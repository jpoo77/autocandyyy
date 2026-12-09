# AutoCandy (Cobbleverse / Cobblemon 1.7.3 · Minecraft 1.21.1 · Fabric)

Cada cierto tiempo te entrega caramelos de experiencia de Cobblemon directo al inventario
(si está lleno, los tira al suelo junto a vos). No usa clases de Cobblemon: busca los items por su ID.

## Config (`config/autocandy.json`, se crea al primer arranque)
- `intervalSeconds`: cada cuántos segundos se entregan (60 por defecto).
- `candies`: lista de `{ "item": "cobblemon:exp_candy_m", "amount": 1 }`. Podés poner varios.
  IDs: cobblemon:exp_candy_xs / _s / _m / _l / _xl (100 / 800 / 3000 / 10000 / 30000 XP) y cobblemon:rare_candy.
- `dropIfInventoryFull`: tirar al suelo si no entran en el inventario.
- `enabled`: interruptor global. `disabledPlayers`: jugadores que lo apagaron para sí.

## Comandos
- `/autocandy [status]` · `/autocandy on` · `/autocandy off` (cada jugador, para sí mismo)
- `/autocandy server on|off` y `/autocandy reload` (solo ops / permiso 2)

## Compilar
Subí todo a un repositorio de GitHub (la carpeta `.github` incluida) y bajá el jar desde Actions → Artifacts.
O en tu PC con JDK 21 y Gradle 8.10+: `gradle build` → `build/libs/autocandy-1.0.0.jar`.
