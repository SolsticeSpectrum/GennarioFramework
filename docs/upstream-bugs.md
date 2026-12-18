# Bugs found while porting

Copied into the Fabric side so both behave the same. Candidates for a fix in both.

- `MessagesUtil.sendMessage` loops over a new empty list, so it never sends anything.
- `LanguageAPI.exist` compares file names to the literal `"name"` instead of the argument.
- `Config` constructors assign `resource` to itself, the ones without a resource argument always have `null`.
- Placeholder segments are split on `_`, so a value that contains `_` (a ticket called `example_timed`) can never match.
- `Items.updateItemMeta` makes an item unbreakable when the section has `durability`, the value is never applied.
- `Items.setItem` checks `replacements != null` for the amount and then uses it unchecked for the material.
- `ActionUtils.runAction` builds a test replacement package (`%ahoj%`, `%player_ip%`) on every call and throws the result away. Left out on Fabric, it has no effect.
- `ShootParticle` with fewer curve points than `pointDistance` never cancels its task and throws `IndexOutOfBoundsException` every tick.
- `MathUtils.fallingPathWithDirection` is an instance method on a `@UtilityClass`, so it cannot be called. Static on Fabric.
- `Cuboid.containsOnly` calls `Material.getId()`, which throws for modern materials, so `contract()` cannot work. On Fabric id 0 means air and it works.
- `PacketEntity.updateTicksFrozen` writes metadata index 6 (the pose) with an int, the spawn path correctly uses 7.
- `ClickData` takes its player from `getKiller()`, so it is null unless the clicker was last hurt by a player.
- A GUI with `preventClose` reopens itself on every `update`, because the update reopens the inventory and that fires the close event.
- `GennarioGUI` with `allowUpdateTitle` or the sync open method sets the title to `Component.toString()`. Fabric shows the title itself.
- `MinigameEvents` clears command tab completions from the deprecated chat tab event, which never sees a command, so it does nothing. Fabric leaves it out.
- `WorldExample` says a null generator makes a void world, it makes normal terrain.
- `Main.getCooldown()` is always null, the field is never assigned.
- On a 26.3 server, custom heads from `head`, `<url>` and `<base64>` items fail to load (`NoSuchMethodError`, `ExceptionInInitializerError`, `NoClassDefFoundError`). Fabric builds them.
- `Cuboid.containsOnly(int)`, and so every `contract()`, throws `IllegalArgumentException` on modern servers: `Material.getId()` only exists for legacy materials. Fabric treats 0 as air and works.
- `GennarioGUI`: every refresh (`update`, `autoUpdate`) reopens the inventory, so `onClose` fires each time, and with `preventClose` each one also schedules a reopen. A reopen still pending at `unregister` opens the GUI again, unmanaged.
