import java.net.URI
import java.util.Properties
import java.util.zip.ZipFile

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("com.google.devtools.ksp")
}

val keystorePropertiesFile = rootProject.file("keystore.properties")
val hasKeystore = keystorePropertiesFile.exists()
val keystoreProperties = Properties().apply { if (hasKeystore) keystorePropertiesFile.inputStream().use { load(it) } }

android {
    namespace = "com.nexora.app"
    compileSdk = 34
    defaultConfig {
        applicationId = "com.nexora.app"
        minSdk = 26
        targetSdk = 34
        versionCode = 22
        versionName = "1.5.8"
        vectorDrawables { useSupportLibrary = true }
        resourceConfigurations += listOf("en", "fa")
        ndk { abiFilters += listOf("armeabi-v7a", "arm64-v8a") }
    }
    signingConfigs {
        if (hasKeystore) create("release") {
            storeFile = rootProject.file(keystoreProperties.getProperty("storeFile"))
            storePassword = keystoreProperties.getProperty("storePassword")
            keyAlias = keystoreProperties.getProperty("keyAlias")
            keyPassword = keystoreProperties.getProperty("keyPassword")
        }
    }
    buildTypes {
        debug { applicationIdSuffix = ".debug"; versionNameSuffix = "-debug" }
        release {
            isMinifyEnabled = false; isShrinkResources = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            signingConfig = if (hasKeystore) signingConfigs.getByName("release") else null
        }
        create("staging") {
            initWith(getByName("release")); applicationIdSuffix = ".fast"; versionNameSuffix = "-fast"
            isDebuggable = false; signingConfig = signingConfigs.getByName("debug"); matchingFallbacks += listOf("release")
        }
    }
    gradle.taskGraph.whenReady {
        val buildingRelease = allTasks.any { t -> t.project == project && t.name.contains("Release") && (t.name.startsWith("assemble") || t.name.startsWith("bundle") || t.name.startsWith("package")) }
        if (buildingRelease && !hasKeystore) throw GradleException("Release build requires keystore.properties. Refusing to use a debug key. See README.md.")
    }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
    kotlinOptions { jvmTarget = "17" }
    buildFeatures { compose = true; buildConfig = true }
    packaging {
        resources.excludes += setOf("/META-INF/{AL2.0,LGPL2.1}", "/META-INF/LICENSE*")
        jniLibs.useLegacyPackaging = true
    }
}

fun downloadWithRetry(url: String, destination: File, attempts: Int = 4) {
    var lastError: Exception? = null
    repeat(attempts) { index ->
        try {
            destination.parentFile?.mkdirs()
            val temporary = File(destination.parentFile, "${destination.name}.part")
            temporary.delete()
            val connection = URI(url).toURL().openConnection().apply {
                connectTimeout = 30_000
                readTimeout = 180_000
                setRequestProperty("User-Agent", "NEXORA-Android-Build")
            }
            connection.getInputStream().buffered().use { input ->
                temporary.outputStream().buffered().use { output -> input.copyTo(output) }
            }
            check(temporary.length() > 0L) { "Downloaded file is empty: $url" }
            if (destination.exists()) destination.delete()
            check(temporary.renameTo(destination)) { "Could not move downloaded file to ${destination.path}" }
            return
        } catch (error: Exception) {
            lastError = error
            destination.delete()
            if (index < attempts - 1) Thread.sleep((index + 1L) * 4_000L)
        }
    }
    throw GradleException("Download failed after $attempts attempts: $url", lastError)
}

val downloadPremiumAssets by tasks.registering {
    group = "nexora"; description = "Downloads the official bundled Vazirmatn font files."
    val fontDir = layout.projectDirectory.dir("src/main/res/font"); outputs.dir(fontDir)
    doLast {
        fontDir.asFile.mkdirs()
        val commit = "6e553e33489a8f9dfaccc76860a2e3f3c1e66de7"
        mapOf("vazirmatn_regular.ttf" to "Vazirmatn-Regular.ttf", "vazirmatn_medium.ttf" to "Vazirmatn-Medium.ttf", "vazirmatn_semibold.ttf" to "Vazirmatn-SemiBold.ttf", "vazirmatn_bold.ttf" to "Vazirmatn-Bold.ttf", "vazirmatn_extrabold.ttf" to "Vazirmatn-ExtraBold.ttf").forEach { (local, remote) ->
            val out = fontDir.file(local).asFile
            if (!out.exists() || out.length() < 100_000) downloadWithRetry("https://raw.githubusercontent.com/rastikerdar/vazirmatn/$commit/fonts/ttf/$remote", out)
        }
    }
}

val downloadPersianVoiceModel by tasks.registering {
    group = "nexora"; description = "Bundles the Apache-2.0 Vosk Persian mobile speech model."
    val assetDir = layout.projectDirectory.dir("src/main/assets/model-fa")
    outputs.dir(assetDir)
    doLast {
        val target = assetDir.asFile
        val marker = target.resolve("conf/model.conf")
        if (marker.exists() && target.walkTopDown().filter { it.isFile }.sumOf { it.length() } > 45_000_000L) return@doLast
        target.deleteRecursively(); target.mkdirs()
        val archive = temporaryDir.resolve("vosk-model-small-fa-0.42.zip")
        downloadWithRetry("https://alphacephei.com/vosk/models/vosk-model-small-fa-0.42.zip", archive)
        ZipFile(archive).use { zip ->
            val prefix = "vosk-model-small-fa-0.42/"
            zip.entries().asSequence().forEach { entry ->
                if (!entry.name.startsWith(prefix)) return@forEach
                val relative = entry.name.removePrefix(prefix)
                if (relative.isBlank()) return@forEach
                val out = target.resolve(relative)
                if (entry.isDirectory) out.mkdirs() else { out.parentFile.mkdirs(); zip.getInputStream(entry).use { source -> out.outputStream().buffered().use { source.copyTo(it) } } }
            }
        }
        check(marker.exists()) { "Persian Vosk model download was incomplete" }
    }
}

tasks.matching { it.name == "preBuild" }.configureEach { dependsOn(downloadPremiumAssets, downloadPersianVoiceModel) }

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2024.09.03")
    implementation(composeBom)
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.activity:activity-compose:1.9.2")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.6")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.6")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.6")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.navigation:navigation-compose:2.8.2")
    implementation("androidx.room:room-runtime:2.6.1")
    implementation("androidx.room:room-ktx:2.6.1")
    ksp("androidx.room:room-compiler:2.6.1")
    implementation("androidx.datastore:datastore-preferences:1.1.1")
    implementation("androidx.work:work-runtime-ktx:2.9.1")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("com.airbnb.android:lottie-compose:6.7.1")
    implementation("androidx.profileinstaller:profileinstaller:1.3.1")
    implementation("com.alphacephei:vosk-android:0.3.75")
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.2.1")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.6.1")
    androidTestImplementation("androidx.room:room-testing:2.6.1")
    androidTestImplementation(composeBom)
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")
    debugImplementation("androidx.compose.ui:ui-tooling")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}
