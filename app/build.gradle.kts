plugins {
    alias(libs.plugins.android.application)
    id("com.google.gms.google-services")

}
android {
    namespace = "com.example.netwatch"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.netwatch"
        minSdk = 25
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    packaging {
        resources {
            excludes += "/META-INF/NOTICE.md"
        }
    }
    buildFeatures {
        viewBinding = true
    }

}

dependencies {
    implementation(libs.activity.ktx)
    implementation(libs.animated.vector.drawable)
    implementation(libs.appcompat)
    implementation(libs.cardview)
    implementation(libs.commons.lang3)
    implementation(libs.constraintlayout)
    implementation(libs.firebase.auth)
    implementation(libs.firebase.database)
    implementation(libs.lifecycle.livedata.ktx)
    implementation(libs.lifecycle.viewmodel.ktx)
    implementation(libs.material)
    implementation(libs.recyclerview)
    implementation(libs.snmp4j)
    testImplementation(libs.junit)
    androidTestImplementation(libs.espresso.core)
    androidTestImplementation(libs.ext.junit)

    //Dépendences FireBase =========================================================
    implementation("com.google.firebase:firebase-analytics")
    implementation("com.google.firebase:firebase-database:23.0.0")
    implementation("com.google.firebase:firebase-auth:25.0.0")

    //Dépendences pour l'Authentification   _______________________________________
    // Import the BoM for the Firebase platform
    implementation(platform("com.google.firebase:firebase-bom:35.2.0"))

    // Add the dependency for the Firebase Authentication library
    // When using the BoM, you don't specify versions in Firebase library dependencies
    implementation("com.google.firebase:firebase-auth")
}