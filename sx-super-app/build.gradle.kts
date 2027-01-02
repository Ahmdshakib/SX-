plugins {
    id("com.android.application") version "8.7.3" apply false
    id("org.jetbrains.kotlin.android") version "2.0.21" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.0.21" apply false
}

val firebaseConfig = java.util.Properties().apply {
    val f = rootProject.file("firebase-config.properties")
    if (f.exists()) f.inputStream().use { load(it) }
}
extra["FIREBASE_API_KEY"] = firebaseConfig.getProperty("FIREBASE_API_KEY", "REPLACE_ME")
extra["FIREBASE_APP_ID"] = firebaseConfig.getProperty("FIREBASE_APP_ID", "REPLACE_ME")
extra["FIREBASE_PROJECT_ID"] = firebaseConfig.getProperty("FIREBASE_PROJECT_ID", "REPLACE_ME")
extra["FIREBASE_DATABASE_URL"] = firebaseConfig.getProperty("FIREBASE_DATABASE_URL", "REPLACE_ME")
