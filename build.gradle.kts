plugins {
    id("java")
}

group = "com.github.matita008"
version = "1.0.0"

val appName = "Rubrica"

repositories {
    mavenCentral()
}

dependencies {
    implementation("org.apache.commons:commons-csv:1.14.1")
}

tasks.jar {
    manifest {
        attributes["Main-Class"] = "rubrica.Main"
    }
}

val javaBin = System.getProperty("java.home") + "/bin/"
val jarDir = layout.buildDirectory.dir("jpackage")
val jreDir = layout.buildDirectory.dir("jre")

tasks.register<Exec>("buildJre") {
    description = "Create the minimal jre"
    group = "other"
    outputs.dir(jreDir)

    commandLine(
        "$javaBin/jlink",
        "--add-modules", "java.base,java.logging,java.desktop",
        "--strip-debug",
        "--no-man-pages",
        "--no-header-files",
        "--strip-native-commands",
        "--compress=zip-8",
        //"--compress=zip-9",
        "--output", jreDir.get().asFile.absolutePath
    )

    doFirst {
        jreDir.get().asFile.deleteRecursively()
    }
}

tasks.register<Sync>("prepareJar") {
    description = "Copies all jars to use in the installer"

    from(tasks.jar)
    from(configurations.runtimeClasspath)
    into(jarDir)
}

tasks.register<Exec>("buildInstaller") {
    description = "Builds an installer"
    group = "build"
    dependsOn("buildJre", "prepareJar")
    val outDir = layout.buildDirectory.dir("installer")
    outputs.dir(outDir)

    doFirst {
        outDir.get().asFile.deleteRecursively()
    }

    commandLine(
        "$javaBin/jpackage",
        "--type", "exe",
        "--app-version", version,
        "--name", appName,
        "--dest", outDir.get().asFile.absolutePath,
        "--vendor", "github.com/Matita008",
        "--runtime-image", jreDir.get().asFile.absolutePath,
        "--input", jarDir.get().asFile.absolutePath,
        "--java-options", "-XX:+UseCompactObjectHeaders",
        "--main-class", "rubrica.Main",
// This works only for fatjar
//        "--main-jar", tasks.jar.get().archiveFileName.get(),
        "--win-upgrade-uuid", "b4be0b11-9360-4786-b963-16fdffb175e1",
        "--win-console",
        "--win-dir-chooser", "--win-menu", "--win-shortcut", "--win-shortcut-prompt", "--win-per-user-install"
    )
}

tasks.register<Exec>("buildPortable") {
    description = "Builds an installer"
    group = "build"
    dependsOn("buildJre", "prepareJar")
    val outDir = layout.buildDirectory.dir("portable")
    outputs.dir(outDir)

    doFirst {
        outDir.get().asFile.deleteRecursively()
    }

    commandLine(
        "$javaBin/jpackage",
        "--type", "app-image",
        "--app-version", version,
        "--name", appName,
        "--dest", outDir.get().asFile.absolutePath,
        "--vendor", "github.com/Matita008",
        "--runtime-image", jreDir.get().asFile.absolutePath,
        "--input", jarDir.get().asFile.absolutePath,
        "--java-options", "-XX:+UseCompactObjectHeaders",
        "--win-console",
        "--main-class", "rubrica.Main"
// This works only for fatjar
//        "--main-jar", tasks.jar.get().archiveFileName.get(),
    )
}
