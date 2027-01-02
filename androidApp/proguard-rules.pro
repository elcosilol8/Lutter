# SweetEditor's JNI surface is name-based: sweeteditor_jni.cpp exports
# Java_io_github_rotalexdev_sweeteditor_native_NativeJni_* symbols and
# resolves the measurer callbacks with GetMethodID by name, so R8 must
# not rename or shrink any of these. The library ships the same rules
# as consumer rules in its AAR; they are repeated here because Lutter
# consumes the library as a composite-build project dependency, where
# consumer-rule flow is not something to bet the editor on. The
# apk-size workflow greps the R8 mapping to prove these names survived.
# Ktor's debug detector references java.lang.management, which Android
# does not ship; the reference is guarded at runtime and R8 only needs
# to not fail the build over the absent JDK classes.
-dontwarn java.lang.management.**
-keep class io.github.rotalexdev.sweeteditor.native.NativeJni { *; }
-keep class io.github.rotalexdev.sweeteditor.compose.ComposeNativeMeasurer { *; }
-keep interface io.github.rotalexdev.sweeteditor.native.NativeTextMeasurer { *; }
-keep class * implements io.github.rotalexdev.sweeteditor.native.NativeTextMeasurer {
    float measureTextWidth(java.lang.String, int);
    float measureInlayHintWidth(java.lang.String);
    float measureIconWidth(int);
    float[] fontMetrics();
}
