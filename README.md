# SpawnFly

A free, configurable Paper and Folia plugin by **PandaScript** that grants flight inside a defined spawn region and reliably removes it when players leave.

## Features

- Folia-compatible with `folia-supported: true` and region-safe schedulers
- Define a spawn flight region with two corners
- Fully configurable permissions, messages, world name, and safety checks
- Multiple safeguards against players getting stuck in fly mode
- Creative and spectator gamemodes are left untouched

## Requirements

- Paper 1.21+ or Folia 1.21+
- Java 21+

## Installation

1. Download or build `SpawnFly-1.0.0.jar`
2. Place the jar in your server's `plugins` folder
3. Restart the server
4. Set your region corners in-game (see below)

## Commands

| Command | Permission | Description |
|---------|------------|-------------|
| `/spawnfly setcorner1` | `spawnfly.admin` | Save corner 1 at your location |
| `/spawnfly setcorner2` | `spawnfly.admin` | Save corner 2 at your location |
| `/spawnfly reload` | `spawnfly.admin` | Reload configuration |
| `/spawnfly info` | `spawnfly.admin` | Show current region info |

## Permissions

| Permission | Default | Description |
|------------|---------|-------------|
| `spawnfly.fly` | `true` | Fly inside the configured region |
| `spawnfly.flybypass` | `false` | Fly anywhere in the configured spawn world |
| `spawnfly.bypass` | `op` | Fly everywhere |
| `spawnfly.admin` | `op` | Use admin commands |

## Configuration

All settings are in `plugins/SpawnFly/config.yml`:

```yaml
region:
  configured: false
  world: spawn
  corner1:
    x: 0.0
    y: 0.0
    z: 0.0
  corner2:
    x: 0.0
    y: 0.0
    z: 0.0

permissions:
  fly: spawnfly.fly
  bypass: spawnfly.bypass
  world-bypass: spawnfly.flybypass
  admin: spawnfly.admin

settings:
  check-interval-ticks: 20
  ignored-gamemodes:
    - CREATIVE
    - SPECTATOR

messages:
  prefix: "&8[&bSpawnFly&8] "
  no-permission: "&cYou do not have permission."
  players-only: "&cOnly players can run this command."
  usage: "&eUsage: /spawnfly <setcorner1|setcorner2|reload|info>"
  corner1-set: "&aCorner 1 saved."
  corner2-set: "&aCorner 2 saved."
  reload-success: "&aConfiguration reloaded."
  region-not-configured: "&cRegion is not fully configured yet."
  region-info: "&eWorld: &f%world% &7| &eCorner 1: &f%corner1% &7| &eCorner 2: &f%corner2%"
```

## Folia Support

This plugin is explicitly marked as Folia-compatible (`folia-supported: true`). All player and world mutations run through Folia's `EntityScheduler` and `GlobalRegionScheduler`, so it works correctly on region-threaded servers. Commands that read player locations are dispatched to the player's region thread before executing.

## Setup

1. Stand at one corner of your spawn fly area and run `/spawnfly setcorner1`
2. Stand at the opposite corner and run `/spawnfly setcorner2`
3. Players with `spawnfly.fly` can now double-tap jump to fly inside that region
4. Flight is removed automatically when they leave the region, change worlds, teleport, respawn, or change gamemode

## Building

```bash
mvn clean package
```

The built jar will be at `target/SpawnFly-1.0.0.jar`.

## License

Free to use, modify, and distribute.

## Author

PandaScript
