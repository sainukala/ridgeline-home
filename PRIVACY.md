# Privacy

Ridgeline Home collects nothing and sends nothing.

- It has no internet permission, so Android does not let it open network connections.
- Its only permission is "view network connections" (`ACCESS_NETWORK_STATE`). It uses it to show whether Wi-Fi is connected and how strong it is. It does not read your network's name, and nothing is stored.
- It asks Android which apps can be opened from a home screen, so that it can show them. That list stays on the TV.
- It stores your app order, hidden apps, scenery and sound choice on the TV. Backups to the cloud are turned off.
- It has no analytics, crash reporting, ads, accounts or third-party libraries.

This covers Ridgeline Home only. The apps you open from it, and the TV's own system, have their own privacy policies.

To check for yourself: `aapt2 dump permissions build/ridgeline-home.apk`
