import org.gradle.api.tasks.testing.Test

plugins {
    id("lutter.kmp.compose")
    alias(libs.plugins.dokka)
}

dependencies {
    commonMainApi(rootLibs.jetbrains.compose.ui)

    commonMainImplementation(rootLibs.jetbrains.compose.foundation)
    commonMainImplementation(rootLibs.jetbrains.compose.material3)
    commonMainImplementation(rootLibs.jetbrains.compose.material.icons.extended)

    // Implementation, not api: no SweetEditor type appears in this module's
    // public signatures, so the ABI dump stays free of the editor library.
    commonMainImplementation(libs.sweeteditor.compose)
    commonMainImplementation(rootLibs.kotlinx.coroutines.core)

    desktopTestImplementation(compose.desktop.currentOs)
    desktopTestImplementation(compose.desktop.uiTestJUnit4)
    desktopTestImplementation(libs.kotest.runner.junit5)
}

tasks.named<Test>("desktopTest") {
    useJUnitPlatform()
}
