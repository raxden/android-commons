# CI workflows

This page lists the GitHub workflows of this repository. They are in `.github/workflows/`.

Back to the [root README](../README.md).

## Workflows

| File | Runs when | What it does |
|---|---|---|
| `ci.yml` | A pull request is opened or updated | Runs Detekt, builds the libraries and runs unit tests. It also does a dry run of the publication. |
| `ci_publish.yml` | A push to `master`, or by hand | Releases the changed libraries and the BOM. See [Publishing](publishing.md). |
| `ci_bump.yml` | By hand | Raises the version of the modules you list, and of the BOM. |
| `ci_reports.yml` | A push to `master`, or by hand | Makes JaCoCo coverage reports and uploads them to Codecov. |

## Pull request checks

`ci.yml` has these jobs:

- `checkstyle`: runs Detekt.
- `verify`: assembles the debug build and runs the unit tests in one Gradle call.
- `publishDryRun`: bumps versions locally from the PR title, builds and signs the artifacts, and checks them against the public repository. It fails if a version is already published.
- `status`: one final check that depends on the others.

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
