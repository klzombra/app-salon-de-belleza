// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    // ✅ ACTUALIZADO: Versión compatible con compileSdk 35
    id("com.android.application") version "8.4.0" apply false
    id("org.jetbrains.kotlin.android") version "1.9.0" apply false
    // Plugin para serialización
    id("org.jetbrains.kotlin.plugin.serialization") version "1.9.0" apply false
}