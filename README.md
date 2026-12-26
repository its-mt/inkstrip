# Inkstrip

[![Build](https://github.com/its-mt/inkstrip/actions/workflows/build.yml/badge.svg?branch=main)](https://github.com/its-mt/inkstrip/actions/workflows/build.yml)
[![Release](https://img.shields.io/github/v/release/its-mt/inkstrip)](https://github.com/its-mt/inkstrip/releases/latest)
[![Downloads](https://img.shields.io/github/downloads/its-mt/inkstrip/total)](https://github.com/its-mt/inkstrip/releases)
[![Licence](https://img.shields.io/github/license/its-mt/inkstrip)](LICENSE)

Design and print 14 × 50 mm labels on a **Phomemo D30** from Android 8 or newer. Inkstrip works offline, remembers your printer and keeps your designs on your phone. No account, ads or subscription.

| Coffee jar · Lobster | Workshop drawer · Anton |
|:---:|:---:|
| ![Coffee Beans label with a mug on the left](docs/coffee.png) | ![Workshop M4 bolts label with tools on the right](docs/tools.png) |

These [illustrative designs](docs/Examples.java) use the bundled fonts and D30 raster encoder. The printer prints black on the colour of your label stock.

## Get the APK

[Download the latest signed APK](https://github.com/its-mt/inkstrip/releases/latest/download/Inkstrip.apk) or open [Releases](https://github.com/its-mt/inkstrip/releases/latest). Under **Assets**, download **Inkstrip.apk**. If no release is listed yet, use the source build instructions below. The temporary APK in Actions uses a different signing key on each run. Use a separate test device or emulator for those builds.

1. Optionally verify the download with `sha256sum -c Inkstrip.apk.sha256` alongside the downloaded checksum.
2. Open the APK on your phone. If prompted, allow installation from the app opening the file. You can turn that permission off again afterwards.
3. Install updates over the existing app to keep local data. If Android rejects an update, check the signing key and version before uninstalling. Uninstalling removes your saved labels and print history.

## First print

1. Load 14 × 50 mm stock. Turn on the D30, pair it in Android Bluetooth settings and close Print Master.
2. Open Inkstrip and tap **Select printer**. Allow Nearby devices access if asked. Choose your D30. The list shows all paired devices and does not detect printer models.
3. Enter up to three lines. Choose from 60 icons and 11 typeface options, set the border and check the preview. The icon can sit on either edge independently of text alignment.
4. Tap **Print label**. Inkstrip remembers the printer. Tap its name to switch. “Label sent” means the Bluetooth transfer completed. Check the physical label for alignment.

Only the D30 on this stock is supported. If a transfer fails, check Bluetooth, wake the printer and close other printing apps. Check the paper before retrying to avoid duplicate labels.

## Keep and reuse designs

Open the top-left menu to navigate.

| Screen | What you can do |
| --- | --- |
| Create label | Return to your draft. The save button beside Print stores a design without printing. A gold bookmark means it is already saved. |
| Saved labels | Tap a preview to edit it. Saving changes creates a separate design. Delete removes only the selected saved design. |
| Print history | Reopen any of the last 50 sends. Remove one entry or clear the list. Saved designs are independent of history. |
| Licences | Read the MIT notices and font licences offline. |

Opening a preview replaces the current draft. Save any edits you want to keep first. Both lists store text and formatting locally in app-private storage. Android backup is disabled. The app requests Bluetooth permissions and has no internet permission.

## Contributing

[Contributor guide](CONTRIBUTING.md) · [Changelog](CHANGELOG.md) · [Report an issue or request a printer](https://github.com/its-mt/inkstrip/issues/new/choose) · [Security](SECURITY.md) · [Code of conduct](CODE_OF_CONDUCT.md)

## Development

[Release and signing guide](docs/RELEASING.md) · [Build workflow](.github/workflows/build.yml) · [Release workflow](.github/workflows/release.yml)

## Build from source

Use Linux, Python 3, JDK 17 or 21, zip, Android SDK Platform 35 and Build Tools 35.0.0. Set ANDROID_HOME to the SDK directory. The optional ECJ variable selects an Eclipse compiler jar instead of javac.

```bash
sdkmanager "platforms;android-35" "build-tools;35.0.0"
bash test.sh
# Once per developer, outside the project directory
keytool -genkeypair -keystore "$HOME/inkstrip-dev.jks" -alias inkstrip -keyalg RSA -validity 10000
export KEYSTORE="$HOME/inkstrip-dev.jks"
read -rs -p "Keystore password " PASS
export PASS
bash build.sh
unset PASS
```

Use the same password for the key and keystore. The output is Inkstrip.apk. A developer key cannot update a differently signed installation. Uninstalling deletes local history. Keep signing material private and backed up separately.

## Adding printers

Main selects one PrinterDriver and renders the editor in a logical 400 × 96 coordinate system. D30 supplies the printable and paper dimensions, RFCOMM transport and timing. Raster packs D30 pixels and commands. Placement handles the content bounds. Implement PrinterDriver for another paired Bluetooth model, supply its dimensions and transport, then add model selection in Main before enabling it. Different aspect ratios need layout tuning to avoid distortion. BLE discovery and USB require additional device selection and permissions. Preserve the option indices in History or migrate old records.

Run bash test.sh for history, placement and packet tests. Before release, check Bluetooth failure, printer recall after restarting, history restore and clear, and physical margins on real hardware.

## Licensing

Inkstrip code and launcher artwork use the [MIT licence](LICENSE). The D30 protocol was informed by [polskafan/phomemo_d30](https://github.com/polskafan/phomemo_d30) under [MIT](assets/D30-MIT.txt).

[Font Awesome Free](https://fontawesome.com/license/free) supplies the solid icon font. Abril Fatface, Anton, Bebas Neue, Lobster and Pacifico come from [Google Fonts](https://github.com/google/fonts). All six font files use SIL OFL 1.1. Keep the [notices](assets/) with their corresponding files. The app displays these in the top-left menu under Licences.
