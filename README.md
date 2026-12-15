# Windfarer-Overheated Plugin Description

## Overview
Windfarer-Overheated is a Minecraft plugin (version 1.18+) that adds heating and cooling mechanics to dispensers in Windfarer worlds. It treats dispensers as weapons that generate heat when used, and can cause explosions or other disasters when they overheat. This plugin depends on the Windfarer plugin.

## Features

### 1. Dispenser Heat System
- **Description**: Dispensers used as weapons will accumulate heat over time based on what is being dispensed
- **How it works**: Every time a dispenser dispenses an item, it's tracked with its heat value. The dispenser heats up over time and loses heat over time
- **Configurable**: Heat rate and dissipation rates can be configured per weapon material (item)
- **Status**: Complete

### 2. Heat Tracking
- **Description**: The plugin tracks every dispenser that has been used, storing heat data in block metadata
- **Features**:
  - Stores UUID for persistent tracking across sessions
  - Tracks heat levels, location, and dispenser state
  - Only tracks dispensers that are actually being used (when dispensed items)
- **Status**: Complete

### 3. Craft Integration
- **Description**: When a Windfarer craft is being piloted, dispensers within the hitbox are automatically bound to the craft
- **Features**:
  - Detects dispensers in Windfarer craft
  - Marks dispensers with UUID for proper tracking
  - Restores UUIDs when dispensers are removed
  - Handles subcrafts
- **Status**: Complete

### 4. Heat Check Command (`/checkheat`)
- **Description**: A command that allows players to check the heat level of a dispenser they're looking at
- **Usage**: Look at a dispenser and type `/checkheat`
- **Output**: Shows current heat value, UUID, and location
- **Status**: Complete (with minor TODOs for better implementation)
- **To be implemented**: A tool that allows you to check over each dispenser instead of a command.

### 5. Configurable Weapons
- **Description**: Different materials can be configured with different heat properties
- **Configurable properties per weapon**:
  - Material (e.g., TNT, FIRE_CHARGE)
  - Dispense directions (which way to check for neighboring dispensers)
  - Heat rate (how fast heat builds up)
  - Heat dissipation (how fast heat naturally cools)
  - Associated disasters and respective configurations
- **Status**: Complete

### 6. Disaster System
- **Description**: When a dispenser reaches certain heat levels, disasters can occur
- **Current implementation**: ExplosionDisaster (placeholder, not functional)
- **Configurable properties**:
  - Explosion power
  - Heat threshold for triggering
  - Random chance of triggering
  - Cooldown between disasters
- **Status**: **UNFINISHED** - Currently a placeholder that logs "This man, explode his balls!" but does not actually explode anything

### 7. Heat Sink and Radiator Blocks
- **Description**: Blocks can be configured to help cool down dispensers
- **Configurable properties**:
  - Heat Sink Blocks: Reduce heat around dispensers
  - Radiator Blocks: Increase heat dissipation
- **Status**: Complete (configuration support exists, actual effect implementation may be incomplete)

### 8. Graph-based Dispenser Network
- **Description**: Uses a graph algorithm to track connected dispensers (BFS forest)
- **Purpose**: Helps track related dispensers in Windfarer crafts
- **Status**: Complete

### 9. Craft Heat Capacity
- **Description**: Windfarer crafts have a base heat capacity that scales with block count
- **Properties**:
  - Base heat capacity (default: 3000)
  - Heat capacity per block (default: 10)
  - Base heat dissipation (default: 5)
  - Dissipation per block (default: 1)
  - Use heat toggle
- **Status**: Complete

## Configuration Files

### config.yml
Main configuration file with:
- List of weapon materials with their properties
- Directions for each weapon type
- Heat rates and dissipation values
- Associated disasters

### Plugin Settings
- HeatCheckInterval: How often to check dispenser heat (default: 1000ms)
- DisasterCheckInterval: How often to check for disasters (default: 10000ms)
- CooldownPerTick: Disasters cooldown per tick (default: 1.0)

## Unfinished Features

### 1. Explosion Disaster (CRITICAL)
- **What's missing**: The `ExplosionDisaster.executeDisaster()` method does nothing except log a message
- **Needs**: Actual explosion logic that:
  - Calculates explosion radius based on explosion power
  - Destores blocks in the radius
  - Potentially damages entities
  - Handles subcrafts (which are more vulnerable)
  - Propagates explosions through connected dispensers
- **Priority**: HIGH - This is the core mechanic of the plugins on heat
- **Status**: Not implemented or planned

## Technical Notes

- **API Version**: 1.18
- **Dependencies**: Windfarer (required)
- **Author**: goodroach
- **Plugin Key**: Windfarer-overheat

## Recommendations for Development

1. **Complete Explosion Disaster**: This is the most critical unfinished feature. Implement actual TNT-like explosion logic with blast radius, destruction, and entity damage.

2. **Add More Disasters**: Consider adding fire, steam, or other disaster types beyond explosions.

(Note: I used a local AI to write this, but I edited where it got things wrong)
