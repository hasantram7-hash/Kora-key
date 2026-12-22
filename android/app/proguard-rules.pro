# Kora Keys — R8 / ProGuard Rules (Production Release)

# Preserve annotations used by Room, Compose, and AndroidX
-keepattributes *Annotation*
-keepattributes Signature
-keepattributes InnerClasses
-keepattributes EnclosingMethod

# Keep Kora Keys Room entities and database schema classes
-keep class app.korakeys.clipboard.ClipboardEntity { *; }
-keep class app.korakeys.clipboard.ShortcutEntity { *; }
-keep class app.korakeys.clipboard.FolderEntity { *; }
-keep class app.korakeys.clipboard.DictionaryWordEntity { *; }
-keep class app.korakeys.clipboard.KoraDatabase { *; }
-keep class * extends androidx.room.RoomDatabase
-dontwarn androidx.room.paging.**

# Keep IME service, application class, and theme/model data classes
-keep public class app.korakeys.KoraApplication { *; }
-keep public class app.korakeys.ime.KoraInputMethodService { *; }
-keep public class app.korakeys.app.MainActivity { *; }
-keep public class app.korakeys.app.ShareReceiverActivity { *; }
-keep class app.korakeys.themes.KeyboardTheme { *; }
-keep class app.korakeys.themes.PhotoBackgroundConfig { *; }
-keep class app.korakeys.settings.KoraSettings { *; }

# Keep AndroidX DataStore generated preferences cleanly
-keepclassmembers class * extends androidx.datastore.preferences.protobuf.GeneratedMessageLite {
    <fields>;
}

# Remove verbose/debug Android log calls in release builds (belt-and-suspenders privacy rule)
-assumenosideeffects class android.util.Log {
    public static int v(...);
    public static int d(...);
    public static int i(...);
}
