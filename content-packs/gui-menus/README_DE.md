# Pack `gui-menus` (Namespace `menus`)

Zwei grafische Menüs mit der GUI-Engine: ein Spielmodus-**Navigator** (3x2-Raster aus Karten, Detailansicht, Hilfeansicht) und ein **Cosmetics**-Menü
(Tabs, Karten, Aktivieren und Umbenennen mit nativem Texteingabe-Dialog). Die Texte sind deutsch und bleiben unverändert.
Die Texturen unter `assets/menus/textures/gui` sind erzeugte Pixelgrafik; die YAML-Dateien können frei bearbeitet werden.

```
/packsmith gui open menus:navigator
/packsmith gui open menus:cosmetics
/packsmith gui list
```

Zum Öffnen braucht man die Berechtigung `packsmith.command.gui` und die Menü-Berechtigung (siehe Packsmith-Dokumentation).
Spieler brauchen das erzeugte Resource-Pack, um die Bilder zu sehen.

Geprüft auf Paper 26.3 ohne Client: Beide Menüs laden mit dem Pack (`Loaded 10 item(s) from 3 pack(s)`, keine Problemzeilen) und das Resource-Pack wird gebaut.
**Nicht geprüft:** wie die Menüs auf einem echten Client aussehen (Ausrichtung, Skalierung, Einfärbung), Klicks, der Texteingabe-Dialog, Hover-Verhalten.
English version: [README.md](README.md).
