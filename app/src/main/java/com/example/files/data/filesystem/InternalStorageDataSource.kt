package com.example.files.data.filesystem

import java.io.File
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Lists only the app's private filesDir; it does not expose shared device storage. */
class InternalStorageDataSource(filesDirectory: File) {
    private val root = filesDirectory.canonicalFile

    suspend fun list(path: String?): List<File> = withContext(Dispatchers.IO) {
        val directory = resolveDirectory(path)
        directory.listFiles()
            ?.sortedWith(compareBy<File> { !it.isDirectory }.thenBy { it.name.lowercase() })
            ?: throw IOException("Could not read directory: ${directory.name}")
    }

    fun resolvePath(path: String?): File {
        if (path == null) return root
        val directory = File(path).canonicalFile
        if (!directory.isWithin(root)) {
            throw SecurityException("Requested path is outside app-private storage")
        }
        return directory
    }

    private fun resolveDirectory(path: String?): File {
        val directory = resolvePath(path)
        if (!directory.exists() || !directory.isDirectory || !directory.canRead()) {
            throw IOException("Directory is unavailable or unreadable")
        }
        return directory
    }

    private fun File.isWithin(parent: File): Boolean =
        this == parent || generateSequence(this.parentFile) { it.parentFile }.any { it == parent }
}
