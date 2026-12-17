# Publishing and releases

This page explains how libraries are published to `maven.raxdenstudios.com` and how to run or fix a release.

Back to the [root README](../README.md).

## Where artifacts go

Artifacts go to `https://maven.raxdenstudios.com`. It is a Maven repository stored in a Cloudflare R2 bucket. The group is `com.raxdenstudios`. Each artifact id starts with `commons-`, for example `commons-core`.

New versions are not published to Maven Central any more. Older versions are still there.

A published version never changes. To fix an artifact, publish a new version.

## What a release does

A release runs in `ci_publish.yml` on each merge to `master` that changes library modules. The modules and the BOM are released together.

1. Detekt, build and unit tests run for the changed modules.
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

The case of the tag does not matter (`[feature]` works too). The whole word `major` or `minor` anywhere in the title also sets that bump (for example `[Fix] Minor: x`). `[Major]` is checked first, then `[Feature]`. The same rule is used by the `publishDryRun` job of `ci.yml`.

Each module keeps its version in `version.properties`. The BOM has its own version.

## Run a release by hand

Open *Run workflow* on `ci_publish.yml`. Use it to publish again or to recover from an error.

| Input | Meaning |
|---|---|
| `modules` | A JSON array such as `[":libraries:core"]`, `all`, or empty to detect changes. |
| `module-bump` | `auto`, `none`, `patch`, `minor` or `major`. `none` publishes the current version. |
| `bom-bump` | The same options for the BOM. |
| `bom-module` | The BOM module path. Default `:bom`. |
| `build-type` | `Debug` or `Release`. Default `Release`. |

Example: `modules=[":libraries:core"]`, `module-bump=none`, `bom-bump=minor` publishes `core` at its current version (if R2 does not have it yet) and a new minor BOM.

## Check a publication on your machine

```bash
./gradlew :bom:publishAllPublicationsToStagingRepository
```

The files are written to `build/staging-repo`. The same task works for a library, for example `:libraries:core:publishAllPublicationsToStagingRepository`.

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
