plugins {
    alias(libs.plugins.kempusbell.android.library)
    alias(libs.plugins.kempusbell.hilt)
    alias(libs.plugins.kotlin.serialization)
}

android { namespace = "com.kempusbell.core.sync" }

dependencies {
    implementation(projects.core.model)
    implementation(projects.core.common)
    implementation(projects.core.data)
    implementation(libs.androidx.work.runtime.ktx)
    implementation(libs.androidx.hilt.work)
    ksp(libs.androidx.hilt.compiler)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.okhttp)
    implementation(libs.androidx.credentials)
    implementation(libs.androidx.credentials.play.services)
    implementation(libs.googleid)
    implementation(libs.play.services.auth)
}
