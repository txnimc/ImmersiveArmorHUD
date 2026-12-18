# Immersive Armor HUD

![banner](banner.png)

Adds information about your armor's durability to the hotbar in a vanilla friendly way.

A row of small icons above the health bar shows each armor piece you are wearing, drawn in the armor's own material.
Once a piece is below half of its durability a bar appears under its icon: orange, then red.

- Icons for the vanilla armors and the elytra, the Aether armors, Create's diving gear and cardboard armor, and a few
  more. Any other armor gets the iron icons.
- Left side (above the hearts) or right side (above the food), with an offset: `config/immersivearmorhud-client.toml`.
- On NeoForge and Forge the row takes its place in the loader's HUD layout, so other HUD mods stack with it.
- Client side only.

## Requirements

| | |
|---|---|
| Minecraft | 26.4.1, 26.1.2, 1.21.1 (Fabric, NeoForge), 1.20.1 (Fabric, Forge) |
| Required | [TxniLib](https://modrinth.com/mod/txnilib) 2.0, Fabric API on Fabric |

## For modpack and resource pack authors

Which icons an armor gets is read from resource packs: `assets/<any namespace>/armor_hud/<anything>.json`.

```json
{
  "textures": {
    "mymod:ruby": "mypack:ruby",
    "othermod:steel": "immersivearmorhud:iron"
  }
}
```

The key is a part of the item id: `mymod:ruby` matches `mymod:ruby_helmet`, `mymod:ruby_chestplate` and so on. When
several keys match, the longest wins. The value is a sprite: `mypack:ruby` is the image
`assets/mypack/textures/gui/sprites/ruby.png`, 33x9 pixels, with four 8x8 icons side by side (helmet, chestplate,
leggings, boots). The built-in list is
[default.json](src/main/resources/assets/immersivearmorhud/armor_hud/default.json); a file with the same key replaces
that entry.

## Building

`./gradlew dist` builds every target into `dist/`.

## License

[ol1v3's MMC License](LICENSE.md). Thanks to PINPAL for the Create icons.
