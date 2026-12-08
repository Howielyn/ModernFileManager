package com.example.files.domain.repository

import com.example.files.domain.model.DirectoryContents

interface FileRepository {
    suspend fun listDirectory(path: String?): DirectoryContents

    suspend fun openSafTree(treeUri: String): DirectoryContents
}
