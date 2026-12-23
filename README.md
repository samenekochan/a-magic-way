![a magic way banner](https://github.com/user-attachments/assets/727aa8d4-2220-42af-af3e-f784a6e7eb3d)
---

<!--
![**Disclosure** AI-generated code is included in this project. If you are uncomfortable with this, refrain from using this mod.](https://github.com/user-attachments/assets/4f878853-8a6d-44b1-8970-92f73f0e42a3)
<img src="https://github.com/user-attachments/assets/4f878853-8a6d-44b1-8970-92f73f0e42a3" width="70%" alt="Disclosure">
-->

> **Disclosure** AI-generated code is included in this project. If you are uncomfortable with this, refrain from using this mod.

A Magic Way is a magic-themed Minecraft mod based on the original Minecraft Bedrock Edition addon created by Kamii.

This project is an unofficial port of A Magic Way to Minecraft Java Edition.

## Installation

Use Java 21, Minecraft 1.21.1 and NeoForge 21.1.268 or newer for 1.21.1.
Install A Magic Way on the server and each client. Clients also need
Player Animation Library (PAL) for NeoForge, version 1.1.6 or newer in the 1.1 series.

[ParticleStorm](https://github.com/westernat/ParticleStorm) by Westernat is
bundled using NeoForge Jar-in-Jar. No separate download is required. If another
mod requires a standalone copy, use a compatible version (1.6.5 to below 1.7).
ParticleStorm is licensed under LGPL-3.0. Its sources and license texts are
included under `META-INF/licenses` in the release JAR.

Run `./gradlew build` to create and verify `build/libs/amw-neoforge_<minecraft_version>-v<mod_version>.jar`.
Use `./gradlew build -Pstable` to append `-stable` before `.jar` without changing the mod version.

### Optional recipe viewers

When both viewers are installed, A Magic Way registers its recipes only with EMI.
Install JEI or EMI on the client to browse recipes for the Magic Learning
Station, Magic Reinforcement Table and Spell Binding Table. Look up a table's
uses to see its recipes. Bookshelf counts are placement requirements.
Binding and attribute upgrades show examples using the item's default state.
Your item's contents and remaining points determine which upgrades are available.

Developers can run `./gradlew runClient -PwithJei` or
`./gradlew runClient -PwithEmi` to test either integration.

### Purify compatibility

Purify removes effects in the `HARMFUL` category, including modded effects.
It also removes Bad Omen, which Minecraft classifies as neutral.
Data packs can adjust this behavior with two mob effect tags.

- `amw:purifiable` adds effects from any category.
- `amw:unpurifiable` protects effects even if they are harmful or appear in both tags.

The [Purify example data pack](examples/amw-purify) works with Minecraft 1.21.1.
Copy the entire `amw-purify` folder into your world's `datapacks` directory
so that `datapacks/amw-purify/pack.mcmeta` exists. Run `/reload` and check
`/datapack list enabled`. With the example enabled, Purify removes Glowing
and Poison but leaves Levitation and Bad Omen. Bad Omen is also in AMW's
default `purifiable` tag, so this demonstrates that protection takes priority.
Remove the folder and run `/reload` to restore the defaults.

For example, place this in `data/amw/tags/mob_effect/unpurifiable.json`
to protect a boss curse when its mod is installed.

```json
{
    "replace": false,
    "values": [
        { "id": "example:boss_curse", "required": false }
    ]
}
```

Use `data/amw/tags/mob_effect/purifiable.json` to add effects instead.
Run `/reload` after editing the data pack.

### Optional ring slots

With [Curios API](https://www.curseforge.com/minecraft/mc-mods/curios)
9.6.0 or newer in the 9.x series for NeoForge 1.21.1, equip a Wizard Ring
or Soul Catcher Ring in a functional ring slot to activate its upgrades.
The Soul Catcher Ring also creates a soul fragment when you kill a living
target that is not undead. Holding a ring grants no additional effect.
Without Curios, hold a ring in either hand to activate it.

AMW adds no spell book slot. Developers can run `./gradlew runClient -PwithCurios`
to test the integration.

Credits:
- Original Creator: Kamii
- Port Developer: samenekochan

Original Project:
- MCPEDL: https://mcpedl.com/a-magic-way/
- CurseForge: https://www.curseforge.com/minecraft-bedrock/addons/a-magic-way

Development:
- Source Code: https://github.com/samenekochan/a-magic-way
- Issue Tracker: https://github.com/samenekochan/a-magic-way/issues

License:
- MIT License
- Original License: https://www.curseforge.com/minecraft-bedrock/addons/a-magic-way/license

