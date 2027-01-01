# SwapMe

A simple, lightweight plugin, initially developed in 2020. Designed for my SMP at the time, SMP Swap, the plugin swaps two players positions randomly.

This version is improved and slightly expanded upon as it fixes a major flaw from the original code, and allows the user to choose between odds-based swapping or set time-based swapping. It also allows the defining of both odds and time in the config.

## Requirements
- **Paper** (or Purpur) **1.21+** **(Should work on latest 26.x releases, but currently untested)**
- **Java 21+**
- At least **2 players online** for swaps to trigger

## How It Works
When a swap happens, both players swap positions, receive Nausea, hear a Nether portal sound at their new location, and get the message **"You have been chosen."**.

- **Odds Mode (`TimeMode: false`):** Every time a player steps onto a new block, there is a `1 in SwapChance` chance they swap with another random online player.
- **Time Mode (`TimeMode: true`):** Every `SwapInterval` seconds, two random online players are swapped automatically.

## Configuration
Edit `plugins/SwapMe/config.yml` and use `/swapme reload` or restart the server after changing settings:

```yaml
# SwapMe Config
# Allows you to choose between odds or time based swapping

# Permission
# swapme.Reload
# Allows player to reload plugin config file

# WorldGuard flag
# swapme-allow (default is true)
# Disable swapping with: /rg flag <region> swapme-allow deny

# Sets the odds of two players swapping locations
SwapChance: 10000

# Enables set time-based swapping of player locations
TimeMode: false

# Sets the time between random players swapping in seconds
SwapInterval: 300

# Sets which worlds should be ignored by the plugin (remove # to disable worlds, or rename them / add custom worlds!)
DisabledWorlds:
  # - "world"
  # - "world_nether"
  # - "world_the_end"

# Sets the radius around spawn in which players are unable to swap locations (0 = off)
SpawnProtectionRadius: 0

# Toggles whether swap wards should be useable
AllowWards: true

# Name used to identify swap wards
WardItemName: "Swap Ward"

# Items that act as charms and their maximum charges
WardItems:
  AMETHYST_SHARD: 15
  ECHO_SHARD: 50
  CONDUIT: 75
  NETHER_STAR: 150

```
