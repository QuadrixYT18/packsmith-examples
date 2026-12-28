# Pack `api-plugin-demo` (Namespace `demo`)

Bilder für das Beispiel-Plugin in [`../../api-plugin`](../../api-plugin): neun Glyphen (ein Lobby-Banner mit 216 x 36, ein Maskottchen, sieben Icons mit 16 x 16; siehe `fonts/glyphs.yml`)
und das Item `demo:allay_helper`. Das Plugin zeigt die Glyphen in nativen Paper-Dialogen. Eigene Pixelgrafik.

Diesen Ordner nach `plugins/Packsmith/packs/api-plugin-demo` kopieren, das Beispiel-Plugin installieren und ausprobieren:

```
/apiexample menu
/apiexample welcome
/apiexample settings
/apiexample selftest
```

Das Pack muss geladen sein: Ohne es lehnt Packsmith das Menü des Plugins ab (als Fehler geloggt) und die Dialoge zeigen ihren Text ohne Bilder.
Geprüft auf Paper 26.3 ohne Client: `/apiexample selftest` findet alle 9 Glyphen. **Nicht geprüft:** wie die Bilder in Dialogen auf einem echten Client aussehen.
English version: [README.md](README.md).
