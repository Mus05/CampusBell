plugins {
    alias(libs.plugins.kempusbell.android.library)
    alias(libs.plugins.kempusbell.android.compose)
}

android { namespace = "com.kempusbell.core.designsystem" }

dependencies {
    api(libs.kyant.backdrop)
    api(libs.androidx.compose.material.icons.extended)
    implementation(libs.androidx.core.ktx)
    implementation(projects.core.model)
}
