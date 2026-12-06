
plugins {
    application
    id("org.openjfx.javafxplugin") version "0.1.0"
}

group = "com.wrid"
version = "1.0.0"

repositories {
    mavenCentral()
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(25))
    }
}

javafx {
    version = "25"
    modules = listOf(
        "javafx.controls",
        "javafx.graphics",
        "javafx.web"
    )
}

application {
    applicationName = "Wrid"
    mainClass.set("com.wrid.app.WridLauncher")
}

dependencies {
    implementation("com.google.code.gson:gson:2.12.1")
    implementation("org.apache.pdfbox:pdfbox:3.0.4")
    implementation("org.apache.poi:poi-ooxml:5.4.1")
    implementation("org.jsoup:jsoup:1.19.1")

    testImplementation("org.junit.jupiter:junit-jupiter:5.11.4")
}

tasks.test {
    useJUnitPlatform()
}

// Creates a self-contained Windows EXE installer.
// Requires JDK 25 and WiX Toolset installed on Windows.

tasks.register<Exec>("jpackageApp") {

    group = "distribution"
    description = "Creates the Wrid Windows EXE installer"

    dependsOn(tasks.installDist)

    onlyIf {
        System.getProperty("os.name")
            .lowercase()
            .contains("windows")
    }

    doFirst {

        val appName = "Wrid"

        val inputDir = layout.buildDirectory
            .dir("install/$appName/lib")
            .get()
            .asFile

        val outputDir = layout.buildDirectory
            .dir("installer")
            .get()
            .asFile

        val mainJar = tasks.jar
            .get()
            .archiveFile
            .get()
            .asFile

        require(inputDir.exists()) {
            "Application distribution not found: ${inputDir.absolutePath}"
        }

        require(mainJar.exists()) {
            "Wrid application JAR not found: ${mainJar.absolutePath}"
        }

        outputDir.mkdirs()

        commandLine(
            "jpackage",

            "--type", "exe",

            "--name", appName,
            "--app-version", project.version.toString(),
            "--vendor", "Wrid",
            "--description", "Wrid Novel Writing Studio",

            "--input", inputDir.absolutePath,
            "--main-jar", mainJar.name,
            "--main-class", "com.wrid.app.WridLauncher",

          // Wrid application icon
            "--icon", file("packaging/wrid.ico").absolutePath,

            "--dest", outputDir.absolutePath,

            "--win-menu",
            "--win-menu-group", "Wrid",
            "--win-shortcut",
            "--win-per-user-install",
            "--win-dir-chooser"
        )
    }
}
