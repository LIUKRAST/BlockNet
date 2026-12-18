Changes
- Themes can change the size of the footer buttons and of the buttons in rows of icons, make the footer stick out of the right side of the panel, and draw the block of the menu next to it, like the menus of Create
- Settings use the whole width of the panel when they fit: the space of the scroll bar is only kept when it is shown

For developers
- New layout values: `footer.overhang`, `footer.button_size`, `footer.icon_margin`, `block` (`size`, `x`, `y`) and `icons` (`button_size`, `icon_margin`). See `BlockNetLayout`
- `BlockNetIconButton.setIconMargin` changes the space around the icon
- `BlockNetLayout` and `BlockNetLayout.Footer` have new components; their 0.2.0 constructors still work
