# CI workflows

This page lists the GitHub workflows of this repository. They are in `.github/workflows/`.

Back to the [root README](../README.md).

## Workflows

| File | Runs when | What it does |
|---|---|---|
| `ci.yml` | A pull request is opened or updated | Runs Detekt, builds the libraries, runs unit tests and compiles the iOS code. It also does a dry run of the publication. |
| `ci_publish.yml` | A push to `master`, or by hand | Releases the changed libraries and the BOM. See [Publishing](publishing.md). |
| `ci_bump.yml` | By hand | Raises the version of the modules you list, and of the BOM. |
| `ci_reports.yml` | A push to `master`, or by hand | Makes JaCoCo coverage reports and uploads them to Codecov. It also saves the caches. |

## Pull request checks

`ci.yml` has these jobs:

- `checkstyle`: runs Detekt.
- `verify`: assembles the debug build and runs the unit tests in one Gradle call.
- `compileIos`: compiles the iOS code of the Kotlin Multiplatform (KMP) modules.
- `publishDryRun`: bumps versions locally from the PR title, builds and signs the artifacts, and checks them against the public repository. It fails if a version is already published. It also fails if a KMP module has no iOS artifacts.
- `status`: one final check that depends on the others.

## Kotlin Multiplatform modules

A KMP module has the targets `android`, `iosArm64` and `iosSimulatorArm64`. It has a `src/commonMain` folder.

### iOS compile

The unit tests only build the Android and common code. The `compileIos` job runs `compileKotlinIosArm64` and `compileKotlinIosSimulatorArm64` on Linux. Gradle runs them only in the modules that have these tasks. It is a separate job, so it runs at the same time as `verify` and does not use its 20 minutes.

### Kotlin/Native cache

The Kotlin/Native compiler is in `~/.konan` and is more than 1 GB. The local action `.github/local-actions/konan-cache` caches it, with one entry for each Kotlin version. Only `ci_reports.yml` saves this cache. Other jobs only restore it. After a new Kotlin version, the jobs download the compiler until `master` saves the new cache.

### Published artifacts

Each KMP module publishes four artifacts. For `core` they are `commons-core`, `commons-core-android`, `commons-core-iosarm64` and `commons-core-iossimulatorarm64`.

If a machine cannot build iOS, Gradle still ends without error and publishes `commons-core` without iOS. A published version never changes. The script `.github/scripts/check_kmp_publication.sh` stops this. It checks the local staging folder, and fails if:

- an iOS artifact has no `.pom`, `.module` or `.klib` file, or
- the `.module` file of the main artifact does not list an iOS target.

The artifact name must be `commons-` and the folder name of the module.

Both the pull request dry run and the release run this check. They pass the script in the `staging-check` input of `publish_maven_r2`. The action runs it after the build and before the upload. If the check fails, nothing is uploaded. If you move or rename the script, change the input in `ci.yml` and in `ci_publish.yml`.

To run the check on your machine, publish to the staging folder first. Then run:

```bash
MODULES='[":libraries:core"]' bash .github/scripts/check_kmp_publication.sh
```

## Manual bump

Run `ci_bump.yml` with these inputs:

| Input | Meaning |
|---|---|
| `modules` | A JSON array of modules, such as `[":libraries:core"]`. Required. |
| `version` | `patch`, `minor` or `major`. Default `patch`. |
| `bom-module` | The BOM module path. Default `:bom`. |

The workflow bumps the modules, then bumps the BOM and creates the BOM tag.

## Shared actions

The workflows use actions from `raxden/android-github-actions`, for example `setup`, `checkstyle`, `unit_tests`, `bump_module_version` and `publish_maven_r2`. They are used remotely at `@master`. The files in `build-logic` and `.github/workflows/README.md` are copies synced from android-convention. Do not edit them here.

Dependabot updates the GitHub Actions versions each week.

## See also

- [Publishing and releases](publishing.md)
- [Root README](../README.md)
