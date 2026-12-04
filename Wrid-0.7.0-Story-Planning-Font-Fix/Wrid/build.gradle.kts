plugins {
    application
    id("org.openjfx.javafxplugin") version "0.1.0"
}

group = "com.wrid"
version = "0.7.0"

repositories { mavenCentral() }

java {
    toolchain { languageVersion.set(JavaLanguageVersion.of(25)) }
}

javafx {
    version = "25"
    modules = listOf("javafx.controls", "javafx.graphics", "javafx.web")
}

application {
    mainClass.set("com.wrid.app.WridApplication")
}

dependencies {
    implementation("com.google.code.gson:gson:2.12.1")
    implementation("org.apache.pdfbox:pdfbox:3.0.4")
    implementation("org.apache.poi:poi-ooxml:5.4.1")
    implementation("org.jsoup:jsoup:1.19.1")
    testImplementation("org.junit.jupiter:junit-jupiter:5.11.4")
}

tasks.test { useJUnitPlatform() }

// Creates a self-contained Windows application image using the JDK's jpackage.
// Run: gradlew jpackageApp (requires Windows JDK + WiX Toolset 3.x installed).
tasks.register<Exec>("jpackageApp") {
    dependsOn(tasks.installDist)
    onlyIf { System.getProperty("os.name").lowercase().contains("windows") }
    val appImage = layout.buildDirectory.dir("wrid-app-image")
    doFirst {
        val inputDir = layout.buildDirectory.dir("install/Wrid/lib").get().asFile
        val mainJar = file("build/libs/Wrid-${project.version}.jar")
        commandLine(
            "jpackage", "--type", "exe",
            "--name", "Wrid",
            "--app-version", project.version.toString(),
            "--input", inputDir.absolutePath,
            "--main-jar", mainJar.name,
            "--main-class", "com.wrid.app.WridApplication",
            "--dest", layout.buildDirectory.dir("installer").get().asFile.absolutePath,
            "--win-menu", "--win-shortcut"
        )
    }
}
