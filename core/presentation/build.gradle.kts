plugins {
    id("replee.android.library")
    id("replee.android.hilt")
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.jetbrains.kotlin.serialization)
}

android {
    namespace = "com.nhuhuy.replee.core.presentation"
}

dependencies {
    api(project(":core:design_system"))
    implementation(project(":core:common"))
    implementation(project(":core:domain"))
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.core.ktx)

    //Nav3
    api(libs.androidx.navigation3.ui)
    api(libs.androidx.navigation3.runtime)
}
