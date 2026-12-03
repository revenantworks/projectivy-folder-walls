# Security Policy

## Scope

Security fixes are best effort, with no guarantee. Only the latest release is considered.

Folder Walls asks for permission to read pictures and has no internet permission. It is meant to
serve only files directly inside `Pictures/Wallpapers`, read-only, and only to Projectivy Launcher.
Report problems such as:

- Another app getting a picture, or any other file, through the plugin.
- The plugin reading or serving a file outside `Pictures/Wallpapers`, or changing one.
- A release APK whose signing certificate does not match the SHA-256 in [`README.md`](README.md).
- Personal data (names, paths, emails, keys) in the repository or its history.

A problem in Projectivy Launcher itself goes to its developer:
<https://github.com/spocky/miproja1>.

## How to report

If the repository's **Security** tab shows **Report a vulnerability**, use that private form. If it
does not, open an issue that says only that you have a security report, with no details, and wait
for a private way to send them.

Include the plugin version, the device and its Android or Fire OS version, what you found, and
steps to reproduce it. Use placeholders instead of real secrets or other people's data.

## What to expect

Reports are read when time allows. No reply is guaranteed, and no fix or fix date is promised. The
plugin is free, unpaid and provided "AS IS" under the Apache License 2.0.
