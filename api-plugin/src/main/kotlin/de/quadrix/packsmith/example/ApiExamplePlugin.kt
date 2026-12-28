package de.quadrix.packsmith.example

import de.quadrix.packsmith.api.PacksmithAPI
import de.quadrix.packsmith.api.behaviour.Behaviour
import de.quadrix.packsmith.api.behaviour.BehaviourFactory
import de.quadrix.packsmith.api.behaviour.BehaviourResult
import de.quadrix.packsmith.api.gui.GuiSpec
import de.quadrix.packsmith.api.gui.guiSpec
import de.quadrix.packsmith.api.gui.region
import de.quadrix.packsmith.api.gui.text
import de.quadrix.packsmith.api.gui.view
import de.quadrix.packsmith.api.registry.ContentId
import org.bukkit.command.Command
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player
import org.bukkit.plugin.java.JavaPlugin

/**
 * Smallest useful plugin that talks to Packsmith:
 *   1. registers an inventory menu with the `guiSpec { }` Kotlin DSL,
 *   2. shows native dialogs (see [ExampleDialogs]) that use pictures from a content pack.
 * The pictures live in the content pack `content-packs/api-plugin-demo` of the packsmith-examples repository (namespace `demo`); the menu needs no pack content.
 */
class ApiExamplePlugin : JavaPlugin() {
    // The menu's id: "<namespace>:<path>". Packsmith checks `packsmith.gui.apiexample.main.open` unless the spec turns that off.
    private val menuId = ContentId("apiexample", "main")

    override fun onEnable() {
        val api = PacksmithAPI.get()

        // (1) A menu built in code. Registration is validated like a YAML file and triggers an asynchronous Packsmith reload,
        //     so the menu can be opened a moment later, not in the same tick.
        api.guis().register(this, "api-plugin-demo", menuSpec())

        // (2) A custom behaviour type. Menu regions (and items, blocks ...) can run it by name, here to open a dialog.
        api.behaviours().register(this, "apiexample_welcome", BehaviourFactory {
            Behaviour { ctx ->
                // Open the dialog one tick after the click, so the menu's own click handling is finished before the screen changes.
                ctx.player?.scheduler?.runDelayed(this, { _ -> ExampleDialogs.welcome(ctx.player!!) }, null, 1L)
                BehaviourResult.CONTINUE
            }
        })

        getCommand("apiexample")!!.setExecutor { sender, _, _, args -> handle(sender, args) }
    }

    override fun onDisable() {
        // Packsmith does not remove registrations of a plugin that gets disabled, so do it here. On a server shutdown Packsmith
        // is going down as well and a reload would only fail, so skip it then.
        if (server.isStopping) return
        val api = PacksmithAPI.get()
        api.behaviours().unregisterAll(this)
        api.guis().unregisterAll(this)
    }

    /** The menu: three rows, three clickable items. `guiSpec` returns a plain data object, so building it never touches the server. */
    fun menuSpec(): GuiSpec = guiSpec(menuId.toString()) {
        rows(3)
        requirePermission(false)             // anybody may open it; otherwise the permission named above is required
        variable("sound", "true")            // a variable with a default value
        persist("sound")                     // ...that is saved per player and survives restarts
        view("main") {
            text("API-Beispiel", 8, 6) { color("#404040") }
            // Item 1: runs the built-in behaviour "message". Colours use MiniMessage.
            region {
                grid(2, 1); item("minecraft:book"); name("<yellow>Nachricht")
                lore("<gray>Schreibt eine Nachricht in den Chat.")
                behaviour("message", mapOf("text" to "<green>Hallo vom Beispiel-Plugin!"))
            }
            // Item 2: runs OUR behaviour from onEnable, which opens the welcome dialog.
            region {
                grid(4, 1); item("minecraft:ender_eye"); name("<aqua>Willkommens-Dialog")
                lore("<gray>Öffnet einen echten Minecraft-Dialog.")
                behaviour("apiexample_welcome")
            }
            // Item 3: toggles the variable. `state` swaps the tooltip while the condition "sound" holds.
            region {
                grid(6, 1); item("minecraft:note_block"); name("<red>Ton: aus"); lore("<gray>Klicken zum Umschalten (wird gespeichert).")
                state(listOf("sound"), "<green>Ton: an", "<gray>Klicken zum Umschalten (wird gespeichert).")
                toggle("sound")
            }
        }
    }

    private fun handle(sender: CommandSender, args: Array<String>): Boolean {
        val sub = args.firstOrNull()?.lowercase() ?: return false
        if (sub == "selftest") { sender.sendMessage(selfTest()); return true }   // console safe, used by the runtime test
        // `/apiexample <menu|welcome|settings> [player]`: the console (or an operator) can open it for somebody else.
        val target = args.getOrNull(1)?.let { server.getPlayerExact(it) } ?: sender as? Player
        val player = target ?: run { sender.sendMessage("Nur für Spieler: /apiexample $sub <Spieler>"); return true }
        when (sub) {
            "menu" -> if (!PacksmithAPI.get().guis().open(player, menuId)) player.sendMessage("Das Menü wird noch geladen, versuche es gleich noch einmal.")
            "welcome" -> ExampleDialogs.welcome(player)
            "settings" -> ExampleDialogs.settings(player, "overview")
            else -> return false
        }
        return true
    }

    /** Builds everything without a player and reports what it found; a failure throws and is shown as an error. */
    private fun selfTest(): String {
        val api = PacksmithAPI.get()
        menuSpec()                                              // the DSL produces a valid structure
        ExampleDialogs.welcomeDialog(api)                       // the Paper dialogs can be built
        ExampleDialogs.TABS.forEach { ExampleDialogs.settingsDialog(api, it.id) }
        val registered = menuId in api.guis().ids()
        val glyphs = ExampleDialogs.GLYPHS.count { api.fonts().component(ContentId("demo", it)) != null }
        return "apiexample selftest OK: menu registered=$registered, glyphs found=$glyphs/${ExampleDialogs.GLYPHS.size}"
    }
}
