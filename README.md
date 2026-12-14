# Tailscale Light

> **Beta.** Tailscale Light is an unofficial, community build that is still being tested. Expect rough edges, and keep another way into your network until you trust it.

Tailscale's open-source Android client, restyled for the Light Phone III and meant for sideloading.

- **What changed:** a black-and-white theme, larger text, the name "Tailscale Light", and its own app ID (`com.tailscalelight.android`) so it can sit beside the stock Tailscale app. Everything else, including the Go networking core and the VPN service, is Tailscale's own code.
- **Made for the phone:** the main screen shows only the on/off switch, the exit node and settings, without the list of other devices, and the scroll wheel changes brightness inside the app.
- **Not affiliated with Tailscale Inc. or The Light Phone, Inc.** Tailscale's code is under the BSD-3-Clause license in [LICENSE](LICENSE).

## Disclaimer

This software is provided "as is", without warranty of any kind, as the BSD-3-Clause license in [LICENSE](LICENSE) also states. You use it at your own risk. The maintainers of this repository are not responsible for any loss of connectivity, network outage, security issue, data loss or other problem that comes from using it, including problems caused by a build that lags behind or differs from Tailscale's official releases. Builds are made automatically and are not reviewed or supported by Tailscale. For anything critical, use Tailscale's official app.

## Screenshots

<p>
<img src="docs/screenshots/1-main.png" width="180" alt="Main screen with the on/off switch and exit node">
<img src="docs/screenshots/2-settings.png" width="180" alt="Settings">
<img src="docs/screenshots/3-accounts.png" width="180" alt="Accounts">
<img src="docs/screenshots/4-login.png" width="180" alt="Log in screen">
<img src="docs/screenshots/5-login-code.png" width="180" alt="Sign in with a QR code from another device">
</p>

## Install on a Light Phone III

1. Get `tailscale-light.apk` from this repo's [Releases](../../releases).
2. On the phone, set Developer options → External tools → **All tools**.
3. Install the APK with the Light Phone manager app (drag and drop) or `adb install -r tailscale-light.apk`.
4. Open Tailscale Light and sign in. If the usual sign-in page won't open on the phone, use **Use an auth key** from the menu (make a key in the Tailscale admin console under Settings → Keys) or the QR code option and scan it from another device.
5. The first connect asks for Android's VPN permission. If no prompt appears, run `adb shell appops set com.tailscalelight.android ACTIVATE_VPN allow` and try again.
6. Optional: by default the scroll wheel changes brightness only while Tailscale Light is open. To let it change the phone's brightness setting, run `adb shell appops set com.tailscalelight.android WRITE_SETTINGS allow`.

Once the repository's signing key is set up (a `LIGHT_SIGNING_KEYSTORE` Actions secret holding a base64-encoded keystore with the `androiddebugkey` alias and the password `android`), every release shares that key, so a newer release installs over an older one. Without it, each build gets a throwaway key: uninstall the old app before installing a newer release. The first build, v0.1.0, used a throwaway key.

## Releases

A nightly workflow checks Tailscale's Android repository for a new stable release (an even minor version, such as 1.106.x). When it finds one without a matching release here, it applies the Light changes from `main` on top of Tailscale's release tag, builds an arm64 APK and publishes it as `v<version>`, so the version number matches Tailscale's. If the Light changes no longer apply cleanly, the workflow opens an issue instead of releasing.

You can also run the **Build and release Tailscale Light** workflow by hand from the Actions tab, for a specific Tailscale tag or for the current `main`.

## Build locally

```
make tailscale-debug.apk GOMOBILE_TARGET=android/arm64
```

## Staying current with Tailscale

Releases follow Tailscale's stable tags automatically. To bring Tailscale's latest development code into `main` as well:

```
git remote add upstream https://github.com/tailscale/tailscale-android.git
git fetch upstream
git merge upstream/main
```

The Light changes live mostly in `android/src/main/java/com/tailscale/ipn/ui/theme/Theme.kt`, so merges should rarely conflict.

## Bugs and contributions

Report problems with Tailscale Light in this repository's [Issues](../../issues), not to Tailscale, since this build isn't theirs. Pull requests are welcome.

## Credits

Tailscale Light is built from [tailscale/tailscale-android](https://github.com/tailscale/tailscale-android). Its README covers setting up a full build environment (Go, the Android SDK and NDK, Android Studio, Docker or Nix). Tailscale is a trademark of Tailscale Inc. WireGuard is a registered trademark of Jason A. Donenfeld.
