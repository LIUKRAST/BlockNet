Changes
- BlockNet is now available for Minecraft 26.3, on both NeoForge and Fabric. The Fabric version needs Fabric API
- Sneaking while clicking with a wrench no longer opens the settings screen, so blocks keep their sneak-wrench actions (dismantling, removing parts)
- The settings panel is only as high as its settings need, between the minimum and the maximum height of the theme: before it always took the maximum height
- The settings screen closes as soon as the player can't use it anymore (too far, no wrench, no permission), not at the next change
- The server accepts changes only for the screen it opened for the player

For developers
- The mod is split in `blocknet-common-26.3`, `blocknet-neoforge-26.3` and `blocknet-fabric-26.3`. The API is the same everywhere, except how it is registered:
  - settings of parts and of blocks of other mods: the capability `BlockNetCapabilities.CONFIGURABLE` on NeoForge, the API lookup `BlockNetLookups.CONFIGURABLE` on Fabric
  - rows, icons and menus: `RegisterBlockNetVisualsEvent` on NeoForge, `RegisterBlockNetVisualsCallback.EVENT` on Fabric. Both give a `BlockNetVisualsRegistry`, so the code can stay in common
- `BlockNetSettings` has `save(ValueOutput)` and `load(ValueInput)` for `saveAdditional` and `loadAdditional`. The methods with `CompoundTag` are still there, for update tags
- `BlockNetConfigurable.WRENCHES` is the tag `c:tools/wrench`
- A block can have more groups of settings, each opened on its own, and blocks of other mods can get settings: register the capability `BlockNetCapabilities.CONFIGURABLE`, whose context is the name of the part. `BlockNetTarget` (position and part) says which group to open
- Settings can be opened from far away, for example from a computer: `BlockNetScreens.open(player, target, access)`, where `BlockNetAccess` checks each tick that the player can still use the screen. `BlockNetScreens.close` and `BlockNetScreens.getOpen` close and find the screen of a player
- `BlockNetScreens.open(player, pos)` now only needs the player to reach the block: holding a wrench is checked only when a block is clicked with it (`BlockNetAccess.wrench`)
- Breaking: `BlockNetConfigurable.canReach(Player)` is now `canReach(Player, BlockPos)`, because a part is not a block entity. `BlockNetConfigurable.getTitle` changes the title of the screen
- Breaking: `RegisterBlockNetVisualsEvent.registerMenu` takes a `BlockNetMenu.Factory`, which also gets the settings that are opened. `MenuContext` has `target()` and `configurable()`
- Breaking: the network protocol is now version 2
- Theme layouts: `max_width` is renamed to `width`, since the panel always has that width; `max_width` is still read. The new `min_height` and `max_height` limit the height of the panel. See `BlockNetLayout`
- `BlockNetLayout` has the new `minHeight` component and `maxWidth()` is renamed to `width()`. The old constructors and `maxWidth()` still work, deprecated: the old constructors make a panel of fixed height, as before
- `ScrollList.getContentHeight` returns the height of all its elements
