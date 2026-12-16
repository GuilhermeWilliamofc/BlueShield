# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.kts.

# Keep all classes in our package
-keep class com.blueshield.filter.** { *; }

# Keep Service classes
-keep class * extends android.app.Service

# Keep Compose
-keep class androidx.compose.** { *; }
-dontwarn androidx.compose.**
