package com.example.files.data.saf

import android.content.ContentResolver
import android.net.Uri
import android.provider.DocumentsContract
import android.util.Base64
import com.example.files.domain.model.DirectoryContents
import com.example.files.domain.model.FileEntry
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class SafDirectoryDataSource(
    private val contentResolver: ContentResolver,
    private val storageAccess: SafStorageAccess,
) {
    suspend fun openTree(treeUriString: String): DirectoryContents = withContext(Dispatchers.IO) {
        val treeUri = Uri.parse(treeUriString)
        if (!DocumentsContract.isTreeUri(treeUri)) {
            throw IOException("The selected location is not a document tree")
        }
        storageAccess.persistTreeReadPermission(treeUri)
        val rootDocumentId = DocumentsContract.getTreeDocumentId(treeUri)
        listBlocking(createLocation(treeUri, listOf(rootDocumentId)))
    }

    suspend fun list(location: String): DirectoryContents = withContext(Dispatchers.IO) {
        listBlocking(location)
    }

    private fun listBlocking(location: String): DirectoryContents {
        val parts = decodeLocation(location)
        val treeUri = parts.first
        val documentIds = parts.second
        val currentDocumentId = documentIds.last()
        val displayName = queryDisplayName(treeUri, currentDocumentId)
        val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, currentDocumentId)
        val cursor = contentResolver.query(childrenUri, PROJECTION, null, null, null)
            ?: throw IOException("The selected provider could not list this directory")

        val entries = cursor.use { result ->
            val idColumn = result.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_DOCUMENT_ID)
            val nameColumn = result.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_DISPLAY_NAME)
            val mimeTypeColumn = result.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_MIME_TYPE)
            val sizeColumn = result.getColumnIndex(DocumentsContract.Document.COLUMN_SIZE)
            val modifiedColumn = result.getColumnIndex(DocumentsContract.Document.COLUMN_LAST_MODIFIED)
            buildList {
                while (result.moveToNext()) {
                    val documentId = result.getString(idColumn)
                    val isDirectory = result.getString(mimeTypeColumn) == DocumentsContract.Document.MIME_TYPE_DIR
                    add(
                        FileEntry(
                            path = createLocation(treeUri, documentIds + documentId),
                            name = result.getString(nameColumn) ?: documentId,
                            isDirectory = isDirectory,
                            sizeBytes = result.longOrZero(sizeColumn).takeUnless { isDirectory } ?: 0L,
                            modifiedAtMillis = result.longOrZero(modifiedColumn),
                        ),
                    )
                }
            }
        }.sortedWith(compareBy<FileEntry> { !it.isDirectory }.thenBy { it.name.lowercase() })

        return DirectoryContents(
            displayName = displayName,
            currentPath = location,
            parentPath = if (documentIds.size > 1) createLocation(treeUri, documentIds.dropLast(1)) else null,
            entries = entries,
        )
    }

    private fun queryDisplayName(treeUri: Uri, documentId: String): String {
        val documentUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, documentId)
        val cursor = contentResolver.query(
            documentUri,
            arrayOf(DocumentsContract.Document.COLUMN_DISPLAY_NAME),
            null,
            null,
            null,
        ) ?: throw IOException("The selected provider could not read this folder")

        return cursor.use { result ->
            if (!result.moveToFirst()) throw IOException("The selected folder is no longer available")
            result.getString(0) ?: "Selected folder"
        }
    }

    private fun android.database.Cursor.longOrZero(column: Int): Long =
        if (column < 0 || isNull(column)) 0L else getLong(column)

    private fun createLocation(treeUri: Uri, documentIds: List<String>): String =
        (listOf(PREFIX, encode(treeUri.toString())) + documentIds.map(::encode)).joinToString("/")

    private fun decodeLocation(location: String): Pair<Uri, List<String>> {
        val segments = location.split('/')
        require(segments.size >= 3 && segments.first() == PREFIX) {
            "Invalid SAF directory location"
        }
        val treeUri = Uri.parse(decode(segments[1]))
        val documentIds = segments.drop(2).map(::decode)
        require(DocumentsContract.isTreeUri(treeUri) && documentIds.isNotEmpty()) {
            "Invalid SAF tree location"
        }
        return treeUri to documentIds
    }

    private fun encode(value: String): String =
        Base64.encodeToString(value.toByteArray(Charsets.UTF_8), Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING)

    private fun decode(value: String): String =
        String(Base64.decode(value, Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING), Charsets.UTF_8)

    companion object {
        const val PREFIX = "saf"

        fun isSafLocation(path: String): Boolean = path.startsWith("$PREFIX/")

        private val PROJECTION = arrayOf(
            DocumentsContract.Document.COLUMN_DOCUMENT_ID,
            DocumentsContract.Document.COLUMN_DISPLAY_NAME,
            DocumentsContract.Document.COLUMN_MIME_TYPE,
            DocumentsContract.Document.COLUMN_SIZE,
            DocumentsContract.Document.COLUMN_LAST_MODIFIED,
        )
    }
}
