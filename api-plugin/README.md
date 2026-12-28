# PacksmithApiExample

A small Kotlin plugin that uses the Packsmith API as a third-party plugin would:

1. registers an inventory menu with the `guiSpec { }` Kotlin DSL (`api.guis().register(...)`),
2. registers a custom behaviour that a menu item runs,
3. opens native Paper dialogs (Dialog API) that contain pictures from the content pack `api-plugin-demo`.

| File | Content |
| --- | --- |
| `src/main/kotlin/.../ApiExamplePlugin.kt` | `onEnable`, the command `/apiexample`, the menu, the behaviour, `selftest` |
| `src/main/kotlin/.../ExampleDialogs.kt` | welcome dialog and settings dialog |
| `src/main/resources/plugin.yml` | `depend: [Packsmith]`, command and permission `packsmith.example.use` |

## Build

Requirements: JDK 25. This is a standalone Gradle project (Gradle 9.9.4 wrapper included).

1. Put the Packsmith API jar into `libs/` as `packsmith-api-<version>.jar` (see [libs/README.md](libs/README.md)); the default version is `0.1.0-SNAPSHOT`.
2. `./gradlew build` (on Windows `gradlew.bat build`).

Result: `build/libs/Packsmith-ApiExample-0.1.0.jar`. Compiled against Paper API `26.3.build.278-stable`. The plugin does **not** bundle Kotlin or the API:
both are `compileOnly` and come from the Packsmith plugin at runtime (`depend: [Packsmith]`). A second copy of the Kotlin standard library would break calls into the API.

## Install and run

Put the jar and the Packsmith jar into `plugins/`, copy `../content-packs/api-plugin-demo` to `plugins/Packsmith/packs/api-plugin-demo`, start Paper 26.3.

| Command | Result |
| --- | --- |
| `/apiexample menu` | opens the 3-row menu "API-Beispiel" |
| `/apiexample welcome` | opens the welcome dialog |
| `/apiexample settings` | opens the settings dialog (tab buttons switch the content) |
| `/apiexample selftest` | console safe; builds the menu and all dialogs, prints `apiexample selftest OK: ...` |
| `/apiexample <menu\|welcome\|settings> <player>` | opens it for another online player |

Permission `packsmith.example.use` (default: everybody).

## Checked and not checked

Checked on Paper 26.3 (build 278) without a client: the plugin builds, enables after Packsmith, `/apiexample selftest` prints
`menu registered=true, glyphs found=9/9`.
Not checked: how menu and dialogs look on a real client, the click callbacks, toggle/persist of the menu, Folia.
Limits of the Dialog API: no sidebar layout, no button colours, pictures are font glyphs (they need the resource pack). German version: [README_DE.md](README_DE.md).
