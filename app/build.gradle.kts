import java.util.Properties
import javax.inject.Inject
import org.gradle.process.ExecOperations

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
}

val localProperties = Properties()
val localPropertiesFile = rootProject.file("local.properties")
if (localPropertiesFile.exists()) {
    localPropertiesFile.inputStream().use { stream ->
        localProperties.load(stream)
    }
}

fun findExecutable(name: String, extraDirs: List<File> = emptyList()): String? =
    ((System.getenv("PATH") ?: "").split(File.pathSeparator).filter { it.isNotEmpty() }.map(::File) + extraDirs)
        .flatMap { dir -> listOf(File(dir, name), File(dir, "$name.exe")) }
        .firstOrNull { it.isFile && it.canExecute() }
        ?.absolutePath

val cargoHome = System.getenv("CARGO_HOME")?.let(::File) ?: File(System.getProperty("user.home"), ".cargo")
val ccacheExecutable: String? = findExecutable("ccache")
val cargoExecutable: String = findExecutable("cargo", listOf(File(cargoHome, "bin"))) ?: "cargo"
val quiverGuardCrate: Directory = rootProject.layout.projectDirectory.dir("native/quiverguard-jni")

val allAbis = listOf("arm64-v8a", "armeabi-v7a", "x86", "x86_64")
val onlyAbi: String? = providers.gradleProperty("onlyAbi").orNull?.takeIf { it in allAbis }
val buildAbis = onlyAbi?.let { listOf(it) } ?: allAbis
val skipMinify = providers.gradleProperty("skipMinify").isPresent

@CacheableTask
abstract class CargoNdkBuild : DefaultTask() {
    @get:InputFiles
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val sources: ConfigurableFileCollection

    @get:Input
    abstract val abis: ListProperty<String>

    @get:Input
    abstract val platform: Property<Int>

    @get:Input
    abstract val ndkVersion: Property<String>

    @get:Internal
    abstract val crateDirectory: DirectoryProperty

    @get:Internal
    abstract val ndkDirectory: DirectoryProperty

    @get:Internal
    abstract val cargo: Property<String>

    @get:OutputDirectory
    abstract val outputDirectory: DirectoryProperty

    @get:Inject
    abstract val execOperations: ExecOperations

    @TaskAction
    fun build() {
        val output = outputDirectory.get().asFile
        output.deleteRecursively()
        output.mkdirs()
        val cargoFile = File(cargo.get())
        execOperations.exec {
            workingDir = crateDirectory.get().asFile
            executable = cargoFile.path
            environment("ANDROID_NDK_HOME", ndkDirectory.get().asFile.absolutePath)
            cargoFile.parentFile?.let { environment("PATH", it.path + File.pathSeparator + (System.getenv("PATH") ?: "")) }
            args("ndk", "--platform", platform.get().toString(), "-o", output.absolutePath)
            abis.get().forEach { args("-t", it) }
            args("build", "--release")
        }
    }
}

android {
    namespace = "com.jhaiian.clint"
    compileSdk {
        version = release(37) {
            minorApiLevel = 2
        }
    }

    ndkVersion = "27.2.12479018"

    defaultConfig {
        applicationId = "com.jhaiian.clint"
        minSdk = 26
        targetSdk = 37
        versionCode = 51
        versionName = "v1.3.0"

        externalNativeBuild {
            cmake {
                arguments.addAll(
                    listOf(
                        "-DANDROID_STL=c++_static",
                        "-DANDROID_SUPPORT_FLEXIBLE_PAGE_SIZES=ON"
                    )
                )
                if (ccacheExecutable != null) {
                    arguments.add("-DCMAKE_CXX_COMPILER_LAUNCHER=$ccacheExecutable")
                }
                abiFilters(*buildAbis.toTypedArray())
            }
        }
    }

    externalNativeBuild {
        cmake {
            path = rootProject.file("native/websiteblocker-cpp/CMakeLists.txt")
            version = "3.22.1"
        }
    }

    val hasSigningConfig = localProperties.getProperty("signingConfig.storePassword") != null

    if (hasSigningConfig) {
        signingConfigs {
            create("release") {
                storeFile = rootProject.file(localProperties.getProperty("signingConfig.storeFile", "app/release_keystore.jks"))
                storePassword = localProperties.getProperty("signingConfig.storePassword")
                keyAlias = localProperties.getProperty("signingConfig.keyAlias")
                keyPassword = localProperties.getProperty("signingConfig.keyPassword")
            }
        }
    }

    dependenciesInfo {
        includeInApk = false
        includeInBundle = false
    }

    flavorDimensions += "distribution"

    productFlavors {
        create("github") {
            dimension = "distribution"
            buildConfigField("boolean", "IS_FOSS", "false")
        }
        create("foss") {
            dimension = "distribution"
            buildConfigField("boolean", "IS_FOSS", "true")
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = !skipMinify
            isShrinkResources = !skipMinify
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            if (hasSigningConfig) {
                signingConfig = signingConfigs["release"]
            }
        }
        debug {
            applicationIdSuffix = ".debug"
            isDebuggable = true
        }
    }

    splits {
        abi {
            isEnable = true
            reset()
            include(*buildAbis.toTypedArray())
            isUniversalApk = onlyAbi == null
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        buildConfig = true
        compose = true
    }

    packaging {
        jniLibs {
            useLegacyPackaging = true
        }
        resources {
            excludes += listOf("META-INF/INDEX.LIST", "META-INF/io.netty.versions.properties")
        }
    }

    bundle {
        language {
            enableSplit = false
        }
    }
}

androidComponents {
    onVariants { variant ->
        val cargoTask = tasks.register<CargoNdkBuild>("cargoNdkBuild${variant.name.replaceFirstChar { it.uppercase() }}") {
            sources.from(quiverGuardCrate.asFileTree.matching { include("src/**", "Cargo.toml", "Cargo.lock") })
            abis.set(buildAbis)
            platform.set(variant.minSdk.apiLevel)
            ndkVersion.set(android.ndkVersion)
            crateDirectory.set(quiverGuardCrate)
            ndkDirectory.set(androidComponents.sdkComponents.ndkDirectory)
            cargo.set(cargoExecutable)
        }
        variant.sources.jniLibs?.addGeneratedSourceDirectory(cargoTask, CargoNdkBuild::outputDirectory)
    }
}

kotlin {
    compilerOptions {
        jvmTarget = org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.20.0")
    implementation("androidx.glance:glance-appwidget:1.2.0")
    implementation("androidx.sharetarget:sharetarget:1.2.0")
    implementation("androidx.documentfile:documentfile:1.1.0")
    implementation("androidx.appcompat:appcompat:1.8.0")
    implementation("androidx.browser:browser:1.10.0")
    implementation("com.google.android.material:material:1.14.0")
    implementation("androidx.webkit:webkit:1.17.0")
    implementation("androidx.preference:preference-ktx:1.2.1")
    implementation("androidx.recyclerview:recyclerview:1.4.0")
    implementation("androidx.swiperefreshlayout:swiperefreshlayout:1.2.0")
    implementation("com.squareup.okhttp3:okhttp:5.5.1")
    implementation(platform("io.github.rosemoe:editor-bom:0.24.7"))
    implementation("io.github.rosemoe:editor")
    implementation("io.github.rosemoe:language-textmate")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.11.0")
    implementation("io.noties.markwon:core:4.6.2")
    implementation("io.noties.markwon:image:4.6.2")
    implementation("com.j256.simplemagic:simplemagic:1.17")
    implementation("androidx.viewpager2:viewpager2:1.1.0")
    implementation("com.caverock:androidsvg-aar:1.4")
    implementation("androidx.activity:activity-ktx:1.13.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.11.0")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.11.0")
    implementation("androidx.lifecycle:lifecycle-service:2.11.0")
    implementation("androidx.work:work-runtime-ktx:2.12.0")
    implementation("androidx.biometric:biometric:1.4.0")
    implementation("org.bouncycastle:bcprov-jdk18on:1.87")
    implementation("org.libtorrent4j:libtorrent4j:2.1.0-39")
    implementation("org.libtorrent4j:libtorrent4j-android-arm64:2.1.0-39")
    implementation("org.libtorrent4j:libtorrent4j-android-arm:2.1.0-39")
    implementation("org.libtorrent4j:libtorrent4j-android-x86:2.1.0-39")
    implementation("org.libtorrent4j:libtorrent4j-android-x86_64:2.1.0-39")
    implementation("androidx.media3:media3-common:1.11.1")
    implementation("androidx.media3:media3-muxer:1.11.1")
    implementation("androidx.media3:media3-exoplayer:1.11.1")
    implementation("androidx.media3:media3-exoplayer-hls:1.11.1")
    implementation("androidx.media3:media3-exoplayer-dash:1.11.1")
    implementation("androidx.media3:media3-datasource-okhttp:1.11.1")
    implementation("androidx.media3:media3-ui:1.11.1")

    implementation(platform("androidx.compose:compose-bom:2026.12.00"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    debugImplementation("androidx.compose.ui:ui-tooling")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("com.github.skydoves:colorpicker-compose:1.3.0")
    implementation("io.github.kyant0:backdrop:2.0.2")
    implementation("androidx.compose.material3:material3-window-size-class")
    implementation("androidx.compose.material3.adaptive:adaptive")
    implementation("androidx.compose.material3.adaptive:adaptive-layout")
    implementation("androidx.compose.material3.adaptive:adaptive-navigation")
    implementation("androidx.activity:activity-compose:1.13.0")
}
