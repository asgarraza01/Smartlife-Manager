# ============================================================
# PROGUARD RULES
# Location: app/proguard-rules.pro
# ============================================================

# Keep Room entities (needed for reflection-based DB access)
-keep class com.smartlife.manager.data.local.entity.** { *; }

# Keep Hilt generated classes
-keep class dagger.hilt.** { *; }
-keep class javax.inject.** { *; }

# Keep Firebase Auth models
-keep class com.google.firebase.auth.** { *; }
-keep class com.google.android.gms.** { *; }

# Keep Kotlin coroutines
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}

# Keep DataStore
-keep class androidx.datastore.** { *; }

# Suppress warnings for optional dependencies
-dontwarn org.bouncycastle.**
-dontwarn org.conscrypt.**
-dontwarn org.openjsse.**
