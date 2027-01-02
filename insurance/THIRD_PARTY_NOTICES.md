This directory stores the retained APK backups and their SHA-256 checksum files. This document records third-party components currently declared by the Android runtime and external tools reviewed for optional interoperability. It is not a substitute for the complete upstream license texts. When redistributing binaries, retain the applicable license and notice files.

# Third-Party Notices and License Review

This file records the third-party components currently declared by the Android runtime and the external tools reviewed for optional interoperability. It is not a substitute for the complete upstream license texts. When redistributing binaries, retain the applicable license and notice files.

## Components included by the Android runtime

| Component | Version / scope | License or terms | Use |
|---|---|---|---|
| Nordic Semiconductor Android BLE Library | `no.nordicsemi.android:ble:2.11.0` | BSD 3-Clause | Declared dependency; the current active GATT session owner is Android's native BluetoothGatt API and no direct Nordic API imports were found in the current source audit. Do not count Nordic as an active runtime adapter until it is wired and tested. Retain the upstream copyright, conditions and disclaimer if the dependency is redistributed. |
| Apache PDFBox Android | `com.tom-roush:pdfbox-android:2.0.27.0` | Apache-2.0; see upstream LICENSE and NOTICE, including notices for bundled subcomponents | Local PDF text extraction. |
| Google ML Kit Chinese Text Recognition | `com.google.mlkit:text-recognition-chinese:16.0.1` | Google ML Kit Terms of Service and Google APIs Terms; not an OSI open-source license | Bundled on-device OCR model. Google describes ML Kit as a no-cost SDK and states image/text processing occurs on-device; SDK may contact Google for updates/compatibility and sends usage/performance metrics. Include appropriate privacy disclosures and comply with the current terms. |
| JSON-java | `org.json:json:20240303` (test scope) | Public domain | JVM test support only; not a production APK dependency. |
| JUnit | `junit:junit:4.13.2` (test scope) | EPL-1.0 | JVM test runner only. |
| Robolectric | `org.robolectric:robolectric:4.14.1` (test scope) | MIT | Android unit-test runtime only. |

AndroidX, Kotlin and Android Gradle Plugin transitive components retain their own upstream licenses and are not modified here. The generated APK should be checked with a dependency/license report before each release so transitive changes are not silently missed.

## Reviewed external tools (not bundled into FAAR)

| Project | License | Decision |
|---|---|---|
| [BlueShark](https://github.com/nphil/BlueShark) | MIT | Optional separate Android companion. FAAR does not copy its source or redistribute its APK; FAAR independently reads the documented Evidence Bundle JSON format. If the BlueShark app itself is redistributed, preserve its MIT copyright and license. |
| [Androguard](https://github.com/androguard/androguard) 4.1.4 | Apache-2.0 | Optional Python library for local APK/DEX static metadata parsing. It is used by the companion bridge and is not embedded in the FAAR APK; review its transitive dependency licenses before redistribution. |
| `tools/androguard-mcp-bridge/server.py` | MIT (local helper license in its folder) | First-party bridge code authored for FAAR. It calls the external Androguard/JADX programs without copying their implementation. |
| [JADX](https://github.com/skylot/jadx) | Apache-2.0 | Optional external DEX-to-Java/resource decompiler. Not embedded in FAAR. |
| [Android-BLE-Monitor](https://github.com/mx0c/Android-BLE-Monitor) | MIT | Reviewed as a separate BLE workbench; not bundled because it duplicates Android BLE radio/session ownership. |
| [BTLeTool](https://github.com/NullString1/BTLeTool) | MIT | Reviewed as a BTSnoop/HCI/L2CAP/ATT parser; not bundled because the supported packet coverage is narrower than BlueShark's evidence workflow. |
| [ChimeraBLE](https://github.com/MatthewKuKanich/ChimeraBLE) | GPL-3.0-or-later | Not bundled and no source code copied. FAAR's JSON-lines reader is an independent parser for the published event format only. A derivative firmware/app incorporating ChimeraBLE code would carry GPL obligations, so it is intentionally excluded from the FAAR APK. |
| [rardex](https://github.com/orbitratechnology/rardex) at `e976664755c7c85c6382b2ed0388d74c427f2a54` | MIT | Installed only in the optional local Python companion via a pinned Git dependency. FAAR uses its offline btsnoop/HCI/GATT/RFCOMM/HFP/AVRCP/A2DP parsers and protocol inference. The optional `bleak` extra and live `scan`/`gatt`/`ctl` commands are not installed or exposed; no radio/session ownership or device writes are delegated to rardex. Preserve upstream MIT notices if redistributing the package. |
| [sputnikdev bluetooth-gatt-parser](https://github.com/sputnikdev/bluetooth-gatt-parser) | Apache-2.0 (declared in upstream POM) | Reviewed but not included: its legacy dependency graph contains older XStream/Gson/BeanUtils/Guava components that need a separate security and compatibility audit. |
| [Ollama](https://github.com/ollama/ollama) | MIT | Optional external local inference server. Not bundled; each downloaded model has its own license and commercial-use conditions. |

## Commercial-use boundary

- MIT, BSD-3-Clause and Apache-2.0 permit commercial use subject to their notice, attribution, patent and redistribution conditions.
- GPL-3.0-or-later permits commercial use, but distributing a derivative that incorporates GPL code creates corresponding source-disclosure and license obligations. FAAR does not bundle ChimeraBLE.
- Google ML Kit is a no-cost SDK under Google's terms, not a blanket open-source grant. Its use is subject to those terms and applicable privacy-disclosure obligations.
- Hosted model APIs are separate services and may charge for inference. Open-source server software does not make every model weight free for commercial use.
- No third-party tool can guarantee that a reverse-engineered device protocol, firmware, app, logo, trademark or captured data is free of third-party rights. Only analyze devices and applications that the operator owns or is authorized to inspect; obtain permission before redistributing device-specific protocol definitions or vendor materials.

## Visual asset sources approved for FAAR UI

The following libraries are approved sources for future packaged visual materials. Their assets are not yet bundled in the Android APK; each selected file must be recorded with its exact source page, asset identifier, license, and checksum before inclusion.

| Source | Asset scope | License | Commercial use / attribution |
|---|---|---|---|
| [Poly Haven](https://polyhaven.com/) | PBR surface textures and material maps | CC0 | Commercial use and redistribution permitted; attribution not required. |
| [ambientCG](https://ambientcg.com/) | Seamless surface textures, PBR maps and material previews | CC0 1.0 Universal | Commercial use and redistribution permitted; attribution not required. |

Official license references:
- Poly Haven: https://polyhaven.com/license
- ambientCG: https://docs.ambientcg.com/license/

Do not treat website logos, site branding, creator profile images, or unrelated preview artwork as covered by the asset license. Only the specific downloadable asset files are eligible. Prefer locally packaged, optimized assets over runtime downloads so the UI remains available offline and builds remain reproducible.
