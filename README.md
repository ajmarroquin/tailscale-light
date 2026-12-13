# Tailscale Light

> **Beta.** Tailscale Light is an unofficial, community build that is still being tested. Expect rough edges, and keep another way into your network until you trust it.

Tailscale's open-source Android client, restyled for the Light Phone III and meant for sideloading.

- **What changed:** a black-and-white theme, larger text, the name "Tailscale Light", and its own app ID (`com.tailscalelight.android`) so it can sit beside the stock Tailscale app. Everything else, including the Go networking core and the VPN service, is Tailscale's own code.
- **Not affiliated with Tailscale Inc. or The Light Phone, Inc.** Tailscale's code is under the BSD-3-Clause license in [LICENSE](LICENSE).

## Disclaimer

This software is provided "as is", without warranty of any kind, as the BSD-3-Clause license in [LICENSE](LICENSE) also states. You use it at your own risk. The maintainers of this repository are not responsible for any loss of connectivity, network outage, security issue, data loss or other problem that comes from using it, including problems caused by a build that lags behind or differs from Tailscale's official releases. Builds are made automatically and are not reviewed or supported by Tailscale. For anything critical, use Tailscale's official app.

## Install on a Light Phone III

1. Get `tailscale-light.apk` from this repo's [Releases](../../releases).
2. On the phone, set Developer options → External tools → **All tools**.
3. Install the APK with the Light Phone manager app (drag and drop) or `adb install -r tailscale-light.apk`.
4. Open Tailscale Light and sign in. If the usual sign-in page won't open on the phone, use **Use an auth key** from the menu (make a key in the Tailscale admin console under Settings → Keys) or the QR code option and scan it from another device.
5. The first connect asks for Android's VPN permission. If no prompt appears, run `adb shell appops set com.tailscalelight.android ACTIVATE_VPN allow` and try again.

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

---

# Tailscale Android Client

https://tailscale.com

Private WireGuard® networks made easy

## Overview

This repository contains the open source Tailscale Android client.

## Using

#### Tailscale Packages

The latest stable release APK can be obtained from the [Tailscale Packages Stable Track](https://pkgs.tailscale.com/stable/#android).

Unstable releases can be obtained from the [Tailscale Packages Unstable Track](https://pkgs.tailscale.com/unstable/#android).

These APKs include all supported platforms and architectures.  For installing compact APKs, Android TV, or if you want automatic updates, visit the [Google Play Store](https://play.google.com/store/apps/details?id=com.tailscale.ipn).

#### Google Playstore

[<img src="https://play.google.com/intl/en_us/badges/images/generic/en-play-badge.png"
     alt="Get it on Google Play"
     height="80">](https://play.google.com/store/apps/details?id=com.tailscale.ipn)

Help us test new features and bug-fixes before they ship to all users! A [beta testing track](https://play.google.com/apps/testing/com.tailscale.ipn) is available on the Play Store. 

#### Amazon Appstore

The app can be downloaded from the [Amazon Appstore](https://www.amazon.com/dp/B0D38TRB3N) for Amazon Fire tablets and Fire TV devices.

#### F-Droid

The [F-Droid](https://f-droid.org/packages/com.tailscale.ipn/) project builds the source code in this repository and maintains independently-built APKs. Note that F-Droid builds are not released, updated, or verified by the Tailscale team.

## Preparing a build environment

There are several options for setting up a build environment. The Android Studio
path is the most useful path for longer term development.

In all cases you will need:

- Go runtime
- Android SDK
- Android SDK components (`make androidsdk` will install them)

### Android Studio

1. Install a Go runtime (https://go.dev/dl/).
2. Install Android Studio (https://developer.android.com/studio).
3. Start Android Studio, from the Welcome screen select "More Actions" and "SDK Manager".
4. In the SDK manager, select the "SDK Tools" tab and install the "Android SDK Command-line Tools (latest)".
3. Run `make androidsdk` to install the necessary SDK components.

If you would prefer to avoid Android Studio, you can also install an Android
SDK. The makefile detects common paths, so `sudo apt install android-sdk` is
sufficient on Debian / Ubuntu systems. To use an Android SDK installed in a
non-standard location, set the `ANDROID_SDK_ROOT` environment variable to the
path to the SDK.

If you installed Android Studio the tools may not be in your path. To get the
correct tool path, run `make androidpath` and export the provided path in your
shell.

#### Code Formatting

The ktmft plugin on the default setting should be used to autoformat all Java, Kotlin
and XML files in Android Studio.  Enable "Format on Save".

### Docker

If you wish to avoid installing software on your host system, a Docker based development strategy is available, you can build and start a shell with:

```sh
make docker-shell
```

Several other makefile recipes are available for setting up the proper build environment and running builds.

Note that the docker makefile recipes s will preserve the image and remove container on completion.
If changes are made to the build environment or toolchain, cached docker images may need to be rebuilt.
The docker build image name is parameterized in the makefile and changing it provides a simple means to do this.

### Nix

If you have Nix 2.4 or later installed, a Nix development environment can
be set up with:

```sh
alias nix='nix --extra-experimental-features "nix-command flakes"'
nix develop
```

The flake provides host tools such as Java, `make`, `curl`, and `git`, and
points the build at a repo-local Android SDK in `./android-sdk`. The SDK
directory is ignored by Git and is reused across builds.

On first use, install the Android SDK components:

```sh
make androidsdk
```

Then build normally:

```sh
make tailscale-debug
```

The debug APK is written to `./tailscale-debug.apk`.

For one-shot commands without entering an interactive shell:

```sh
nix develop --command make androidsdk
nix develop --command make tailscale-debug
```

For faster Kotlin-only iteration while avoiding the `gomobile bind` step:

```sh
nix develop --command bash -lc 'cd android && ./gradlew ktfmtCheck compileDebugKotlin'
```

  ## Integration tests
    
  In GitHub Actions, integration tests run automatically for pull requests that change relevant Android, Go, or build/test infrastructure code. They can also be triggered by adding the run-integration-test label to a pull request or manually through the Integration Test workflow. The UI smoke test runs as its own Smoke Test check on every pull request, and both checks also run three times a night on main.

## Building

```sh
make apk
make install
```

## Building a release

Use `make tag_release` to stamp the Play Store version code, update the version
name, and tag the current commit. The version code is derived from wall-clock
time (minutes since the Unix epoch) at release time and committed into
`android/build.gradle`, so it increases monotonically across all builds and
branches while staying fixed for any given commit.

We only guarantee to support the latest Go release and any Go beta or
release candidate builds (currently Go 1.14) in module mode. It might
work in earlier Go versions or in GOPATH mode, but we're making no
effort to keep those working.

## Developing on a Fire Stick TV

On the Fire Stick:

* Settings > My Fire TV > Developer Options > ADB Debugging > ON

Then some useful commands:
```
adb connect 10.2.200.213:5555
adb install -r tailscale-fdroid.apk
adb shell am start -n com.tailscale.ipn/com.tailscale.ipn.MainActivity
adb shell pm uninstall com.tailscale.ipn
```

## Bugs

Please file any issues about this code or the hosted service on
[the tailscale issue tracker](https://github.com/tailscale/tailscale/issues).

## Contributing

`under_construction.gif`

PRs welcome, but we are still working out our contribution process and
tooling.

We require [Developer Certificate of
Origin](https://en.wikipedia.org/wiki/Developer_Certificate_of_Origin)
`Signed-off-by` lines in commits.

## About Us

We are [Tailscale](https://tailscale.com). See
https://tailscale.com/company for more about us and what we're
building.

WireGuard is a registered trademark of Jason A. Donenfeld.
