plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.compose.compiler)
}

@OptIn(org.jetbrains.kotlin.gradle.ExperimentalWasmDsl::class)
kotlin {
    wasmJs {
        browser {
            runTask {
                // port is configured differently in newer versions
            }
            testTask {
                useKarma {
                    useChromeHeadless()
                }
            }
            webpackTask {
                cssSupport {
                    enabled.set(true)
                }
                output.libraryTarget = "umd"
                output.library = "composeApp"
            }
            binaries.executable()
        }
    }

    sourceSets {
        commonMain.dependencies {
            implementation(kotlin("stdlib"))
            implementation(compose.runtime)
            implementation(compose.foundation)
            implementation(compose.material3)
            implementation(compose.materialIconsExtended)
            implementation(compose.animation)
            implementation(compose.ui)
            implementation(compose.components.resources)
            implementation(libs.kotlinx.serialization.json)
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.kotlinx.datetime)
            implementation(libs.lifecycle.viewmodel.compose)
            implementation(libs.lifecycle.runtime.compose)
            implementation(libs.ktor.client.core)
            implementation(libs.ktor.client.content.negotiation)
            implementation(libs.ktor.serialization.kotlinx.json)
            implementation(libs.ktor.client.logging)
            implementation(libs.ktor.client.auth)
            implementation(libs.koin.core)
            implementation(libs.koin.compose)
            implementation(libs.decompose)
            implementation(libs.decompose.extensions.compose)
        }
        wasmJsMain.dependencies {
            implementation(compose.runtime)
            implementation(libs.ktor.client.js)
        }
        commonTest.dependencies {
            implementation(kotlin("test"))
        }
    }

    compilerOptions {
        freeCompilerArgs.add(
            "-opt-in=kotlin.RequiresOptIn"
        )
    }
}

kotlin {
    jvmToolchain(21)
}

// Copy PWA resources to production output
tasks.named("wasmJsBrowserProductionWebpack") {
    doLast {
        val outputDir = layout.buildDirectory.dir("wasm-js/productionExecutable")
        val resourcesDir = project.layout.projectDirectory.dir("src/wasmJsMain/resources")
        val filesToCopy = listOf(
            "manifest.json",
            "sw.js",
            "index.html",
            "icons/icon.svg"
        )

        filesToCopy.forEach { file ->
            val src = resourcesDir.file(file).asFile
            val dest = outputDir.get().file(file).asFile
            if (src.exists()) {
                dest.parentFile?.mkdirs()
                src.copyTo(dest, overwrite = true)
                println("Copied $file to WASM output")
            }
        }
    }
}
