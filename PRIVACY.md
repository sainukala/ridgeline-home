# Privacy

Ridgeline Home collects nothing about you.

- **Internet:** the app uses it for one thing. At most once a day, while the home screen is showing, it asks github.com which release is the latest. It sends no information about you, your TV or your apps. As with any website you visit, GitHub sees your internet address; see [GitHub's privacy statement](https://docs.github.com/site-policy/privacy-policies/github-general-privacy-statement). Nothing is downloaded or installed. To turn it off, open the control panel, then Updates, then Daily check. The code is in `Updates.java`, and the build fails if any other file uses the internet.
- **Permissions:** `INTERNET`, for that check, and `ACCESS_NETWORK_STATE`, to show whether Wi-Fi or Ethernet is connected, whether the cable gives internet, and how strong the Wi-Fi is. The app does not read your network's name.
- **Your apps:** it asks Android which apps can be opened from a home screen, so that it can show them. That list stays on the TV.
- **Stored on the TV only:** your app order, hidden apps, scenery, switches, and the latest version number it saw. Backups to the cloud are turned off.
- **Not in the app:** analytics, crash reporting, ads, accounts and third-party libraries.

This covers Ridgeline Home only. The apps you open from it, and the TV's own system, have their own privacy policies.

To check the permissions yourself: `aapt2 dump permissions ridgeline-home.apk`
