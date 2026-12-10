Changes
- First automated release on GitHub and maven.liukrast.net. The code is the same as 0.1.1

For developers (new since 0.0.6, already in 0.1.1)
- `BlockNetConfigurable.canOpenScreen(player)` and `canConfigure(player)` decide who can open the settings screen and who can save changes. Both allow everyone by default
- `BlockNetSetting.canEdit(player)` does the same for a single setting
- `BlockNetConfigurable.setSettings` now also takes the player: update your overrides and calls
