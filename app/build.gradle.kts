import java.util.Properties

// تنظیمات امضای انتشار فقط از فایل محلی خوانده می‌شود؛ رمزها در سورس قرار نمی‌گیرند.
val releaseSigningPropertiesFile = rootProject.file("keystore.properties")
val releaseSigningProperties = Properties().apply {
    if (releaseSigningPropertiesFile.isFile) {
        releaseSigningPropertiesFile.inputStream().use { load(it) }
    }
}

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.kapt)
}

android {
    namespace = "com.waxew.hesabet"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.waxew.hesabet"
        minSdk = 30
        targetSdk = 36
        versionCode = 6
        versionName = "0.5.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        // کلید خصوصی خارج از مخزن نگهداری می‌شود و فقط در سیستم انتشار خوانده می‌شود.
        if (releaseSigningPropertiesFile.isFile) {
            create("release") {
                val storePath = releaseSigningProperties.getProperty("storeFile")
                    ?.takeIf { it.isNotBlank() }
                    ?: throw GradleException("مسیر keystore در keystore.properties مشخص نشده است.")
                val storePass = releaseSigningProperties.getProperty("storePassword")
                    ?.takeIf { it.isNotBlank() }
                    ?: throw GradleException("storePassword در keystore.properties خالی است.")
                val alias = releaseSigningProperties.getProperty("keyAlias")
                    ?.takeIf { it.isNotBlank() }
                    ?: throw GradleException("keyAlias در keystore.properties خالی است.")
                val keyPass = releaseSigningProperties.getProperty("keyPassword")
                    ?.takeIf { it.isNotBlank() }
                    ?: throw GradleException("keyPassword در keystore.properties خالی است.")
                val releaseKeystore = rootProject.file(storePath)
                if (!releaseKeystore.isFile) {
                    throw GradleException("فایل keystore پیدا نشد: $storePath")
                }
                storeFile = releaseKeystore
                storePassword = storePass
                keyAlias = alias
                keyPassword = keyPass
            }
        }
    }


    buildTypes {
        getByName("release") {
            if (releaseSigningPropertiesFile.isFile) {
                signingConfig = signingConfigs.getByName("release")
            }
        }
    }

    buildFeatures { compose = true }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions { jvmTarget = "17" }

    lint {
        abortOnError = true
        checkReleaseBuilds = false
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

kapt {
    correctErrorTypes = true
    arguments {
        arg("room.schemaLocation", "$projectDir/schemas")
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.viewmodel.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)

    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    kapt(libs.androidx.room.compiler)

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.test.junit)
    androidTestImplementation(libs.androidx.test.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)

    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}


// ساخت نسخه انتشار بدون تنظیم keystore مجاز نیست؛ از تولید APK امضانشده جلوگیری می‌شود.
tasks.register("verifyReleaseSigning") {
    doLast {
        if (!releaseSigningPropertiesFile.isFile) {
            throw GradleException(
                "برای ساخت Release، فایل keystore.properties را طبق راهنمای docs/RELEASE_SIGNING.md بسازید."
            )
        }
    }
}
tasks.matching { it.name == "assembleRelease" || it.name == "bundleRelease" }.configureEach {
    dependsOn("verifyReleaseSigning")
}
