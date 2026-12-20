package de.seelen;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

/** Zeigt über der Hotbar, welche Fähigkeit gerade gewählt ist, welche davor und danach kommen und ob sie bereit ist. */
public final class Hud {
    private Hud() {}

    public static void show(SeelenPlugin plugin, Player p) {
        ItemStack item = p.getInventory().getItemInMainHand();
        if (!WeaponItem.isWeapon(plugin, item)) return;
        Ability[] all = Ability.values();
        int n = all.length;
        int sel = WeaponItem.selected(plugin, item) % n;
        Ability cur = all[sel];
        Ability prev = all[(sel + n - 1) % n];
        Ability next = all[(sel + 1) % n];
        long left = plugin.remainingMillis(p.getUniqueId(), cur);
        Component status = left > 0
                ? Component.text("  " + (left / 1000 + 1) + "s", NamedTextColor.RED)
                : Component.text("  bereit", NamedTextColor.GREEN);
        Component msg = Component.text("\u2039 " + prev.displayName + "    ", NamedTextColor.DARK_GRAY)
                .append(Component.text("[" + (sel + 1) + "/" + n + "] " + cur.displayName, cur.color, TextDecoration.BOLD))
                .append(status)
                .append(Component.text("    " + next.displayName + " \u203a", NamedTextColor.DARK_GRAY));
        p.sendActionBar(msg);
    }
}
