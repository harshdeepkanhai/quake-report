# Security Policy

## Reporting a vulnerability

Please report vulnerabilities privately. Don't open a public issue.

On this repository's GitHub page, go to **Security** > **Report a vulnerability**. Include the
affected version or commit, the steps to reproduce, and the impact you expect.

## Supported versions

Only the latest commit on the default branch receives fixes.

## Security design

- The app requests only the `INTERNET` permission and stores no personal data.
- Earthquake data is loaded from `earthquake.usgs.gov` over HTTPS only.
- Responses are treated as untrusted. They are limited to 1 MiB, and links open only if they
  point to `https://earthquake.usgs.gov`.
