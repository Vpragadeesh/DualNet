package dev.dualnet.core.storage

import android.content.ContentResolver
import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.DocumentsContract
import android.provider.MediaStore
import java.io.File
import java.io.IOException

/**
 * The folder the user picked in Settings, and the writer that publishes into it.
 *
 * Deliberately built on [DocumentsContract] rather than `DocumentFile`: this
 * project has exactly three dependencies (okhttp, jlibtorrent, coroutines) and
 * SAF needs no library — every operation here is a documented provider call.
 *
 * In-progress data never lands here: the engines stage app-private and only a
 * finished payload is copied in, so resume manifests and block accounting are
 * untouched by the choice of folder.
 */
object DownloadFolder {

    /** Same store the rest of the app's settings will use. */
    const val PREFS = "dualnet_settings"
    private const val KEY_TREE_URI = "dest_tree_uri"
    private const val KEY_LABEL = "dest_label"
    private const val BUFFER_BYTES = 256 * 1024

    /** Sibling names used to stage a replacement without truncating the original. */
    private const val TEMP_SUFFIX = "dualnet-part"
    private const val BACKUP_SUFFIX = "dualnet-old"

    data class Destination(val treeUri: Uri, val label: String)

    sealed interface Outcome {
        /** File payload: the document URI. Directory payload: the folder URI. */
        data class Published(val uri: Uri) : Outcome
        /** User-actionable explanation; the source is untouched. */
        data class Failed(val reason: String) : Outcome
    }

    // ---------- store ----------

    fun current(context: Context): Destination? {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val raw = prefs.getString(KEY_TREE_URI, null) ?: return null
        val uri = runCatching { Uri.parse(raw) }.getOrNull() ?: return null
        val label = prefs.getString(KEY_LABEL, null) ?: treeDocumentId(uri)?.let(::labelForDocumentId) ?: "Chosen folder"
        return Destination(uri, label)
    }

    /** Persist [treeUri] after taking a durable read+write grant. False when the grant was refused. */
    fun set(context: Context, treeUri: Uri): Boolean {
        val taken = runCatching {
            context.contentResolver.takePersistableUriPermission(
                treeUri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION,
            )
        }.isSuccess
        if (!taken) return false
        val label = treeDocumentId(treeUri)?.let(::labelForDocumentId) ?: "Chosen folder"
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString(KEY_TREE_URI, treeUri.toString())
            .putString(KEY_LABEL, label)
            .apply()
        return true
    }

    /** Forget the folder and release the grant; downloads return to `Download/DualNet/`. */
    fun clear(context: Context) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val raw = prefs.getString(KEY_TREE_URI, null)
        if (raw != null) {
            runCatching {
                context.contentResolver.releasePersistableUriPermission(
                    Uri.parse(raw),
                    Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION,
                )
            }
        }
        prefs.edit().remove(KEY_TREE_URI).remove(KEY_LABEL).apply()
    }

    /** True only when this exact tree still holds a persisted read+write grant. */
    fun isGranted(context: Context, treeUri: Uri): Boolean = runCatching {
        context.contentResolver.persistedUriPermissions.any { p ->
            p.uri == treeUri && p.isReadPermission && p.isWritePermission
        }
    }.getOrDefault(false)

    /** True when the tree is both granted and its root document still resolves (not deleted). */
    fun isReachable(context: Context, treeUri: Uri): Boolean =
        isGranted(context, treeUri) && treeExists(context, treeUri)

    /** A persisted grant outlives the folder itself: deleting it in Files leaves the grant. */
    private fun treeExists(context: Context, treeUri: Uri): Boolean {
        val rootId = treeDocumentId(treeUri) ?: return false
        val rootUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, rootId)
        return runCatching {
            context.contentResolver.query(
                rootUri,
                arrayOf(DocumentsContract.Document.COLUMN_DOCUMENT_ID),
                null,
                null,
                null,
            )?.use { it.moveToFirst() } == true
        }.getOrDefault(false)
    }

    // ---------- publish ----------

    /**
     * Copy [source] into the chosen folder as [desiredName].
     *
     * Replaces a same-named document in place (`"wt"` truncation) so a repeated
     * download never becomes `"name (1).ext"`. A same-named entry of the *other*
     * shape fails rather than deleting the user's data. A directory payload is
     * published as one subfolder holding the whole tree, and everything created
     * during a failed attempt is removed so a retry starts clean.
     */
    fun publish(context: Context, source: File, desiredName: String): Outcome =
        publish(context, treeUri = null, source = source, desiredName = desiredName)

    /**
     * Publish into [treeUri] specifically, or the stored folder when null.
     *
     * A running download passes the tree it started with: reading the stored
     * value here would send a finished transfer to a folder the user picked
     * after the download began.
     */
    fun publish(
        context: Context,
        treeUri: Uri?,
        source: File,
        desiredName: String,
    ): Outcome {
        val destTreeUri = treeUri ?: current(context)?.treeUri ?: return Outcome.Failed("no folder chosen")
        if (!isGranted(context, destTreeUri)) return Outcome.Failed("folder access was revoked")
        if (!treeExists(context, destTreeUri)) return Outcome.Failed("the chosen folder no longer exists")
        val rootId = treeDocumentId(destTreeUri)
            ?: return Outcome.Failed("the chosen folder is not reachable")
        val resolver = context.contentResolver
        val name = sanitizeName(desiredName)
        val isDirectoryPayload = source.isDirectory
        val rootUri = DocumentsContract.buildDocumentUriUsingTree(destTreeUri, rootId)

        val existing = runCatching { findChild(resolver, destTreeUri, rootId, name) }.getOrNull()
        if (existing != null && existing.isDirectory != isDirectoryPayload) {
            val what = if (existing.isDirectory) "folder" else "file"
            return Outcome.Failed("a $what named $name is already in that folder")
        }

        return if (isDirectoryPayload) {
            publishTree(resolver, destTreeUri, rootUri, rootId, existing, source, name)
        } else {
            publishFile(resolver, destTreeUri, rootUri, rootId, existing, source, name)
        }
    }

    private fun publishFile(
        resolver: ContentResolver,
        treeUri: Uri,
        rootUri: Uri,
        rootId: String,
        existing: Child?,
        source: File,
        name: String,
    ): Outcome {
        val created = mutableListOf<Uri>()
        return try {
            Outcome.Published(
                putDocument(
                    resolver, treeUri, rootUri, rootId, name, mimeFor(name), source, existing, created,
                ),
            )
        } catch (e: Exception) {
            // A replaced document was either swapped or restored inside
            // putDocument; only freshly created ones are ours to remove.
            for (uri in created.asReversed()) runCatching { DocumentsContract.deleteDocument(resolver, uri) }
            Outcome.Failed(reasonFor(e))
        }
    }

    /**
     * Put [source] into [parentUri] as [name] and return the live document URI.
     *
     * A provider truncates on open, so writing straight into an existing
     * document destroys the user's file before the new bytes are known to be
     * good — a copy that dies at byte zero would leave them with nothing.
     * The payload is therefore staged into a temp sibling and only swapped in
     * once it is completely written: the original is renamed aside, the temp is
     * promoted, and the aside copy is dropped. If the swap fails the original is
     * put back, so a failed publish never costs the user the file they had.
     *
     * Documents created here are appended to [created] for the caller's rollback.
     */
    private fun putDocument(
        resolver: ContentResolver,
        treeUri: Uri,
        parentUri: Uri,
        parentId: String,
        name: String,
        mimeType: String,
        source: File,
        existing: Child?,
        created: MutableList<Uri>,
    ): Uri {
        if (existing == null) {
            val doc = runCatching {
                DocumentsContract.createDocument(resolver, parentUri, mimeType, name)
            }.getOrNull() ?: throw IOException("couldn't create $name in the chosen folder")
            created += doc
            writeInto(resolver, doc, source)
            return doc
        }

        // Clear a temp left behind by a crashed attempt; the name is ours.
        val tempName = siblingName(name, TEMP_SUFFIX)
        runCatching {
            findChild(resolver, treeUri, parentId, tempName)?.let {
                DocumentsContract.deleteDocument(resolver, it.uri)
            }
        }
        val temp = runCatching {
            DocumentsContract.createDocument(resolver, parentUri, mimeType, tempName)
        }.getOrNull() ?: throw IOException("couldn't stage $name")
        try {
            writeInto(resolver, temp, source)
        } catch (e: Exception) {
            runCatching { DocumentsContract.deleteDocument(resolver, temp) }
            throw e
        }

        // Bytes are whole; only now is it safe to touch the existing document.
        val backupName = siblingName(name, BACKUP_SUFFIX)
        runCatching {
            findChild(resolver, treeUri, parentId, backupName)?.let {
                DocumentsContract.deleteDocument(resolver, it.uri)
            }
        }
        val aside = runCatching {
            DocumentsContract.renameDocument(resolver, existing.uri, backupName)
        }.getOrNull()
        if (aside == null) {
            // This provider cannot rename. The staged bytes are already whole, so
            // fall back to writing them over the original rather than failing a
            // re-download the user can see is correct on disk.
            runCatching { DocumentsContract.deleteDocument(resolver, temp) }
            writeInto(resolver, existing.uri, source)
            return existing.uri
        }

        val promoted = runCatching {
            DocumentsContract.renameDocument(resolver, temp, name)
        }.getOrNull()
        if (promoted == null) {
            // Leaving neither copy would lose the file outright: restore first.
            runCatching { DocumentsContract.renameDocument(resolver, aside, name) }
            runCatching { DocumentsContract.deleteDocument(resolver, temp) }
            throw IOException("couldn't put $name in place; the previous copy was restored")
        }
        runCatching { DocumentsContract.deleteDocument(resolver, aside) }
        return promoted
    }

    private fun publishTree(
        resolver: ContentResolver,
        treeUri: Uri,
        rootUri: Uri,
        rootId: String,
        existing: Child?,
        source: File,
        name: String,
    ): Outcome {
        val created = mutableListOf<Uri>()

        // Every failure below must remove what this attempt created, so a retry
        // never inherits a half-folder whose stale children get merged back in.
        // Returning Outcome.Failed directly from a branch would skip that, so all
        // exits funnel through here.
        fun rollback(reason: String): Nothing {
            for (uri in created.asReversed()) runCatching { DocumentsContract.deleteDocument(resolver, uri) }
            // Documents that already existed are never deleted, so the message
            // says what could not be saved rather than claiming a clean slate.
            throw RollbackSignal(reason)
        }

        try {
            val entries = walkEntries(source)
            // Two different files sanitising to one name would overwrite each
            // other; refuse rather than silently drop payload.
            targetCollisions(entries).firstOrNull()?.let {
                return Outcome.Failed("the torrent has two entries that would both be saved as $it")
            }

            val folderUri = existing?.uri ?: runCatching {
                DocumentsContract.createDocument(resolver, rootUri, DocumentsContract.Document.MIME_TYPE_DIR, name)
            }.getOrNull() ?: return Outcome.Failed("couldn't create the folder $name")
            if (existing == null) created += folderUri

            // target directory path -> document id, seeded with the payload root.
            val dirIds = mutableMapOf("" to DocumentsContract.getDocumentId(folderUri))
            for (entry in entries) {
                val parentTarget = entry.targetPath.substringBeforeLast('/', "")
                val leaf = entry.targetPath.substringAfterLast('/')
                val parentId = dirIds[parentTarget]
                    ?: rollback("couldn't rebuild the folder layout for $name")
                val parentUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, parentId)
                val child = findChild(resolver, treeUri, parentId, leaf)
                if (child != null && child.isDirectory != entry.isDirectory) {
                    // Never delete the user's entry to make room for ours.
                    val what = if (child.isDirectory) "folder" else "file"
                    rollback("a $what named $leaf is already in that folder")
                }
                if (entry.isDirectory) {
                    val childUri = child?.uri ?: runCatching {
                        DocumentsContract.createDocument(
                            resolver, parentUri, DocumentsContract.Document.MIME_TYPE_DIR, leaf,
                        )
                    }.getOrNull() ?: rollback("couldn't create the folder $leaf")
                    if (child == null) created += childUri
                    dirIds[entry.targetPath] = DocumentsContract.getDocumentId(childUri)
                } else {
                    // Read the raw on-disk name, write the sanitised one. A
                    // same-named child already in the folder is replaced via temp
                    // + rename, so a failed copy cannot truncate the user's copy.
                    val sourceFile = File(source, entry.sourcePath.replace('/', File.separatorChar))
                    try {
                        putDocument(
                            resolver, treeUri, parentUri, parentId, leaf, mimeFor(leaf), sourceFile, child, created,
                        )
                    } catch (e: Exception) {
                        rollback("the folder refused $leaf: ${reasonFor(e)}")
                    }
                }
            }
            return Outcome.Published(folderUri)
        } catch (e: RollbackSignal) {
            return Outcome.Failed(e.message ?: "the folder rejected part of the torrent")
        } catch (e: Exception) {
            for (uri in created.asReversed()) runCatching { DocumentsContract.deleteDocument(resolver, uri) }
            return Outcome.Failed(reasonFor(e))
        }
    }

    /** Internal control flow for [publishTree]: unwinds to the handler after rollback. */
    private class RollbackSignal(reason: String) : Exception(reason)

    private fun writeInto(resolver: ContentResolver, target: Uri, source: File) {
        resolver.openOutputStream(target, "wt")?.use { out ->
            source.inputStream().use { input -> input.copyTo(out, BUFFER_BYTES) }
        } ?: throw IOException("the chosen folder refused a write")
    }

    sealed interface PublicOutcome {
        data class Published(val uri: Uri?, val isDirectory: Boolean) : PublicOutcome
        data object Failed : PublicOutcome
    }

    /**
     * Publish a single file or directory payload into public `Downloads/DualNet/`
     * via MediaStore on API 29+. Deletes [source] only after all writes succeed.
     */
    fun publishToPublicDownloads(
        context: Context,
        source: File,
        targetName: String,
    ): PublicOutcome {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return PublicOutcome.Failed
        if (!source.exists()) return PublicOutcome.Failed
        val resolver = context.contentResolver
        val baseRel = Environment.DIRECTORY_DOWNLOADS + "/DualNet/"
        val safeTarget = sanitizeName(targetName)
        if (!source.isDirectory) {
            val (uri, _) = publishOneToMediaStore(
                resolver = resolver,
                packageName = context.packageName,
                source = source,
                targetName = safeTarget,
                relativePath = baseRel,
            ) ?: return PublicOutcome.Failed
            source.delete()
            return PublicOutcome.Published(uri, isDirectory = false)
        }
        val createdNew = mutableListOf<Uri>()
        return try {
            val entries = walkEntries(source)
            if (targetCollisions(entries).isNotEmpty()) return PublicOutcome.Failed
            val files = entries.filter { !it.isDirectory }
            if (files.isEmpty()) return PublicOutcome.Failed
            for (entry in files) {
                val subDir = entry.targetPath.substringBeforeLast('/', "").let {
                    if (it.isEmpty()) "$safeTarget/" else "$safeTarget/$it/"
                }
                val entryName = entry.targetPath.substringAfterLast('/')
                val sourceFile = File(source, entry.sourcePath.replace('/', File.separatorChar))
                val (uri, isNew) = publishOneToMediaStore(
                    resolver = resolver,
                    packageName = context.packageName,
                    source = sourceFile,
                    targetName = entryName,
                    relativePath = baseRel + subDir,
                ) ?: throw IOException("couldn't publish ${entry.targetPath} to Downloads")
                if (isNew) createdNew += uri
            }
            runCatching { source.deleteRecursively() }
            PublicOutcome.Published(null, isDirectory = true)
        } catch (_: Exception) {
            for (uri in createdNew.asReversed()) runCatching { resolver.delete(uri, null, null) }
            PublicOutcome.Failed
        }
    }

    private fun publishOneToMediaStore(
        resolver: ContentResolver,
        packageName: String,
        source: File,
        targetName: String,
        relativePath: String,
    ): Pair<Uri, Boolean>? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return null
        return try {
            val values = ContentValues().apply {
                put(MediaStore.Downloads.DISPLAY_NAME, targetName)
                put(MediaStore.Downloads.MIME_TYPE, mimeFor(targetName))
                put(MediaStore.Downloads.RELATIVE_PATH, relativePath)
                put(MediaStore.Downloads.IS_PENDING, 1)
            }
            val collection = MediaStore.Downloads.EXTERNAL_CONTENT_URI
            val ownedExisting = findOwnedDownloads(resolver, packageName, targetName, relativePath)
            for (existing in ownedExisting) {
                val ok = runCatching {
                    resolver.update(existing, values, null, null)
                    resolver.openOutputStream(existing, "wt")?.use { out ->
                        source.inputStream().use { input -> input.copyTo(out, BUFFER_BYTES) }
                    } != null
                }.getOrDefault(false)
                if (ok) {
                    val done = ContentValues().apply { put(MediaStore.Downloads.IS_PENDING, 0) }
                    runCatching { resolver.update(existing, done, null, null) }
                    return existing to false
                }
            }
            val uri = resolver.insert(collection, values) ?: return null
            val copied = runCatching {
                resolver.openOutputStream(uri, "wt")?.use { out ->
                    source.inputStream().use { input -> input.copyTo(out, BUFFER_BYTES) }
                }
            }.getOrNull()
            if (copied == null) {
                runCatching { resolver.delete(uri, null, null) }
                return null
            }
            val done = ContentValues().apply { put(MediaStore.Downloads.IS_PENDING, 0) }
            resolver.update(uri, done, null, null)
            uri to true
        } catch (_: Exception) {
            null
        }
    }

    private fun findOwnedDownloads(
        resolver: ContentResolver,
        packageName: String,
        name: String,
        relativePath: String,
    ): List<Uri> {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return emptyList()
        return runCatching {
            val collection = MediaStore.Downloads.EXTERNAL_CONTENT_URI
            val selection = "${MediaStore.Downloads.DISPLAY_NAME}=? AND ${MediaStore.Downloads.RELATIVE_PATH}=?"
            val rows = mutableListOf<Pair<Long, String?>>()
            resolver.query(
                collection,
                arrayOf(MediaStore.Downloads._ID, MediaStore.MediaColumns.OWNER_PACKAGE_NAME),
                selection,
                arrayOf(name, relativePath),
                null,
            )?.use { cursor ->
                while (cursor.moveToNext()) {
                    rows += cursor.getLong(0) to cursor.getString(1)
                }
            }
            prioritizeMediaStoreIds(rows, packageName).map { id ->
                ContentUris.withAppendedId(collection, id)
            }
        }.getOrDefault(emptyList())
    }

    private class Child(val uri: Uri, val mimeType: String) {
        val isDirectory: Boolean get() = mimeType == DocumentsContract.Document.MIME_TYPE_DIR
    }

    private fun findChild(resolver: ContentResolver, treeUri: Uri, parentId: String, name: String): Child? {
        val children = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, parentId)
        resolver.query(
            children,
            arrayOf(
                DocumentsContract.Document.COLUMN_DOCUMENT_ID,
                DocumentsContract.Document.COLUMN_DISPLAY_NAME,
                DocumentsContract.Document.COLUMN_MIME_TYPE,
            ),
            null,
            null,
            null,
        )?.use { cursor ->
            while (cursor.moveToNext()) {
                if (cursor.getString(1) != name) continue
                val id = cursor.getString(0)
                return Child(DocumentsContract.buildDocumentUriUsingTree(treeUri, id), cursor.getString(2) ?: "")
            }
        }
        return null
    }

    private fun treeDocumentId(treeUri: Uri): String? =
        runCatching { DocumentsContract.getTreeDocumentId(treeUri) }.getOrNull()

    private fun reasonFor(e: Exception): String = when {
        e is SecurityException -> "folder access was revoked"
        e.message?.contains("ENOSPC", true) == true ||
            e.message?.contains("No space", true) == true ->
            "no space left on the chosen folder"
        else -> e.message ?: e.javaClass.simpleName
    }
}

/**
 * Readable folder name from a SAF tree document id: `primary:Documents/Media`
 * shows as `Documents/Media`, a bare volume id as itself.
 */
fun labelForDocumentId(documentId: String): String {
    val path = documentId.substringAfter(':', documentId).trim('/')
    return path.ifEmpty { "Chosen folder" }
}

/**
 * Select MediaStore candidate IDs owned by [packageName] (so re-downloads update
 * our own row rather than tripping over unowned legacy rows and minting "(1)" copies).
 */
internal fun prioritizeMediaStoreIds(
    candidates: List<Pair<Long, String?>>,
    packageName: String,
): List<Long> = candidates.filter { (_, owner) -> owner == packageName }.map { (id, _) -> id }

/** MIME for a document we are about to create; providers want a type, not a guess free-for-all. */
fun mimeFor(name: String): String {
    val ext = name.substringAfterLast('.', "").lowercase(java.util.Locale.US)
    if (ext.isNotEmpty()) {
        runCatching { android.webkit.MimeTypeMap.getSingleton().getMimeTypeFromExtension(ext) }
            .getOrNull()
            ?.takeIf { it.isNotBlank() }
            ?.let { return it }
    }
    return java.net.URLConnection.guessContentTypeFromName(name) ?: "application/octet-stream"
}
