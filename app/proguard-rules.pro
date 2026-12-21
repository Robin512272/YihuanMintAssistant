-keepattributes Signature, InnerClasses, EnclosingMethod, *Annotation*
-dontwarn kotlinx.**
-dontwarn com.google.mlkit.**
-dontwarn com.google.android.gms.**
-dontwarn rikka.shizuku.**
# Shizuku binder entry points are reached via reflection/AIDL
-keep class rikka.shizuku.** { *; }
-keep class moe.shizuku.** { *; }

# Shizuku UserService is loaded by class name in the shell process and
# instantiated reflectively; the AIDL stub dispatches by transaction code.
# Without these keeps R8 strips the constructors/onTransact (0.5.10-0.6.0
# bug: bindUserService never called back, 15s timeout, "Shizuku 未连接"
# even though Shizuku was running and authorized).
-keep class com.yihuan.assistant.ShellService { <init>(); <init>(android.content.Context); *; }
-keep class com.yihuan.assistant.ShellService$* { *; }
-keep class com.yihuan.assistant.IShellService { *; }
-keep class com.yihuan.assistant.IShellService$* { *; }
