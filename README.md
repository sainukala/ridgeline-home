# Ridgeline Home

A calm home screen for Android TV and Google TV. Scenery, your apps, and nothing else.

![Resting view: scenery with five large app tiles](docs/home.png)
![All apps view](docs/all-apps.png)
![The control panel, with a special day greeting](docs/control-panel.png)

- **No ads, shows or recommendations.** There is no code that could show them.
- **No data collection.** No accounts, analytics or ads. Once a day the app asks GitHub whether there is a newer version; that is all it uses the internet for, it sends nothing about you or your TV, and you can turn it off. See [PRIVACY.md](PRIVACY.md).
- **Two permissions.** One shows whether Wi-Fi or Ethernet is connected, the other is for the update check. The build fails if any other is ever added.
- **Smooth.** Shadows and rounded corners are drawn once and reused, not worked out for every frame.
- **Small.** Under 100 KB, plain Java, no third-party libraries.

## Install, without a computer

1. On the TV, install the free **Downloader by AFTVnews** app from the Play Store.
2. Open Downloader and enter this address:

       github.com/sainukala/ridgeline-home/releases/latest/download/ridgeline-home.apk

3. Android asks whether Downloader may install apps. Allow it, then choose Install.
4. Open Ridgeline Home from your apps. Press the Menu button, or hold OK on an app and choose Control panel, then choose **Use as my home screen**.

To update, do steps 2 and 3 again. Your settings are kept.

**If the Home button still opens Google's home screen:** many Google TV models keep that button for themselves, and an app can't change it. You can still open Ridgeline Home like any other app, or switch Google's home off from a computer (see below).

## Using it

| Press | What happens |
|---|---|
| Left, Right, OK | Choose and open an app |
| Down | Show all apps |
| Up | The connection icon beside the clock (Wi-Fi strength, or Ethernet); OK opens the TV's network settings |
| Up, then Right | The date and time; OK drops down the control panel |
| Back or Home | Return to the resting view |
| Hold OK on an app | Move it, hide it, see its app info, or open the control panel |
| Menu, if your remote has it | The control panel |

The control panel has the connection, Bluetooth, scenery, click sounds, TV settings, special days, updates and any hidden apps. Android doesn't let a home screen switch Wi-Fi or Bluetooth itself, so those open the TV's own pages. Auto scenery shows dawn from 5 AM, dusk from 4 PM and night from 7 PM.

## Special days

On India's main holidays a greeting with its own artwork floats at the top left: Santa and snow at Christmas, fireworks at New Year, a lamp at Diwali. On other days nothing is shown. You can switch them off in the control panel, or keep pressing OK on Preview to see them all.

The dates are in `Days.java`. Those that move from year to year follow the central government's 2027 holiday list and need adding for later years. Eid, Bakrid, Muharram and Milad can shift by a day with the moon.

## Build

You need a JDK (17 or newer) and the Android SDK with a platform and build tools. Nothing else is downloaded.

    ./build.sh

This runs the tests and writes `build/ridgeline-home.apk`, signed with a throwaway key. To sign with your own key, set `RH_KEYSTORE` (alias `ridgelinehome`) and `RH_PASS_FILE`. Android only installs an update signed with the same key as the installed version.

The click sounds are made by `tools/make_sounds.py`. To build with your own, set `RH_SOUNDS` to a folder holding `click.wav` and `tick.wav`.

## Install from a computer

Turn on debugging in the TV's developer options, then:

    adb connect <tv-address>:5555
    adb install -r ridgeline-home.apk
    adb shell cmd role add-role-holder --user 0 android.app.role.HOME app.ridgelinehome.tv 0

If the Home button still opens Google's home, switch that off. Only do this once Ridgeline Home is installed and works:

    adb shell pm disable-user --user 0 com.google.android.apps.tv.launcherx

To undo it, run `adb shell pm enable com.google.android.apps.tv.launcherx`, then uninstall Ridgeline Home. The package name can differ between TVs.

Turn debugging off when you are done if you don't need it.

## What it stores

Your app order, hidden apps, scenery, switches and the latest version number it saw, in the app's private storage on the TV. Uninstalling removes them. See [PRIVACY.md](PRIVACY.md).

## Tested on

Lumio Vision 55" (Android 14). It should run on Android 8 or newer, but other TVs are untested.

App names and logos in the screenshots belong to their owners. Ridgeline Home does not include them; it shows the pictures supplied by the apps installed on your TV.

## Licence

[MIT](LICENSE)
