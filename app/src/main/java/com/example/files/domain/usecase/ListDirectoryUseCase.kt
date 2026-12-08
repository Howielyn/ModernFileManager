package com.example.files.domain.usecase

import com.example.files.domain.model.DirectoryContents
import com.example.files.domain.repository.FileRepository

class ListDirectoryUseCase(
    private val repository: FileRepository,
) {
    suspend operator fun invoke(path: String? = null): DirectoryContents =
        repository.listDirectory(path)
}
