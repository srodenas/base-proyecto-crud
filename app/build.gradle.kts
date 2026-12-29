plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.example.proyectobaserecicler"
    compileSdk {
        version = release(37) {
            minorApiLevel = 1
        }
    }

    defaultConfig {
        applicationId = "com.example.proyectobaserecicler"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = false
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    buildFeatures{
        viewBinding = true  //habilitamos el viewBinding
    }
}

dependencies {
    implementation(libs.androidx.activity.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.fragment)
    implementation(libs.androidx.lifecycle.viewmodel.ktx) //ViewModel (MVVM)
    implementation(libs.androidx.lifecycle.livedata)      //LiveData y MutableLiveData
    implementation(libs.kotlinx.coroutines.android)       //Corrutinas (Dispatchers.Main en Android)
    implementation(libs.androidx.navigation.fragment.ktx) //Navigation: NavHostFragment y NavController
    implementation(libs.androidx.navigation.ui.ktx)       //Navigation: conecta Toolbar, Drawer y BottomNavigation
    implementation(libs.androidx.recyclerview)
    implementation(libs.material)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)

    //----librerías ajenas al core
    implementation(libs.glide)

}