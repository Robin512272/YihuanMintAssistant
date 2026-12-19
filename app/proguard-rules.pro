-keepattributes Signature, InnerClasses, EnclosingMethod, *Annotation*
-dontwarn kotlinx.**
-dontwarn com.google.mlkit.**
-dontwarn com.google.android.gms.**
-dontwarn rikka.shizuku.**
# Shizuku binder entry points are reached via reflection/AIDL
-keep class rikka.shizuku.** { *; }
-keep class moe.shizuku.** { *; }
