plugins {
    alias(libs.plugins.android.application)
}

android {
    // IMPORTANTE: Asegúrate de que este namespace coincida con tus carpetas
    namespace = "com.example.gestorjuegos"
    compileSdk = 36 // Bajamos a 34 como recomendaba Claude para evitar errores de preview

    defaultConfig {
        applicationId = "com.example.gestorjuegos"
        minSdk = 21
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
}

dependencies {
    // Usamos las librerías del catálogo (libs) que ya vienen configuradas
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.constraintlayout)
    implementation(libs.activity)

    // Si CardView no está en tu archivo libs.versions.toml, puedes ponerlo así:
    implementation("androidx.cardview:cardview:1.0.0")

    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
}