# test-network

Ein lokales Docker-Netzwerk zum Ausprobieren von Packsmith: ein Velocity-Proxy (Packsmith Relay) und drei Paper-Backends (Packsmith Engine): `lobby`,
`survival` und `test`. Es ist nur für den eigenen Rechner gedacht. English version: [README.md](README.md).

| Server | An den Client gesendete Packs |
| --- | --- |
| lobby | `network-base` (gemeinsam) + `lobby` |
| survival | `network-base` (gemeinsam, byte-identisch zu dem der Lobby) + `survival` |
| test | nur `test` |

Die Lobby lädt außerdem die Content-Packs `example`, `gui-menus` und `api-plugin-demo` aus diesem Repository (die Engine liest sie, sie gehören aber zu keinem
Layer und landen daher im letzten Pack), das Beispiel-Plugin aus [`../api-plugin`](../api-plugin) (wenn du es gebaut hast) und bis zu drei eigene Packs
(siehe [Eigene Packs](#eigene-packs)).

## Voraussetzungen

- Docker mit Compose v2 (`docker compose`).
- Die Packsmith-Jars `Packsmith-Paper-<Version>.jar` und `Packsmith-Velocity-<Version>.jar`. Sie sind **nicht** Teil dieses Repositorys.
- Die [Minecraft-EULA](https://aka.ms/MinecraftEULA) musst du selbst lesen und akzeptieren; das Netzwerk startet nur mit `MINECRAFT_EULA=TRUE` in `.env`.
- Optional: das Jar des Beispiel-Plugins (`../api-plugin/build/libs/Packsmith-ApiExample-*.jar`, siehe [../api-plugin/README_DE.md](../api-plugin/README_DE.md)).
- Bash für `prepare.sh` und `smoke.sh`. Ohne bash (reines Windows) nimmst du `prepare.ps1`; `smoke.sh` braucht Git Bash oder WSL.

## Starten

1. Beide Packsmith-Jars nach `runtime/plugins/` legen (Ordner anlegen oder das Prepare-Skript einmal laufen lassen und danach kopieren). Alternativ die Pfade übergeben:
   `./prepare.sh <paper.jar> <velocity.jar>`, in PowerShell `.\prepare.ps1 -PaperJar <Pfad> -VelocityJar <Pfad>`.
2. Prepare-Skript ausführen:

   ```
   ./prepare.sh          # Linux, macOS, Git Bash, WSL
   ```

   ```powershell
   .\prepare.ps1         # Windows PowerShell, ohne bash
   ```

   Es lässt das Paper-Jar in `runtime/plugins` (survival, test) und `runtime/lobby-plugins` (Lobby, zusammen mit dem Beispiel-Plugin), verschiebt das Velocity-Jar nach
   `runtime/velocity/plugins`, schreibt das Forwarding-Secret und je Server eine `paper-global.yml`, legt alle Ordner an (damit Docker nie ein Verzeichnis
   anlegt, wo eine Datei erwartet wird) und schreibt `.env` mit dem Wert der Umgebungsvariable `MINECRAFT_EULA`, falls es `.env` noch nicht gibt.
   Ist die Variable nicht gesetzt, wird `.env` aus `.env.example` kopiert; setze dann `MINECRAFT_EULA=TRUE` selbst.
3. `docker compose up` (mit `-d` im Hintergrund). Der erste Start lädt Paper herunter und dauert einige Minuten: Drei Server bauen gleichzeitig ihre Packs, deshalb
   erlaubt der Health-Check bis zu 10 Minuten.
4. Optional, in einer zweiten Shell, sobald alles gesund ist: `./smoke.sh`.
5. Einen Minecraft-Client mit `localhost:25577` verbinden.

Stoppen mit `docker compose down` (oder Strg+C). Der Proxy lauscht nur auf `127.0.0.1` und läuft im Offline-Modus ohne Kontenprüfung.
**Ändere das nicht** und mache das Netzwerk nicht von außen erreichbar; es ist für lokale Tests.

## Daten, Zurücksetzen und Jars aktualisieren

Jedes Serververzeichnis ist ein normaler Ordner auf dem Host: `runtime/<server>/data` (Konfiguration, Plugins, Packs, Welt) und `runtime/velocity`. Für einen
frischen Server `docker compose down`, den Ordner `runtime/<server>/data` löschen und neu starten. Alles zurücksetzen: den Ordner `runtime` komplett löschen
(das Forwarding-Secret erzeugt das Prepare-Skript dann neu).

Nach dem Bauen neuer Packsmith-Jars: das Prepare-Skript mit den neuen Jars erneut ausführen (es ersetzt die alten) und
`docker compose up -d --force-recreate`.

## Operator-Rechte und Befehle

Die Server laufen im Offline-Modus. Mach dich über die Server-Konsole zum Operator (der Name ist dein Spielername):

```
docker compose exec lobby rcon-cli op <name>
```

Danach zum Beispiel im Spiel: `/packsmith give <name> example:ruby_block`, `/packsmith entity spawn example:ruby_golem`,
`/packsmith gui open menus:navigator`, `/apiexample menu`, `/apiexample welcome`, `/apiexample settings`. Befehle gehen auch vom Host aus:
`docker compose exec lobby rcon-cli packsmith list`. Auf der Proxy-Konsole: `/packsmithproxy status`, `/packsmithproxy inspect <Spieler>`.

## Eigene Packs

Die Lobby hat drei Plätze für eigene Packs, zum Beispiel eines, das du gekauft hast oder entwickelst. Kopiere das Pack so, dass `pack.yml` direkt im Platz-Ordner liegt,
und erzeuge die Lobby neu:

```
cp -r /pfad/zu/meinem-pack/. extra-packs/1/
docker compose up -d --force-recreate lobby
```

```powershell
Copy-Item C:\pfad\zu\meinem-pack\* extra-packs\1\ -Recurse -Force
docker compose up -d --force-recreate lobby
```

Die Plätze sind `extra-packs/1`, `extra-packs/2` und `extra-packs/3` (im Container schreibgeschützt; das Prepare-Skript legt sie an). Ein leerer Platz wird ignoriert.
`extra-packs/` wird von git nicht verfolgt.

## Szenarien (manuell, brauchen einen Client)

1. **Erster Beitritt** (Lobby): Der Client lädt `network-base` und `lobby`.
2. **Lobby zu Survival**: `network-base` hat dieselbe UUID und SHA-1, wird also nicht erneut geladen; der Lobby-Layer wird nach der Gnadenfrist entfernt
   (`remove-unused: true`), der Survival-Layer wird geladen.
3. **Survival zu Test**: Beide vorherigen Layer werden entfernt, `test` wird geladen.
4. **Erneuter Beitritt**: Es wird nichts erneut geladen, solange der Client-Cache gültig ist.

## Was geprüft wurde, und die Grenzen

Geprüft (Docker 29.10 mit Compose, `itzg/minecraft-server:java25` mit Paper 26.3 Build 278, `itzg/mc-proxy:java25` mit Velocity 4.4.1, Packsmith
0.1.0-SNAPSHOT): `docker compose config` akzeptiert die Datei; `prepare.sh` bereitet die Ordner vor; alle vier Container wurden gesund; die Lobby lud 13 Items aus 5 Packs,
Survival 2 Items aus 2 Packs, Test 1 Item aus 1 Pack; das Relay lud auf dem Proxy; `smoke.sh` lief durch (Packs per HTTP ausgeliefert, 404 für einen unbekannten Hash,
identische Base-Pack-Datei auf Lobby und Survival); `/apiexample selftest` antwortete mit `OK`; `rcon-cli op` funktionierte; ein Pack in `extra-packs/1` wurde nach dem Neuerzeugen der Lobby geladen.

**Nicht geprüft:**

- Es verband sich kein Minecraft-Client: Forwarding, Pack-Auslieferung an einen Client, die Relay-Deduplizierung bei einem echten Beitritt und alles zum Aussehen der Inhalte sind ungetestet.
- `prepare.ps1` wurde nicht ausgeführt (beim Schreiben stand keine PowerShell zur Verfügung); ebenso die PowerShell-Zeilen für die eigenen Packs.
- Andere Docker-Versionen, andere Image-Tags und andere Minecraft-Versionen als die Standardwerte.

Das Netzwerk ist nur lokal: Offline-Modus, keine Authentifizierung, Ports an `127.0.0.1` gebunden. Es ist keine Vorlage für einen öffentlichen Server.
Überschreibungen (Tags, Version) gehören in `.env`: `MC_VERSION`, `MC_IMAGE_TAG`, `PROXY_IMAGE_TAG`.
