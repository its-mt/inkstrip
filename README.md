# Inkstrip

Offline Android label designer for Phomemo D30 printers with 14 × 50 mm stock. Android 8 or newer. Independent project with no manufacturer affiliation.

## Install and print

Download the signed APK from the release assets when available. Check its SHA-256 against the release checksum, then open it on Android. Pair the D30 in Bluetooth settings, close Print Master and grant Nearby devices permission when prompted. Select only a D30. The picker lists all paired devices and does not identify printer models.

Enter up to three lines, choose an icon, font, alignment and border, then press Print label. Tap the printer name to change devices. A successful send means the Bluetooth write completed. The printer does not confirm paper output.

Tap the save icon beside Print label to store a design on this phone without printing. Open Saved labels in the drawer and tap a preview to edit. Saving a modified design keeps both versions. Use Delete beside a saved preview or tap the gold bookmark and confirm to remove the current design. Clearing history leaves saved labels intact. Uninstalling removes both lists.

Print history in the top-left menu keeps the last 50 sent designs in app-private storage, including label text and formatting. Tap a preview to replace the editor contents, then edit or print. Choose Create label in the drawer to return to your current draft. Use Clear history to remove all entries. The saved printer is stored separately. No internet permission, analytics or cloud sync. Android backup is disabled.

## Build from source

Use Linux, JDK 17 or 21, zip, Android SDK Platform 35 and Build Tools 35.0.0. Set ANDROID_HOME to the SDK directory. The optional ECJ variable selects an Eclipse compiler jar instead of javac.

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
