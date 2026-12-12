# Cobblemon Seasons

**Make Cobblemon spawns follow the seasons.** Works with **Serene Seasons** (Fabric, Forge, NeoForge) and **Fabric Seasons** (Fabric).

### Default behaviour
- ❄️ Winter: Ice ×2.5
- 🌸 Spring: Bug and Grass ×2
- ☀️ Summer: Fire and Ground ×2
- 🍂 Autumn: Ghost and Dark ×2
- Other types are unchanged. Seasonal types are **halved** outside their season (or blocked, your choice).

### Fully configurable
- Multipliers per season, per type and per species or form (`vulpix_alola`).
- Per-species seasons: make Alolan Vulpix spawn **only in winter**.
- Out-of-season mode: `reduce`, `block` or `none`.
- `/cobbleseasons info` shows the current season and the active multipliers; `/cobbleseasons reload` reloads the config.

### Good to know
- Server-side only: clients don't need it.
- Without a season mod it does nothing (and says so in the log).
- Uses Cobblemon's public spawning API, no mixins.
- Requires Cobblemon (1.5.x on 1.20.1, 1.8.x on 1.21.1).

---

**ES:** Cambia los spawns de Cobblemon según la estación (Serene Seasons o Fabric Seasons). Hielo en invierno, bicho y planta en primavera, fuego y tierra en verano, fantasma y siniestro en otoño. Todo configurable por tipo, especie y forma, con modo fuera de temporada reducir/bloquear. Solo servidor.
