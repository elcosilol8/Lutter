
plugins {
    id("com.android.application")
    alias(libs.plugins.paparazzi)

    alias(rootLibs.plugins.compose)
    alias(rootLibs.plugins.compose.compiler)
}

android {
    namespace = "dev.rotalex.lutter.androidapp"
    compileSdk = rootLibs.versions.androidCompileSdk.get().toInt()

    defaultConfig {
        applicationId = "dev.rotalex.lutter"
        minSdk = rootLibs.versions.androidMinSdk.get().toInt()
        targetSdk = rootLibs.versions.androidTargetSdk.get().toInt()

        versionCode = (findProperty("versionCode") as String?)?.toInt() ?: 1
        versionName = (findProperty("versionName") as String?) ?: "0.1.0"

        // The editor native core ships arm64-v8a and x86_64, so the default
        // APK carries both JNI libraries. `-Plutter.abi=arm64-v8a` (or
        // x86_64) packages a single ABI instead; the apk-size workflow
        // builds one release APK per ABI that way. A property rather than
        // product flavors on purpose: flavors would rename every variant
        // task (recordPaparazziDebug, testDebugUnitTest) and break the
        // Paparazzi and unit-test wiring, and unconditional ABI splits
        // would change the universal debug APK the nightly publishes and
        // the Maestro smoke installs. An unknown value fails here instead
        // of silently packaging an APK with no native library at all.
        providers.gradleProperty("lutter.abi").orNull?.let { abi ->
            require(abi == "arm64-v8a" || abi == "x86_64") {
                "lutter.abi must be arm64-v8a or x86_64, was: $abi"
            }
            ndk {
                abiFilters += abi
            }
        }
    }

    buildTypes {
        release {
            // Minified and resource-shrunk: the unminified debug dex is
            // dominated by material-icons-extended and the transitive
            // Netty/Ktor server stack, almost none of which the Android
            // app reaches. R8 is also the risk: the editor JNI surface is
            // name-based, so proguard-rules.pro keeps it (the library
            // ships the same rules as consumer rules; the app copy makes
            // the build correct even if consumer rules do not flow
            // through the composite-build project dependency), and the
            // apk-size workflow verifies the mapping kept those names.
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )

            // There is no keystore in this repository, so release is
            // signed with the debug key: the APK installs by sideload,
            // which is how it is handed to a person today. It cannot be
            // upgraded in place by a future properly signed build;
            // replace this the day a real signing config exists.
            signingConfig = signingConfigs.getByName("debug")
        }
    }

    buildFeatures {
        compose = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.toVersion(rootLibs.versions.jvmTarget.get())
        targetCompatibility = JavaVersion.toVersion(rootLibs.versions.jvmTarget.get())
    }

    testOptions {
        unitTests {
            isIncludeAndroidResources = true
        }
    }

    packaging {
        resources {

            excludes += "/META-INF/{AL2.0,LGPL2.1}"
            excludes += "META-INF/io.netty.versions.properties"
            excludes += "META-INF/INDEX.LIST"
        }
    }

    sourceSets.getByName("main") {

        assets.srcDir("../desktopApp/src/commonMain/resources")
    }
}

dependencies {
    implementation(project(":shared"))

    implementation(project(":tools:mcp"))
    implementation(libs.ktor.server.cio)
    implementation(project(":core:builtins-compose"))
    implementation(project(":core:runtime"))
    implementation(project(":core:serialization"))

    implementation(libs.androidx.activity.compose)
    implementation(compose.ui)
    implementation(compose.foundation)
    implementation(compose.material3)

    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.test.manifest)

    testImplementation("org.jetbrains.kotlin:kotlin-test:${rootLibs.versions.kotlin.get()}")
}
