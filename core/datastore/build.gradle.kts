plugins {
    alias(libs.plugins.kempusbell.android.library)
    alias(libs.plugins.kempusbell.hilt)
}

android { namespace = "com.kempusbell.core.datastore" }

dependencies {
    implementation(projects.core.model)
    implementation(projects.core.common)
    api(libs.androidx.datastore.preferences)
    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.test.core)
}
