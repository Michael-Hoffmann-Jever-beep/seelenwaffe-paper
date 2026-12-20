package de.seelen;

import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class SeelenPlugin extends JavaPlugin {
    private NamespacedKey key;
    private final Map<String, Long> cooldowns = new HashMap<>();
    private final Map<UUID, Long> rushUntil = new HashMap<>();
    private HipSword hip;
    private PackManager packs;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        key = new NamespacedKey(this, "seelenwaffe");
        hip = new HipSword(this);
        hip.start();
        packs = new PackManager(this);
        packs.start();
        getServer().getPluginManager().registerEvents(packs, this);
        getServer().getPluginManager().registerEvents(new AnvilListener(this), this);
        getServer().getPluginManager().registerEvents(new SeelenListener(this), this);
        getServer().getScheduler().runTaskTimer(this, () -> {
            for (Player pl : getServer().getOnlinePlayers()) Hud.show(this, pl);
        }, 20L, 20L);
    }

    @Override
    public void onDisable() {
        if (hip != null) hip.shutdown();
        if (packs != null) packs.stop();
        Abilities.shutdown();
    }

    public NamespacedKey key() { return key; }
    public HipSword hip() { return hip; }

    public long remainingMillis(UUID id, Ability a) {
        return Math.max(0, cooldowns.getOrDefault(id + ":" + a.name(), 0L) - System.currentTimeMillis());
    }

    public void startCooldown(UUID id, Ability a) {
        cooldowns.put(id + ":" + a.name(), System.currentTimeMillis() + a.cooldown * 1000L);
    }

    public void setRush(UUID id, long until) { rushUntil.put(id, until); }

    public boolean isRush(UUID id) { return rushUntil.getOrDefault(id, 0L) > System.currentTimeMillis(); }

    public void heal(Player p, double amount) {
        AttributeInstance attr = p.getAttribute(Attribute.MAX_HEALTH);
        double max = attr == null ? 20 : attr.getValue();
        p.setHealth(Math.min(max, p.getHealth() + amount));
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!(sender instanceof Player p)) { sender.sendPlainMessage("Nur im Spiel."); return true; }
        if (args.length > 0 && args[0].equalsIgnoreCase("pack")) { packs.send(p); return true; }
        if (!getConfig().getBoolean("give-command", false)) {
            p.sendPlainMessage("Die Seelenwaffe entsteht am Amboss: Netherite-Schwert in \"" + getConfig().getString("anvil.name", "Duskblade") + "\" umbenennen.");
            return true;
        }
        p.getInventory().addItem(WeaponItem.create(this));
        return true;
    }
}
