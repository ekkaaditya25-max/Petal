# Petal security

## Reporting a concern

Use **Security → Report a vulnerability** on this repository when the private reporting option is available. If you cannot see the option, open a public issue asking the maintainer for a private contact channel. Do not put private reports, original themes, device identifiers, recordings, credentials or reproduction files in a public issue.

For general bugs, list the Petal version, Android version, wallpaper mode and the steps that produced the issue. A minimal example with invented text and non-personal images is usually enough.

## Using Petal safely

- Use the [signed Petal 2.2 APK](downloads/Petal-2.2.apk) and compare the file hash and signing certificate with [the verification record](VERIFICATION.md).
- Import themes from sources you trust. Inspect the preview before you apply a wallpaper. The lock screen can reveal whatever the theme displays.
- Keep Android screen security enabled. Petal delegates unlock requests to Android. It does not collect passwords or biometric data.
- A release signed with a different key cannot update the original installation in place. Keep your own local signing material outside this repository.

## Verifying a download

Keep the [checksum file](downloads/Petal-2.2.apk.sha256) next to the APK. With Android SDK Build Tools on your path, run these commands in that directory. Compare the signer with a trusted previous copy when possible. A checksum verifies file integrity, while the signer establishes update continuity.

```sh
sha256sum -c Petal-2.2.apk.sha256
apksigner verify --verbose --print-certs Petal-2.2.apk
```

This release was tested with a simulated Android runtime. See [the test record](VERIFICATION.md) for coverage and limitations.
