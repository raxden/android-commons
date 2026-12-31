import com.raxdenstudios.publishing.model.Coordinates
import com.raxdenstudios.publishing.model.Developer

plugins {
    alias(libs.plugins.android.versioning)
    alias(libs.plugins.kmp.library.conventions)
    alias(libs.plugins.android.publish.library)
    id("org.jetbrains.kotlin.plugin.serialization")
}

kotlin {

    android {
        namespace = "com.raxdenstudios.commons.preferences"
    }

    sourceSets {
        commonMain.dependencies {
            api(libs.coroutines.core)
        }
        androidMain.dependencies {
            api(libs.androidx.preference.ktx)
            api(libs.gson)
            api(libs.kotlinx.serialization.json)
        }
        getByName("androidHostTest").dependencies {
            implementation(libs.androidx.arch.core.testing)
            implementation(libs.androidx.test.junit.ktx)
            implementation(libs.coroutines.test)
            implementation(libs.robolectric)
            implementation(libs.truth)
        }
    }
}

versioning {
    filePath = "version.properties"
}

publishLibrary {
    name = "Preferences Commons"
    description = "Preferences commons is a library with a set of useful classes to help to " +
            "developer to work with preferences."
    url = "https://github.com/raxden/android-commons"
    developer = Developer(
        id = "raxden",
        name = "Ángel Gómez",
        email = "raxden.dev@gmail.com",
    )
    coordinates = Coordinates.default.copy(artifactId = "commons-preferences")
}
