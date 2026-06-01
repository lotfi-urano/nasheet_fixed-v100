# ---- Stack traces (helps debug Play Console crashes) ----
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
-keepattributes Signature, InnerClasses, EnclosingMethod, *Annotation*

# ---- Kotlin / Coroutines ----
-dontwarn kotlinx.coroutines.**
-keepclassmembernames class kotlinx.** { volatile <fields>; }

# ---- OkHttp / Retrofit ----
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn javax.annotation.**
-dontwarn retrofit2.**
-keep class retrofit2.** { *; }
-keepclasseswithmembers class * { @retrofit2.http.* <methods>; }
-keep,allowobfuscation,allowshrinking interface retrofit2.Call
-keep,allowobfuscation,allowshrinking class retrofit2.Response

# ---- Moshi (JSON) ----
-keep class com.squareup.moshi.** { *; }
-keep @com.squareup.moshi.JsonClass class * { *; }
-keepclassmembers @com.squareup.moshi.JsonClass class * extends java.lang.Enum {
    <fields>;
    **[] values();
}
-keepclassmembers class **JsonAdapter { <init>(...); <fields>; }

# ---- Room ----
-keep class * extends androidx.room.RoomDatabase { *; }
-keep @androidx.room.Entity class * { *; }
-keep @androidx.room.Dao class * { *; }
-dontwarn androidx.room.paging.**

# ---- App data classes used as Retrofit bodies ----
-keep class com.example.data.database.ChildProfile { *; }
-keep class com.example.data.database.ActivityLog { *; }
-keep class com.example.data.database.DiagnosticResult { *; }
-keep class com.example.data.database.AppNotification { *; }
-keep class com.example.data.api.SyncResponse { *; }

# ---- Compose ----
-dontwarn androidx.compose.**
