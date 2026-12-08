package com.example.files.data.saf

import android.content.ContentResolver
import android.content.Intent
import android.net.Uri

/**
 * Persists a user-granted Storage Access Framework tree permission.
 *
 * API 21 introduced ACTION_OPEN_DOCUMENT_TREE. Legacy shared-storage
 * permissions are install-time on API 21-22 and runtime permissions on API
 * 23-28; user-selected trees avoid broad access. Android 10 (API 29)
 * introduced scoped storage, and Android 11+ restricts access to some
 * shared-storage roots and app-private directories. SAF grants access only to
 * the tree selected by the user. App-private filesDir remains directly
 * accessible to this app on every supported API level.
 */
class SafStorageAccess(
    private val contentResolver: ContentResolver,
) {
    fun persistTreeReadPermission(uri: Uri) {
        contentResolver.takePersistableUriPermission(
            uri,
            Intent.FLAG_GRANT_READ_URI_PERMISSION,
        )
    }
}
