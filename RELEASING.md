# Release and Signing Guide

PiggyBite release binaries are built and published by
[`.github/workflows/android-release.yml`](.github/workflows/android-release.yml).
No keystore, password, or signed binary is stored in this repository.

## Security model

- The release keystore lives outside Git at `android/keystore/piggybite-release.jks`
  (git-ignored) or only inside GitHub Actions secrets.
- `android/keystore.properties` is git-ignored and is only for local builds.
- CI reads `PIGGYBITE_STORE_FILE`, `PIGGYBITE_STORE_PASSWORD`,
  `PIGGYBITE_KEY_ALIAS`, and `PIGGYBITE_KEY_PASSWORD` from environment variables.
- `APK/` is git-ignored. Release binaries are attached to GitHub Releases with a
  `SHA256SUMS.txt` file.

## One-time setup

### 1. Create the release keystore

On Windows:

```powershell
powershell -ExecutionPolicy Bypass -File scripts/generate-release-keystore.ps1
```

The script creates:

- `android/keystore/piggybite-release.jks`
- `android/keystore.properties` (contains the generated password)

Back up both files in a password manager. Losing the upload key can prevent you
from publishing updates to an app that is already distributed outside Google
Play.

### 2. Add GitHub Actions secrets

In **Settings → Secrets and variables → Actions**, add:

| Secret | Value |
| --- | --- |
| `ANDROID_KEYSTORE_BASE64` | Base64 of the `.jks` file, one line |
| `ANDROID_KEYSTORE_PASSWORD` | Keystore password |
| `ANDROID_KEY_ALIAS` | `piggybite` |
| `ANDROID_KEY_PASSWORD` | Key password |

PowerShell command to produce the Base64 value without line breaks:

```powershell
[Convert]::ToBase64String([IO.File]::ReadAllBytes("android/keystore/piggybite-release.jks"))
```

Do not paste the Base64 value into an issue, chat, commit, or build log.

### 3. Google Play

If PiggyBite is already published on Google Play:

1. Enroll in **Play App Signing** if the app is not already enrolled. Google
   then holds the app signing key; the local keystore becomes the upload key.
2. If the old key was uploaded to Play or used for a published build, reset the
   upload key in **Play Console → Setup → App signing** and upload a certificate
   generated from the new keystore.
3. If the compromised key was the app signing key (the app is not enrolled in
   Play App Signing), contact Google Play support. A new package name may be
   required because Android will not accept an update signed with a different
   app signing key.

Direct APK users must uninstall the old build before installing a build signed
with the new key. Android rejects an in-place update when the signing
certificate changes.

## Publishing a release

1. Bump `versionCode` and `versionName` in `android/app/build.gradle`.
2. Commit the change.
3. Create and push a tag:

   ```bash
   git tag v1.0.1
   git push origin v1.0.1
   ```

   The workflow can also be started manually with **Run workflow** and a tag
   such as `v1.0.1`.

4. The workflow builds a signed APK and AAB, verifies the APK signature,
   generates `SHA256SUMS.txt`, and creates the GitHub Release.

## Verifying a release

Linux/macOS:

```bash
sha256sum -c SHA256SUMS.txt
```

Windows PowerShell:

```powershell
Get-FileHash .\PiggyBite-v1.0.1.apk -Algorithm SHA256
```

Compare the output with the corresponding line in `SHA256SUMS.txt`.

The official APK signing certificate SHA-256 fingerprint is:

```text
2E:E0:21:0B:9B:D2:22:1F:92:C7:8B:A4:3C:C1:3A:47:6B:42:AE:89:8D:D1:12:5F:A8:E0:8E:77:2B:52:31:04
```

To inspect an APK directly:

```bash
apksigner verify --print-certs PiggyBite-v1.0.1.apk
```

## Key compromise response

If a keystore or password is ever exposed:

1. Treat the key as permanently compromised. Removing the file from Git does not
   remove it from clones, forks, caches, or logs.
2. Generate a new keystore and reset the Play upload key as described above.
3. Remove the secret from every branch and tag in Git history:

   ```bash
   git filter-repo --invert-paths \
     --path android/app/piggybite-release.jks \
     --path APK/
   git remote add origin https://github.com/vinh0407/PiggyBite.git
   git push --force-with-lease origin main --tags
   ```

4. Ask collaborators to re-clone. Force-pushing does not invalidate existing
   clones, forks, or cached commit URLs.
5. Remove affected GitHub Releases and tell users to uninstall old APKs signed
   with the compromised key.

### Compromised key fingerprint

The following certificate was committed to this repository before the incident
and must no longer be trusted:

```text
SHA-256: 5B:DC:AD:DA:47:0B:26:3B:5C:F5:3C:F7:43:55:01:BE:2E:0C:BD:5C:3C:FD:70:55:C5:E2:7B:6B:01:BB:B1:32
SHA-1:   03:29:DB:C6:AA:23:DC:D3:F1:52:16:7B:A5:97:B0:7A:49:56:D8:AF
```
