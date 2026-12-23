# Frogtopia Zombie Horse Breeding

A Paper plugin that allows players to breed skeleton and zombie horses with golden carrots or golden apples.

Each foal independently inherits max health, movement speed, and jump strength from its parents
using Minecraft's midpoint, spread, three-roll average, and range-reflection formula.

Plugin-born skeleton and zombie horse foals grow into adults after 24,000 loaded ticks by default.
Growth pauses while a foal's chunk is unloaded or its age is locked, and progress persists across
server restarts.

## Configuration

```yaml
growth-duration-ticks: 24000
```

The duration is applied when a new foal is born. At 20 TPS, 24,000 ticks is 20 minutes. Changing
the setting does not alter the remaining growth time of existing managed foals.

## Requirements

- Paper 26.4.1
- Java 25

## Building

Run:

```shell
./gradlew build
```

The plugin JAR is created in `build/libs`.

## Project layout

```text
src/
`-- main/
    |-- java/        Java plugin source
    `-- resources/   Paper plugin metadata
```

## License

This project is licensed under the GNU Affero General Public License v3.0. See [LICENSE](LICENSE).
