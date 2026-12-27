# Ridgeline Home

A calm home screen for Android TV and Google TV. Scenery, your apps, and nothing else.

![Resting view: scenery with five large app tiles](docs/home.png)
![All apps view](docs/all-apps.png)

- **No ads, shows or recommendations.** There is no code that could show them.
- **No data collection.** The app has no internet permission, so Android won't let it open a network connection. Its only permission lets it see whether Wi-Fi is connected and how strong it is. The build fails if any other is ever added.
- **Smooth.** Shadows and rounded corners are drawn once and reused, not worked out for every frame.
- **Small.** Under 50 KB, plain Java, no third-party libraries.

## Using it

| Press | What happens |
|---|---|
| Left, Right, OK | Choose and open an app |
| Down | Show all apps |
| Up | Wi-Fi strength beside the clock; OK opens the TV's Wi-Fi settings |
| Back or Home | Return to the resting view |
| Hold OK on an app | Move it, hide it, see its app info, or open Home settings |
| Menu, if your remote has it | Home settings: scenery, click sounds and hidden apps |

## Build

You need a JDK (17 or newer) and the Android SDK with a platform and build tools. Nothing else is downloaded.

    ./build.sh

This runs the tests and writes `build/ridgeline-home.apk`, signed with a throwaway key. To sign with your own key, set `RH_KEYSTORE` (alias `ridgelinehome`) and `RH_PASS_FILE`. Android only installs an update signed with the same key as the installed version.

The click sounds are made by `tools/make_sounds.py`. To build with your own, set `RH_SOUNDS` to a folder holding `click.wav` and `tick.wav`.

## Install

Turn on debugging in the TV's developer options, then:

    adb connect <tv-address>:5555
    adb install -r build/ridgeline-home.apk
    adb shell cmd role add-role-holder --user 0 android.app.role.HOME app.ridgelinehome.tv 0

To go back, repeat the last command with your old home screen's package name, then uninstall Ridgeline Home. Keep another home screen installed until you have tried this one.

Turn debugging off when you are done if you don't need it.

## What it stores

Your app order, hidden apps, scenery and sound choice, in the app's private storage on the TV. Uninstalling removes them. See [PRIVACY.md](PRIVACY.md).

## Tested on

Lumio Vision 55" (Android 14). It should run on Android 8 or newer, but other TVs are untested.

App names and logos in the screenshots belong to their owners. Ridgeline Home does not include them; it shows the pictures supplied by the apps installed on your TV.

## Licence

[MIT](LICENSE)
