# packsmith-examples

Einfache, allgemeine Beispiele für **Packsmith**, eine Minecraft-Content-Engine (Paper-Plugin und API). Sie zeigen Entwicklern, wie man Content-Packs
schreibt und wie ein eigenes Plugin die Packsmith-API nutzt. Packsmith selbst ist ein eigenes Produkt; dieses Repository enthält nur Beispiele.
Die vollständige Referenz (Content-Typen, Befehle, API) steht in der Packsmith-Dokumentation. English version: [README.md](README.md).

## Inhalt

| Pfad | Was es ist |
| --- | --- |
| [`content-packs/example`](content-packs/example) | Rubin-Set: Items, Schwert und Rüstung mit getragenen Ebenen, Essen, Block, Säule, Stuhl (Möbel), Golem-Entity mit Modell und Animationen, Beschwörer-Item, Rezepte, HUD mit Herz-Glyphen, ein Menü, Ausrüstungsset, Sound, Weltgenerierung |
| [`content-packs/gui-menus`](content-packs/gui-menus) | Zwei grafische Menüs mit der GUI-Engine: Spielmodus-Navigator und Cosmetics (deutsche Texte) |
| [`content-packs/api-plugin-demo`](content-packs/api-plugin-demo) | Bilder (Glyphen) und ein Item für das Beispiel-Plugin |
| [`api-plugin`](api-plugin) | `PacksmithApiExample`: ein kleines Kotlin-Plugin, das über die Packsmith-API ein Menü registriert und native Paper-Dialoge öffnet |
| [`test-network`](test-network) | Lokales Docker-Netzwerk (Velocity-Proxy und drei Paper-Backends) zum Ausprobieren von Packs und des Packsmith Relay; braucht die Packsmith-Jars |

Alle Texturen sind eigene Pixelgrafik, die für diese Beispiele angelegt wurde.

## Ein Content-Pack ausprobieren

1. Packsmith auf einem Paper-26.3-Server installieren (siehe Packsmith-Dokumentation).
2. Einen Pack-Ordner, z. B. `content-packs/example`, nach `plugins/Packsmith/packs/` kopieren (danach existiert `plugins/Packsmith/packs/example/pack.yml`).
3. Server starten oder `/packsmith reload` ausführen. Das Log zeigt `Loaded N item(s) from M pack(s)`.

Jeder Pack-Ordner hat eine eigene README mit den Befehlen zum Ausprobieren.

## Beispiel-Plugin bauen und installieren

Voraussetzungen: JDK 25 und die Packsmith-API-Jar (nicht in diesem Repository enthalten).

```
cd api-plugin
# packsmith-api-<version>.jar nach libs/ legen (siehe libs/README.md)
./gradlew build
```

Die Plugin-Jar liegt unter `api-plugin/build/libs/Packsmith-ApiExample-0.1.0.jar`. Sie kommt zusammen mit der Packsmith-Jar nach `plugins/`;
`content-packs/api-plugin-demo` wird nach `plugins/Packsmith/packs/` kopiert. Details: [api-plugin/README_DE.md](api-plugin/README_DE.md).

## Was geprüft wurde

Auf einem echten Paper-26.3-Server (Build 278), offline, ohne Minecraft-Client: Die drei Packs laden zusammen ohne Problemmeldungen
(`Loaded 10 item(s) from 3 pack(s)`), das Resource-Pack wird gebaut, das Plugin baut und startet nach Packsmith, und `/apiexample selftest`
gibt `apiexample selftest OK: menu registered=true, glyphs found=9/9` aus.

**Nicht geprüft:** wie etwas auf einem echten Client aussieht (Modelle, Animationen, Schriften, Menüs, Dialoge), Klicks in Menüs und Dialogen sowie andere Server-Versionen.

## Lizenz

MIT, siehe [LICENSE](LICENSE).
