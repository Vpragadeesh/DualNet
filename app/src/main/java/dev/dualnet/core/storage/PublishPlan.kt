package dev.dualnet.core.storage

import java.io.File

/** How one payload should land in the chosen folder: reuse the exact-name document or create it. */
data class PublishPlan(
    val targetName: String,
    val reuseExisting: Boolean,
)

object PublishPlanResolver {
    /**
     * Exact-match (case-sensitive) resolution of [desiredName] against the names
     * already present. A numbered duplicate such as `"report (1).pdf"` never
     * counts as a match for `"report.pdf"`: the caller creates `report.pdf`
     * itself rather than truncating the duplicate MediaProvider made earlier.
     */
    fun resolve(existingNames: Collection<String>, desiredName: String): PublishPlan {
        val target = sanitizeName(desiredName)
        return PublishPlan(targetName = target, reuseExisting = target in existingNames)
    }
}

/**
 * Names SAF/DocumentsProvider reject or mishandle (`/ \ : * ? " < > |` and
 * control characters) become `_`. `"."`/`".."` and empty results fall back to
 * `"download"` so a publish never targets a traversal or empty name.
 */
fun sanitizeName(raw: String): String {
    val sb = StringBuilder(raw.length)
    for (ch in raw) {
        if (ch.code < 0x20 || ch.code == 0x7F || ch in "/\\:*?\"<>|") {
            sb.append('_')
        } else {
            sb.append(ch)
        }
    }
    val cleaned = sb.toString().trim()
    return if (cleaned.isEmpty() || cleaned == "." || cleaned == "..") "download" else cleaned
}

/**
 * One entry of a payload walk. [sourcePath] is where the bytes actually live on
 * disk (raw, unsanitised) and [targetPath] is what to create in the chosen
 * folder (sanitised). They differ whenever a torrent name contains a character
 * SAF rejects, and conflating them makes the copier read a file that does not
 * exist. Both use `/` separators.
 */
data class WalkEntry(
    val sourcePath: String,
    val targetPath: String,
    val isDirectory: Boolean,
)

/**
 * Walk order for a payload with the root's own entry excluded, so a copier is a
 * flat loop. A single file yields one non-directory entry. Within each
 * directory, files come before subdirectories (each followed by its own
 * contents), names sorted — deterministic on every platform and parents always
 * precede their children.
 */
fun walkEntries(source: File): List<WalkEntry> {
    if (!source.isDirectory) {
        val name = source.name
        return listOf(WalkEntry(name, sanitizeName(name), false))
    }
    val out = mutableListOf<WalkEntry>()
    fun walk(dir: File, sourcePrefix: String, targetPrefix: String) {
        val children = dir.listFiles()?.sortedBy { it.name } ?: return
        for (child in children.filter { !it.isDirectory }) {
            out += WalkEntry(
                "$sourcePrefix${child.name}",
                "$targetPrefix${sanitizeName(child.name)}",
                false,
            )
        }
        for (child in children.filter { it.isDirectory }) {
            val sourceRel = "$sourcePrefix${child.name}"
            val targetRel = "$targetPrefix${sanitizeName(child.name)}"
            out += WalkEntry(sourceRel, targetRel, true)
            walk(child, "$sourceRel/", "$targetRel/")
        }
    }
    walk(source, "", "")
    return out
}

/** Target-side projection of [walkEntries]: `(sanitised path, isDirectory)`. */
fun relativePaths(source: File): List<Pair<String, Boolean>> =
    walkEntries(source).map { it.targetPath to it.isDirectory }

/**
 * A sibling document name derived from [name], e.g. `report.dualnet-part.pdf`.
 *
 * Only the last extension is kept at the end so a provider still infers the
 * type; a name with no extension (`Makefile`) or a leading dot (`.hidden`) just
 * gains the suffix. The result is sanitised, so a hostile torrent name cannot
 * smuggle a separator into the temp/backup document.
 */
fun siblingName(name: String, suffix: String): String {
    val clean = sanitizeName(name)
    val dot = clean.lastIndexOf('.')
    return if (dot > 0 && dot < clean.length - 1) {
        "${clean.substring(0, dot)}.$suffix${clean.substring(dot)}"
    } else {
        "$clean.$suffix"
    }
}

/**
 * Target paths produced by more than one entry, sorted.
 *
 * Sanitising is not injective: `a:b.txt` and `a?b.txt` both become `a_b.txt`,
 * and a file `Subs` plus a directory `S?bs` can collide too. Copying both would
 * have the second silently overwrite the first, so the caller refuses the
 * publish instead. Path comparison is case-sensitive, matching how providers
 * are queried by display name.
 */
fun targetCollisions(entries: List<WalkEntry>): List<String> =
    entries.groupBy { it.targetPath }
        .filterValues { it.size > 1 }
        .keys
        .sorted()
