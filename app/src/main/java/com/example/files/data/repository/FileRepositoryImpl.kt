package com.example.files.data.repository

import com.example.files.data.filesystem.InternalStorageDataSource
import com.example.files.data.saf.SafDirectoryDataSource
import com.example.files.domain.model.DirectoryContents
import com.example.files.domain.model.FileEntry
import com.example.files.domain.repository.FileRepository

class FileRepositoryImpl(
    private val dataSource: InternalStorageDataSource,
    private val safDataSource: SafDirectoryDataSource,
) : FileRepository {
    override suspend fun listDirectory(path: String?): DirectoryContents {
        if (path != null && SafDirectoryDataSource.isSafLocation(path)) {
            return safDataSource.list(path)
        }

        val directory = dataSource.resolvePath(path)
        val entries = dataSource.list(directory.path).map { file ->
            FileEntry(
                path = file.canonicalPath,
                name = file.name,
                isDirectory = file.isDirectory,
                sizeBytes = if (file.isFile) file.length() else 0L,
                modifiedAtMillis = file.lastModified(),
            )
        }
        val isRoot = directory == dataSource.resolvePath(null)

        return DirectoryContents(
            displayName = if (isRoot) "Internal storage" else directory.name,
            currentPath = directory.path,
            parentPath = directory.parentFile?.path.takeUnless { isRoot },
            entries = entries,
        )
    }

    override suspend fun openSafTree(treeUri: String): DirectoryContents =
        safDataSource.openTree(treeUri)
}
