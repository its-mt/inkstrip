# Publishing Inkstrip

## First push

Use an empty GitHub repository. From a clone of the project, run these commands in a trusted terminal. Substitute the repository owner. GitHub needs permission to write repository contents and workflow files.

```bash
gh auth login --web --git-protocol https --scopes workflow
gh auth setup-git
git remote add origin https://github.com/OWNER/Inkstrip.git
git push -u origin main
```

Push the branch first. Wait for Build to pass. Leave old tags local to avoid triggering old releases. Never put a token in a remote URL.

## Signing

Create a GitHub Actions environment called **release** in repository Settings → Environments. Restrict deployments to trusted version tags, restrict who can create those tags and require reviewer approval where available. Review tagged code before approval. A tagged workflow can access environment secrets.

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

If you cannot use the original key, a new key starts a separate installation line. Plan the transition before publishing. A signed local APK and checksum can also be uploaded manually through GitHub Releases without giving Actions the key. In that case create the tag via the Releases UI after disabling the automated Release workflow to prevent a competing run.

## Versioned releases

For a new version, increase versionCode and versionName in AndroidManifest.xml, update RELEASE.md, run tests and commit to main. Verify the Build run and test the editor, saved labels, individual history deletion, Bluetooth transfer and physical print alignment. Use a tag matching the manifest. Run Release manually on main to verify signing without publishing. The workflow checks the original certificate fingerprint before publication. The early offline v0.10 tag predates the workflow fixes. Use the current main commit for the initial release.

```bash
git push origin main
git tag v0.10  # for a fresh clone of main before the first release
git push origin v0.10
```

Release checks the tag, runs tests, builds an aligned APK, signs it, verifies the signature and publishes Inkstrip.apk and Inkstrip.apk.sha256 using the repository token. Check the published certificate with Android Build Tools apksigner verify --print-certs and compare it with your previous release.
