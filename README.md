# PatPat Polymer Patch

This server-side add-on gives vanilla clients a simple way to pat a living entity while PatPat is installed on the server. A vanilla player sneaks and uses an empty main hand on a living target. The patch displays a short animated hand sprite and plays a sound through Polymer's generated resource pack. PatPat clients continue using PatPat's own packet and animation path.

The substitute does not reproduce PatPat's client animation, per-entity animation packs, client menus, statistics screen, or proximity features. The current patch was compiled and booted on a headless server; its hand and sound still need confirmation with a real vanilla 26.2 client. Treat those visuals as untested.

## Install

Install Fabric Loader, Fabric API, Polymer 0.17.5+26.2, PatPat 1.3.2+26.2+fabric, and this patch on the server. The patch requires Polymer's resource pack and serves its generated assets through Polymer AutoHost. Keep a vanilla client unmodded and accept the server pack prompt when joining. A client with PatPat installed should continue using PatPat's native animation.

The build resolves the exact PatPat base artifact from Modrinth Maven and slices the default animation texture into generated resource-pack frames. The upstream jar is not included in this repository or patch output.

## Controls and limits

- Vanilla trigger: sneak + right-click with an empty main hand.
- `/patpatv toggle` disables or enables vanilla-triggered pats for the current session; `/patpatv status` reports the setting.
- PatPat's server allow/deny list and rate limit are reused.
- Horse interactions and ridden animal interactions are left to vanilla.
- PatPat-only animation/configuration choices cannot be read by vanilla players and are replaced with the default hand sprite.
- The animation position, sounds, native PatPat interoperability, opt-out behavior and edge cases need live-client checks. ViaVersion is untested.

## Build

Use Java 25 or later and run `./gradlew build`. The project uses Minecraft 26.2, Fabric Loader 0.19.5, Fabric API 0.152.2+26.2, Polymer 0.17.5+26.2, and PatPat 1.3.2+26.2+fabric.

## Credits

PatPat is by LopyMine and nikita51: [source](https://github.com/LopyMine/PatPat), [Modrinth](https://modrinth.com/mod/patpat). Its default hand texture and sound effects are used by the generated patch resource pack under PatPat's LGPL-3.0-only license. This project is an unofficial add-on and is not affiliated with the PatPat authors.
