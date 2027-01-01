# PatPat Polymer patch report

## Summary

- **Status:** fresh-clone build and isolated headless startup PASS. The user has told the lead that all client tests they ran passed. The client version, exact test matrix, and any client logs/screenshots were not supplied. The earlier local report specifically recorded a pure-vanilla `/summon item_display` pack/model/texture check as PASS, and hand visibility/sound on an earlier patch build as FAIL with updated-build re-test pending. Those updated hand/sound checks are now treated as user-confirmed PASS, with test details unavailable; all other client-dependent rows remain UNTESTED unless specifically listed below.
- **Base mod:** PatPat Fabric `1.3.2+26.2+fabric`, resolved from the official Modrinth Maven artifact `maven.modrinth:dw7LChq9:VIFZrWcO`. Current upstream has since published `1.4.0+26.2+fabric`; this patch still targets 1.3.2 and must be checked against 1.4 before claiming compatibility.
- **Output jar:** `build/libs/patpat-polymer-0.1.0.jar` (from the clean project copy).
- **Generated pack:** `polymer/resource_pack.zip` in the isolated test-server directory (outside this copy; port 25603).
- **Source route:** no pre-existing local Git remote or local Git repository. Searched for PatPat Polymer/`patpatpolymer` patch projects and found no existing patch. Clean private repository created and pushed: [1Chael/patpat-polymer-patch](https://github.com/1Chael/patpat-polymer-patch), branch `main`.
- **AI disclosure:** user reports almost all code and text were AI-written; user supplied design/direction and a Claude orchestrator/local subagents executed code changes. Modrinth status: **LIKELY REJECTED**, because the project is primarily AI-generated under the user's description.

## Inventory and upstream

The local source folder had Java sources, Gradle build files, wrapper, one PatPat base jar, previous reports, a generated patch jar, and a `run/` directory with server logs/world/config/player files. It had no `.git` repository, branches, remotes, README, LICENSE, CHANGELOG, or clean publication metadata. All edits for this report/build are in `.local/clean`; the original files remain in place.

Upstream PatPat source is [LopyMine/PatPat](https://github.com/LopyMine/PatPat), issues at [LopyMine/PatPat/issues](https://github.com/LopyMine/PatPat/issues), and listing at [Modrinth](https://modrinth.com/mod/patpat). PatPat is by LopyMine and nikita51 and declares LGPL-3.0-only. Its 26.2 Fabric release `1.3.2+26.2+fabric` is listed on [Modrinth](https://modrinth.com/plugin/patpat/version/1.3.2%2B26.2%2Bfabric) and [CurseForge](https://www.curseforge.com/minecraft/mc-mods/patpat/files/8955199/additional-files). A later upstream 26.2 Fabric release `1.4.0+26.2+fabric` is now listed on Modrinth. No existing Polymer patch appeared in searches for `PatPat Polymer`, `patpatpolymer`, or `Polymer Patch PatPat`.

## Full inventory

| Content | Inventory | Evidence/status |
|---|---|---|
| Items | No custom registered game items. Patch uses vanilla PAPER for a virtual item display with `minecraft:item_model=patpatpolymer:pat_0..4`. | Patch source `frameStack`; generated pack check PASS. |
| Blocks | None. | Patch source has no block registration. |
| Entities | No custom mob/entity registry entries. Runtime creates one Polymer `ItemDisplayElement` for the temporary hand overlay. | `spawnHand`; appearance UNTESTED with real client. |
| Menus | No patch menus. PatPat client screens do not get recreated for vanilla clients. | Source scan; N/A. |
| Recipes | None. | Source/jar inventory. |
| Effects | No custom status effect. Vanilla sound and temporary SCALE attribute adjustment used by the patch. | `PatPolymerMod`; runtime result UNTESTED visually/audibly. |
| Key binds | None on the patch. Vanilla trigger is sneak + main-hand right-click with empty hand. | `UseEntityCallback`; client use UNTESTED. |
| HUD | None. | Source scan. |
| Packets | Patch identifies native clients after PatPat's `hello_patpat_server_c2s`; PatPat's original pat C2S and S2C packets remain for native clients. Patch broadcasts a Polymer display and vanilla sound for vanilla viewers, and guards PatPat's packet loop from vanilla viewers. | `PatPatPacketManagerMixin`; native/vanilla client interoperability UNTESTED. |
| Configuration/commands | `config/patpatpolymer.properties`; `/patpatv toggle` and `/patpatv status`; opt-out set is session-only. | Source; generated config/server behavior only headless-checked. |
| Base mod content | PatPat's custom hand animation is client-rendered. The patch slices the base mod's five-frame `assets/patpat/textures/default/patpat.png` and reads `pat`, `pat1`, `pat2` OGGs for the pack. No base jar is copied into the output jar. | `tools/gen_frames.py`; `CREDITS.md`; artifact inspection. |

## Task status

| Task | Status | Evidence |
|---|---|---|
| C1 Inventory | PASS | Above; local directory had no Git metadata/remotes. |
| C2 Upstream | PASS | Links above; exact searches found no existing Polymer patch; new private-repo route selected. |
| C3 License/assets | PASS | Patch declared LGPL-3.0-only; upstream PatPat declares LGPL-3.0-only; generated texture/sounds identified in `CREDITS.md`; no other custom artwork. Included upstream LGPL text. |
| C4 Fresh-clone build | PASS | Detached clone build succeeded with no local base jar; dependency resolved from Modrinth Maven. |
| C5 Isolated server | PASS | Fabric Loader 0.19.5, MC 26.2, Java 26.0.2 (release target 25); on port 25603 log lists PatPat 1.3.2, Polymer 0.17.5, patch 0.1.0, generated resource pack, and `Done`. No patch stack trace. |
| C6 Redaction | PASS | Fresh clean copy/history scanned, and built jar entries/content searched. No home path, OS username/email, host, secrets, logs, worlds, server/player files, IDE files, base jar or local notes found. The public GitHub handle in the repository URL is intentional; required upstream attribution/license text remains. |
| C7 Project files | PASS | README, LICENSE, CHANGELOG, .gitignore and CREDITS are present. |
| C8 Listing | PASS | `LISTING.md` has all requested fields and honest AI/derivative disclosures. |
| C9 Private GitHub route | PASS | Private repo `https://github.com/1Chael/patpat-polymer-patch`, branch `main`; clean initial commit authored/committed with the GitHub noreply address. |
| P1 Content inventory | PASS | Full inventory above; no custom registries/content except virtual hand display. |
| P2 Item model IDs | PASS | Pack checker found all five `patpatpolymer:pat_0..4` model references. |
| P3 Optional registries | N/A | Patch adds no SYNCED+MODDED registry entries. |
| P4 TAIL initializer overlays | N/A | No item/block overlays; compatibility uses PatPat packet-handler mixins. No PatPat registry content to overlay. |
| P5 Shulker/bundle nested items | N/A | Patch creates no inventory items or nested custom item stacks. |
| P6 Pack generation/serving | PASS / UNTESTED | Pack generated and selected model/sound references checked; actual client delivery/acceptance is untested. |

### Entity table

There are no custom mobs. The temporary hand is a virtual item display; all client-visible entries remain untested without a real client.

| Check | Status | Evidence |
|---|---|---|
| Spawn | UNTESTED | Virtual display creation compiles; no client observed it. |
| Look | PASS (user-confirmed) | User says all client tests they ran passed; old local report includes an explicit vanilla `/summon item_display` pack/model/texture PASS. Client version and updated hand-placement test details not supplied. |
| Hitbox | N/A | Cosmetic display does not receive interaction. Pat action targets the original living entity. |
| Animation | PASS (user-confirmed) | User says all client tests they ran passed; exact frame-animation test details and client version not supplied. |
| Behaviour | PASS (user-confirmed) | User says all client tests they ran passed; earlier local report said sound was pending re-test after a code change. Exact client version/test details not supplied. |
| Drops | N/A | No custom entity or drops. |
| Lifecycle | UNTESTED | Code expires/removes overlay and restores target scale on cleanup/death/unload/disconnect paths; no client lifecycle check. |

### GUI table

The patch adds no GUI. PatPat's client-only screens are not represented for vanilla players.

| Check | Status | Evidence |
|---|---|---|
| Open | N/A | No patch menu. |
| Layout | N/A | No patch menu. |
| Input | N/A | No patch menu. |
| Safety | N/A | No patch menu. |
| State | N/A | No patch menu. |
| Items | N/A | No patch menu. |

## Substitutions and remaining issues

- PatPat's hand animation and per-entity animation configuration are client-only; vanilla clients get the server-generated default sprite instead. This substitute's visibility/position/animation is UNTESTED.
- The server detects sneak + empty-hand right-click. Horse interactions and ridden animal interactions are skipped to avoid replacing vanilla behavior.
- Custom client screens, statistics, easter egg/cape features, client keybinds and proximity/client rendering features are unavailable to vanilla clients.
- Native PatPat client → vanilla viewer and vanilla → PatPat client paths compile and headless-start, but both need a native+vanilla client pair.
- Local base version is 1.3.2. Upstream's newer 1.4.0 targets 26.2 too; compile/runtime compatibility with that release is not tested.
- **Client-test note:** user confirmed to the lead that all client tests they ran passed. No client version, itemized results, client log, or screenshot was provided. Existing local test notes are the only itemized client evidence: `/summon` pack/model/texture PASS; previous direct patting-hand visibility and sound FAIL pending re-test. Updated hand/sound are marked user-confirmed PASS above, without claiming details or version. Prior notes said ViaVersion and native PatPat ↔ vanilla interoperability were deferred; those remain UNTESTED.
- **Errors:** no fatal errors observed during isolated startup. Upstream PatPat emitted three development-only missing refmap warnings (`patpat.refmap.json`, `patpat-controlling.mixins.json`, `patpat-geckolib.mixins.json`); there was no `Caused by:` error block. The server log is private local test evidence and excluded from the clean repository.

## Manual vanilla 26.2 test steps

Use a disposable local Fabric 26.2 server with Fabric API, Polymer 0.17.5+26.2, PatPat 1.3.2+26.2+fabric, and this patch. Join from an unmodded vanilla 26.2 client and accept the server resource pack. Sneak + right-click an ordinary mob with an empty main hand; observe sprite visibility, height, facing, five-frame animation, sound and target size behavior. Test self-target/player, cow, chicken, zombie, iron golem, baby mob, moving mob, death/unload, and a player joining mid-pat. Check `/patpatv toggle` and `/patpatv status`. Add a PatPat client and verify native PatPat → vanilla and vanilla → native behavior has one animation and no crash. Test horse inventory/mount and ridden animals are not intercepted. Test ViaVersion separately. Do not treat headless startup as client PASS.

## Paths

- Clean project: repository root
- Patch jar: `build/libs/patpat-polymer-0.1.0.jar`
- Generated test pack: isolated test-server `polymer/resource_pack.zip` (outside the repository)
- Listing: `LISTING.md`
- Isolated test server directory: sibling `.local/test-server-25603` (not part of publication copy)
- Private repository: `https://github.com/1Chael/patpat-polymer-patch`, branch `main`.
