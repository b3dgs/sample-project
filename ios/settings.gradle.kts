pluginManagement {
    repositories {
        mavenCentral()
        gradlePluginPortal()
    }
}

// The iOS front-end of the engine: the projects of its own Gradle build, compiled from the pinned checkout.
val engine = file(providers.gradleProperty("engineDir").orElse("../../lionengine").get()).resolve("ios")
require(engine.resolve("launcher-ios").isDirectory) { "Set -PengineDir to a LionEngine main checkout" }

dependencyResolutionManagement {
    repositories {
        // LionEngine modules installed from the pinned checkout, see README.md.
        mavenLocal { mavenContent { includeGroup("com.b3dgs.lionengine") } }
        maven("https://central.sonatype.com/repository/maven-snapshots") {
            mavenContent { snapshotsOnly() }
        }
        // R8, whose D8 rewrites the classes of the application.
        google { content { includeGroup("com.android.tools") } }
        mavenCentral()
    }
    // RoboVM and R8, at the versions of the engine: its tasks of an application read this catalog.
    versionCatalogs {
        create("libs") { from(files(engine.resolve("gradle/libs.versions.toml"))) }
    }
}
rootProject.name = "sample-ios"
includeBuild(engine)
