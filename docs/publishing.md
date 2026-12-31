# Publishing and releases

This page explains how libraries are published to `maven.raxdenstudios.com` and how to run or fix a release.

Back to the [root README](../README.md).

## Where artifacts go

Artifacts go to `https://maven.raxdenstudios.com`. It is a Maven repository stored in a Cloudflare R2 bucket. The group is `com.raxdenstudios`. Each artifact id starts with `commons-`, for example `commons-core`.

New versions are not published to Maven Central any more. Older versions are still there.

A published version never changes. To fix an artifact, publish a new version.

## Kotlin Multiplatform libraries

`commons-core`, `commons-coroutines`, `commons-android-room` and `commons-preferences` are Kotlin Multiplatform libraries. Each one publishes four artifacts with the same version:

| Artifact | Content |
|---|---|
| `commons-core` | The root artifact. It keeps the same coordinates as before. It has the common metadata and points to the other artifacts. |
| `commons-core-android` | The Android library (`.aar`). |
| `commons-core-iosarm64` | The iOS library for devices (`.klib`). |
| `commons-core-iossimulatorarm64` | The iOS library for simulators on Apple Silicon (`.klib`). |

`commons-coroutines`, `commons-android-room` and `commons-preferences` have the same four artifacts.

Always add the root artifact to a project. Gradle reads its `.module` file and downloads the artifact for the right platform. The BOM lists only the root artifacts.

The other libraries are Android libraries and publish one artifact.

## Dependencies between libraries

The published `.pom` and `.module` files list the other `commons-*` libraries that a library needs. For example, `commons-pagination-co` needs `commons-coroutines`, and `commons-coroutines` needs `commons-core`.

Old versions have a problem: their published files also contain excludes, so an app does not get the `commons-*` libraries that come through another library. For example, an app that adds an old `commons-pagination-co` does not get `commons-core`, and must add it too. A published version never changes, so each library has the correct files only from its first release after this fix.

The root `build.gradle.kts` stops the build from using published `commons-*` artifacts instead of the local modules. It replaces them with a dependency substitution. Do not use `exclude` for this. Gradle also publishes the excludes, and apps would lose the libraries that come through another library.

## What a release does

A release runs in `ci_publish.yml` on each merge to `master` that changes library modules. The modules and the BOM are released together.

1. Detekt and unit tests run at the same time for the changed modules. The release job waits for both.
2. The workflow bumps the version of each changed module and of the BOM. It does this locally.
3. It builds and signs the artifacts. It uploads them to R2, with the BOM last. It then rebuilds `maven-metadata.xml`.
4. Only after a good upload, it pushes the bump commits and the BOM tag. The tag is the plain BOM version number, with no prefix.
5. It sends an `update-commons-bom` event to android-convention with the new BOM version.

If a version already exists in the bucket, the release stops before it uploads anything. If a run stops half way (no `.pom` uploaded yet), you can run it again.

## Version bump

The bump comes from the pull request title.

| Title starts with | Bump |
|---|---|
| `[Major]` | major |
| `[Feature]` | minor |
| Anything else | patch |

Each module keeps its version in `version.properties`. The BOM has its own version.

## Run a release by hand

Open *Run workflow* on `ci_publish.yml`. Use it to publish again or to recover from an error.

| Input | Meaning |
|---|---|
| `modules` | A JSON array such as `[":libraries:core"]`, `all`, or empty to detect changes. |
| `module-bump` | `auto`, `none`, `patch`, `minor` or `major`. `none` publishes the current version. |
| `bom-bump` | The same options for the BOM. |
| `bom-module` | The BOM module path. Default `:bom`. |

Example: `modules=[":libraries:core"]`, `module-bump=none`, `bom-bump=minor` publishes `core` at its current version (if R2 does not have it yet) and a new minor BOM.

## Check a publication on your machine

```bash
./gradlew :bom:publishAllPublicationsToStagingRepository
```

The files are written to `build/staging-repo`. The same task works for a library, for example `:libraries:core:publishAllPublicationsToStagingRepository`. For a Kotlin Multiplatform library, it writes the four artifacts.

## Settings the workflow needs

These are set in the GitHub repository. Values are never stored in the code.

| Kind | Name | Use |
|---|---|---|
| Secret | `CLOUDFLARE_R2_ACCESS_KEY_ID`, `CLOUDFLARE_R2_SECRET_ACCESS_KEY` | R2 token with read and write access to the bucket. |
| Variable | `CLOUDFLARE_R2_ACCOUNT_ID`, `CLOUDFLARE_R2_BUCKET` | R2 endpoint and bucket name. |
| Secret | `SIGNING_KEY`, `SIGNING_KEY_ID`, `SIGNING_PASSWORD` | GPG signing of the artifacts. |
| Secret | `SSH_PRIVATE_KEY` | Deploy key to push the bump commits and the tag. |
| Variable | `CI_GIT_USER_NAME`, `CI_GIT_USER_EMAIL` | Author of the bump commits. |
| Variable and secret | `CI_CONVENTION_REPOSITORY`, `CI_CONVENTION_PAT` | Send the event to android-convention. |
| Secret | `CODECOV_TOKEN` | Upload coverage reports. |

The shared file [.github/workflows/README.md](../.github/workflows/README.md) is a copy that other repositories share. It can list older settings. This page is the reference for this repository.

## See also

- [CI workflows](workflows.md)
- [Root README](../README.md)
