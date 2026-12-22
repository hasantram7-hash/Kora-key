package app.korakeys.app

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import app.korakeys.KoraApplication
import app.korakeys.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Handles explicit ACTION_SEND image intents (for example from Android's screenshot share sheet).
 * Copies bytes privately into filesDir/clipboard_images so temporary URI grants never expire.
 */
class ShareReceiverActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val uri: Uri? = if (intent?.action == Intent.ACTION_SEND && intent.type?.startsWith("image/") == true) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                intent.getParcelableExtra(Intent.EXTRA_STREAM, Uri::class.java)
            } else {
                @Suppress("DEPRECATION")
                intent.getParcelableExtra(Intent.EXTRA_STREAM)
            }
        } else {
            null
        }

        if (uri == null) {
            Toast.makeText(this, R.string.share_failed_toast, Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        val app = application as KoraApplication
        CoroutineScope(Dispatchers.IO).launch {
            val settings = app.settingsStore.settingsFlow.first()
            val saved = app.clipboardRepository.importImageFromUri(
                uri = uri,
                mimeType = intent.type,
                title = "Shared screenshot",
                expiryHours = settings.clipboardExpiryHours,
            )
            withContext(Dispatchers.Main) {
                Toast.makeText(
                    this@ShareReceiverActivity,
                    if (saved) R.string.share_saved_toast else R.string.share_failed_toast,
                    Toast.LENGTH_SHORT,
                ).show()
                finish()
            }
        }
    }
}
