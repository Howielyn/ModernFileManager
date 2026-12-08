package com.example.files.ui

import com.example.files.domain.model.DirectoryContents

data class FileBrowserUiState(
    val directory: DirectoryContents? = null,
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
)
