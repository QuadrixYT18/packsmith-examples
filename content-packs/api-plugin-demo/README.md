# Pack `api-plugin-demo` (namespace `demo`)

Pictures for the example plugin in [`../../api-plugin`](../../api-plugin): nine glyphs (a 216 x 36 lobby banner, a mascot, seven 16 x 16 icons; see `fonts/glyphs.yml`)
and the item `demo:allay_helper`. The plugin shows the glyphs inside native Paper dialogs. Original pixel art.

Copy this folder to `plugins/Packsmith/packs/api-plugin-demo`, install the example plugin and try:

```
/apiexample menu
/apiexample welcome
/apiexample settings
/apiexample selftest
```

The pack must be loaded: without it Packsmith rejects the plugin's menu (logged as an error) and the dialogs show their text without pictures.
Checked on Paper 26.3 without a client: `/apiexample selftest` finds all 9 glyphs. **Not checked:** how the pictures look in dialogs on a real client.
German version: [README_DE.md](README_DE.md).
