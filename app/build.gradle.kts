import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile
import org.jetbrains.kotlin.konan.properties.Properties
import java.io.FileInputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.TimeZone

plugins {
    alias(libs.plugins.android)
    alias(libs.plugins.ksp)
    alias(libs.plugins.kotlinSerialization)
    alias(libs.plugins.detekt)
}

val keystorePropertiesFile: File = rootProject.file("keystore.properties")
val keystoreProperties = Properties()
if (keystorePropertiesFile.exists()) {
    keystoreProperties.load(FileInputStream(keystorePropertiesFile))
}

fun hasSigningVars(): Boolean {
    return providers.environmentVariable("SIGNING_KEY_ALIAS").orNull != null
            && providers.environmentVariable("SIGNING_KEY_PASSWORD").orNull != null
            && providers.environmentVariable("SIGNING_STORE_FILE").orNull != null
            && providers.environmentVariable("SIGNING_STORE_PASSWORD").orNull != null
}

// The fork version: "<upstream VERSION_NAME>+<pin>+<NNN>".
// - The pin names the upstream commit `custom` is rebased on (the merge base with the mirror branch
//   `main`): "<committer date>.<HH-mm>.g<first 8 of the sha>", in UTC (git-versioning skill).
// - NNN is BUILD_NUMBER, zero-padded to three digits in the NAME only, so APK files, tags and release
//   titles sort in build order. It starts again at +000 on every new base.
// - The version code is the plain number FORK_VERSION_CODE: one higher with every build, never reset
//   and computed from nothing. buildFoss raises both in gradle.properties.
fun gitOut(vararg args: String): String? = try {
    val process = ProcessBuilder("git", *args).directory(rootDir).redirectErrorStream(true).start()
    val out = process.inputStream.bufferedReader().readText().trim()
    if (process.waitFor() == 0 && out.isNotEmpty()) out else null
} catch (_: Exception) {
    null
}

val forkUpstreamPin: String = run {
    val base = gitOut("merge-base", "HEAD", "main") ?: return@run ""
    val epoch = gitOut("show", "-s", "--format=%ct", base)?.toLongOrNull() ?: return@run ""
    val format = SimpleDateFormat("yyyy-MM-dd.HH-mm")
    format.timeZone = TimeZone.getTimeZone("UTC")
    "+${format.format(Date(epoch * 1000))}.g${base.take(8)}"
}
val forkBuildNumber = project.property("BUILD_NUMBER").toString().toInt()
val forkVersionName = "${project.property("VERSION_NAME")}$forkUpstreamPin+${"%03d".format(forkBuildNumber)}"
val forkVersionCode = project.property("FORK_VERSION_CODE").toString().toInt()

base {
    archivesName = "shiroikuma-memo_${forkVersionName}_arm64-v8a"
}

android {
    compileSdk = project.libs.versions.app.build.compileSDKVersion.get().toInt()

    defaultConfig {
        applicationId = project.property("APP_ID").toString()
        minSdk = project.libs.versions.app.build.minimumSDK.get().toInt()
        targetSdk = project.libs.versions.app.build.targetSDK.get().toInt()
        versionName = forkVersionName
        versionCode = forkVersionCode
        ksp {
            arg("room.schemaLocation", "$projectDir/schemas")
        }
    }

    signingConfigs {
        if (keystorePropertiesFile.exists()) {
            register("release") {
                keyAlias = keystoreProperties.getProperty("keyAlias")
                keyPassword = keystoreProperties.getProperty("keyPassword")
                storeFile = file(keystoreProperties.getProperty("storeFile"))
                storePassword = keystoreProperties.getProperty("storePassword")
            }
        } else if (hasSigningVars()) {
            register("release") {
                keyAlias = providers.environmentVariable("SIGNING_KEY_ALIAS").get()
                keyPassword = providers.environmentVariable("SIGNING_KEY_PASSWORD").get()
                storeFile = file(providers.environmentVariable("SIGNING_STORE_FILE").get())
                storePassword = providers.environmentVariable("SIGNING_STORE_PASSWORD").get()
            }
        } else {
            logger.warn("Warning: No signing config found. Build will be unsigned.")
        }
    }

    buildFeatures {
        viewBinding = true
        buildConfig = true
    }

    buildTypes {
        debug {
            applicationIdSuffix = ".debug"
        }
        release {
            isMinifyEnabled = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            if (keystorePropertiesFile.exists() || hasSigningVars()) {
                signingConfig = signingConfigs.getByName("release")
            }
        }
    }

    flavorDimensions.add("variants")
    productFlavors {
        register("foss")
        register("gplay")
    }

    sourceSets {
        getByName("main").java.directories.add("src/main/kotlin")
    }

    compileOptions {
        val currentJavaVersionFromLibs = JavaVersion.valueOf(libs.versions.app.build.javaVersion.get())
        sourceCompatibility = currentJavaVersionFromLibs
        targetCompatibility = currentJavaVersionFromLibs
    }

    dependenciesInfo {
        includeInApk = false
    }

    androidResources {
        @Suppress("UnstableApiUsage")
        generateLocaleConfig = true
    }

    tasks.withType<KotlinCompile> {
        compilerOptions.jvmTarget.set(
            JvmTarget.fromTarget(project.libs.versions.app.build.kotlinJVMTarget.get())
        )
    }

    namespace = project.property("APP_NAMESPACE").toString()

    lint {
        checkReleaseBuilds = false
        abortOnError = true
        warningsAsErrors = false
        baseline = file("lint-baseline.xml")
        lintConfig = rootProject.file("lint.xml")
    }

    bundle {
        language {
            enableSplit = false
        }
    }
}

detekt {
    baseline = file("detekt-baseline.xml")
    config.setFrom("$rootDir/detekt.yml")
    buildUponDefaultConfig = true
    allRules = false
}

tasks.register("buildFoss") {
    description = "Build the foss release APK, copy it to ~/tmp, and raise BUILD_NUMBER and FORK_VERSION_CODE."
    dependsOn("assembleFossRelease")
    doLast {
        val apkName = "shiroikuma-memo_${forkVersionName}_arm64-v8a.apk"
        val outputDir = layout.buildDirectory.dir("outputs/apk/foss/release").get().asFile
        val targetDir = File(System.getProperty("user.home"), "tmp")
        targetDir.mkdirs()
        outputDir.listFiles { _, name -> name.endsWith(".apk") }?.firstOrNull()?.let { apk ->
            val targetFile = File(targetDir, apkName)
            if (targetFile.exists()) throw GradleException("$targetFile exists already; a build never overwrites an older one")
            apk.copyTo(targetFile)
            println("\u001b[1;36m>>> ${targetFile.absolutePath}\u001b[0m")
            println("\u001b[1;36m>>> versionCode $forkVersionCode\u001b[0m")
        } ?: throw GradleException("No APK found in $outputDir")

        // Raise BUILD_NUMBER and FORK_VERSION_CODE for the next build.
        val propsFile = rootProject.file("gradle.properties")
        val nextBuildNumber = forkBuildNumber + 1
        val nextVersionCode = forkVersionCode + 1
        propsFile.writeText(
            propsFile.readText()
                .replace("BUILD_NUMBER=$forkBuildNumber", "BUILD_NUMBER=$nextBuildNumber")
                .replace("FORK_VERSION_CODE=$forkVersionCode", "FORK_VERSION_CODE=$nextVersionCode")
        )
        println("\u001b[1;36m>>> BUILD_NUMBER raised to $nextBuildNumber, FORK_VERSION_CODE to $nextVersionCode\u001b[0m")
    }
}

dependencies {
    implementation(libs.fossify.commons)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.documentfile)
    implementation(libs.kotlinx.serialization.json)

    implementation(libs.bundles.room)
    ksp(libs.androidx.room.compiler)
    detektPlugins(libs.compose.detekt)
}
