# FAAR UI Material Sourcing

## Goal

Use real, permissively licensed material scans and visual assets to add restrained surface character to the existing eight art directions. Keep the component geometry, navigation, interaction model, and text contrast independent from the selected material.

## Approved sources

| UI direction | Candidate source | Intended treatment |
|---|---|---|
| Paper / editorial | ambientCG CC0 paper, plaster and fine-grain surface assets | Very low-opacity texture on large canvas or editorial cards |
| Nature / organic | Poly Haven CC0 stone, wood and fabric surface maps | Restrained local texture on selected cards, not a full-screen photographic background |
| Soft / clay | ambientCG CC0 plaster and ceramic surface assets | Soft surface grain with existing rounded geometry |
| Glass / future | Poly Haven CC0 brushed metal or subtle surface maps | Small highlight/detail overlays; do not simulate transparency with a busy texture |
| Swiss / minimal | No texture by default | Preserve whitespace and typographic hierarchy |
| Terminal / OLED | No photographic texture by default | Preserve deep blacks and crisp text |

## Licensing

- Poly Haven assets are CC0: https://polyhaven.com/license
- ambientCG assets are CC0 1.0 Universal: https://docs.ambientcg.com/license/

The individual asset page and downloaded file must be checked before packaging. Do not use a site's logo, user avatar, marketing render, or unrelated image as though it were covered by the asset license.

## Packaging and performance rules

1. Download only the actual material maps from the official asset page.
2. Prefer 1K source maps; resize UI overlays to the smallest useful resolution (normally 512–1024 px).
3. Keep only the color/albedo map needed by the UI; do not ship unused normal, roughness, displacement, or 8K maps.
4. Store assets locally in Android resources; do not fetch textures at runtime.
5. Record source URL, asset ID, license, retrieval date, and SHA-256 for every bundled file.
6. Test both light and dark appearance, large text, and low-end memory behavior with textures enabled.
7. If an asset is missing or fails to decode, fall back to the existing solid surface.

## Current status

The sources and selection rules are recorded, but no third-party texture image is claimed as bundled yet. The current build environment could not resolve the asset hosts, so adding unverified or fabricated binary assets is intentionally avoided. This document is the acquisition checklist for the next connected CI asset-import pass.
