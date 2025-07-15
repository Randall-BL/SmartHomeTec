plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.kapt) apply false // Usar el alias configurado en toml
}



allprojects {
    // No debes incluir el bloque de `repositories` aquí.
}

tasks.register("clean", Delete::class) {
    delete(rootProject.buildDir)
}
