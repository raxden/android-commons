import com.raxdenstudios.publishing.model.Coordinates
import com.raxdenstudios.publishing.model.Developer

plugins {
    alias(libs.plugins.android.versioning)
    alias(libs.plugins.kmp.library.conventions)
    alias(libs.plugins.android.publish.library)
}

kotlin {

    android {
        namespace = "com.raxdenstudios.commons.core"
    }

    sourceSets {
        getByName("androidHostTest").dependencies {
            implementation(libs.androidx.arch.core.testing)
            implementation(libs.truth)
            implementation(libs.mockk.android)
        }
    }
}

versioning {
    filePath = "version.properties"
}

publishLibrary {
    name = "Android"
    description = "Android Core"
    url = "https://github.com/raxden/android-commons"
    developer = Developer(
        id = "raxden",
        name = "Ángel Gómez",
        email = "raxden.dev@gmail.com",
    )
    coordinates = Coordinates.default.copy(artifactId = "commons-core")
}
