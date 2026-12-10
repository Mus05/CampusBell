plugins {
    alias(libs.plugins.kempusbell.android.library)
    alias(libs.plugins.kempusbell.hilt)
}

android { namespace = "com.kempusbell.core.data" }

dependencies {
    api(projects.core.model)
    implementation(projects.core.common)
    implementation(projects.core.database)
    implementation(projects.core.datastore)
}
