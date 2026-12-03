# Proguard rules for Daynox

# Compose
-keepclassmembers class * extends androidx.compose.ui.Modifier { *; }

# Room Database
-keep class * extends androidx.room.RoomDatabase
-dontwarn androidx.room.paging.**
-keep class androidx.room.** { *; }

# Kotlin Coroutines
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}
-keepclassmembernames class kotlinx.** {
    volatile <fields>;
}

# Hilt & Dagger
-dontwarn com.google.errorprone.annotations.**
-keep class dagger.hilt.** { *; }
-keep class * extends dagger.hilt.android.HiltAndroidApp { *; }
-keepclassmembers class * {
    @dagger.hilt.android.lifecycle.HiltViewModel <init>(...);
}

# Coil Image Loader
-keep class coil.** { *; }
-dontwarn coil.**

# Domain Models & Room Entities
-keep class com.example.daywell.domain.model.** { *; }
-keep class com.example.daywell.data.local.entity.** { *; }

# Hilt EntryPoints & Workers (WorkManager)
-keep @dagger.hilt.EntryPoint interface * { *; }
-keep class * extends androidx.work.CoroutineWorker { *; }
-keep class com.example.daywell.workers.** { *; }
-keep class androidx.work.** { *; }

# DataStore
-keep class androidx.datastore.** { *; }

# Keep generic signatures & annotations for Hilt / Firebase / Room
-keepattributes Signature,*Annotation*
