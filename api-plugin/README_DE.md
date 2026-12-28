# PacksmithApiExample

Ein kleines Kotlin-Plugin, das die Packsmith-API so nutzt, wie es ein Fremd-Plugin tut:

1. registriert ein Inventar-Menü mit der Kotlin-DSL `guiSpec { }` (`api.guis().register(...)`),
2. registriert ein eigenes Behaviour, das ein Menü-Item ausführt,
3. öffnet native Paper-Dialoge (Dialog-API) mit Bildern aus dem Content-Pack `api-plugin-demo`.

| Datei | Inhalt |
| --- | --- |
| `src/main/kotlin/.../ApiExamplePlugin.kt` | `onEnable`, der Befehl `/apiexample`, das Menü, das Behaviour, `selftest` |
| `src/main/kotlin/.../ExampleDialogs.kt` | Willkommens- und Einstellungsdialog |
| `src/main/resources/plugin.yml` | `depend: [Packsmith]`, Befehl und Berechtigung `packsmith.example.use` |

## Bauen

Voraussetzung: JDK 25. Eigenständiges Gradle-Projekt (Gradle-9.9.4-Wrapper liegt bei).

1. Die Packsmith-API-Jar als `packsmith-api-<version>.jar` nach `libs/` legen (siehe [libs/README.md](libs/README.md)); Standardversion ist `0.1.0-SNAPSHOT`.
2. `./gradlew build` (unter Windows `gradlew.bat build`).

Ergebnis: `build/libs/Packsmith-ApiExample-0.1.0.jar`. Kompiliert gegen die Paper-API `26.3.build.278-stable`. Das Plugin bündelt **weder** Kotlin **noch** die API:
beides ist `compileOnly` und kommt zur Laufzeit vom Packsmith-Plugin (`depend: [Packsmith]`). Eine zweite Kopie der Kotlin-Standardbibliothek würde Aufrufe in die API zerstören.

## Installieren und starten

Jar und Packsmith-Jar nach `plugins/` legen, `../content-packs/api-plugin-demo` nach `plugins/Packsmith/packs/api-plugin-demo` kopieren, Paper 26.3 starten.

| Befehl | Ergebnis |
| --- | --- |
| `/apiexample menu` | öffnet das dreizeilige Menü „API-Beispiel“ |
| `/apiexample welcome` | öffnet den Willkommensdialog |
| `/apiexample settings` | öffnet den Einstellungsdialog (die Tab-Buttons wechseln den Inhalt) |
| `/apiexample selftest` | konsolentauglich; baut Menü und alle Dialoge, gibt `apiexample selftest OK: ...` aus |
| `/apiexample <menu\|welcome\|settings> <Spieler>` | öffnet es für einen anderen Online-Spieler |

Berechtigung `packsmith.example.use` (Standard: alle).

## Geprüft und nicht geprüft

Geprüft auf Paper 26.3 (Build 278) ohne Client: Das Plugin baut, startet nach Packsmith, `/apiexample selftest` gibt
`menu registered=true, glyphs found=9/9` aus.
Nicht geprüft: wie Menü und Dialoge auf einem echten Client aussehen, die Klick-Callbacks, Toggle/Persist des Menüs, Folia.
Grenzen der Dialog-API: kein Seitenleisten-Layout, keine Button-Farben, Bilder sind Schrift-Glyphen (sie brauchen das Resource-Pack). English version: [README.md](README.md).
