# Petal 2.4 preview launch review

14 December 2026 · Android 9 and later · app.petal.wall

This checklist covers the offline Android preview and its public distribution. It records completed checks and the remaining steps for a possible store submission.

## Android and distribution

| Topic | Decision or evidence |
|---|---|
| Onboarding | A skippable first-run guide explains private previews, import and wallpaper destinations. It can be reopened in Help & privacy. |
| Distribution | Signed preview APK and source available on GitHub. Petal 2.2 remains the stable release. No app store submission. |
| Privacy | An offline privacy policy is reachable from setup and Help & privacy. An HTML reading copy is included. A published, stable, publicly accessible policy URL is still needed for a store listing. |
| Terms | Offline terms explain usage, limits, security, private content and permissions. |
| IP and licence | The original Petal licence allows free use and unchanged sharing with notices. Changes to Petal itself require written permission. The Shizuku MIT and both font licences remain independent. |
| Data safety | DATA_SAFETY.md records local-only processing, consent, disclosure and deletion. It is a draft for store review. Recheck SDK behavior, audience, third-party sharing and store questionnaires against the exact binary before submission. |
| Analytics | Optional, local aggregate counters only. Disabled initially. No advertising, persistent tracking ID, or third-party analytics SDK. The developer receives no retention data. |
| Error tracking | First-party counts for handled import, picker and wallpaper failures, when enabled. No remote reporting or automatic crash upload. |
| Support | The maintainer chose GitHub Issues for general support. Confirmation comes before opening the external page. The link includes no report or user data. No support email has been invented. |
| Mobile check | Simulated Android 16 UI and native graphics tests. A real phone, lock-screen checks, accessibility checks and a real Shizuku connection remain on the device checklist. |
| Images and app icon | The launcher icon stays bundled. Preset imports use bounded extraction and downsampling. The original file is never recompressed. No external image service is contacted. |
| Secrets and API spend | No paid API client or backend secret is needed. Signing material is held outside the project. |
| Storage and backups | Private imports, settings and local diagnostic counts. App backup is disabled. Android 12+ exclusion rules cover personal app files and settings. Original exports remain under user control. |
| Abuse limits | Local archive, image, formula and layer limits apply. No public web API accepts traffic. |
| Accounts and payments | No sign-in, password reset, transactional email, subscription or checkout flow. These controls have no role in this build. |
| Website | A self-contained legal page includes a favicon, mobile layout and link metadata. Custom domain, a site-level 404 page, indexing, Search Console and domain email require a separate site deployment. No domain or server has been provisioned. |

## Name and creative rights

The package name is app.petal.wall. The product name is Petal. The public repository and the app use a flower icon. Kustom, KLCK, KLWP, KWGT, KOMP, KWCH, Nothing and Shizuku are used for compatibility identification. No Kustom application packages are distributed with Petal.

**Trademark clearance remains open.** Petal is a common word with existing software uses, including the name Petal Maps. Treat it as a potential conflict requiring review. The registry sites were unavailable during this check. No conclusion about registrability or infringement can be drawn. Before a wider release, search the intended countries, similar spellings, sound-alikes and flower marks, including downloadable software in Class 9. Check the [Indian Trade Marks Registry](https://tmrsearch.ipindia.gov.in/tmrpublicsearch/) and [WIPO Global Brand Database](https://branddb.wipo.int/), and review earlier rights and logos with a qualified professional if needed. No application was filed.

## Before a store submission

Confirm a working public policy URL and the store’s required developer contact information. GitHub Issues is the chosen in-app contact. It may not meet every store’s separate contact requirements. Confirm the actual developer identity, target audience, regional disclosures, store rules for privileged integrations, and applicable licence rights. Review privacy and terms with a qualified professional. Test setup, camera denial, hardware wake, offline behavior, optional controls and restore on a physical device. See [device checklist](build.md).
