# Add project specific ProGuard rules here.
-keepattributes *Annotation*,InnerClasses,Signature
-keep class com.techvehicle.app.data.** { *; }
-keep class com.techvehicle.app.network.** { *; }
-dontwarn okhttp3.**
-dontwarn okio.**
