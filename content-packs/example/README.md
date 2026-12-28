# Pack `example` (namespace `example`)

A small ruby set that uses most content types of Packsmith. Copy this folder to `plugins/Packsmith/packs/example`.

| File | Content |
| --- | --- |
| `items/items.yml` | `ruby`, `ruby_sword`, `ruby_apple` (food), `ruby_helmet`, `ruby_chestplate` (with worn layers under `assets/example/textures/entity/equipment`), `golem_summoner` |
| `blocks/blocks.yml` | `ruby_block`, `ruby_pillar` (different top and side textures) |
| `furniture/furniture.yml` | `ruby_chair` (with its own model) |
| `entities/entities.yml` | `ruby_golem` (iron golem base, bone models and animations under `assets/example/models/entity/ruby_golem`) |
| `recipes/recipes.yml` | sword, smelting, block and pillar recipes, chair, summoner |
| `sets/sets.yml` | the ruby armor set bonus (two pieces) |
| `guis/guis.yml` | the menu `example:shop` |
| `huds/huds.yml`, `fonts/glyphs.yml` | health HUD built from the heart glyphs |
| `sounds/sounds.yml` | `ruby_hit` (points to a vanilla sound file) |
| `worldgen/worldgen.yml` | ore feature `ruby_deposit` and structure `ruby_shrine` |

## Try it

```
/packsmith give <player> example:ruby_sword
/packsmith give <player> example:ruby_chestplate
/packsmith give <player> example:golem_summoner
/packsmith entity spawn example:ruby_golem
/packsmith gui open example:shop
/packsmith hud toggle example:health
```

## Checked and not checked

Checked on Paper 26.3: the pack loads together with the other example packs (`Loaded 10 item(s) from 3 pack(s)`, no problem lines) and the resource pack builds.
Not checked: how the models, armor layers, golem animations, glyphs and HUD look on a client, interaction with furniture and entities, world generation results.
German version: [README_DE.md](README_DE.md).
