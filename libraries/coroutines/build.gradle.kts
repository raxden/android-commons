import com.raxdenstudios.publishing.model.Coordinates
import com.raxdenstudios.publishing.model.Developer

plugins {
    alias(libs.plugins.android.versioning)
    alias(libs.plugins.kmp.library.conventions)
    alias(libs.plugins.android.publish.library)
}

kotlin {

    android {
        namespace = "com.raxdenstudios.commons.coroutines"
    }

    sourceSets {
        commonMain.dependencies {
            api(projects.libraries.core)
            api(libs.coroutines.core)
        }
        androidMain.dependencies {
            api(libs.coroutines.android)
        }
        getByName("androidHostTest").dependencies {
            implementation(projects.libraries.coroutinesTest)
            implementation(libs.truth)
            implementation(libs.mockk.android)
        }
    }
}

versioning {
    filePath = "version.properties"
}

publishLibrary {
    name = "Coroutines"
    description = "Coroutines library"
    url = "https://github.com/raxden/android-commons"
    developer = Developer(
        id = "raxden",
        name = "Ángel Gómez",
        email = "raxden.dev@gmail.com",
    )
    coordinates = Coordinates.default.copy(artifactId = "commons-coroutines")
}
