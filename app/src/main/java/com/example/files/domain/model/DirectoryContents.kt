package com.example.files.domain.model

data class DirectoryContents(
    val displayName: String,
    val currentPath: String,
    val parentPath: String?,
    val entries: List<FileEntry>,
)
