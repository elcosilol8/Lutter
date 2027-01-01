
pluginManagement {

    includeBuild("build-logic")

    includeBuild("plugins/lutter-plugin")

    repositories {
        google()
        // Google's read-only mirror of Maven Central: same artifacts, served
        // without the per-IP rate limit Central applies to shared CI egress.
        maven { url = uri("https://maven-central.storage-download.googleapis.com/maven2") }
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {

    repositoriesMode.set(RepositoriesMode.PREFER_SETTINGS)

    repositories {
        google()
        maven { url = uri("https://maven-central.storage-download.googleapis.com/maven2") }
        mavenCentral()
    }

    versionCatalogs {

        create("rootLibs") {
            from("io.github.alexanderrotela20.catalog:version-catalog:1.2.7")
        }

    }
}

// The owner's own editor library, consumed as a composite build from the
// pinned submodule: it is not published to Maven, and the substitution below
// is the only resolution path, so a checkout without submodules fails loud
// instead of silently resolving something else. Its own nested submodule
// (the compiled core) is why CI checks out with `submodules: recursive`.
includeBuild("external/sweeteditor") {
    dependencySubstitution {
        substitute(module("io.github.rotalexdev:sweeteditor-compose"))
            .using(project(":sweeteditor-compose"))
    }
}

rootProject.name = "lutter"

enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

include(":core:model")
include(":core:schema")
include(":core:serialization")
include(":core:interpreter")
include(":core:analysis")
include(":core:editing")
include(":core:codegen")
include(":core:scaffold")
include(":core:runtime")
include(":core:builtins")
include(":core:builtins-compose")
include(":core:ui")
include(":core:test-support")
include(":tools:cli")
include(":tools:mcp")

include(":tools:plugin-container")
include(":tools:architecture-tests")
include(":integration:generated-compile")

include(":integration:fixture-plugin")
include(":samples:desktop-preview")
include(":shared")

include(":desktopApp")

include(":androidApp")
