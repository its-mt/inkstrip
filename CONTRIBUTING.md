# Contributing to Inkstrip

Start with the [build instructions](README.md#build-from-source). Fork the repository, create a short-lived branch and keep each pull request focused on one change. Include a test for a fixed bug where practical.

## Commit and PR titles

Use [Conventional Commits](https://www.conventionalcommits.org/en/v1.0.0/). Write a lowercase type, optional scope, optional breaking-change marker, a colon and a short description. The PR title check runs without access to signing secrets. When squash merging, use the PR title as the commit subject.

| Example | Effect |
| --- | --- |
| `fix(history): keep other copies when deleting a print` | Patch |
| `feat(editor): add line spacing` | Minor |
| `feat(storage)!: replace the saved design format` | Major. Explain migration in the body. |
| `ci: update the Android toolchain` | Maintenance |

Other accepted types are `perf`, `revert`, `docs`, `style`, `refactor`, `test`, `build` and `chore`. Use a `BREAKING CHANGE:` footer for incompatible changes. Leave version files and the changelog to Release Please.

## Before review

- Run `bash test.sh` and build an APK. Include the commands and results.
- For editor changes include a screenshot using fictional label text. For driver changes include printer model, stock size and a photo of the output if available. State what remains untested.
- Preserve existing saved labels, history, offline operation and Android 8 support. Include licence notices for new assets.
- Never attach signing files, Bluetooth addresses, real personal labels or private logs. See [security reporting](SECURITY.md) and the [code of conduct](CODE_OF_CONDUCT.md).
