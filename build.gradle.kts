import org.jetbrains.compose.desktop.application.dsl.TargetFormat

plugins {
    kotlin("multiplatform")
    id("org.jetbrains.compose")
    id("org.jetbrains.kotlin.plugin.compose")
}

group = "minerofmillions"
version = "1.0.0"

repositories {
    google()
    mavenCentral()
    maven("https://maven.pkg.jetbrains.space/public/p/compose/dev")
    maven { url = uri("https://maven.pkg.github.com/timrs2998/pdf-builder") }
}

kotlin {
    jvmToolchain {
        languageVersion = JavaLanguageVersion.of("17")
    }

    jvm {
        withJava()
    }

    sourceSets {
        val jvmMain by getting {
            dependencies {
                implementation(compose.desktop.currentOs)
                implementation("com.godaddy.android.colorpicker:compose-color-picker-jvm:0.5.1")
                implementation("com.github.librepdf:openpdf:3.0.0")
                implementation("com.github.librepdf:openpdf-kotlin:3.0.0")
            }
        }
        val jvmTest by getting
    }
}

compose.desktop {
    application {
        mainClass = "minerofmillions.woodworkplanner.ui.MainKt"
        nativeDistributions {
            targetFormats(TargetFormat.Dmg, TargetFormat.Msi, TargetFormat.Deb)
            packageName = project.name
            packageVersion = project.version.toString()

            windows {
                iconFile.set(project.file("icon.ico"))
            }
        }
    }
}
