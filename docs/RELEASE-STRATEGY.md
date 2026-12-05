# Release Strategy and Multiple Versions (Dev)

> Written on 2026-12-05 from real CurseForge data and the cost of maintaining 3 branches.

## 1. General Rule: Trunk on `1.21.1`, Ports at Milestones

Do not release all 3 Minecraft versions for every patch (`X.Y.Z`):

- **Ongoing development and quick patches (`2.2.1`, `2.2.2`, …) → `main` only (`1.21.1` NeoForge):**
  - It is the **Bubie Pack** version (`1801989`), where everything is checked alongside 200+ mods (`runPackGameTest`).
  - Less rework, no drift between branches, fast iteration.
- **Port to `forge-1.20.1` and `mc-26.3` only at milestones (*minor/major*, e.g. `2.3.0`)**, or for a hotfix of a serious crash that affects those branches:
  - Collect the improvements and fixes that settled on `1.21.1` and do **a single round of port + GameTests**.
  - Saves ~60–70% of the repeated effort and ships much more polished releases on the other versions.

## 2. Priority per Mod

Baseline seen on CurseForge on 2026-12-05 (recent downloads per MC version):

| Mod | Project ID | Total | Recent `1.21.1` | Recent `1.20.1` | Recent `26.3` | Recommended cadence |
|---|---:|---:|---:|---:|---:|---|
| **Bubie** | `1818331` | 476 | 49 | 54 | 20 | 3 versions at `X.Y.0` milestones; patches on `1.21.1` only |
| **Just Reactors** | `1833932` | 210 | 22 | 20 | 6 | 3 versions at `X.Y.0` milestones; patches on `1.21.1` only |
| **Base Blueprint** | `1809447` | 299 | 49 | 7 | 8 | Focus on `1.21.1`; port only for a big feature or when Bubie needs it |
| **Voltaic Dynamics** | `1809423` | 299 | 44 | 6 | 12 | Focus on `1.21.1`; port only for big changes |

**Why keep `1.20.1` and `26.3` for Bubie (at milestones)?**
- **`1.20.1` (Forge):** matches or beats `1.21.1` in organic downloads, thanks to the large legacy base of Forge modpacks.
- **`26.3` (NeoForge):** smaller volume today, but almost no competition in CurseForge's filters (good organic discovery, and it readies the mod for the next migration).

## 3. Bubie Branches: Technical Reference

| Branch | Minecraft | Loader | JDK | CurseForge `gameVersions` |
|---|---|---|---|---|
| `main` | `1.21.1` | NeoForge | JDK 21 | `[11779, 10150, 9638, 9639]` |
| `mc-26.3` | `26.3` | NeoForge | JDK 25 | `[17045, 10150, 9638, 9639]` |
| `forge-1.20.1` | `1.20.1` | Forge | JDK 17 | `[9990, 7498, 9638, 9639]` |

> Environment IDs: `9638` = Client, `9639` = Server. Mod loaders: `10150` = NeoForge, `7498` = Forge.

### Fixed architecture rules
- **No required dependency on other mods:** Bubie must work fully in vanilla Minecraft (the Station takes redstone directly to fill its internal FE bar). Integrations (`Base Blueprint`, `Jade`, `FTB Teams`, FE cables) are always optional and **never** a `requiredDependency` on CurseForge.
- **Performance:** run `./gradlew build runGameTestServer` on every branch before publishing (keep `PerfGameTests` healthy).
- **Future architecture:** if keeping 3 branches gets heavy, consider **Stonecutter** to unify the source. For now, porting only at `X.Y.0` solves most of the friction.

## 4. Updating the Bubie Pack (`1801989`)

Repository: `/home/yay/minecraft-repos/bubie-pack`

1. Publish the `1.21.1` version of the mod on CurseForge first and wait for public approval (`tools/check_files.py` checks it through `api.cfwidget.com`).
2. Update `pack/manifest.json` (pack version + new `fileID`), `pack/mod-files.json`, `pack/overrides/config/bcc-common.toml`, `CHANGELOG.md` and `release-notes/<ver>.md`.
3. Commit + push to `origin/main`.
4. Run `tools/build.sh --server` and check with `tools/prepare-pack-test.sh` + `./gradlew runPackGameTest` in `bubie-mod` (`main`, JDK 21).
5. Publish the pack on CurseForge (`1801989`, `gameVersions: [11779, 10150]`), create the GitHub Release (`v<ver>`) and attach the server pack (`parentFileID`).
   - *Note:* the server pack (~418 MB because of the 210 bundled `.jar`s, especially `the_bumblezone` at 80 MB and `L_Ender's Cataclysm` at 70 MB) can hit a Cloudflare `524` when uploading to CurseForge; always check the *Files* tab before re-sending with `tools/release.sh --server-only <parentFileID>`.
