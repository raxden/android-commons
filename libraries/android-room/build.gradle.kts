import com.raxdenstudios.publishing.model.Coordinates
import com.raxdenstudios.publishing.model.Developer

plugins {
    alias(libs.plugins.android.versioning)
    alias(libs.plugins.kmp.library.conventions)
    alias(libs.plugins.ksp)
    alias(libs.plugins.android.publish.library)
}

kotlin {

    android {
        namespace = "com.raxdenstudios.commons.android.room"
    }

    sourceSets {
        commonMain.dependencies {
            api(libs.room.runtime)
        }
        androidMain.dependencies {
            api(libs.room.ktx)
        }
        getByName("androidHostTest").dependencies {
            implementation(libs.bundles.test)
            implementation(libs.coroutines.test)
            implementation(libs.robolectric)
        }
    }
}

versioning {
    filePath = "version.properties"
}

publishLibrary {
    name = "Android Room Commons"
    description = "Android Room commons is a library with a set of useful classes to help " +
            "developers to work with Room persistence library."
    url = "https://github.com/raxden/android-commons"
    developer = Developer(
        id = "raxden",
        name = "Ángel Gómez",
        email = "raxden.dev@gmail.com",
    )
    coordinates = Coordinates.default.copy(artifactId = "commons-android-room")
}

dependencies {
    // The host tests declare their own Room database, so only they need the compiler
    "kspAndroidHostTest"(libs.room.compiler)
}
