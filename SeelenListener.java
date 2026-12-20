package de.seelen;

import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerAnimationEvent;
import org.bukkit.event.player.PlayerAnimationType;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class SeelenListener implements Listener {
    private final SeelenPlugin plugin;
    private final Map<UUID, Integer> combo = new HashMap<>();
    private final Map<UUID, Integer> lastSwing = new HashMap<>();
    private final Map<UUID, Integer> lastCast = new HashMap<>();
    private final Map<UUID, Integer> lastSwitch = new HashMap<>();

    public SeelenListener(SeelenPlugin plugin) { this.plugin = plugin; }

    @EventHandler
    public void onInteract(PlayerInteractEvent e) {
        if (e.getHand() != EquipmentSlot.HAND) return;
        Action a = e.getAction();
        if (a != Action.RIGHT_CLICK_AIR && a != Action.RIGHT_CLICK_BLOCK) return;
        Player p = e.getPlayer();
        ItemStack item = p.getInventory().getItemInMainHand();
        if (!WeaponItem.isWeapon(plugin, item) || !p.hasPermission("seelenwaffe.use")) return;
        e.setCancelled(true);
        lastCast.put(p.getUniqueId(), Bukkit.getCurrentTick());
        if (p.isSneaking()) {   // Schleichen + Rechtsklick: nächste Fähigkeit
            int now = Bukkit.getCurrentTick();
            Integer last = lastSwitch.get(p.getUniqueId());
            if (last == null || now - last >= 6) {   // gehaltene Maustaste wechselt nicht im Sekundentakt durch
                lastSwitch.put(p.getUniqueId(), now);
                int n = Ability.values().length;
                WeaponItem.setSelected(plugin, item, (WeaponItem.selected(plugin, item) + 1) % n);
                p.getInventory().setItemInMainHand(item);
                p.playSound(p.getLocation(), Sound.UI_BUTTON_CLICK, 0.6f, 1.4f);
                Hud.show(plugin, p);
            }
            return;
        }
        Ability[] all = Ability.values();
        Ability ab = all[WeaponItem.selected(plugin, item) % all.length];
        long left = plugin.remainingMillis(p.getUniqueId(), ab);
        if (left > 0) {
            p.sendActionBar(Component.text(ab.displayName + ": " + (left / 1000 + 1) + "s", net.kyori.adventure.text.format.NamedTextColor.RED));
            return;
        }
        if (ab.cast(plugin, p)) plugin.startCooldown(p.getUniqueId(), ab);
    }

    /** Armschwung (Luft oder Gegner): 1. und 2. Schnitt, 3. Schlag ist ein Kreuzschnitt. */
    @EventHandler
    public void onSwing(PlayerAnimationEvent e) {
        if (e.getAnimationType() != PlayerAnimationType.ARM_SWING) return;
        Player p = e.getPlayer();
        if (!WeaponItem.isWeapon(plugin, p.getInventory().getItemInMainHand())) return;
        UUID id = p.getUniqueId();
        int t = Bukkit.getCurrentTick();
        Integer castT = lastCast.get(id);
        if (castT != null && t - castT < 4) return; // Rechtsklick-Schwung ignorieren
        Integer last = lastSwing.get(id);
        if (last != null && t - last < 4) return;
        int n = (last == null || t - last > 25) ? 0 : combo.getOrDefault(id, 0);
        lastSwing.put(id, t);
        n++;
        if (n >= 3) { combo.put(id, 0); Fx.cross(plugin, p); }
        else { combo.put(id, n); Fx.swing(plugin, p, n == 1); }
    }

    /** F wechselt die Fähigkeit, Shift+F geht rückwärts. */
    @EventHandler
    public void onSwap(PlayerSwapHandItemsEvent e) {
        Player p = e.getPlayer();
        ItemStack item = p.getInventory().getItemInMainHand();
        if (!WeaponItem.isWeapon(plugin, item)) return;
        e.setCancelled(true);
        int n = Ability.values().length;
        int sel = (WeaponItem.selected(plugin, item) + (p.isSneaking() ? n - 1 : 1)) % n;
        WeaponItem.setSelected(plugin, item, sel);
        p.getInventory().setItemInMainHand(item);
        Hud.show(plugin, p);
    }

    @EventHandler(ignoreCancelled = true)
    public void onHit(EntityDamageByEntityEvent e) {
        if (!(e.getDamager() instanceof Player p) || !(e.getEntity() instanceof LivingEntity t)) return;
        if (plugin.isRush(p.getUniqueId())) plugin.heal(p, e.getFinalDamage() * 0.35);
        if (e.getCause() != org.bukkit.event.entity.EntityDamageEvent.DamageCause.ENTITY_ATTACK) return;
        if (!WeaponItem.isWeapon(plugin, p.getInventory().getItemInMainHand())) return;
        Fx.impact(p, t);
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        plugin.hip().remove(e.getPlayer().getUniqueId());
        combo.remove(e.getPlayer().getUniqueId());
        lastSwing.remove(e.getPlayer().getUniqueId());
        lastCast.remove(e.getPlayer().getUniqueId());
        lastSwitch.remove(e.getPlayer().getUniqueId());
    }
}
