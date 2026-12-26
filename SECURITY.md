# Official builds and safe reporting

[Project home](README.md) · [Releases](https://github.com/w-rakeeb/call-scheduler-android/releases) · [Privacy](PRIVACY.md)

## Verify the APK

Get **Call-Scheduler.apk** and **SHA256SUMS.txt** from the [same GitHub release](https://github.com/w-rakeeb/call-scheduler-android/releases/latest). Check the filename and compare the file digest with the checksum published for that release.

From the folder containing both downloads, run the following in PowerShell.

```powershell
$expected = ((Get-Content -LiteralPath .\SHA256SUMS.txt -First 1) -split '\s+')[0]
$actual = (Get-FileHash -LiteralPath .\Call-Scheduler.apk -Algorithm SHA256).Hash
if ($actual -ne $expected) { throw 'APK checksum mismatch' }
Write-Output 'APK checksum matches'
```

A checksum identifies the file for one release. To check the signing certificate with Android SDK Build Tools, run the following with `apksigner` on your path.

```powershell
apksigner verify --verbose --print-certs .\Call-Scheduler.apk
```

The **signing certificate SHA-256** for [v1.5.0](https://github.com/w-rakeeb/call-scheduler-android/releases/tag/v1.5.0) is

```text
38f6aee1e4a4a87a4f48fbe0810dd73c92248dc935622b720a92f0c2d47d4970
```

The official package name is `com.wrakeeb.callscheduler`. Source builds generate their own signing keys. If verification fails, keep the existing installation and check the release source before continuing.

## Report a security concern

GitHub issues are public. Keep sensitive details, private data and reproduction files out of public reports. If a private reporting channel is unavailable, [ask the maintainer for a private contact method](https://github.com/w-rakeeb/call-scheduler-android/issues/new?title=Private%20reporting%20contact&body=Please%20provide%20a%20private%20contact%20method.) without describing the issue. For ordinary scheduling problems, use [Support](SUPPORT.md).
