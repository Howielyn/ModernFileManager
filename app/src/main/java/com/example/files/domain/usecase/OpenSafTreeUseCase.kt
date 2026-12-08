package com.example.files.domain.usecase

import com.example.files.domain.model.DirectoryContents
import com.example.files.domain.repository.FileRepository

class OpenSafTreeUseCase(
    private val repository: FileRepository,
) {
    suspend operator fun invoke(treeUri: String): DirectoryContents =
        repository.openSafTree(treeUri)
}
