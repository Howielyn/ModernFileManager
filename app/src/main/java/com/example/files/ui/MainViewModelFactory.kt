package com.example.files.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.files.domain.usecase.ListDirectoryUseCase
import com.example.files.domain.usecase.OpenSafTreeUseCase

class MainViewModelFactory(
    private val listDirectory: ListDirectoryUseCase,
    private val openSafTree: OpenSafTreeUseCase,
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        require(modelClass.isAssignableFrom(MainViewModel::class.java)) {
            "Unsupported ViewModel type: ${modelClass.name}"
        }
        return MainViewModel(listDirectory, openSafTree) as T
    }
}
