# Pack `gui-menus` (namespace `menus`)

Two graphical menus built with the GUI engine: a game mode **navigator** (3x2 grid of cards, detail view, help view) and a **cosmetics** menu
(tabs, cards, Activate and Rename with a native text input dialog). The texts are German and are kept as they are.
The textures under `assets/menus/textures/gui` are generated pixel art; the YAML files can be edited freely.

```
/packsmith gui open menus:navigator
/packsmith gui open menus:cosmetics
/packsmith gui list
```

Opening a menu needs the `packsmith.command.gui` permission and the menu permission (see the Packsmith documentation).
Players need the generated resource pack to see the pictures.

Checked on Paper 26.3 without a client: both menus load with the pack (`Loaded 10 item(s) from 3 pack(s)`, no problem lines) and the resource pack builds.
**Not checked:** how the menus look on a real client (alignment, scaling, tinting), clicks, the text input dialog, hover behaviour.
German version: [README_DE.md](README_DE.md).
