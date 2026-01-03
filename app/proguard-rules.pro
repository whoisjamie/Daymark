# Compose-specific rules
-keep class androidx.compose.material3.** { *; }

# Keep data classes used in serialization/persistence if obfuscation causes issues
# (Though DataStore Preferences mainly uses primitives/strings, passing objects might need this)
-keep class uz.neopulsar.daymark.data.DaymarkPersisted { *; }

# WorkManager
-keep class uz.neopulsar.daymark.worker.** { *; }

# Standard Android keeps
-keepattributes *Annotation*
-keepattributes SourceFile,LineNumberTable
-keep public class * extends android.app.Activity
-keep public class * extends android.app.Application
-keep public class * extends android.app.Service
-keep public class * extends android.content.BroadcastReceiver
-keep public class * extends androidx.work.Worker
-keep public class * extends androidx.work.ListenableWorker