/*
 * The game on an iPhone or an iPad: the sources of game compiled ahead of time with RoboVM, with the iOS front-end of the
 * engine and its tasks of an application (its docs/features/ios-frontend.md):
 * - iosCheck, on any system: fails on a class or a method the class library of RoboVM lacks;
 * - iosSimulatorApp and iosDeviceApp, on macOS with Xcode: the application, in build/ios/<architecture>/. A device needs a
 *   signature: -Pios.identity=<identity>.
 */
plugins {
    java
    checkstyle
}

val engineIos = file(providers.gradleProperty("engineDir").orElse("../../lionengine").get()).resolve("ios")
val engineVersion = "11.0.0-SNAPSHOT"
val buildtoolsVersion = "3.0.0-SNAPSHOT"

java {
    sourceCompatibility = JavaVersion.VERSION_21
    targetCompatibility = JavaVersion.VERSION_21
}

sourceSets.main {
    java.srcDir("../game/src/main/java")
    resources.srcDir("../game/src/main/resources")
    // Development data of the game stays out of the application: asset provenance and playtest scripts.
    resources.exclude("**/provenance.json", "**/playtests/**")
}

val buildtools = configurations.create("buildtools") { isTransitive = false }
val robovm = configurations.create("robovm") { isTransitive = false }

/** Unpacks RoboVM, as the build of the engine does: its compiler, its class library and the bindings of iOS. */
val unpackRobovm = tasks.register<Sync>("unpackRobovm") {
    from({ tarTree(resources.gzip(robovm.singleFile)) }) {
        eachFile { path = path.substringAfter('/') }
        includeEmptyDirs = false
    }
    into(layout.buildDirectory.dir("robovm"))
}
val robovmHome: Provider<Directory> = layout.dir(unpackRobovm.map { it.destinationDir })

// What the tasks of an application of the engine read.
extra["robovmHome"] = robovmHome
extra["iosMainClass"] = "com.b3dgs.sample.ios.GameApplication"
extra["iosName"] = "Sample"
extra["iosPlist"] = file("Info.plist")
apply(from = engineIos.resolve("gradle/application.gradle.kts"))

dependencies {
    robovm(variantOf(libs.robovm.dist) { artifactType("tar.gz") })
    // The bindings of iOS, which the application brings.
    compileOnly(files(listOf("rt", "objc", "cocoatouch", "bro-bridge").map { name ->
        robovmHome.map { it.file("lib/robovm-$name.jar") }
    }))
    // The launcher of the iOS build of the engine, included by settings.gradle.kts.
    implementation("lionengine-ios:launcher-ios")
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

// Same rules, license header and suppressions as the Maven modules, on the sources of the iOS launcher.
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
