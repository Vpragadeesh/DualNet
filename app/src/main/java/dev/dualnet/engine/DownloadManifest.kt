package dev.dualnet.engine

/**
 * Resume manifest (line format v1, JVM-testable):
 * ```
 * dualnet-manifest-v1
 * url=<request url>
 * total=<bytes>
 * etag=<etag or empty>
 * blockSize=<bytes>
 * completed=<0/1 per block, in index order>
 * ```
 * Values must not contain newlines (URLs/ETags in scope satisfy this).
 * Malformed manifests parse to null -> caller restarts cleanly.
 */
data class DownloadManifest(
    val url: String,
    val totalBytes: Long,
    val etag: String?,
    val blockSize: Long,
    val completed: List<Boolean>,
    val lastModified: String? = null,
) {
    fun serialize(): String = buildString {
        appendLine("dualnet-manifest-v1")
        appendLine("url=$url")
        appendLine("total=$totalBytes")
        appendLine("etag=${etag ?: ""}")
        if (!lastModified.isNullOrBlank()) {
            appendLine("lastModified=$lastModified")
        }
        appendLine("blockSize=$blockSize")
        append("completed=")
        for (b in completed) append(if (b) '1' else '0')
    }

    fun withBlockCompleted(index: Int): DownloadManifest =
        copy(completed = completed.mapIndexed { i, c -> if (i == index) true else c })

    val completedCount: Int get() = completed.count { it }
    val isComplete: Boolean get() = completed.isNotEmpty() && completed.all { it }

    /**
     * End offset of the last claimed-complete block, i.e. the minimum staged
     * file length consistent with this manifest. A shorter staging file means
     * bytes were lost (truncation/eviction) and resuming would leave holes.
     */
    fun claimedEndOffset(): Long = completed.indices
        .filter { completed[it] }
        .maxOfOrNull { idx -> minOf((idx.toLong() + 1) * blockSize, totalBytes) } ?: 0L

    companion object {
        fun parse(text: String): DownloadManifest? {
            val lines = text.lineSequence().map { it.trimEnd('\r') }.filter { it.isNotEmpty() }.toList()
            if (lines.size < 6 || lines[0] != "dualnet-manifest-v1") return null
            val fields = HashMap<String, String>(lines.size)
            for (i in 1 until lines.size) {
                val eq = lines[i].indexOf('=')
                if (eq <= 0) return null
                fields[lines[i].substring(0, eq)] = lines[i].substring(eq + 1)
            }
            val url = fields["url"] ?: return null
            val total = fields["total"]?.toLongOrNull() ?: return null
            val etag = fields["etag"]?.takeIf { it.isNotEmpty() }
            val lastModified = fields["lastModified"]?.takeIf { it.isNotEmpty() }
            val blockSize = fields["blockSize"]?.toLongOrNull() ?: return null
            val completedRaw = fields["completed"] ?: return null
            if (total <= 0 || blockSize <= 0) return null
            if (completedRaw.any { it != '0' && it != '1' }) return null
            val completed = completedRaw.map { it == '1' }
            // Cross-check block count against plan size for total/blockSize.
            val expectedBlocks = ChunkPlanner.plan(total, blockSize).size
            if (completed.size != expectedBlocks) return null
            return DownloadManifest(url, total, etag, blockSize, completed, lastModified)
        }
    }
}
