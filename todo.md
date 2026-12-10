# TODO

- [ ] Fix a typo in an error name. When a player tries to change a block's settings without permission, the game sends back `block.forbitten`. It should be `block.forbidden`, like the one used when they can't open the screen. It's in `BlockNetNetworking.kt`, in the part that saves the settings.
