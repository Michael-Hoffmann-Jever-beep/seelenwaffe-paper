package de.seelen;

import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.PrepareAnvilEvent;
import org.bukkit.inventory.ItemStack;

/** Netherite-Schwert am Amboss auf "Duskblade" umbenennen = Seelenwaffe. Anders umbenennen = wieder normal. */
public final class AnvilListener implements Listener {
    private final SeelenPlugin plugin;

    public AnvilListener(SeelenPlugin plugin) { this.plugin = plugin; }

    @EventHandler
    public void onPrepare(PrepareAnvilEvent e) {
        ItemStack result = e.getResult();
        if (result == null || result.getType() != Material.NETHERITE_SWORD) return;
        String text = e.getView().getRenameText();
        if (text == null) return;
        String wanted = plugin.getConfig().getString("anvil.name", "Duskblade");
        boolean match = text.strip().equalsIgnoreCase(wanted.strip());
        boolean marked = WeaponItem.isWeapon(plugin, result);
        if (match && !marked) {
            ItemStack r = result.clone();
            WeaponItem.mark(plugin, r);
            e.setResult(r);
        } else if (!match && marked) {
            ItemStack r = result.clone();
            WeaponItem.unmark(plugin, r);
            e.setResult(r);
        }
    }
}
