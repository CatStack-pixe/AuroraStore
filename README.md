# Aurora Store

Aurora Store is an independent Android client for searching Google Play, downloading apps and managing updates. This distribution uses the application ID `com.infinity.store`.

**[Download the signed APK](https://github.com/CatStack-pixe/AuroraStore/releases/latest)** · [Privacy](POLICY.md) · [Project origin](NOTICE.md) · [License](LICENSE)

## Installation

Download the APK from Releases and verify its SHA-256 against the checksum file. Android 6.0 or later is required. The unsigned Actions artifact is an intermediate build for the maintainer.

The SHA-256 fingerprint of the **signing certificate** for this distribution is
`212847d613730b14049123c6f2f7fff432c13a7d4c4dc8791d8ec0ef039892bb`.
Check it with `apksigner verify --print-certs`. The APK file checksum changes with each release.

## Build

Use JDK 21 and Android SDK 37 with the included Gradle wrapper.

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
