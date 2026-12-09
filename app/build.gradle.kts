import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
}

// Formal signing material lives outside the repo in 09_keystore. If it is absent,
// release builds are left unsigned instead of silently falling back to the debug key.
val keystorePropertiesFile = listOf(
    rootProject.file("../09_keystore/keystore.properties"),
    rootProject.file("../../09_keystore/keystore.properties")
).firstOrNull { it.exists() }
val keystoreProperties = Properties().apply {
    // Properties.load(InputStream) is ISO-8859-1; use UTF-8 so the Chinese path survives.
    keystorePropertiesFile?.reader(Charsets.UTF_8)?.use { load(it) }
}
val hasReleaseSigning = keystorePropertiesFile != null

android {
    namespace = "dev.cheeseowl.gmbg"
    compileSdk = 37
    buildToolsVersion = "36.0.0"
    defaultConfig {
        applicationId = "dev.cheeseowl.gmbg"
        minSdk = 28
        targetSdk = 35
        versionCode = 40013
        versionName = "1.7.1"
    }
    signingConfigs {
        if (hasReleaseSigning) {
            create("release") {
                storeFile = file(keystoreProperties.getProperty("storeFile"))
                storePassword = keystoreProperties.getProperty("storePassword")
                keyAlias = keystoreProperties.getProperty("keyAlias")
                keyPassword = keystoreProperties.getProperty("keyPassword")
            }
        }
    }
    buildTypes {
        debug {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            signingConfig = signingConfigs.findByName("release")
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures {
        buildConfig = false
        compose = true
    }
    packaging { resources.excludes += setOf("META-INF/DEPENDENCIES") }
}

dependencies {
    compileOnly(files("../vendor/libxposed-api-102.0.0.jar"))

    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.activity:activity-compose:1.10.1")
    implementation(platform("androidx.compose:compose-bom:2025.02.00"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.foundation:foundation")
    debugImplementation("androidx.compose.ui:ui-tooling-preview")

    implementation("top.yukonga.miuix.kmp:miuix-ui:0.9.4")
    implementation("top.yukonga.miuix.kmp:miuix-preference:0.9.4")
    implementation("top.yukonga.miuix.kmp:miuix-icons:0.9.4")

    testImplementation("junit:junit:4.13.2")
}

// Miuix 0.9.4 publishes Kotlin metadata newer than the Kotlin compiler bundled
// with AGP 9.3.3. Skip the metadata version gate until both are aligned.
tasks.withType<org.jetbrains.kotlin.gradle.tasks.KotlinCompile>().configureEach {
    compilerOptions {
        freeCompilerArgs.add("-Xskip-metadata-version-check")
    }
}

// Optional, build-host-only Windows workaround. Never a runtime APK dependency.
tasks.withType<Test>().configureEach {
    providers.gradleProperty("gmbgHostAgent").orNull?.let { jvmArgs("-javaagent:$it") }
}

// This project has no device tasks in its supported build workflow.
gradle.taskGraph.whenReady {
    require(allTasks.none { it.name.contains("install", true) ||
        it.name.contains("connected", true) || it.name.contains("managedDevice", true) }) {
        "Device operations are permanently outside this project execution scope"
    }
}
