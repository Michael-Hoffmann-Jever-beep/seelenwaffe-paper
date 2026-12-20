package de.seelen;

import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Tameable;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.function.Consumer;

public final class Fx {
    private Fx() {}

    private static final Particle.DustOptions DARK = new Particle.DustOptions(Color.fromRGB(12, 0, 16), 1.6f);
    private static final Particle.DustOptions VIOLET = new Particle.DustOptions(Color.fromRGB(90, 0, 120), 1.2f);
    private static final Particle.DustOptions BLOOD = new Particle.DustOptions(Color.fromRGB(150, 0, 12), 1.5f);
    private static final Particle.DustOptions BLOOD_DARK = new Particle.DustOptions(Color.fromRGB(80, 0, 8), 1.3f);

    /** Schatten mit etwas Blutrot. */
    public static void shadow(Location l, int n, double spread) {
        World w = l.getWorld();
        w.spawnParticle(Particle.DUST, l, n, spread, spread, spread, 0, DARK);
        w.spawnParticle(Particle.DUST, l, n / 3 + 1, spread, spread, spread, 0, VIOLET);
        w.spawnParticle(Particle.DUST, l, n / 3 + 1, spread, spread, spread, 0, BLOOD);
        w.spawnParticle(Particle.SMOKE, l, n / 3 + 1, spread, spread, spread, 0.01);
        w.spawnParticle(Particle.SCULK_SOUL, l, 1, spread, spread, spread, 0.02);
    }

    /** Reines Blut. */
    public static void blood(Location l, int n, double spread) {
        World w = l.getWorld();
        w.spawnParticle(Particle.DUST, l, n, spread, spread, spread, 0, BLOOD);
        w.spawnParticle(Particle.DUST, l, n / 2 + 1, spread, spread, spread, 0, BLOOD_DARK);
        w.spawnParticle(Particle.BLOCK, l, n / 3 + 1, spread, spread, spread, Material.REDSTONE_BLOCK.createBlockData());
        w.spawnParticle(Particle.DAMAGE_INDICATOR, l, 1, spread, spread, spread, 0.1);
    }

    private static void streak(Location l, boolean red) {
        l.getWorld().spawnParticle(Particle.DUST, l, 2, 0.04, 0.04, 0.04, 0, red ? BLOOD : DARK);
    }

    private static final Particle.DustOptions EDGE = new Particle.DustOptions(Color.fromRGB(45, 0, 45), 0.9f);

    /** Leuchtender Punkt wie auf den Referenzbildern: rot/orange, die roten Punkte mit dunklem Rand. */
    public static void dot(Location l, boolean core) {
        World w = l.getWorld();
        w.spawnParticle(Particle.DUST, l, 1, 0, 0, 0, 0, core ? SLASH_CORE : SLASH_RED);
        if (!core) w.spawnParticle(Particle.DUST, l, 1, 0.05, 0.05, 0.05, 0, EDGE);
    }

    /** Dünne rote Linie von a nach b. */
    public static void line(Location a, Location b, double step) {
        Vector d = b.toVector().subtract(a.toVector());
        double len = d.length();
        if (len < 1e-6) return;
        d.normalize();
        for (double t = 0; t <= len; t += step) {
            Location l = a.clone().add(d.clone().multiply(t));
            dot(l, false);
            dot(l, true);
        }
    }

    private static final Particle.DustOptions GHOST = new Particle.DustOptions(Color.fromRGB(120, 135, 160), 1.3f);

    /** Nachbild des Spielers: durchscheinender Schatten in Spielerform aus Staubpartikeln. */
    public static void afterimage(Location feet, float yawDeg) {
        World w = feet.getWorld();
        double yaw = Math.toRadians(yawDeg);
        double cos = Math.cos(yaw), sin = Math.sin(yaw);
        double[][] boxes = {          // x0, x1, y0, y1 (x liegt quer zur Blickrichtung)
            {-0.25, 0.25, 1.40, 1.90},   // Kopf
            {-0.25, 0.25, 0.70, 1.40},   // Rumpf
            {-0.50, -0.25, 0.70, 1.40},  // Arm
            {0.25, 0.50, 0.70, 1.40},    // Arm
            {-0.25, 0.00, 0.00, 0.70},   // Bein
            {0.00, 0.25, 0.00, 0.70}};   // Bein
        for (double[] b : boxes) {
            for (double x = b[0] + 0.1; x < b[1]; x += 0.15) {
                for (double y = b[2] + 0.1; y < b[3]; y += 0.2) {
                    Location l = feet.clone().add(x * cos, y, x * sin);
                    w.spawnParticle(Particle.DUST, l, 1, 0.03, 0.03, 0.03, 0, GHOST);
                }
            }
        }
    }

    public static boolean valid(SeelenPlugin plugin, Player src, LivingEntity e) {
        if (e.equals(src) || e instanceof ArmorStand || e.isDead()) return false;
        if (e instanceof Tameable t && t.isTamed()) return false;
        if (e instanceof Player && !plugin.getConfig().getBoolean("pvp", true)) return false;
        return true;
    }

    public static void ring(Location c, double r, int n, Consumer<Location> f) {
        for (int i = 0; i < n; i++) {
            double a = 2 * Math.PI * i / n;
            f.accept(c.clone().add(Math.cos(a) * r, 0, Math.sin(a) * r));
        }
    }

    public static void sphere(Location c, double r, int n, Consumer<Location> f) {
        double phi = Math.PI * (3 - Math.sqrt(5));
        for (int i = 0; i < n; i++) {
            double y = 1 - (i / (double) Math.max(1, n - 1)) * 2;
            double rad = Math.sqrt(Math.max(0, 1 - y * y));
            double th = phi * i;
            f.accept(c.clone().add(Math.cos(th) * rad * r, y * r, Math.sin(th) * rad * r));
        }
    }

    private static Vector sideOf(Vector dir) {
        Vector s = dir.clone().crossProduct(new Vector(0, 1, 0));
        if (s.lengthSquared() < 1e-4) s = new Vector(1, 0, 0);
        return s.normalize();
    }

    private static final Particle.DustOptions SLASH_RED = new Particle.DustOptions(Color.fromRGB(255, 45, 25), 1.0f);
    private static final Particle.DustOptions SLASH_CORE = new Particle.DustOptions(Color.fromRGB(255, 190, 110), 0.55f);
    private static final Particle.DustOptions SPARK = new Particle.DustOptions(Color.fromRGB(220, 20, 30), 0.5f);

    /** Normaler Schlag (auch in die Luft): lange dünne Schnittlinie mit Bögen. flip wechselt den Winkel. */
    public static void swing(SeelenPlugin plugin, Player p, boolean flip) {
        beam(plugin, p, Math.toRadians(flip ? 24 : -18), true);
    }

    /** Dritter Schlag der Kombo: zwei sich kreuzende Schnittlinien. */
    public static void cross(SeelenPlugin plugin, Player p) {
        beam(plugin, p, Math.toRadians(30), false);
        beam(plugin, p, Math.toRadians(-30), false);
        p.getWorld().playSound(p.getLocation(), Sound.ENTITY_WARDEN_SONIC_BOOM, 0.5f, 1.6f);
    }

    private static void beam(SeelenPlugin plugin, Player p, double tilt, boolean arcs) {
        Location eye = p.getEyeLocation();
        Vector dir = eye.getDirection().normalize();
        Vector side = sideOf(dir);
        Vector up = side.clone().crossProduct(dir).normalize();
        Vector axis = side.clone().multiply(Math.cos(tilt)).add(up.clone().multiply(Math.sin(tilt)));
        Location c = eye.clone().add(dir.clone().multiply(3.5)).add(0, -0.2, 0);
        World w = p.getWorld();
        w.playSound(eye, Sound.ENTITY_PLAYER_ATTACK_SWEEP, 1f, 0.6f);
        new BukkitRunnable() {
            int age = 0;
            @Override public void run() {
                if (age >= 3 || !p.isOnline()) { cancel(); return; }
                double stepSize = age == 0 ? 0.25 : 0.5;
                for (double t = -14; t <= 14; t += stepSize) {
                    Location l = c.clone().add(axis.clone().multiply(t));
                    w.spawnParticle(Particle.DUST, l, 1, 0, 0, 0, 0, SLASH_RED);
                    w.spawnParticle(Particle.DUST, l, 1, 0, 0, 0, 0, SLASH_CORE);
                }
                if (age <= 1 && arcs) {
                    for (double r : new double[] {2.4, 2.8, 3.2}) {
                        for (int d = -75; d <= 75; d += 5) {
                            double a = Math.toRadians(d);
                            Vector v = dir.clone().multiply(Math.cos(a)).add(axis.clone().multiply(Math.sin(a))).multiply(r);
                            Location l = eye.clone().add(v);
                            w.spawnParticle(Particle.DUST, l, 1, 0, 0, 0, 0, Math.abs(d) < 35 ? SLASH_RED : SLASH_CORE);
                        }
                    }
                }
                if (age == 0) {
                    for (int i = 0; i < 25; i++) {
                        Location l = c.clone().add((Math.random() - 0.5) * 1.8, (Math.random() - 0.5) * 1.8, (Math.random() - 0.5) * 1.8);
                        w.spawnParticle(Particle.DUST, l, 1, 0, 0, 0, 0, SPARK);
                    }
                }
                age++;
            }
        }.runTaskTimer(plugin, 0L, 1L);
    }

    /** Treffer am Gegner: Blut und Schatten. */
    public static void impact(Player p, LivingEntity target) {
        World w = p.getWorld();
        Location to = target.getLocation().add(0, 1, 0);
        blood(to, 25, 0.4);
        shadow(to, 15, 0.4);
        w.spawnParticle(Particle.SWEEP_ATTACK, to, 1);
        w.spawnParticle(Particle.SQUID_INK, to, 12, 0.4, 0.5, 0.4, 0.05);
        w.playSound(to, Sound.ENTITY_WITHER_HURT, 0.5f, 1.6f);
    }
}
