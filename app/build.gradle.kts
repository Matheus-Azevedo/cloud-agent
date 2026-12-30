plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.kotlin.plugin.serialization")
    id("org.jlleitschuh.gradle.ktlint")
}

// O número interno sai daqui: 0.1.0 vira 100 e 1.2.3 vira 10203. Cada parte vai até 99.
val appVersion = "0.1.0"
val versionParts = appVersion.split(".").map { part -> part.toInt() }
require(versionParts.size == 3 && versionParts.all { part -> part in 0..99 }) { "Versão fora da forma 1.2.3: $appVersion" }

android {
    namespace = "dev.remoteagent"
    compileSdk {
        version =
            release(37) {
                minorApiLevel = 1
            }
    }
    defaultConfig {
        // O identificador do app publicado. Depois da primeira versão ele não muda mais.
        applicationId = "io.github.matheus_azevedo.cloudagent"
        minSdk = 26
        targetSdk = 36
        versionCode = versionParts.fold(0) { code, part -> code * 100 + part }
        versionName = appVersion
    }
    buildFeatures {
        compose = true
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

// O app de teste é outro app para o Android: pode ficar ao lado do publicado.
androidComponents {
    onVariants(selector().withBuildType("debug")) { variant -> variant.applicationId.set("dev.remoteagent") }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2026.11.01")
    implementation(composeBom)
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.activity:activity-compose:1.13.0")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.9.0")
    testImplementation("junit:junit:4.13.2")
    testImplementation("com.squareup.okhttp3:mockwebserver:4.12.0")
    testImplementation("com.squareup.okhttp3:okhttp-tls:4.12.0")
}

ktlint {
    version.set("1.8.0")
}

afterEvaluate {
    tasks.named("test") {
        dependsOn("ktlintCheck")
    }
}
