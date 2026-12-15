package dev.dualnet.core.storage

import android.content.ContentResolver
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.DocumentsContract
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
    private const val BUFFER_BYTES = 8 * 1024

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
            publishFile(resolver, rootUri, existing, source, name)
        }
    }

    private fun publishFile(
        resolver: ContentResolver,
        rootUri: Uri,
        existing: Child?,
        source: File,
        name: String,
    ): Outcome {
        val target = existing?.uri ?: runCatching {
            DocumentsContract.createDocument(resolver, rootUri, mimeFor(name), name)
        }.getOrNull() ?: return Outcome.Failed("couldn't create $name in the chosen folder")
        return try {
            writeInto(resolver, target, source)
            Outcome.Published(target)
        } catch (e: Exception) {
            // Only a document this call created is ours to remove.
            if (existing == null) runCatching { DocumentsContract.deleteDocument(resolver, target) }
            Outcome.Failed(reasonFor(e))
        }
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
                    ?: return Outcome.Failed("couldn't rebuild the folder layout for $name")
                val parentUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, parentId)
                val child = findChild(resolver, treeUri, parentId, leaf)
                if (child != null && child.isDirectory != entry.isDirectory) {
                    // Never delete the user's entry to make room for ours.
                    val what = if (child.isDirectory) "folder" else "file"
                    return Outcome.Failed("a $what named $leaf is already in that folder")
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
                    // Read the raw on-disk name, write the sanitised one.
                    val sourceFile = File(source, entry.sourcePath.replace('/', File.separatorChar))
                    val childUri = child?.uri ?: runCatching {
                        DocumentsContract.createDocument(resolver, parentUri, mimeFor(leaf), leaf)
                    }.getOrNull() ?: rollback("couldn't create $leaf")
                    if (child == null) created += childUri
                    try {
                        writeInto(resolver, childUri, sourceFile)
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

/** MIME for a document we are about to create; providers want a type, not a guess free-for-all. */
fun mimeFor(name: String): String =
    java.net.URLConnection.guessContentTypeFromName(name) ?: "application/octet-stream"
