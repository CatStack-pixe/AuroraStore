<p align="center">
  <img src="./app/src/main/res/mipmap-xxxhdpi/ic_launcher.png" alt="Aurora Store" width="160">
</p>

<h1 align="center">Aurora Store</h1>

<p align="center">
  <a href="https://github.com/CatStack-pixe/AuroraStore/releases"><img src="https://img.shields.io/github/downloads/CatStack-pixe/AuroraStore/total?style=flat-square&label=downloads" alt="Downloads"></a>
  <a href="https://github.com/CatStack-pixe/AuroraStore/releases/latest"><img src="https://img.shields.io/github/v/release/CatStack-pixe/AuroraStore?display_name=tag&style=flat-square&label=latest%20release" alt="Latest release"></a>
  <a href="https://github.com/CatStack-pixe/AuroraStore/actions/workflows/release.yml"><img src="https://img.shields.io/github/actions/workflow/status/CatStack-pixe/AuroraStore/release.yml?branch=main&style=flat-square&label=build" alt="Release build"></a>
  <a href="https://github.com/CatStack-pixe/AuroraStore/blob/main/LICENSE"><img src="https://img.shields.io/badge/license-GPL--3.0--or--later-blue?style=flat-square" alt="License"></a>
</p>


Aurora Store is an independent Android client for searching Google Play, downloading apps and managing updates. This distribution uses the application ID `com.infinity.store`.

**[Download the signed APK](https://github.com/CatStack-pixe/AuroraStore/releases/latest)** · [Privacy](POLICY.md) · [Project origin](NOTICE.md) · [License](LICENSE)

## Installation

Download the APK from Releases and verify its SHA-256 against the checksum file. Android 6.0 or later is required. The unsigned Actions artifact is an intermediate build for the maintainer.

The SHA-256 fingerprint of the **signing certificate** for this distribution is
`212847d613730b14049123c6f2f7fff432c13a7d4c4dc8791d8ec0ef039892bb`.
Check it with `apksigner verify --print-certs`. The APK file checksum changes with each release.

## Build

Use JDK 21 and Android SDK 37 with the included Gradle wrapper.

Builds append the first seven characters of the Git commit to the version name, for example `1.0.1-abcdef0`. Update the base version and increment `versionCode` in `app/build.gradle.kts` for each release.

```sh
./gradlew :app:testVanillaDebugUnitTest :app:assembleVanillaRelease
```

Without a local signing configuration Gradle produces an unsigned APK in `app/build/outputs/apk/vanilla/release/`. Sign your own builds with your own key. The project signing key is never committed or passed to GitHub Actions.

## FAQ

**Can I keep upstream Aurora Store installed?** Yes. The apps have separate data directories and signing identities. Accounts and preferences do not migrate.

**How do I update this build?** Download the latest signed build from this repository. Use the same signing identity for every update. Upstream self-update feeds are disabled.

**Is anonymous login private?** It avoids using your own Google credentials. Network services can still see your IP address and receive request data. See the privacy notice for details.

## Credits

Aurora Store includes work by Aurora OSS, The Calyx Institute and other contributors. See [NOTICE.md](NOTICE.md), the source headers, [REUSE.toml](REUSE.toml) and [LICENSES](LICENSES) for attribution. Google Play is operated by Google. This project has no official affiliation with Google or Aurora OSS.
