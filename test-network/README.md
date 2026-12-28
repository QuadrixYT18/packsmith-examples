# test-network

A local Docker network for trying Packsmith: one Velocity proxy (Packsmith Relay) and three Paper backends (Packsmith Engine): `lobby`,
`survival` and `test`. It is meant for your own computer only. German version: [README_DE.md](README_DE.md).

| Server | Packs sent to the client |
| --- | --- |
| lobby | `network-base` (shared) + `lobby` |
| survival | `network-base` (shared, byte-identical to lobby's) + `survival` |
| test | `test` only |

The lobby also loads the content packs `example`, `gui-menus` and `api-plugin-demo` from this repository (they are read by the Engine, but are not
part of a layer, so they end up in the last pack), the example plugin from [`../api-plugin`](../api-plugin) (if you built it) and up to three
packs of your own (see [Extra packs](#extra-packs)).

## Requirements

- Docker with Compose v2 (`docker compose`).
- The Packsmith jars `Packsmith-Paper-<version>.jar` and `Packsmith-Velocity-<version>.jar`. They are **not** part of this repository.
- You must read and accept the [Minecraft EULA](https://aka.ms/MinecraftEULA) yourself; the network starts only with `MINECRAFT_EULA=TRUE` in `.env`.
- Optional: the example plugin jar (`../api-plugin/build/libs/Packsmith-ApiExample-*.jar`, see [../api-plugin/README.md](../api-plugin/README.md)).
- Bash for `prepare.sh` and `smoke.sh`. Without bash (plain Windows) use `prepare.ps1` instead; `smoke.sh` needs Git Bash or WSL.

## Start

1. Put both Packsmith jars into `runtime/plugins/` (create the folder, or run the prepare script once and copy them afterwards). Alternatively pass the paths:
   `./prepare.sh <paper.jar> <velocity.jar>`, in PowerShell `.\prepare.ps1 -PaperJar <path> -VelocityJar <path>`.
2. Run the prepare script:

   ```
   ./prepare.sh          # Linux, macOS, Git Bash, WSL
   ```

   ```powershell
   .\prepare.ps1         # Windows PowerShell, no bash needed
   ```

   It keeps the Paper jar in `runtime/plugins` (survival, test) and `runtime/lobby-plugins` (lobby, together with the example plugin), moves the Velocity jar to
   `runtime/velocity/plugins`, writes the forwarding secret and one `paper-global.yml` per server, creates all folders (so that Docker never creates a
   directory where a file is expected) and writes `.env` with the value of the environment variable `MINECRAFT_EULA` if `.env` does not exist yet.
   If the variable is not set, `.env` is copied from `.env.example`; set `MINECRAFT_EULA=TRUE` in it yourself.
3. `docker compose up` (add `-d` to run in the background). The first start downloads Paper and takes a few minutes: three servers build their packs at
   once, so the health check allows up to 10 minutes.
4. Optional, in a second shell once everything is healthy: `./smoke.sh`.
5. Connect a Minecraft client to `localhost:25577`.

Stop with `docker compose down` (or Ctrl+C). The proxy listens on `127.0.0.1` only and runs in offline mode, without account verification.
**Do not change that** and do not expose the network; it is for local testing.

## Data, reset and updating the jars

Every server directory is a normal folder on the host: `runtime/<server>/data` (configuration, plugins, packs, world) and `runtime/velocity`. To start a
server from scratch, run `docker compose down`, delete its `runtime/<server>/data` folder and start again. Delete `runtime` completely to reset everything
(the forwarding secret is then created again by the prepare script).

After building new Packsmith jars: run the prepare script again with the new jars (it replaces the old ones) and
`docker compose up -d --force-recreate`.

## Operator rights and commands

Servers run in offline mode. Make yourself operator through the server console (the name is your player name):

```
docker compose exec lobby rcon-cli op <name>
```

Then, for example, in game: `/packsmith give <name> example:ruby_block`, `/packsmith entity spawn example:ruby_golem`,
`/packsmith gui open menus:navigator`, `/apiexample menu`, `/apiexample welcome`, `/apiexample settings`. Commands can also be sent from the host:
`docker compose exec lobby rcon-cli packsmith list`. On the proxy console: `/packsmithproxy status`, `/packsmithproxy inspect <player>`.

## Extra packs

The lobby has three slots for packs of your own, for example one you bought or are developing. Copy the pack so that `pack.yml` is directly inside the slot
folder, then recreate the lobby:

```
cp -r /path/to/my-pack/. extra-packs/1/
docker compose up -d --force-recreate lobby
```

```powershell
Copy-Item C:\path\to\my-pack\* extra-packs\1\ -Recurse -Force
docker compose up -d --force-recreate lobby
```

The slots are `extra-packs/1`, `extra-packs/2` and `extra-packs/3` (read-only inside the container; the prepare script creates them). An empty slot is ignored.
`extra-packs/` is not tracked by git.

## Scenarios (manual, need a client)

1. **First join** (lobby): the client downloads `network-base` and `lobby`.
2. **lobby to survival**: `network-base` has the same UUID and SHA-1, so it is not downloaded again; the lobby layer is removed after the grace period
   (`remove-unused: true`), the survival layer is downloaded.
3. **survival to test**: both previous layers are removed, `test` is downloaded.
4. **Rejoin**: nothing is downloaded again as long as the client cache is valid.

## What was checked, and the limits

Checked (Docker 29.10 with Compose, `itzg/minecraft-server:java25` with Paper 26.3 build 278, `itzg/mc-proxy:java25` with Velocity 4.4.1, Packsmith
0.1.0-SNAPSHOT): `docker compose config` accepts the file; `prepare.sh` prepares the folders; all four containers became healthy; the lobby loaded 13 items from 5 packs,
survival 2 items from 2 packs, test 1 item from 1 pack; the Relay loaded on the proxy; `smoke.sh` passed (packs served over HTTP, 404 for an unknown hash,
identical base pack file on lobby and survival); `/apiexample selftest` answered `OK`; `rcon-cli op` worked; a pack in `extra-packs/1` was loaded after recreating the lobby.

**Not checked:**

- No Minecraft client connected: forwarding, pack delivery to a client, the Relay's deduplication in a live join and everything about how content looks are untested.
- `prepare.ps1` was not run (no PowerShell was available when it was written); the PowerShell lines for the extra packs likewise.
- Other Docker versions, other image tags and other Minecraft versions than the defaults.

The network is local only: offline mode, no authentication, ports bound to `127.0.0.1`. It is not a template for a public server.
Overrides (tags, version) go into `.env`: `MC_VERSION`, `MC_IMAGE_TAG`, `PROXY_IMAGE_TAG`.
