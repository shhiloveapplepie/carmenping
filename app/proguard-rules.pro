# Keep JNI entry points and native bridge declarations.
-keep class com.carmenping.nativecore.NativeBridge { *; }
-keepclasseswithmembernames,includedescriptorclasses class * {
    native <methods>;
}

# Remove verbose library metadata from the optimized release.
-assumenosideeffects class android.util.Log {
    public static *** d(...);
    public static *** v(...);
}
