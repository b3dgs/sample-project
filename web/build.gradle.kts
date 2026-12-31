/*
 * The game in a web page: the sources of game compiled with TeaVM to WebAssembly and to JavaScript, with the browser
 * front-end of the engine (its docs/features/web-frontend.md).
 *
 * The task webPage writes the page in build/web, a folder any static server gives:
 * - index.html and loader.js, the page of the engine;
 * - game.wasm with its runtime, and game.js, the same game for a browser without the garbage collection of WebAssembly;
 * - assets, the resources of the game, with their index files.txt.
 */
import org.teavm.gradle.api.OptimizationLevel

plugins {
    java
    checkstyle
    id("org.teavm") version "0.17.1"
}

val engineWeb = file(providers.gradleProperty("engineDir").orElse("../../lionengine").get()).resolve("web")
val engineVersion = "11.0.0-SNAPSHOT"
val buildtoolsVersion = "3.0.0-SNAPSHOT"

java {
    sourceCompatibility = JavaVersion.VERSION_21
    targetCompatibility = JavaVersion.VERSION_21
}

sourceSets.main {
    java.srcDir("../game/src/main/java")
}

val buildtools = configurations.create("buildtools") { isTransitive = false }

dependencies {
    // The projects of the web build of the engine, included by settings.gradle.kts.
    for (module in listOf("launcher-web", "platform-web", "resources-web", "classlib-web")) {
        implementation("lionengine-web:$module")
    }
    // The versions of the engine modules: each is named without one.
    implementation(platform("com.b3dgs.lionengine:lionengine-bom:$engineVersion"))
    // The engine modules of game/pom.xml.
    implementation("com.b3dgs.lionengine:lionengine-composition")
    buildtools("com.b3dgs:b3dgs-buildtools:$buildtoolsVersion")
}

tasks.withType<JavaCompile>().configureEach {
    options.release = 21
    options.encoding = "UTF-8"
}

teavm {
    all {
        mainClass = "com.b3dgs.sample.web.Web"
        // The loop waits for the frames of the display, and a file for the server.
        asyncEnabled = true
        optimization = OptimizationLevel.AGGRESSIVE
        outOfProcess = false
    }
    js {
        targetFileName = "game.js"
        obfuscated = true
    }
    wasmGC {
        targetFileName = "game.wasm"
        obfuscated = true
        copyRuntime = true
        // The memory of the direct buffers, in megabytes, reserved at the start: TeaVM does not see that a browser, that
        // of a phone for example, refuses to extend it, and the game stops there.
        minDirectBuffersSize = 64
        maxDirectBuffersSize = 256
    }
}

/** The resources of the game, without its development data, listed for the page: a browser cannot list a folder. */
val webAssets = tasks.register<Sync>("webAssets") {
    description = "Gathers the resources of the game and lists them."
    from("../game/src/main/resources/com/b3dgs/sample")
    exclude("**/provenance.json", "**/playtests/**")
    into(layout.buildDirectory.dir("web-assets"))
    includeEmptyDirs = false
    doLast {
        val files = destinationDir.walkTopDown().filter { it.isFile }.map { it.relativeTo(destinationDir) }
        val paths = files.map { it.invariantSeparatorsPath }.sorted()
        destinationDir.resolve("files.txt").writeText(paths.joinToString("") { it + "\n" })
    }
}

tasks.register<Sync>("webPage") {
    group = "build"
    description = "Writes the page of the game in build/web."
    from(engineWeb.resolve("gradle/page")) {
        filesMatching("index.html") {
            filter { it.replace("@title@", "Sample") }
        }
    }
    from(tasks.named("generateJavaScript"))
    from(tasks.named("generateWasmGC"))
    // Written in the folder of the task before.
    dependsOn("copyWasmGCRuntime")
    from(webAssets) {
        into("assets")
    }
    into(layout.buildDirectory.dir("web"))
    includeEmptyDirs = false
}

// Same rules, license header and suppressions as the Maven modules, on the sources of the web launcher.
checkstyle {
    toolVersion = "14.1.0"
    config = resources.text.fromArchiveEntry(buildtools, "checkstyle-checker.xml")
    configProperties = mapOf(
        "checkstyle.header.file" to resources.text.fromArchiveEntry(buildtools, "checkstyle-header.txt").asFile(),
        "checkstyle.suppressions.file" to
            resources.text.fromArchiveEntry(buildtools, "checkstyle-suppressions.xml").asFile(),
    )
}

tasks.named<Checkstyle>("checkstyleMain") {
    // Those of game are checked by its Maven module.
    setSource("src/main/java")
    classpath = files()
}

tasks.named("compileJava") { dependsOn("checkstyleMain") }
