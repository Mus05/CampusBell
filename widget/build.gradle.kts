plugins {
    alias(libs.plugins.kempusbell.android.library)
    alias(libs.plugins.kempusbell.hilt)
}

android { namespace = "com.kempusbell.widget" }

dependencies {
    implementation(projects.core.model)
    implementation(projects.core.common)
    implementation(projects.core.data)
    implementation(libs.androidx.glance.appwidget)
    implementation(libs.androidx.glance.material3)
}
