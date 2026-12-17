Changes
- BlockNet is now written in Java. It no longer needs Kotlin for Forge or BrassUI
- New look for the settings screen, drawn with a theme. Each block can choose its own theme
- The overview shows the settings split by tab, with the title of each tab above them
- Enum settings can be shown as a row of icons, with arrows when they don't fit
- Color settings show preset colors as small buttons, plus a custom color that opens the color picker
- Hold buttons show their progress with a sprite of the theme

For developers
- The API moved to `net.liukrast.blocknet.api`: update your imports. Mods built for 0.1 don't work with 0.2
- Themes are resource pack files in `assets/<namespace>/blocknet_themes/`. They can have a parent theme and set colors, the layout of the panel (header, body, footer, title, tabs, section titles) and offsets for the content of each sprite
- Sprites can be different for each type of setting: they are searched first in a folder named after the setting type
- `BlockNetConfigurable.getTheme()` chooses the theme of a block, `hasSidebar()` hides the tabs
- `BlockNetMenu`, registered with `RegisterBlockNetVisualsEvent.registerMenu`, adds footer buttons, widgets and custom drawing to the screen of a block
- `BlockNetIcon` can draw anything: textures, sprites, items, blocks in 3D (`BlockNetIcon.block`) or your own models. Icons know if they are hovered, selected or active
- `registerEnumIcons` shows an enum setting as icons
- `ColorSetting` takes a list of preset colors
