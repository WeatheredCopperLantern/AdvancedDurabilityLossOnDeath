# Advanced Durability Loss On Death

A Hytale server plugin that lets you choose **which inventory sections** lose durability when a
player dies.

In vanilla Hytale, the world's death config sets a durability loss percentage that applies to the
player's items on death. This plugin keeps that percentage but lets you decide where it applies.
For example, only worn armor can lose durability while tools and weapons on the hotbar keep theirs.

## How it works

- When a player dies, the plugin reads the durability loss percentage the vanilla death config would
  apply, then sets the vanilla loss to 0 for that death.
- It applies the same loss itself, but only to the inventory sections enabled in the config.
- Each affected item loses `maxDurability × percentage` durability. The vanilla rules still apply:
  empty, invalid, unbreakable or already broken items are skipped, and so are items that opt out of
  durability loss on death.
- If a piece of armor breaks, the player's stats are recalculated, as in vanilla.
- The respawn screen still shows the configured percentage, not 0%.
- If the world's percentage is 0, or the player is in a state where vanilla wouldn't reduce
  durability, nothing happens.

## Configuration

The plugin writes `config.json` to its data folder on first start:

```json
{
  "AffectArmorSlots": true,
  "AffectHotbarSlots": false,
  "AffectInventorySlots": false,
  "AffectBackpackSlots": false,
  "AffectUtilitySlots": false
}
```

| Key                    | Default | Section affected          |
|------------------------|---------|---------------------------|
| `AffectArmorSlots`     | `true`  | Equipped armor            |
| `AffectHotbarSlots`    | `false` | Hotbar                    |
| `AffectInventorySlots` | `false` | Main inventory (storage)  |
| `AffectBackpackSlots`  | `false` | Backpack                  |
| `AffectUtilitySlots`   | `false` | Utility slots             |

To change *how much* durability is lost, edit the world's death config
(`ItemsDurabilityLossPercentage`). This plugin only controls *where* the loss applies.

## Installation

1. Download the plugin JAR or build it yourself (see below).
2. Put it in your server's `mods` folder.
3. Start the server once to create the config, then edit it as needed and restart.

Supported server versions: `>=0.8.3 <0.9.0`.

## Building

Requires Java 25. The Gradle wrapper is included.

```bash
# Set up the local Hytale development environment (first time only)
./gradlew setupHytaleDev

# Build the plugin JAR
./gradlew build

# Run a local development server with the plugin loaded
./gradlew runServer
```

On Windows, use `gradlew.bat` instead of `./gradlew`.

This project uses AzureDoom's [Hytale Gradle Plugin](https://github.com/AzureDoom/Hytale-Gradle-Plugin).
`manifest.json` is generated from the values in `gradle.properties`.

## License

MIT. See [LICENSE](LICENSE).
