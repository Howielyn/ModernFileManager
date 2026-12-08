package com.example.files.ui

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.OnBackPressedCallback
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.files.R
import com.example.files.data.filesystem.InternalStorageDataSource
import com.example.files.data.repository.FileRepositoryImpl
import com.example.files.data.saf.SafDirectoryDataSource
import com.example.files.data.saf.SafStorageAccess
import com.example.files.domain.usecase.ListDirectoryUseCase
import com.example.files.domain.usecase.OpenSafTreeUseCase
import com.google.android.material.appbar.MaterialToolbar
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {
    private val viewModel: MainViewModel by viewModels {
        val dataSource = InternalStorageDataSource(filesDir)
        val safDataSource = SafDirectoryDataSource(contentResolver, SafStorageAccess(contentResolver))
        val repository = FileRepositoryImpl(dataSource, safDataSource)
        MainViewModelFactory(ListDirectoryUseCase(repository), OpenSafTreeUseCase(repository))
    }

    private val chooseFolder = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            result.data?.data?.let { viewModel.openSafTree(it.toString()) }
        }
    }

    private lateinit var toolbar: MaterialToolbar
    private lateinit var progress: View
    private lateinit var message: TextView
    private lateinit var list: RecyclerView
    private lateinit var adapter: FileEntryAdapter
    private lateinit var backCallback: OnBackPressedCallback

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        toolbar = findViewById(R.id.toolbar)
        progress = findViewById(R.id.progress)
        message = findViewById(R.id.message)
        list = findViewById(R.id.file_list)
        adapter = FileEntryAdapter(viewModel::open)
        list.layoutManager = LinearLayoutManager(this)
        list.adapter = adapter

        toolbar.setNavigationOnClickListener { viewModel.navigateUp() }
        toolbar.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                R.id.action_refresh -> {
                    viewModel.refresh()
                    true
                }
                R.id.action_choose_folder -> {
                    chooseFolder.launch(
                        Intent(Intent.ACTION_OPEN_DOCUMENT_TREE).addFlags(
                            Intent.FLAG_GRANT_READ_URI_PERMISSION or
                                Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION,
                        ),
                    )
                    true
                }
                R.id.action_internal_storage -> {
                    viewModel.load()
                    true
                }
                else -> false
            }
        }

        backCallback = object : OnBackPressedCallback(false) {
            override fun handleOnBackPressed() {
                viewModel.navigateUp()
            }
        }
        onBackPressedDispatcher.addCallback(this, backCallback)

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.state.collect(::render)
            }
        }
        viewModel.load()
    }

    private fun render(state: FileBrowserUiState) {
        toolbar.title = state.directory?.displayName ?: getString(R.string.app_name)
        backCallback.isEnabled = state.directory?.parentPath != null
        toolbar.navigationIcon = if (!backCallback.isEnabled) null else
            getDrawable(android.R.drawable.ic_media_previous)
        progress.visibility = if (state.isLoading) View.VISIBLE else View.GONE

        val error = state.errorMessage
        val entries = state.directory?.entries.orEmpty()
        message.text = when {
            error != null -> error
            state.isLoading -> ""
            entries.isEmpty() -> getString(R.string.empty_directory)
            else -> ""
        }
        message.visibility = if (message.text.isEmpty()) View.GONE else View.VISIBLE
        list.visibility = if (state.isLoading || error != null) View.GONE else View.VISIBLE
        adapter.submitList(entries)
    }
}
