# packsmith-examples

Basic, generic examples for **Packsmith**, a Minecraft content engine (Paper plugin and API). They show creators how to write content packs
and how a separate plugin uses the Packsmith API. Packsmith itself is a separate product; this repository contains only examples.
For the full reference (content types, commands, API) see the Packsmith documentation. German version: [README_DE.md](README_DE.md).

## Contents

| Path | What it is |
| --- | --- |
| [`content-packs/example`](content-packs/example) | Ruby set: items, sword and armor with worn layers, food, block, pillar, chair (furniture), golem entity with model and animations, summoner item, recipes, HUD with heart glyphs, a menu, equipment set, sound, world generation |
| [`content-packs/gui-menus`](content-packs/gui-menus) | Two graphical menus built with the GUI engine: game mode navigator and cosmetics (German texts) |
| [`content-packs/api-plugin-demo`](content-packs/api-plugin-demo) | Pictures (glyphs) and one item for the example plugin |
| [`test-network`](test-network) | Local Docker network (Velocity proxy and three Paper backends) for trying packs and the Packsmith Relay; needs the Packsmith jars |
| [`api-plugin`](api-plugin) | `PacksmithApiExample`: a small Kotlin plugin that registers a menu through the Packsmith API and opens native Paper dialogs |

All textures are original pixel art made for these examples.

## Try a content pack

1. Install Packsmith on a Paper 26.3 server (see the Packsmith documentation).
2. Copy a pack folder, for example `content-packs/example`, into `plugins/Packsmith/packs/` (so that `plugins/Packsmith/packs/example/pack.yml` exists).
3. Start the server or run `/packsmith reload`. The log shows `Loaded N item(s) from M pack(s)`.

Each pack folder has its own README with the commands to try.

## Build and install the example plugin

Requirements: JDK 25 and the Packsmith API jar (not included in this repository).

```
cd api-plugin
# put packsmith-api-<version>.jar into libs/ (see libs/README.md)
./gradlew build
```

The plugin jar is `api-plugin/build/libs/Packsmith-ApiExample-0.1.0.jar`. Put it into `plugins/` next to the Packsmith jar and copy
`content-packs/api-plugin-demo` into `plugins/Packsmith/packs/`. Details: [api-plugin/README.md](api-plugin/README.md).

## What was checked

On a real Paper 26.3 server (build 278), offline, without a Minecraft client: the three packs together load without problem messages
(`Loaded 10 item(s) from 3 pack(s)`), the resource pack builds, the plugin builds and enables after Packsmith, and `/apiexample selftest`
prints `apiexample selftest OK: menu registered=true, glyphs found=9/9`.

**Not checked:** how anything looks on a real client (models, animations, fonts, menus, dialogs), clicks in menus and dialogs, and other server versions.

## License

MIT, see [LICENSE](LICENSE).
