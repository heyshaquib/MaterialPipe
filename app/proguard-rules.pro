# ProGuard rules for MaterialPipe

# Keep NewPipe Extractor
-keep class org.schabi.newpipe.extractor.** { *; }
-dontwarn org.schabi.newpipe.extractor.**

-keep class org.mozilla.javascript.** { *; }
-dontwarn org.mozilla.javascript.**
-dontwarn javax.script.**
-dontwarn javax.xml.stream.**
-dontwarn java.beans.**

# Keep Room entities
-keep class dev.heyshaquib.materialpipe.core.database.entity.** { *; }

# Keep serialization
-keepattributes *Annotation*
-keep class kotlinx.serialization.** { *; }
-keep @kotlinx.serialization.Serializable class * { *; }

# OkHttp
-dontwarn okhttp3.**
-dontwarn okio.**
-keep class okhttp3.** { *; }

# Coil
-keep class coil3.** { *; }
-dontwarn coil3.PlatformContext

# Apache Commons Compress (used by youtubedl-android)
-keep class org.apache.commons.compress.** { *; }
-dontwarn org.apache.commons.compress.**

# youtubedl-android
-keep class com.yausername.youtubedl_android.** { *; }
-keep class com.yausername.youtubedl_common.** { *; }
