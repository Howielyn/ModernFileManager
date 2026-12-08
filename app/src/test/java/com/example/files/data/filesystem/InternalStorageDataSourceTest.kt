package com.example.files.data.filesystem

import java.io.File
import java.nio.file.Files
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

class InternalStorageDataSourceTest {
    @Test
    fun listsDirectChildrenWithDirectoriesFirst() = runBlocking {
        val root = Files.createTempDirectory("file-manager-test").toFile()
        try {
            File(root, "b.txt").writeText("data")
            File(root, "a-folder").mkdir()
            File(root, "a.txt").writeText("data")

            val result = InternalStorageDataSource(root).list(null)

            assertEquals(listOf("a-folder", "a.txt", "b.txt"), result.map(File::getName))
            assertTrue(result.first().isDirectory)
        } finally {
            root.deleteRecursively()
        }
    }

    @Test
    fun rejectsPathsOutsideThePrivateRoot() = runBlocking {
        val root = Files.createTempDirectory("file-manager-root").toFile()
        val outside = Files.createTempDirectory("file-manager-outside").toFile()
        try {
            val source = InternalStorageDataSource(root)
            try {
                source.list(outside.path)
                fail("Expected paths outside the app-private root to be rejected")
            } catch (_: SecurityException) {
                // Expected: callers cannot traverse outside filesDir.
            }
        } finally {
            root.deleteRecursively()
            outside.deleteRecursively()
        }
    }
}
