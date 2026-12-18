plugins {
    id("com.android.application") version "8.13.2" apply false
    id("org.jetbrains.kotlin.android") version "1.9.24" apply false
    // KSP: generates the Room database code at compile time
    id("com.google.devtools.ksp") version "1.9.24-1.0.20" apply false
    // Reads app/google-services.json (Firebase project config)
    id("com.google.gms.google-services") version "4.4.2" apply false
}
