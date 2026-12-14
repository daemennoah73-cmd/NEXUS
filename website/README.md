# NEXUS website

This folder contains the standalone NEXUS landing page.

## Preview locally

Open `index.html` in a browser. There is no build step, package manager or external JavaScript dependency.

## Deployment target

Approved target: `https://nexus.toolora.eu` (the NEXUS subdomain only; do not change the root `toolora.eu` website).

The site is prepared for GitHub Pages using the workflow in `.github/workflows/deploy-website.yml`. Once GitHub Pages is enabled for this repository and the domain's DNS is pointed to GitHub Pages, pushes to `website/` on `main` will deploy the page automatically.

### GitHub repository owner setup

1. Open this repository's **Settings → Pages**.
2. Under **Build and deployment**, set **Source** to **GitHub Actions**.
3. Under **Custom domain**, enter `nexus.toolora.eu` and save it.
4. Enable **Enforce HTTPS** once GitHub has issued the certificate.

GitHub's custom-domain setting is required for an Actions-based Pages deployment; a `CNAME` file by itself does not configure the domain.

### Toolora DNS setup

Ask the Toolora owner or DNS administrator to add this record for the NEXUS subdomain only:

| Type | Name / Host | Target |
| --- | --- | --- |
| CNAME | `nexus` | `daemennoah73-cmd.github.io` |

Do not replace or edit the existing apex/root records for `toolora.eu`. DNS should be changed only by the domain administrator after confirming the record with the GitHub Pages configuration. GitHub recommends verifying a custom domain to protect it from takeover.

## Page notes

- Responsive layout, mobile navigation, accessible labels and reduced-motion support.
- No external fonts, analytics, tracking scripts or third-party JavaScript.
- The module window is an illustrative website mockup, not an in-game screenshot.
- Version and compatibility information should be checked against `gradle.properties` and the repository README whenever the mod is updated.
- The page currently advertises development builds from GitHub Actions because the repository does not yet have a tagged public release.
