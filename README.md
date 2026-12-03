# Saha Asistanı — Field Assistant for Geotechnical Site Investigation

**Saha Asistanı** ("Field Assistant") is a mobile app for geotechnical site investigations: soil borings, SPT testing and foundation reports. It runs on phones in the field and gives the office engineer report-ready data.

> *Simple interface for the crew in the field, fully processed data for the engineer in the office.*

<p align="center"><img src="docs/splash.png" width="240" alt="Saha Asistanı start screen"></p>

## What it does

### In the field
- **Project → borehole → sample** structure. Parcel information is entered once per project, and each borehole (SK-1, SK-2 …) is added under it.
- **SPT logging** with blow counts for each 15 cm interval, refusal ("refü") entry, and automatic next-depth suggestion every 1.5 m.
- **Undisturbed (UD) samples and rock core runs** (TCR / SCR / RQD, fracture count, weathering, strength).
- **Lithology and groundwater** entries: first and final groundwater level, plus the reading after 24 hours.
- **GPS coordinates**, converted to Turkish national grid (ITRF96 / TM3) and UTM. The app waits for ±2 m accuracy.
- **Automatic video naming**: each SPT video is named by project, borehole and depth, so nobody has to rename hundreds of files later.
- **Quality checks** while drilling: a sample in every 1.5 m run, duplicate depths, required drilling depth, and missing records.
- **Works offline.** Data stays on the device, with backup / restore to a single file.

### In the office
- **SPT corrections** according to the Turkish Building Earthquake Code (TBDY 2018, Annex 16B): N60 and N1,60.
- **Bearing capacity** with Meyerhof (SPT based) and TBDY Eq. 16.8. Laboratory results are used when available. When they are missing, values are estimated from SPT and clearly flagged.
- **Site class** (ZA–ZF) from (N1)60 / Vs30 and **liquefaction screening** (TBDY Annex 16B).
- **Boring logs** in the standard format of the Chamber of Geological Engineers of Turkey (JMO), with standard lithology symbols, ready to print.
- **Geological cross-sections between boreholes**, with SPT N-value colouring and adjustable vertical exaggeration. Layer boundaries can be drawn as **linear** or **smooth** interpolation. Layer correlations can be corrected by hand.
- **3D block view**: with three or more boreholes, a rotatable 3D soil block is built from the real borehole positions and can be saved as a high-resolution image for the report.
- **Site plan**, laboratory results entry and project status tracking.

<p align="center"><img src="docs/2d-section.png" width="640" alt="2D cross-section: linear vs. smooth layer boundaries"></p>
<p align="center"><img src="docs/3d-section.png" width="640" alt="3D block view of six boreholes"></p>

*Screenshots use a demo project with made-up data.*

## Platforms

| | |
|---|---|
| **iPhone / any browser** | Install from https://harunnceylan.github.io/saha-asistani/ ("Add to Home Screen"); works offline. |
| **Android** | APK: https://harunnceylan.github.io/saha-asistani/SahaAsistani.apk. An Android phone is recommended for field use because of video handling and SD-card storage. |

The whole app is a single offline web page (`index.html`). The Android version wraps the same page in a WebView, so both platforms share one codebase. No external libraries or servers are used, and project data never leaves the device unless the user exports it.

## Repository layout

| Path | Contents |
|---|---|
| `index.html` | The complete application |
| `sw.js` | Offline cache (service worker) |
| `android/` | Android wrapper and build notes |
| `KARARLAR.md` | Design decision log with reasons (in Turkish) |
| `ornekler/` | Experiments and prototypes |

## Status

The app is in active development and has not been field-tested yet. Calculations follow TBDY 2018 and have been checked against real site investigation reports, but results must always be reviewed by a qualified engineer.

## Developer

**Bilge Zemin Teknolojileri** — Harun Ceylan, geological engineer.

© 2026 Bilge Zemin Teknolojileri. All rights reserved.
