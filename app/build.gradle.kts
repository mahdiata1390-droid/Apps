import java.net.URI
import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("com.google.devtools.ksp")
}

val keystorePropertiesFile = rootProject.file("keystore.properties")
val hasKeystore = keystorePropertiesFile.exists()
val keystoreProperties = Properties().apply {
    if (hasKeystore) keystorePropertiesFile.inputStream().use { load(it) }
}

android {
    namespace = "com.nexora.app"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.nexora.app"
        minSdk = 26
        targetSdk = 34
        versionCode = 11
        versionName = "1.2.5"
        vectorDrawables { useSupportLibrary = true }
        resourceConfigurations += listOf("en", "fa")
    }

    signingConfigs {
        if (hasKeystore) {
            create("release") {
                storeFile = rootProject.file(keystoreProperties.getProperty("storeFile"))
                storePassword = keystoreProperties.getProperty("storePassword")
                keyAlias = keystoreProperties.getProperty("keyAlias")
                keyPassword = keystoreProperties.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        debug {
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-debug"
        }
        release {
            isMinifyEnabled = false
            isShrinkResources = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            // Sign with the real upload key when keystore.properties is present.
            // Otherwise leave the release build unsigned on purpose: a store-bound
            // release must never silently fall back to the Android debug key.
            signingConfig = if (hasKeystore) signingConfigs.getByName("release") else null
        }
        // "fast" = same code and same visual effects as release (not debuggable, ART uses the
        // baseline profile), but signed with the debug key so it installs without a keystore.
        // For on-phone testing only. NEVER publish it: the store build is `release`.
        create("staging") {
            initWith(getByName("release"))
            applicationIdSuffix = ".fast"
            versionNameSuffix = "-fast"
            isDebuggable = false
            signingConfig = signingConfigs.getByName("debug")
            matchingFallbacks += listOf("release")
        }
    }

    // Guard: if someone runs a release build without a keystore, stop with a clear
    // message instead of shipping an unsigned or debug-signed artifact.
    gradle.taskGraph.whenReady {
        val buildingRelease = allTasks.any { t ->
            t.project == project && t.name.contains("Release") &&
                (t.name.startsWith("assemble") || t.name.startsWith("bundle") ||
                    t.name.startsWith("package"))
        }
        if (buildingRelease && !hasKeystore) {
            throw GradleException(
                "Release build requires keystore.properties in the project root " +
                    "(storeFile, storePassword, keyAlias, keyPassword). " +
                    "Refusing to sign a release with the debug key. " +
                    "See README.md > Signed release for Myket."
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
    buildFeatures { compose = true; buildConfig = true }
    packaging { resources.excludes += setOf("/META-INF/{AL2.0,LGPL2.1}", "/META-INF/LICENSE*") }
}

val downloadPremiumAssets by tasks.registering {
    group = "nexora"
    description = "Downloads premium bundled assets used by NEXORA: Vazirmatn fonts."
    val fontDir = layout.projectDirectory.dir("src/main/res/font")
    outputs.dir(fontDir)
    doLast {
        fontDir.asFile.mkdirs()
        val commit = "6e553e33489a8f9dfaccc76860a2e3f3c1e66de7"
        val weights = mapOf(
            "vazirmatn_regular.ttf" to "Vazirmatn-Regular.ttf",
            "vazirmatn_medium.ttf" to "Vazirmatn-Medium.ttf",
            "vazirmatn_semibold.ttf" to "Vazirmatn-SemiBold.ttf",
            "vazirmatn_bold.ttf" to "Vazirmatn-Bold.ttf",
            "vazirmatn_extrabold.ttf" to "Vazirmatn-ExtraBold.ttf",
        )
        weights.forEach { (local, remote) ->
            val out = fontDir.file(local).asFile
            if (!out.exists() || out.length() < 100_000) {
                val url = "https://raw.githubusercontent.com/rastikerdar/vazirmatn/$commit/fonts/ttf/$remote"
                URI(url).toURL().openStream().use { input -> out.outputStream().use { input.copyTo(it) } }
            }
        }
    }
}

tasks.matching { it.name == "preBuild" }.configureEach { dependsOn(downloadPremiumAssets) }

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
    // Installs the baseline profile on first launch even without Google Play
    // (needed for Myket / sideloaded installs), so Compose screens start and scroll smoothly.
    implementation("androidx.profileinstaller:profileinstaller:1.3.1")
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.2.1")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.6.1")
    androidTestImplementation("androidx.room:room-testing:2.6.1")
    androidTestImplementation(composeBom)
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")
    debugImplementation("androidx.compose.ui:ui-tooling")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}
