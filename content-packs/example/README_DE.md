# Pack `example` (Namespace `example`)

Ein kleines Rubin-Set, das die meisten Content-Typen von Packsmith nutzt. Diesen Ordner nach `plugins/Packsmith/packs/example` kopieren.

| Datei | Inhalt |
| --- | --- |
| `items/items.yml` | `ruby`, `ruby_sword`, `ruby_apple` (Essen), `ruby_helmet`, `ruby_chestplate` (mit getragenen Ebenen unter `assets/example/textures/entity/equipment`), `golem_summoner` |
| `blocks/blocks.yml` | `ruby_block`, `ruby_pillar` (unterschiedliche Ober- und Seitentextur) |
| `furniture/furniture.yml` | `ruby_chair` (mit eigenem Modell) |
| `entities/entities.yml` | `ruby_golem` (Eisengolem als Basis, Knochenmodelle und Animationen unter `assets/example/models/entity/ruby_golem`) |
| `recipes/recipes.yml` | Rezepte für Schwert, Schmelzen, Block und Säule, Stuhl, Beschwörer |
| `sets/sets.yml` | Set-Bonus der Rubinrüstung (zwei Teile) |
| `guis/guis.yml` | das Menü `example:shop` |
| `huds/huds.yml`, `fonts/glyphs.yml` | Lebens-HUD aus den Herz-Glyphen |
| `sounds/sounds.yml` | `ruby_hit` (verweist auf eine Vanilla-Sounddatei) |
| `worldgen/worldgen.yml` | Erz-Feature `ruby_deposit` und Struktur `ruby_shrine` |

## Ausprobieren

```
/packsmith give <Spieler> example:ruby_sword
/packsmith give <Spieler> example:ruby_chestplate
/packsmith give <Spieler> example:golem_summoner
/packsmith entity spawn example:ruby_golem
/packsmith gui open example:shop
/packsmith hud toggle example:health
```

## Geprüft und nicht geprüft

Geprüft auf Paper 26.3: Das Pack lädt zusammen mit den anderen Beispiel-Packs (`Loaded 10 item(s) from 3 pack(s)`, keine Problemzeilen) und das Resource-Pack wird gebaut.
Nicht geprüft: wie Modelle, Rüstungsebenen, Golem-Animationen, Glyphen und HUD auf einem Client aussehen, Interaktion mit Möbeln und Entities, Ergebnisse der Weltgenerierung.
English version: [README.md](README.md).
