# NEXUS website

This folder contains the standalone NEXUS landing page.

## Preview locally

Open `index.html` in a browser. There is no build step, package manager or external JavaScript dependency.

## Deploy to a host

Upload the contents of this folder to any static-site host that supports HTML files. The entry point is `index.html`.

Suggested destination: `nexus.toolora.eu` (subject to the Toolora owner's approval).

The host owner should:
1. Create the subdomain in the hosting control panel.
2. Provide the DNS record(s) required by that specific host.
3. Attach the domain to the static site and enable HTTPS.
4. Confirm the final canonical URL so the Open Graph metadata can be adjusted if needed.

Do not change the root `toolora.eu` domain for this project. The page currently advertises development builds from GitHub Actions because the repository does not yet have a tagged public release.

## Page notes

- Responsive layout, mobile navigation, accessible labels and reduced-motion support.
- No external fonts, analytics, tracking scripts or third-party JavaScript.
- The module window is an illustrative website mockup, not an in-game screenshot.
- Version and compatibility information should be checked against `gradle.properties` and the repository README whenever the mod is updated.
