package de.seelen;

import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.entity.BlockDisplay;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Zeigt das Waffenmodell an der Hüfte, wenn die Waffe im Inventar (Hotbar/Nebenhand) aber nicht in der Hand ist. */
public final class HipSword {
    private final SeelenPlugin plugin;
    private final Map<UUID, List<BlockDisplay>> displays = new HashMap<>();
    private final Map<UUID, Boolean> hasWeapon = new HashMap<>();
    private BukkitRunnable task;
    private int tick = 0;

    public HipSword(SeelenPlugin plugin) { this.plugin = plugin; }

    public void start() {
        task = new BukkitRunnable() {
            @Override public void run() {
                tick++;
                for (Player p : Bukkit.getOnlinePlayers()) update(p);
            }
        };
        task.runTaskTimer(plugin, 1L, 1L);
    }

    private boolean carries(Player p) {
        for (int i = 0; i < 9; i++) {
            if (WeaponItem.isWeapon(plugin, p.getInventory().getItem(i))) return true;
        }
        return WeaponItem.isWeapon(plugin, p.getInventory().getItemInOffHand());
    }

    private void update(Player p) {
        UUID id = p.getUniqueId();
        if (tick % 10 == 0 || !hasWeapon.containsKey(id)) hasWeapon.put(id, carries(p));
        boolean show = plugin.getConfig().getBoolean("carry.enabled", true)
                && hasWeapon.getOrDefault(id, false)
                && !p.isDead() && p.getGameMode() != GameMode.SPECTATOR
                && !WeaponItem.isWeapon(plugin, p.getInventory().getItemInMainHand());
        if (!show) { remove(id); return; }

        double by = Math.toRadians(p.getBodyYaw());
        boolean mirror = plugin.getConfig().getBoolean("carry.mirror", false);
        double side = plugin.getConfig().getDouble("carry.side", 0.25) * (mirror ? -1 : 1);   // + = linke Seite
        double back = plugin.getConfig().getDouble("carry.back", 0.22);                         // Abstand zum Rücken
        double height = plugin.getConfig().getDouble("carry.height", 0.95) - (p.isSneaking() ? 0.25 : 0);
        Location loc = p.getLocation().add(
                Math.cos(by) * side + Math.sin(by) * back, height,
                Math.sin(by) * side - Math.cos(by) * back);
        loc.setYaw(p.getBodyYaw());
        loc.setPitch(0f);

        List<BlockDisplay> list = displays.get(id);
        boolean ok = list != null && !list.isEmpty() && list.get(0).isValid()
                && list.get(0).getWorld().equals(p.getWorld());
        if (!ok) {
            remove(id);
            float scale = (float) plugin.getConfig().getDouble("carry.scale", 0.75);
            float roll = (float) plugin.getConfig().getDouble("carry.roll", 135) * (mirror ? -1 : 1);
            displays.put(id, WeaponModel.spawnSheathed(loc, scale, roll));
            hasWeapon.put(id, true);
        } else {
            for (BlockDisplay d : list) d.teleport(loc);
        }
    }

    public void remove(UUID id) {
        List<BlockDisplay> list = displays.remove(id);
        if (list != null) for (BlockDisplay d : list) d.remove();
        hasWeapon.remove(id);
    }

    public void shutdown() {
        if (task != null) task.cancel();
        for (UUID id : new ArrayList<>(displays.keySet())) remove(id);
    }
}
