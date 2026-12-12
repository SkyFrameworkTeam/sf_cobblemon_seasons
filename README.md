# Cobblemon Seasons (`sf_cobblemon_seasons`)

Cambia los spawns de Cobblemon según la estación de **Serene Seasons** o **Fabric Seasons**.

## Qué hace
- Por defecto: hielo ×2,5 en invierno; bicho y planta ×2 en primavera; fuego y tierra ×2 en verano; fantasma y siniestro ×2 en otoño. El resto de tipos no cambia.
- Un Pokémon con algún tipo "de temporada" está **fuera de temporada** cuando ninguno de sus tipos sube en la estación actual: se **reduce** (×0,5), se **bloquea** o no se toca (`offSeasonMode`: `reduce` | `block` | `none`).
- Con dos tipos se usa el multiplicador mayor (Swinub, hielo/tierra, sube en invierno y en verano).
- Multiplicadores configurables por estación, por tipo y por especie o forma (`vulpix`, `vulpix_alola`).
- Reglas de temporada por especie: `"vulpix_alola": {"seasons": ["winter"], "offSeason": "block"}` = solo en invierno. Mandan sobre la regla de tipos.
- Comandos: `/cobbleseasons info` (estación y multiplicadores activos donde estás) y `/cobbleseasons reload` (permiso 2).
- Sin mod de estaciones no hace nada y lo avisa en el log. En biomas tropicales de Serene Seasons y en dimensiones sin estaciones tampoco cambia nada.
- Solo servidor: los clientes no necesitan el mod (si lo tienen, ven los textos traducidos).

## Cómo funciona
Añade una *spawning influence* a los spawners de jugador de Cobblemon (y a los de cebo/Poké Snack en 1.21.1) mediante la API pública `PlayerSpawnerFactory.influenceBuilders`. No usa mixins. Las fuentes de estación son clases separadas que solo se cargan si su mod está instalado.

## Configuración (`config/sf_cobblemon_seasons.json`)
| Clave | Por defecto | Qué hace |
|---|---|---|
| `enabled` | `true` | Interruptor general |
| `seasonSource` | `auto` | `auto` (Serene Seasons y, si no, Fabric Seasons), `serene_seasons` o `fabric_seasons` |
| `offSeasonMode` | `reduce` | `reduce`, `block` o `none` |
| `offSeasonMultiplier` | `0.5` | Factor fuera de temporada con `reduce` |
| `typeMultipliers` | ver arriba | estación → tipo → multiplicador |
| `speciesMultipliers` | vacío | estación → especie o especie_forma → multiplicador |
| `speciesSeasons` | vacío | especie → `{seasons, offSeason}` |

El archivo se reescribe al cargar con comentarios (claves `//…`).

## Plataformas y dependencias
| Jar | Minecraft | Loader | Cobblemon | Estaciones |
|---|---|---|---|---|
| `sf_cobblemon_seasons-fabric-1.20.1-*.jar` | 1.20.1 | Fabric (+ Fabric API) | 1.5.x | Serene Seasons 9.x o Fabric Seasons 2.4.x |
| `sf_cobblemon_seasons-forge-1.20.1-*.jar` | 1.20.1 | Forge 47 | 1.5.x | Serene Seasons 9.x |
| `sf_cobblemon_seasons-fabric-1.21.1-*.jar` | 1.21.1 | Fabric (+ Fabric API) | 1.8.x | Serene Seasons 10.x o Fabric Seasons 2.4.x |
| `sf_cobblemon_seasons-neoforge-1.21.1-*.jar` | 1.21.1 | NeoForge 21.1 | 1.8.x | Serene Seasons 10.x |

Obligatoria: Cobblemon. Necesaria para que tenga efecto: Serene Seasons o Fabric Seasons (Fabric Seasons solo existe en Fabric).

Aviso para modpacks: COBBLEVERSE y Cobblemon Delta **no traen** ningún mod de estaciones; hay que añadir uno.

## Compilar y probar
Estructura: un proyecto Architectury por versión (`1.20.1/` con common+fabric+forge, `1.21.1/` con common+fabric+neoforge). La lógica pura (`shared/`) es el mismo código en las dos versiones.

```
cd 1.21.1   # o 1.20.1
./gradlew build                                     # jars (sube mod_version) + JUnit de la lógica
./gradlew :neoforge:runGametest -Pgametest          # GameTests NeoForge (1.20.1: :forge:runGametest)
./gradlew :neoforge:runGametest -Pgametest -Pseasons=none   # sin mod de estaciones
./gradlew :fabric:remapJar -Pgametest && ../pruebas/fabric_gametest.sh 1.21.1 serene <carpeta>   # Fabric
```
Fabric se prueba en un servidor de producción (`pruebas/fabric_gametest.sh`, variantes `serene`, `fabric`, `none`) porque Cobblemon para Fabric no arranca en el entorno de desarrollo de Loom. Los jars de `-Pgametest` llevan las pruebas: no se publican.

## Licencia
MIT.

## Links

- Issues and suggestions: https://github.com/SkyFrameworkTeam/SkyFrameworkMods-Issues/issues
- Discord: TODO(Javi): add the SkyFramework Discord invite.
- How this mod was made (AI assistance): [AI_DISCLOSURE.md](AI_DISCLOSURE.md)
- Design notes: [DESIGN.md](DESIGN.md)
