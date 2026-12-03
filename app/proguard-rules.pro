# NEXORA release rules.
# Room entities are referenced through generated code; keep model class names.
-keep class com.nexora.app.data.db.** { *; }
# OkHttp
-dontwarn okhttp3.**
-dontwarn okio.**
-keepclassmembers class * { @androidx.room.* <methods>; }
