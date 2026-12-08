package com.example.files.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.files.domain.model.DirectoryContents
import com.example.files.domain.model.FileEntry
import com.example.files.domain.usecase.ListDirectoryUseCase
import com.example.files.domain.usecase.OpenSafTreeUseCase
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MainViewModel(
    private val listDirectory: ListDirectoryUseCase,
    private val openSafTreeUseCase: OpenSafTreeUseCase,
) : ViewModel() {
    private val mutableState = MutableStateFlow(FileBrowserUiState())
    val state: StateFlow<FileBrowserUiState> = mutableState.asStateFlow()
    private var loadJob: Job? = null

    fun open(entry: FileEntry) {
        if (entry.isDirectory) load(entry.path)
    }

    fun navigateUp() {
        state.value.directory?.parentPath?.let(::load)
    }

    fun refresh() {
        load(state.value.directory?.currentPath)
    }

    fun load(path: String? = null) {
        loadWith { listDirectory(path) }
    }

    fun openSafTree(treeUri: String) {
        loadWith { openSafTreeUseCase(treeUri) }
    }

    private fun loadWith(loadDirectory: suspend () -> DirectoryContents) {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            mutableState.value = mutableState.value.copy(isLoading = true, errorMessage = null)
            try {
                mutableState.value = FileBrowserUiState(directory = loadDirectory(), isLoading = false)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (failure: IOException) {
                mutableState.value = mutableState.value.copy(
                    isLoading = false,
                    errorMessage = failure.message ?: "Could not read this directory",
                )
            } catch (failure: SecurityException) {
                mutableState.value = mutableState.value.copy(
                    isLoading = false,
                    errorMessage = failure.message ?: "This directory is not accessible",
                )
            } catch (failure: IllegalArgumentException) {
                mutableState.value = mutableState.value.copy(
                    isLoading = false,
                    errorMessage = failure.message ?: "The selected location is invalid",
                )
            }
        }
    }
}
