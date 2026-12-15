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
 * Walk order for a payload: `(relativePath, isDirectory)` entries with the
 * root's own entry excluded, so a copier is a flat loop. A single file yields
 * `[("<name>", false)]`. Within each directory, files come before
 * subdirectories (each followed by its own contents), names sorted — the
 * order is deterministic on every platform and parents always precede their
 * children. Separators are always `/`.
 */
fun relativePaths(source: File): List<Pair<String, Boolean>> {
    if (!source.isDirectory) {
        return listOf(sanitizeName(source.name).ifBlank { "download" } to false)
    }
    val out = mutableListOf<Pair<String, Boolean>>()
    fun walk(dir: File, prefix: String) {
        val children = dir.listFiles()?.sortedBy { it.name } ?: return
        // Every segment is sanitised: a torrent's own file/folder names are not
        // under our control and a single ':' would fail document creation.
        // Files first, then directories (with their contents) — see KDoc.
        for (child in children.filter { !it.isDirectory }) {
            out += "$prefix${sanitizeName(child.name)}" to false
        }
        for (child in children.filter { it.isDirectory }) {
            val rel = "$prefix${sanitizeName(child.name)}"
            out += rel to true
            walk(child, "$rel/")
        }
    }
    walk(source, "")
    return out
}
