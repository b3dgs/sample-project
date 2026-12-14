plugins {
    id("com.android.application") version "9.5.3"
}

val engine = file(providers.gradleProperty("engineDir").orElse("../../lionengine").get())
val fromSource = providers.gradleProperty("engineSources").isPresent
val engineVersion = "11.0.0-SNAPSHOT"
val frontend = engine.resolve("android/platform-android/src/main/java")
require(frontend.isDirectory) { "Set -PengineDir to a LionEngine rewrite/v11 checkout" }

android {
    namespace = "com.b3dgs.sample"
    compileSdk { version = release(37) { minorApiLevel = 2 } }
    defaultConfig {
        applicationId = "com.b3dgs.sample"
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
        isCoreLibraryDesugaringEnabled = true
    }
    sourceSets["main"].apply {
        java.directories.addAll(listOf("../game/src/main/java", frontend.path))
        res.directories.add(engine.resolve("android/platform-android/src/main/res").path)
        if (fromSource) {
            for (module in listOf("core", "resources", "runtime", "render-api", "platform-api", "render-opengl")) {
                java.directories.add(engine.resolve("lionengine-$module/src/main/java").path)
            }
            resources.directories.add(engine.resolve("lionengine-platform-api/src/main/resources").path)
        }
    }
}

dependencies {
    coreLibraryDesugaring("com.android.tools:desugar_jdk_libs:2.1.5")
    if (!fromSource) {
        for (module in listOf("runtime", "platform-api", "render-opengl")) {
            implementation("com.b3dgs.lionengine:lionengine-$module:$engineVersion")
        }
    }
}
