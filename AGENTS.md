# Inkstrip repository instructions

- Read README.md and CONTRIBUTING.md. Use Conventional Commit subjects and PR titles.
- Run bash test.sh for code changes. Build with bash build.sh and a disposable key when possible. Run actionlint on workflow edits. Report hardware checks separately.
- Keep the editor independent of transport. Implement device behaviour in PrinterDriver implementations. Keep Raster packet tests and Placement tests current.
- Preserve History option IDs and persistence formats or provide a tested migration.
- Keep Android 8 support, offline behaviour and third-party licence notices. Use fictional examples.
- Release Please owns version.txt, .release-please-manifest.json and CHANGELOG.md. version.py generates out/AndroidManifest.xml. Review docs/RELEASING.md before changing automation.
- Keep credentials and keystores outside Git. Never print secrets. Leave release merges to maintainers.
