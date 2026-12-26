# Publishing Inkstrip

## Release flow

Enable **Allow GitHub Actions to create and approve pull requests** in [Actions settings](https://github.com/its-mt/inkstrip/settings/actions). Release Please creates or refreshes a PR on main after releasable commits. It never approves or merges its own PR. Use squash merges with Conventional Commit titles.

Review the proposed changelog and version, run the tests and check a sample print. Merge the release PR when ready, preserving its release title, body and pending label. Release Please creates the tag and release on main. The same run builds the tagged commit, verifies its signing certificate and uploads the APK and SHA-256 file. GitHub's default token suppresses recursive workflows, so a separate tag trigger would miss this event. If upload fails, rerun the failed job on that release run. A manual run on main reconciles release PRs and checks signing when no release is due.

The existing v0.10 release is the 0.10.0 baseline. Version 0.11.0 uses Android code 11000. version.py derives later codes from major × 1000000 + minor × 1000 + patch, with minor and patch limited to 999. The baseline retains code 10. Never republish the baseline. Generated manifests live in out/.

## Signing

Create a GitHub Actions environment called **release** in repository Settings → Environments. Restrict deployments to the protected main branch, restrict who can create those tags and require reviewer approval where available. Review tagged code before approval. A tagged workflow can access environment secrets.

Keep the original keystore and password backed up securely outside Git. The existing builds use a single alias and matching key and store passwords. Check the signing certificate before uploading any secrets. For the original Inkstrip line the SHA-256 certificate fingerprint is:

```
180576ae18c8e74df0cee7766a59aba73258bdd28930e8c0ab238d29e066acd5
```

Use a private terminal with gh authenticated to the intended repository. Set KEYSTORE to the path of your protected signing file. Enter the password at the hidden prompt. Base64 is only an encoding. Never paste credentials into chat, an issue or source code.

```bash
keytool -list -v -keystore "$KEYSTORE"
base64 < "$KEYSTORE" | tr -d '\n' | gh secret set INKSTRIP_KEYSTORE_BASE64 --env release
gh secret set INKSTRIP_STORE_PASSWORD --env release
```
