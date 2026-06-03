# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# WebView JavaScript Interface
-keepclassmembers class com.nicemensclub.hypergallery.web.** {
    public *;
}

# Keep line number information for debugging
-keepattributes SourceFile,LineNumberTable

# Hide original source file name
-renamesourcefileattribute SourceFile

# Keep model classes
-keep class com.nicemensclub.hypergallery.network.model.** { *; }

# Keep encryption utilities
-keep class com.nicemensclub.hypergallery.utils.** { *; }