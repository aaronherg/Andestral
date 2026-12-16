import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidMultiplatformLibrary)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)

    // Serializacion
    alias(libs.plugins.jetbrains.kotlin.serialization)
    // KSP
    alias(libs.plugins.ksp)
    // Room
    alias(libs.plugins.androidxRoom)
}

val javaFxPlatform = run {
    val os = System.getProperty("os.name").lowercase()
    val arch = System.getProperty("os.arch").lowercase()

    when {
        os.contains("mac") && (arch.contains("aarch64") || arch.contains("arm64")) -> "mac-aarch64"
        os.contains("mac") -> "mac"
        os.contains("win") -> "win"
        os.contains("linux") && (arch.contains("aarch64") || arch.contains("arm64")) -> "linux-aarch64"
        else -> "linux"
    }
}

val javaFxBase = project.dependencies.variantOf(libs.javafx.base) { classifier(javaFxPlatform) }
val javaFxGraphics = project.dependencies.variantOf(libs.javafx.graphics) { classifier(javaFxPlatform) }
val javaFxControls = project.dependencies.variantOf(libs.javafx.controls) { classifier(javaFxPlatform) }
val javaFxMedia = project.dependencies.variantOf(libs.javafx.media) { classifier(javaFxPlatform) }
val javaFxWeb = project.dependencies.variantOf(libs.javafx.web) { classifier(javaFxPlatform) }
val javaFxSwing = project.dependencies.variantOf(libs.javafx.swing) { classifier(javaFxPlatform) }

kotlin {
    listOf(
        iosArm64(),
        iosSimulatorArm64()
    ).forEach { iosTarget ->
        iosTarget.binaries.framework {
            baseName = "Shared"
            isStatic = true

            //Room
            linkerOpts.add("-lsqlite3")
        }
    }

    jvm {
        compilerOptions {
            jvmTarget = JvmTarget.JVM_17
        }
    }

    js {
        browser()
    }

    @OptIn(ExperimentalWasmDsl::class)
    wasmJs {
        browser()
    }

    androidLibrary {
       namespace = "com.gooservis.andestral.shared"
       compileSdk = libs.versions.android.compileSdk.get().toInt()
       minSdk = libs.versions.android.minSdk.get().toInt()

       compilerOptions {
           jvmTarget = JvmTarget.JVM_11
       }
       androidResources {
           enable = true
       }
       withHostTest {
           isIncludeAndroidResources = true
       }
    }

    sourceSets {
        val roomMain by creating {
            dependsOn(commonMain.get())
            dependencies {
                implementation(libs.androidx.room.runtime)
                implementation(libs.androidx.sqliteBundled)
            }
        }
        androidMain {
            dependsOn(roomMain)
            dependencies {

                implementation(libs.compose.uiToolingPreview)
                implementation(libs.androidx.activity.compose)

                // SplashScreen
                implementation(libs.androidx.core.splashscreen)
                // Koin
                implementation(project.dependencies.platform(libs.koin.bom))
                implementation(libs.koin.android)
                // Ktor
                implementation(libs.ktor.client.okhttp)
                implementation(libs.androidx.core.i18n)
                // Cámara
                implementation(libs.androidx.camera.core)
                implementation(libs.androidx.camera.camera2)
                implementation(libs.androidx.camera.lifecycle)
                implementation(libs.androidx.camera.view)
                implementation(libs.guava)
                implementation(libs.mlkit.face.detection)
                // QR
                implementation(libs.zxing.core)
                // Coil
                implementation(libs.coil.gif)
                implementation(libs.coil.network.okhttp)
                // Mapas y ubicación
                implementation(libs.maps.compose)
                implementation(libs.play.services.maps)
                implementation(libs.play.services.location)
                implementation(libs.accompanist.permissions)
                implementation(libs.android.maps.utils)
                implementation(libs.okhttp)
                // Google Pay
                implementation(libs.play.services.wallet)
            }
        }
        commonMain.dependencies {
            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            implementation(libs.compose.material3)
            implementation(libs.compose.ui)
            implementation(libs.compose.components.resources)
            implementation(libs.compose.uiToolingPreview)
            implementation(libs.androidx.lifecycle.runtimeCompose)

            // Navegación
            implementation(libs.jetbrains.navigation.compose)
            // Serialización
            implementation(libs.kotlinx.serialization.json)
            // ViewModel
            implementation(libs.lifecycle.viewmodel.compose)
            // Koin
            implementation(project.dependencies.platform(libs.koin.bom))
            implementation(libs.koin.core)
            implementation(libs.koin.compose)
            implementation(libs.koin.compose.viewmodel)
            // Ktor
            implementation(libs.ktor.client.core)
            implementation(libs.ktor.client.negotiation)
            implementation(libs.kotlin.serialization)
            implementation(libs.ktor.client.websockets)
            // Datetime
            implementation(libs.kotlinx.datetime)
            //Coil
            implementation(libs.coil.compose)
            //Iconos Compose
            implementation(compose.materialIconsExtended)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
        iosMain {
            dependsOn(roomMain)
            dependencies {
                implementation(libs.ktor.client.darwin)
            }
        }
        iosArm64Main {
            dependsOn(iosMain.get())
        }
        iosSimulatorArm64Main {
            dependsOn(iosMain.get())
        }
        jvmMain {
            dependsOn(roomMain)
            dependencies {
                implementation("com.alphacephei:vosk:0.3.45")
                implementation("javazoom:jlayer:1.0.1")
                implementation(compose.desktop.currentOs)
                implementation(libs.kotlinx.coroutinesSwing)
                implementation(libs.zxing.core)

                // JavaFX usado por el bridge de tokenizacion dLocal en Desktop.
                implementation(javaFxBase)
                implementation(javaFxGraphics)
                implementation(javaFxControls)
                implementation(javaFxMedia)
                implementation(javaFxWeb)
                implementation(javaFxSwing)

                // Ktor
                implementation(libs.ktor.client.cio)
                // Mapas
                implementation(libs.jxmapviewer)
            }
        }
        webMain{
            dependsOn(commonMain.get())
            dependencies {
                implementation(libs.qr.web)
            }
        }
        jsMain{
            dependsOn(webMain.get())
            dependencies {
                implementation(libs.wrappers.browser)
                // Imagenes
                implementation(libs.kamel.image)
            }
        }
        wasmJsMain{
            dependsOn(webMain.get())
            dependencies {
                implementation(libs.wrappers.browser)
                // Imagenes
                implementation(libs.kamel.image)
            }
        }
    }
}

dependencies {
    androidRuntimeClasspath(libs.compose.uiTooling)

    //Room
    add("kspAndroid", libs.androidx.room.compiler)
    add("kspIosSimulatorArm64", libs.androidx.room.compiler)
    add("kspIosArm64", libs.androidx.room.compiler)
    add("kspJvm", libs.androidx.room.compiler)
}

room {
    schemaDirectory("$projectDir/schemas")
}

compose.resources {
    packageOfResClass = "andestral.shared.generated.resources"
}
