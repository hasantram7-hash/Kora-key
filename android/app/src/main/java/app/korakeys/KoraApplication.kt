package app.korakeys

import android.app.Application
import app.korakeys.clipboard.ClipboardRepository
import app.korakeys.clipboard.KoraDatabase
import app.korakeys.settings.KoraSettingsStore

class KoraApplication : Application() {

    val database: KoraDatabase by lazy { KoraDatabase.getInstance(this) }
    val clipboardRepository: ClipboardRepository by lazy { ClipboardRepository(this, database) }
    val settingsStore: KoraSettingsStore by lazy { KoraSettingsStore(this) }
}
