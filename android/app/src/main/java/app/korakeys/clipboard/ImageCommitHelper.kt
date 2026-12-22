package app.korakeys.clipboard

import android.content.ClipDescription
import android.content.Context
import android.content.Intent
import android.os.Build
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputConnection
import android.widget.Toast
import androidx.core.content.FileProvider
import androidx.core.view.inputmethod.EditorInfoCompat
import androidx.core.view.inputmethod.InputConnectionCompat
import androidx.core.view.inputmethod.InputContentInfoCompat
import app.korakeys.R
import java.io.File

object ImageCommitHelper {

    fun commitImage(
        context: Context,
        ic: InputConnection,
        editorInfo: EditorInfo?,
        imageFile: File,
        mimeType: String,
        label: String,
    ): Boolean {
        if (editorInfo == null || !imageFile.exists()) return false
        val accepted = runCatching { EditorInfoCompat.getContentMimeTypes(editorInfo) }.getOrDefault(emptyArray())
        val supports = accepted.any {
            it == "image/*" || it.equals(mimeType, ignoreCase = true)
        }
        if (!supports) return false

        return runCatching {
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                imageFile,
            )
            val contentInfo = InputContentInfoCompat(
                uri,
                ClipDescription(label, arrayOf(mimeType)),
                null,
            )
            val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N_MR1) {
                InputConnectionCompat.INPUT_CONTENT_GRANT_READ_URI_PERMISSION
            } else {
                context.grantUriPermission(
                    editorInfo.packageName,
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION,
                )
                0
            }
            InputConnectionCompat.commitContent(ic, editorInfo, contentInfo, flags, null)
        }.getOrDefault(false)
    }

    fun launchShareFallback(context: Context, imageFile: File, mimeType: String) {
        if (!imageFile.exists()) return
        Toast.makeText(context, R.string.image_unsupported_toast, Toast.LENGTH_SHORT).show()
        runCatching {
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                imageFile,
            )
            val send = Intent(Intent.ACTION_SEND).apply {
                type = mimeType
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            val chooser = Intent.createChooser(send, "Share image")
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(chooser)
        }
    }
}
