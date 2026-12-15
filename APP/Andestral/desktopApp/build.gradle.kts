import org.jetbrains.compose.desktop.application.dsl.TargetFormat

val appVersion = "1.0.1"
val appName = "Andestral"
val appDescription = "Sistema de ventas"
val appUUIDCode = "7d3b1c5e-92a4-4f0e-8c61-5a9b2f40d7c3"


plugins {
    alias(libs.plugins.kotlinJvm)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
}

dependencies {
    implementation(projects.shared)

    implementation(compose.desktop.currentOs)
    implementation("net.java.dev.jna:jna:5.6.0")
    implementation(libs.compose.material3)
    implementation(libs.kotlinx.coroutinesSwing)

    implementation(libs.compose.uiToolingPreview)
}

compose.desktop {
    application {
        mainClass = "com.gooservis.andestral.MainKt"

        nativeDistributions {
            targetFormats(TargetFormat.Dmg, TargetFormat.Msi, TargetFormat.Deb)
            packageName = appName
            packageVersion = appVersion
            description = appDescription
            vendor = "GooServis"
            appResourcesRootDir.set(project.layout.projectDirectory.dir("src/main/resources"))

            macOS {
                iconFile.set(project.file("src/main/resources/logo.icns"))
                dmgPackageVersion = appVersion
                packageBuildVersion = appVersion
            }

            windows {
                iconFile.set(project.file("src/main/resources/logo.ico"))
                menuGroup = appName
                upgradeUuid = appUUIDCode
                shortcut = true
                dirChooser = true
                perUserInstall = true
                menuGroup = appName
            }

            linux {
                iconFile.set(project.file("src/main/resources/logo.png"))
                shortcut = true
                menuGroup = appName
            }
        }

        jvmArgs(
            "-Dapp.name=${appName}",
            "-Dapp.version=${appVersion}",
            "--add-opens=java.base/java.lang=ALL-UNNAMED",
            "--add-opens=java.base/java.util=ALL-UNNAMED",
            "--add-opens=java.base/java.io=ALL-UNNAMED",
            "--add-opens=java.base/sun.nio.ch=ALL-UNNAMED",
            "--add-opens=java.base/java.nio=ALL-UNNAMED"
        )
    }
}
