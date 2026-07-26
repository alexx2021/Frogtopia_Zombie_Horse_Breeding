# Frogtopia Zombie Horse Breeding

A Paper plugin that allows players to breed skeleton and zombie horses with golden carrots or golden apples.

Each foal independently inherits max health, movement speed, and jump strength from its parents
using Minecraft's midpoint, spread, three-roll average, and range-reflection formula.

## Requirements

- Paper 26.2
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
