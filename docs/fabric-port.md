# Fabric port

## Layout

Same package names on both sides. Platform adapters live in `platform/paper` and `platform/fabric`.

    common/  compiled into both, no Bukkit or Minecraft types
    paper/   Maven build, public API unchanged
    fabric/  Gradle (Loom) build

`common` is compiled as source into each side, so it may refer to a class that both sides provide under the same name (`PolySQL` is one). That shares logic without moving or changing any Paper signature.

## Rules

- No Paper signature is removed or changed. Check by comparing `javap -protected` output of the upstream jar and the new one.
- A Fabric class has the same name and package as its Paper one, with Minecraft types (`ServerPlayer`, `Vec3`, `ItemStack`).
- Behaviour is compared against the Paper side, not rewritten from memory. Bugs found on the way are copied and listed in `docs/upstream-bugs.md`.

## Modules

| Module | State |
|---|---|
| mysql | done |
| platform adapters used by common callers | done |
| layout: platform/fabric | done |
| platform free classes to common (discord, placeholder parsing, table, strings) | done |
| commands (GennarioCommand, arguments, dispatcher, Brigadier) | done |
| utils/commands (CommandAPI), webhook config builders | done |
| replacement, language, config, messages, placeholder | done |
| items (ItemBuilder, Items, HeadItem, serializer, config) | done |
| utils/packet (vanilla packets, clicks through a mixin) | done |
| entities | done |
| gui (vanilla container menus) | done |
| scheduler, cooldown, debug, conditions, actions | done |
| math, location, cuboid, bezier, particles | done |
| world manager (Fantasy, WorldEdit optional), email, pinger | done |
| minigame adapter, inventory backup, updater | done |
| utilcommands, test tools | done |
| parity harness | todo |

## Not portable

ItemsAdder, Oraxen and Nexo item ids resolve to items that Polymer or other mods register (`namespace:id` or a bare id). There is no packet library to pick: packets are vanilla and clicks come through a mixin, the backend methods on `PacketUtils` report what Paper reports.

## Differences that cannot be avoided

- `ItemSerializer` strings are not portable: Paper writes Bukkit's serialization, Fabric writes NBT.
- `ItemFlag` and `DyeColor` are Fabric types with Bukkit's names, enchantments are registry holders.
- Armor stand poses take `Rotations` in degrees, Bukkit's `EulerAngle` is in radians.
