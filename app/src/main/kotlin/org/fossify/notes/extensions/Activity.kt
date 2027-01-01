package org.fossify.notes.extensions

import android.net.Uri
import android.os.SystemClock
import androidx.activity.result.ActivityResultLauncher
import androidx.annotation.StringRes
import org.fossify.commons.extensions.toast
import org.fossify.commons.filedialog.ChooseDirectory
import org.fossify.commons.filedialog.DirectoryRequest
import org.fossify.commons.filedialog.SkFiles
import org.fossify.notes.R
import org.fossify.notes.activities.SimpleActivity
import java.io.File

/**
 * Asks for a directory from inside a dialog, where no launcher can be registered beforehand, and hands back its
 * path. [path] is where to begin. The key is new each time: an answer left over from an activity that is gone
 * reaches nobody.
 */
fun SimpleActivity.chooseDirectoryPath(@StringRes what: Int, path: String, callback: (String) -> Unit) {
    var launcher: ActivityResultLauncher<DirectoryRequest>? = null
    val key = "choose_directory_${SystemClock.elapsedRealtimeNanos()}"
    launcher = activityResultRegistry.register(key, ChooseDirectory()) { uri ->
        launcher?.unregister()
        val directory = SkFiles.directory(uri)
        if (directory != null) {
            callback(directory.path)
        } else if (uri != null) {
            toast(R.string.files_not_on_device)
        }
    }
    val start = path.takeIf { it.isNotEmpty() }?.let { Uri.fromFile(File(it)) }
    runCatching { launcher.launch(DirectoryRequest(what, start)) }.onFailure {
        launcher.unregister()
        toast(org.fossify.commons.R.string.no_app_found)
    }
}
