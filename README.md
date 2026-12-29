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
Edit `plugins/SwapMe/config.yml` and restart the server after changing settings:

```yaml
# Set to true for timer-based swaps, or false for random block-step odds
TimeMode: false

# Odds per new block stepped when TimeMode is false (1 in SwapChance)
SwapChance: 10000

# Time between swaps in seconds when TimeMode is true (300 = 5 minutes)
SwapInterval: 300
```
