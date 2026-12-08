package com.example.files.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.files.R
import com.example.files.domain.model.FileEntry
import java.text.DateFormat
import java.util.Date

class FileEntryAdapter(
    private val onClick: (FileEntry) -> Unit,
) : ListAdapter<FileEntry, FileEntryAdapter.FileEntryViewHolder>(DiffCallback) {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FileEntryViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_file_entry, parent, false)
        return FileEntryViewHolder(view, onClick)
    }

    override fun onBindViewHolder(holder: FileEntryViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class FileEntryViewHolder(
        itemView: View,
        private val onClick: (FileEntry) -> Unit,
    ) : RecyclerView.ViewHolder(itemView) {
        private val name: TextView = itemView.findViewById(R.id.file_name)
        private val details: TextView = itemView.findViewById(R.id.file_details)

        fun bind(entry: FileEntry) {
            name.text = entry.name
            val modified = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT)
                .format(Date(entry.modifiedAtMillis))
            details.text = if (entry.isDirectory) {
                itemView.context.getString(R.string.folder_details, modified)
            } else {
                itemView.context.getString(R.string.file_details, formatSize(entry.sizeBytes), modified)
            }
            itemView.isClickable = entry.isDirectory
            itemView.isFocusable = entry.isDirectory
            itemView.setOnClickListener { if (entry.isDirectory) onClick(entry) }
        }

        private fun formatSize(bytes: Long): String = when {
            bytes < 1024 -> itemView.context.getString(R.string.size_bytes, bytes)
            bytes < 1024 * 1024 -> itemView.context.getString(R.string.size_kilobytes, bytes / 1024.0)
            else -> itemView.context.getString(R.string.size_megabytes, bytes / (1024.0 * 1024.0))
        }
    }

    private companion object DiffCallback : DiffUtil.ItemCallback<FileEntry>() {
        override fun areItemsTheSame(oldItem: FileEntry, newItem: FileEntry): Boolean =
            oldItem.path == newItem.path

        override fun areContentsTheSame(oldItem: FileEntry, newItem: FileEntry): Boolean =
            oldItem == newItem
    }
}
