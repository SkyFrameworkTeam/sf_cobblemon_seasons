# Design — Cobblemon Seasons

This file only contains what is recorded in the code and in my project notes. Sections marked TODO are for me to write.

## Why this mod exists (the problem it solves on my server)

TODO(Javi): explain what was missing on your server and why you wanted it.

## Key design decisions

- Cobblemon spawns change with the season (Serene Seasons and Fabric Seasons supported).
- Hooked through Cobblemon's spawning influences (`PlayerSpawnerFactory.influenceBuilders`), no mixins.

## Permissions

- `/cobbleseasons`: requires permission level 2 (operators).

## Naming and versioning

- Naming: every SkyFramework mod starts with `sf_` (project folder, mod id and jar name). Rule set on 2026-10-28.
- Versioning: `mod_version` in `gradle.properties`.
- Jar names follow `sf_<id>-<loader>-<minecraft>-<version>.jar` in the newer mods.

## More detailed notes

- [README.md](README.md)
