package de.seelen;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.List;

/**
 * Die Seelenwaffe ist ein ganz normales Netherite-Schwert. Erst wenn es am Amboss auf den
 * eingestellten Namen (config: anvil.name, Standard Duskblade) umbenannt wird, bekommt es die Markierung und das Modell.
 */
public final class WeaponItem {
    private WeaponItem() {}

    private static final NamespacedKey MODEL = new NamespacedKey("seelen", "seelenwaffe");

    private static List<Component> lore() {
        return List.of(
                Component.text("F: Schattenfähigkeit wechseln", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false),
                Component.text("Rechtsklick: Fähigkeit einsetzen", NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
    }

    /** Netherite-Schwert zur Seelenwaffe machen (Name, Modell, Markierung). */
    public static void mark(SeelenPlugin plugin, ItemStack item) {
        ItemMeta m = item.getItemMeta();
        String name = plugin.getConfig().getString("anvil.name", "Duskblade").strip();
        m.displayName(Component.text(name, NamedTextColor.DARK_RED).decoration(TextDecoration.ITALIC, false));
        m.lore(lore());
        m.setItemModel(MODEL); // Modell aus dem Resource Pack
        m.getPersistentDataContainer().set(plugin.key(), PersistentDataType.INTEGER, 0);
        item.setItemMeta(m);
    }

    /** Markierung wieder entfernen: das Schwert ist danach wieder ein normales Netherite-Schwert. */
    public static void unmark(SeelenPlugin plugin, ItemStack item) {
        ItemMeta m = item.getItemMeta();
        m.getPersistentDataContainer().remove(plugin.key());
        m.setItemModel(null);
        m.lore(null);
        item.setItemMeta(m);
    }

    /** Nur für Admins (config: give-command). */
    public static ItemStack create(SeelenPlugin plugin) {
        ItemStack item = new ItemStack(Material.NETHERITE_SWORD);
        mark(plugin, item);
        return item;
    }

    public static boolean isWeapon(SeelenPlugin plugin, ItemStack item) {
        return item != null && item.getType() == Material.NETHERITE_SWORD && item.hasItemMeta()
                && item.getItemMeta().getPersistentDataContainer().has(plugin.key(), PersistentDataType.INTEGER);
    }

    public static int selected(SeelenPlugin plugin, ItemStack item) {
        Integer v = item.getItemMeta().getPersistentDataContainer().get(plugin.key(), PersistentDataType.INTEGER);
        return v == null ? 0 : v;
    }

    public static void setSelected(SeelenPlugin plugin, ItemStack item, int index) {
        ItemMeta m = item.getItemMeta();
        m.getPersistentDataContainer().set(plugin.key(), PersistentDataType.INTEGER, index);
        item.setItemMeta(m);
    }
}
