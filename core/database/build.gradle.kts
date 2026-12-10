plugins {
    alias(libs.plugins.kempusbell.android.library)
    alias(libs.plugins.kempusbell.hilt)
    alias(libs.plugins.kempusbell.room)
}

android { namespace = "com.kempusbell.core.database" }

dependencies {
    implementation(projects.core.model)
    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.test.core)
}
