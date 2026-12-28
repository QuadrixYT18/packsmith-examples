package de.quadrix.packsmith.example

import de.quadrix.packsmith.api.PacksmithAPI
import de.quadrix.packsmith.api.registry.ContentId
import io.papermc.paper.dialog.Dialog
import io.papermc.paper.registry.data.dialog.ActionButton
import io.papermc.paper.registry.data.dialog.DialogBase
import io.papermc.paper.registry.data.dialog.action.DialogAction
import io.papermc.paper.registry.data.dialog.body.DialogBody
import io.papermc.paper.registry.data.dialog.type.DialogType
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.event.ClickCallback
import net.kyori.adventure.text.format.NamedTextColor
import net.kyori.adventure.text.format.TextDecoration
import org.bukkit.entity.Player
import org.bukkit.plugin.java.JavaPlugin
import java.time.Duration

/**
 * Native Minecraft dialogs (Paper's Dialog API) with pictures from a Packsmith content pack.
 *
 * How a picture gets into a dialog: the pack declares it in `fonts/glyphs.yml`; Packsmith turns it into a font character and
 * `fonts().component(id)` returns a Component that shows it. Put that Component into any text of the dialog (body, button
 * label, title). The player sees the picture once the resource pack is loaded; without it the client shows an empty box.
 */
object ExampleDialogs {
    /** All glyph ids this example uses (the content pack `api-plugin-demo` has the namespace `demo`). */
    val GLYPHS = listOf("banner_lobby", "icon_allay", "icon_gear", "icon_sun", "icon_people", "icon_bell", "icon_wings", "icon_eye", "icon_globe")

    class Row(val icon: String, val text: String)
    class Tab(val id: String, val label: String, val icon: String, val rows: List<Row>)

    /** What the settings dialog shows. Plain data, so adding a tab means adding one line. */
    val TABS = listOf(
        Tab("overview", "Übersicht", "icon_gear", listOf(Row("icon_sun", "Einstellungen > Allgemein"), Row("icon_people", "Einstellungen > Soziales"), Row("icon_bell", "Benachrichtigungen & Rechte"), Row("icon_wings", "Einstellungen > Bewegung"), Row("icon_eye", "Einstellungen > Sichtbarkeit"))),
        Tab("general", "Allgemein", "icon_sun", listOf(Row("icon_sun", "Helligkeit anpassen"), Row("icon_gear", "Spielstart-Verhalten"))),
        Tab("social", "Soziales", "icon_people", listOf(Row("icon_people", "Freundschaftsanfragen"), Row("icon_bell", "Private Nachrichten"))),
        Tab("notices", "Hinweise", "icon_bell", listOf(Row("icon_bell", "Chat-Hinweise"), Row("icon_sun", "Titel und Actionbar"))),
        Tab("movement", "Bewegung", "icon_wings", listOf(Row("icon_wings", "Flugmodus"), Row("icon_gear", "Sprint-Verhalten"))),
        Tab("visible", "Sichtbar", "icon_eye", listOf(Row("icon_eye", "Andere Spieler anzeigen"), Row("icon_people", "Nur Freunde anzeigen"))),
        Tab("language", "Sprache", "icon_globe", listOf(Row("icon_globe", "Deutsch"), Row("icon_globe", "English"))),
    )

    private fun plugin() = JavaPlugin.getPlugin(ApiExamplePlugin::class.java)

    /** The picture [id] as a Component, or an empty one when Packsmith does not know it (pack not installed). */
    private fun glyph(api: PacksmithAPI, id: String): Component = api.fonts().component(ContentId("demo", id)) ?: Component.empty()

    /** A button that runs [then] on the player's own thread. Dialog callbacks arrive on the network thread, so never touch the world there. */
    private fun button(player: Player, label: Component, tooltip: String? = null, then: () -> Unit): ActionButton {
        val options = ClickCallback.Options.builder().uses(1).lifetime(Duration.ofMinutes(5)).build()
        val action = DialogAction.customClick({ _, _ -> player.scheduler.run(plugin(), { _ -> then() }, null) }, options)
        return ActionButton.builder(label).action(action).apply { tooltip?.let { tooltip(Component.text(it)) } }.build()
    }

    // ------------------------------------------------------------------------------------------------ welcome dialog

    fun welcome(player: Player) = player.showDialog(welcomeDialog(PacksmithAPI.get(), player))

    /** Banner on top, the mascot to the left of the text, two buttons below. [player] is only needed for the button callbacks. */
    fun welcomeDialog(api: PacksmithAPI, player: Player? = null): Dialog {
        // The banner is 36 px tall, a text line only 9 px: three more lines make room for it so nothing overlaps.
        val banner = glyph(api, "banner_lobby").append(Component.text("\n\n\n "))
        val title = Component.text("Willkommen im Beispiel!", NamedTextColor.GOLD, TextDecoration.BOLD)
        val text = Component.text("Möchtest du die Lobby sehen? Dieser Dialog ist ein echter Minecraft-Dialog; die Bilder kommen aus dem Content-Pack ", NamedTextColor.WHITE)
            .append(Component.text("api-plugin-demo", NamedTextColor.AQUA)).append(Component.text("."))
        val description = DialogBody.plainMessage(title.appendNewline().append(text), 200)

        // "item next to text" is the only side-by-side layout the dialog has: the mascot is a Packsmith item (demo:allay_helper).
        val mascotId = ContentId("demo", "allay_helper")
        val body = mutableListOf<DialogBody>(DialogBody.plainMessage(banner, 216))
        body += if (api.items().exists(mascotId))
            DialogBody.item(api.items().create(mascotId, 1)).description(description).showDecorations(false).showTooltip(false).width(48).height(48).build()
        else description   // content pack missing: still show the text

        val no = ActionButton.builder(Component.text("Nein, danke")).build()   // no action: the button just closes the dialog
        val yes = if (player != null) button(player, Component.text("Ja, zeig mir die Lobby!", NamedTextColor.GOLD, TextDecoration.BOLD)) {
            player.sendMessage(Component.text("Los geht's!", NamedTextColor.GREEN))
        } else ActionButton.builder(Component.text("Ja, zeig mir die Lobby!", NamedTextColor.GOLD, TextDecoration.BOLD)).build()

        val base = DialogBase.builder(Component.text("Willkommen")).body(body).canCloseWithEscape(true).build()
        return Dialog.create { factory -> factory.empty().base(base).type(DialogType.multiAction(listOf(no, yes)).columns(2).build()) }
    }

    // ------------------------------------------------------------------------------------------------ settings dialog

    fun settings(player: Player, tab: String) = player.showDialog(settingsDialog(PacksmithAPI.get(), tab, player))

    /**
     * The "sidebar" is a grid of buttons (two columns), the "right panel" is the dialog body. A tab button re-opens the dialog
     * with another tab selected: a dialog cannot change its content in place.
     */
    fun settingsDialog(api: PacksmithAPI, tabId: String, player: Player? = null): Dialog {
        val current = TABS.firstOrNull { it.id == tabId } ?: TABS.first()
        val gold = NamedTextColor.GOLD
        val arrow = Component.text("  >", gold)

        val body = mutableListOf<DialogBody>(DialogBody.plainMessage(Component.text("◆ ", gold).append(Component.text(current.label, gold)), 216))
        body += DialogBody.plainMessage(glyph(api, "banner_lobby").append(Component.text("\n\n\n ")), 216)
        // A row is two lines tall (18 px) so the 16 px icon fits; the second line stays empty.
        for (row in current.rows) body += DialogBody.plainMessage(glyph(api, row.icon).append(Component.text(" ${row.text}", NamedTextColor.WHITE)).append(arrow).appendNewline().append(Component.text(" ")), 216)

        val tabs = TABS.map { tab ->
            val selected = tab.id == current.id
            val label = glyph(api, tab.icon).append(Component.text(" " + tab.label, if (selected) gold else NamedTextColor.WHITE, *(if (selected) arrayOf(TextDecoration.BOLD) else emptyArray())))
            if (player != null) button(player, label) { settings(player, tab.id) } else ActionButton.builder(label).build()
        }.toMutableList()
        tabs += if (player != null) button(player, Component.text("Mein Profil")) { player.sendMessage(Component.text("Profil: ${player.name}", NamedTextColor.GREEN)) } else ActionButton.builder(Component.text("Mein Profil")).build()

        val back = ActionButton.builder(Component.text("Zurück")).build()   // the exit button; with no action it closes the dialog
        val base = DialogBase.builder(Component.text("Einstellungen")).body(body).canCloseWithEscape(true).build()
        return Dialog.create { factory -> factory.empty().base(base).type(DialogType.multiAction(tabs).columns(2).exitAction(back).build()) }
    }
}
