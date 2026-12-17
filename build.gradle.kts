// Fitxer Gradle de l'arrel: només declara els plugins que farà servir el mòdul :app
plugins {
    id("com.android.application") version "8.7.3" apply false
    id("org.jetbrains.kotlin.android") version "2.1.0" apply false
    // Des de Kotlin 2.0 el compilador de Compose és un plugin de Kotlin
    id("org.jetbrains.kotlin.plugin.compose") version "2.1.0" apply false
}
