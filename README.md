# Universal Elytra Fly

Universal Elytra Fly (UEF) is a Meteor addon that provides a powerful and versatile elytra flight module, with multiple flight and movement modes.

The relevant module is called **Elytra Fly Pro**, located under meteor's **Movement** tab.

# Why?
The vast majority of clients and elytra fly addons typically package flight modes and movement together per mode.
UEF is different. It seperates these so they can be configured individually. This leads to many possible combinations for elytra flight.
As a result, there is typically at least one or two combinations that are compatible with the majority of servers.
This is why it is named as the *Universal Elytra Fly*.

Flight modes: The method by which the elytra fly attempts to save elytra durability.
Movement modes: The actual vector of movement with how the elytra fly moves around.

# Installation

1. Download the latest compatible version from the [Releases](../../releases) page.
2. Place the downloaded `.jar` file in your `.minecraft/mods` folder.
3. Make sure [Meteor Client](https://meteorclient.com/) is installed.

# Flight Modes

Flight modes determine how elytra flight is handled.

### Vanilla

The basic flight mode. Uses a standard elytra to fly, consuming durability as normal.

### FakeFly

FakeFly uses rapid chest-slot swapping to prevent elytra durability consumption. Because the elytra is only equipped temporarily, you can continue wearing a chestplate while flying.

It is called *FakeFly* because, to other players, your flight can appear similar to flying with hacks rather than using an elytra.

**How it works:**

1. Temporarily swaps the elytra into the chest slot.
2. Sends gliding packets to the server.
3. Swaps the elytra back into your inventory.

**Usage:**

Keep an elytra somewhere in your inventory, but not in your chest slot. To start flying, simply jump while in the air, just as you would in Creative mode.

**Configuration notes:**

- **Fall Multiplier:** Use a value of at least `0.1` to help prevent the server from kicking you.
- **Spoof Gliding:** When using FakeFly with Baritone elytra, enabling this setting is recommended for smoother flight.
- **Inventory Move Bypass:** This setting helps prevent kicks on Minecraft 1.21.2 and newer on servers that have disabled inventory movement.

### Packet

Packet mode repeatedly sends packets to reset elytra flight before durability can be consumed.

Elytra durability is only consumed after gliding for a certain amount of time. By interrupting the gliding state before that threshold is reached, durability consumption can be prevented. This is the principle behind Packet mode, and it is similar to how FakeFly works.

**Configuration notes:**

- **Fall Multiplier:** Can be set to `0.0`, but keep **Packet Interval** below `20`.
- **Spoof Gliding:** When using Packet mode with Baritone elytra, enabling this setting is recommended for smoother flight.

# Movement Modes

Movement modes determine how the addon controls your movement while flying.

### None

Does not apply any movement. This allows you to use Packet and FakeFly independently, without additional movement control.

### Control

Provides basic directional flight control.

### Creative

Similar to Control mode, but with smoother movement. Particularly useful for building.

### Fireworks

Does not apply additional movement. Instead, it allows you to customize firework behavior while flying.

**Settings:**

- **Firework Speed:** Controls how quickly fireworks accelerate you.
- **Firework Maximum Speed:** Sets the maximum speed you can reach using fireworks. Set this to your server's speed limit.
- **Client Firework:** Prevents firework consumption by making fireworks client-side only.
- **Firework Duration:** Controls how long firework boosts last.

Fireworks mode was designed primarily for use with Baritone's elytra navigation.

**Recommended Baritone configuration:**

- Packet mode is more reliable, but FakeFly can also be used.
- Keep **Firework Duration** low (between `1` and `5`).

The following Baritone settings may also need to be configured:

- `#ElytraFireworkSpeed`: Set this to match the module's configured **Firework Speed**.
- `#ElytraMinFireworksBeforeLanding`: Recommended value is `0`.
- `#ElytraAllowEmergencyLand`: Disable this when using FakeFly.

Baritone's elytra navigation is not completely reliable. Make sure to use an auto-log feature when flying, especially in the Nether.

# Generic Settings

The following settings are worth configuring depending on the server you're playing on.

### Reset Elytra

Some servers like Constantiam occasionally force flying players to land. **Reset Elytra** attempts to counteract this behavior by automatically resetting your elytra flight.

**Settings:**

- **Reset Elytra Time:** Determines how long to wait before attempting an elytra reset. Lower values are generally preferable.
- **Reset Elytra Buffer Time:** Determines how long to wait before retrying after a failed reset. Medium to high values are generally preferable.
- **Log Reset To Chat:** Logs each reset attempt to chat. Useful for diagnosing and fine-tuning the reset timings.
