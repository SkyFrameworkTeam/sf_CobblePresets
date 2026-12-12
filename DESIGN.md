# Design — CobblePresets

This file only contains what is recorded in the code and in my project notes. Sections marked TODO are for me to write.

## Why this mod exists (the problem it solves on my server)

TODO(Javi): explain what was missing on your server and why you wanted it.

## Key design decisions

- Client-only: move presets on Cobblemon's Summary screen (mixin on the Summary screen + accessors for private Kotlin fields).
- Applying a preset uses Cobblemon's own packets (`BenchMovePacket`, `RequestMoveSwapPacket`), so the server validates it; party only.
- Tooltip drawn at z=2000 because Cobblemon draws the Summary widgets at z=1000.

## Permissions

No commands. TODO(Javi): describe any other permission rules (owner checks, claims, config).

## Naming and versioning

- Naming: every SkyFramework mod starts with `sf_` (project folder, mod id and jar name). Rule set on 2026-10-28.
- Versioning: `mod_version` in `gradle.properties`.
- Jar names follow `sf_<id>-<loader>-<minecraft>-<version>.jar` in the newer mods.

## More detailed notes

- [README.md](README.md)
