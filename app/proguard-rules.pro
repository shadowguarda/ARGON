-keepattributes *Annotation*
-keepclassmembers class kotlinx.serialization.json.** { *; }
-keep,includedescriptorclasses class com.argon.launcher.core.model.**$$serializer { *; }
-keepclassmembers class com.argon.launcher.core.model.** {
    *** Companion;
}
-dontwarn kotlinx.serialization.**
