package de.seelen;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.FluidCollisionMode;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

public final class Abilities {
    private Abilities() {}

    /** Gegner, die gerade schweben (Schattenfessel): Schwerkraft wird beim Ende oder Abschalten zurückgegeben. */
    private static final Set<LivingEntity> floating = new HashSet<>();

    public static void shutdown() {
        for (LivingEntity e : floating) e.setGravity(true);
        floating.clear();
    }

    /** 1. Schattenhieb: eine durchschlagende Schattenwelle nach vorn. */
    static boolean slash(SeelenPlugin plugin, Player p) {
        World w = p.getWorld();
        Vector dir = p.getEyeLocation().getDirection().normalize();
        Vector s = dir.clone().crossProduct(new Vector(0, 1, 0));
        if (s.lengthSquared() < 1e-4) s = new Vector(1, 0, 0);
        final Vector side = s.normalize();
        Location cur = p.getEyeLocation().add(dir);
        w.playSound(cur, Sound.ENTITY_PLAYER_ATTACK_SWEEP, 2f, 0.5f);
        w.playSound(cur, Sound.ENTITY_WITHER_SHOOT, 1f, 1.4f);
        new BukkitRunnable() {
            int age = 0;
            final Set<UUID> hit = new HashSet<>();
            @Override public void run() {
                for (int step = 0; step < 2; step++) {
                    cur.add(dir);
                    if (!cur.getBlock().isPassable()) { Fx.shadow(cur, 30, 0.6); cancel(); return; }
                    for (double t = -1; t <= 1.01; t += 0.2) {
                        Location q = cur.clone().add(side.clone().multiply(t * 3)).add(0, 1.2 - t * t * 1.2, 0);
                        Fx.shadow(q, 2, 0.05);
                    }
                    for (LivingEntity e : w.getNearbyLivingEntities(cur, 3.0)) {
                        if (Fx.valid(plugin, p, e) && hit.add(e.getUniqueId())) {
                            e.damage(12, p);
                            e.setVelocity(dir.clone().multiply(1.2).setY(0.3));
                            Fx.shadow(e.getLocation().add(0, 1, 0), 40, 0.5);
                        }
                    }
                }
                if (++age > 15) cancel();
            }
        }.runTaskTimer(plugin, 0L, 1L);
        return true;
    }

    /** 2. Schattenschritt: hinter das anvisierte Ziel teleportieren, sonst Dash nach vorn. */
    static boolean step(SeelenPlugin plugin, Player p) {
        World w = p.getWorld();
        Location eye = p.getEyeLocation();
        Vector dir = eye.getDirection().normalize();
        RayTraceResult r = w.rayTraceEntities(eye, dir, 25, 1.2,
                e -> e instanceof LivingEntity le && Fx.valid(plugin, p, le));
        Location from = p.getLocation();
        Location to;
        LivingEntity target = null;
        if (r != null && r.getHitEntity() instanceof LivingEntity le) {
            target = le;
            Vector back = le.getLocation().getDirection().setY(0);
            if (back.lengthSquared() < 1e-4) back = dir.clone().setY(0);
            back.normalize();
            to = le.getLocation().subtract(back.multiply(1.5));
            to.setDirection(le.getLocation().toVector().subtract(to.toVector()));
        } else {
            RayTraceResult b = w.rayTraceBlocks(eye, dir, 10, FluidCollisionMode.NEVER, true);
            double dist = b == null ? 10 : Math.max(0, b.getHitPosition().distance(eye.toVector()) - 1.2);
            to = from.clone().add(dir.clone().multiply(dist));
            to.setDirection(dir);
        }
        if (!to.getBlock().isPassable() || !to.clone().add(0, 1, 0).getBlock().isPassable()) {
            p.sendActionBar(Component.text("Kein Platz", NamedTextColor.GRAY));
            return false;
        }
        Vector line = to.toVector().subtract(from.toVector());
        for (int i = 0; i <= 20; i++) {
            Fx.shadow(from.clone().add(line.clone().multiply(i / 20.0)).add(0, 1, 0), 6, 0.2);
        }
        Fx.shadow(from.clone().add(0, 1, 0), 40, 0.5);
        p.teleport(to);
        Fx.shadow(to.clone().add(0, 1, 0), 40, 0.5);
        w.playSound(to, Sound.ENTITY_ENDERMAN_TELEPORT, 1.5f, 0.5f);
        if (target != null) {
            target.damage(8, p);
            w.spawnParticle(Particle.SWEEP_ATTACK, target.getLocation().add(0, 1, 0), 1);
        }
        return true;
    }

    /** 3. Schattenfessel: Gegner werden an roten Linien gefesselt, schweben und schlagen dann auf. */
    static boolean bind(SeelenPlugin plugin, Player p) {
        World w = p.getWorld();
        Location c = p.getLocation().clone();
        List<LivingEntity> targets = new ArrayList<>();
        for (LivingEntity e : w.getNearbyLivingEntities(c, 9)) {
            if (Fx.valid(plugin, p, e) && targets.size() < 10) targets.add(e);
        }
        if (targets.isEmpty()) {
            p.sendActionBar(Component.text("Keine Ziele in der Nähe", NamedTextColor.GRAY));
            return false;
        }
        w.playSound(c, Sound.ENTITY_WITHER_AMBIENT, 2f, 0.6f);
        for (LivingEntity e : targets) {
            if (e instanceof Player) {
                e.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 70, 9, false, true, true));
                e.addPotionEffect(new PotionEffect(PotionEffectType.JUMP_BOOST, 70, 128, false, false, false));
            } else {
                e.setGravity(false);
                floating.add(e);
            }
        }
        new BukkitRunnable() {
            int age = 0;
            @Override public void run() {
                Location from = (p.isOnline() ? p.getLocation() : c).clone().add(0, 1.2, 0);
                for (LivingEntity e : targets) {
                    if (e.isDead() || !e.isValid()) continue;
                    if (!(e instanceof Player)) e.setVelocity(new Vector(0, age < 10 ? 0.3 : 0, 0));
                    if (age % 2 == 0) {
                        Location mid = e.getLocation().add(0, 1, 0);
                        Fx.line(from, mid, 0.5);                                              // Fessel zum Spieler
                        Fx.line(mid.clone().add(0, 3, 0), mid.clone().add(0, -1, 0), 0.4);   // senkrechte Linie
                    }
                }
                if (age % 4 == 0) {
                    ThreadLocalRandom r = ThreadLocalRandom.current();
                    for (int i = 0; i < 3; i++) {   // Schnittlinien kreuz und quer
                        Location a = c.clone().add(r.nextDouble(-8, 8), r.nextDouble(0.5, 5), r.nextDouble(-8, 8));
                        Vector d = new Vector(r.nextDouble(-1, 1), r.nextDouble(-0.6, 0.6), r.nextDouble(-1, 1)).normalize().multiply(6);
                        Fx.line(a, a.clone().add(d), 0.35);
                    }
                }
                age++;
                if (age >= 70) {
                    for (LivingEntity e : targets) {
                        if (floating.remove(e)) e.setGravity(true);
                        if (e.isDead() || !e.isValid()) continue;
                        e.damage(8, p);
                        if (!(e instanceof Player)) e.setVelocity(new Vector(0, -1.0, 0));
                        Fx.blood(e.getLocation().add(0, 1, 0), 20, 0.4);
                    }
                    w.playSound(c, Sound.ENTITY_GENERIC_EXPLODE, 1.5f, 0.7f);
                    cancel();
                }
            }
        }.runTaskTimer(plugin, 0L, 1L);
        return true;
    }

    /** 4. Schattensturm: zieht Gegner heran, dann Schattenexplosion. */
    static boolean burst(SeelenPlugin plugin, Player p) {
        World w = p.getWorld();
        w.playSound(p.getLocation(), Sound.ENTITY_WARDEN_SONIC_CHARGE, 2f, 0.7f);
        new BukkitRunnable() {
            int age = 0;
            @Override public void run() {
                if (!p.isOnline()) { cancel(); return; }
                Location ctr = p.getLocation().add(0, 1, 0);
                if (age < 20) {
                    double r = 9 * (1 - age / 20.0) + 0.5;
                    Fx.ring(ctr, r, 24, l -> Fx.shadow(l, 1, 0.1));
                    Fx.ring(ctr.clone().add(0, 1, 0), r * 0.8, 16, l -> Fx.shadow(l, 1, 0.1));
                    for (LivingEntity e : w.getNearbyLivingEntities(ctr, 10)) {
                        if (!Fx.valid(plugin, p, e)) continue;
                        Vector v = ctr.toVector().subtract(e.getLocation().toVector());
                        if (v.length() > 1) e.setVelocity(e.getVelocity().add(v.normalize().multiply(0.12)));
                    }
                } else {
                    w.playSound(ctr, Sound.ENTITY_GENERIC_EXPLODE, 2f, 0.6f);
                    w.spawnParticle(Particle.EXPLOSION, ctr, 1);
                    for (int i = 2; i <= 9; i += 2) {
                        Fx.ring(ctr, i, 36, l -> Fx.shadow(l, 2, 0.1));
                    }
                    for (LivingEntity e : w.getNearbyLivingEntities(ctr, 9)) {
                        if (!Fx.valid(plugin, p, e)) continue;
                        e.damage(15, p);
                        Vector v = e.getLocation().toVector().subtract(ctr.toVector());
                        if (v.lengthSquared() < 1e-4) v = new Vector(0, 1, 0);
                        e.setVelocity(v.normalize().multiply(1.6).setY(0.5));
                        e.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, 60, 0, false, false, false));
                    }
                    cancel();
                    return;
                }
                age++;
            }
        }.runTaskTimer(plugin, 0L, 1L);
        return true;
    }

    /** 5. Schattendomäne: Kreis mit rissigem Boden, Funken an den Gegnern und Kreuzschnitte von oben. */
    static boolean domain(SeelenPlugin plugin, Player p) {
        World w = p.getWorld();
        Location c = p.getLocation().clone();
        double R = 10;
        ThreadLocalRandom rnd = ThreadLocalRandom.current();
        List<List<Vector>> cracks = new ArrayList<>();
        for (int k = 0; k < 8; k++) {   // Risse im Boden, vom Zentrum nach außen
            List<Vector> pts = new ArrayList<>();
            double ang = rnd.nextDouble(0, Math.PI * 2), x = 0, z = 0;
            for (double d = 0.5; d <= R; d += 0.6) {
                ang += rnd.nextDouble(-0.35, 0.35);
                x += Math.cos(ang) * 0.6;
                z += Math.sin(ang) * 0.6;
                pts.add(new Vector(x, 0.1, z));
            }
            cracks.add(pts);
        }
        w.playSound(c, Sound.ENTITY_WITHER_SPAWN, 2f, 0.6f);
        new BukkitRunnable() {
            int age = 0;
            @Override public void run() {
                if (age >= 200 || !p.isOnline()) { cancel(); return; }
                if (age % 2 == 0) {
                    Fx.ring(c.clone().add(0, 0.1, 0), R, 90, l -> Fx.dot(l, age % 4 == 0));
                    for (List<Vector> pts : cracks) {
                        for (Vector v : pts) Fx.dot(c.clone().add(v), false);
                    }
                }
                for (LivingEntity e : w.getNearbyLivingEntities(c, R)) {
                    if (e.getLocation().distanceSquared(c) > R * R) continue;
                    if (e.equals(p)) {
                        if (age % 10 == 0) {
                            e.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 40, 1, false, false, false));
                            e.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, 40, 1, false, false, false));
                        }
                        continue;
                    }
                    if (!Fx.valid(plugin, p, e)) continue;
                    if (age % 10 == 0) e.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 25, 1, false, false, false));
                    if (age % 4 == 0) {
                        w.spawnParticle(Particle.END_ROD, e.getEyeLocation().add(0, 0.6, 0), 3, 0.25, 0.15, 0.25, 0.02);
                    }
                    if (age % 30 == 10) strike(p, e);
                }
                age++;
            }
        }.runTaskTimer(plugin, 0L, 1L);
        return true;
    }

    /** Einschlag in der Schattendomäne: Lichtlinie von oben, zwei sich kreuzende Sicheln, Ring am Boden. */
    private static void strike(Player p, LivingEntity e) {
        World w = e.getWorld();
        Location t = e.getLocation().add(0, 0.1, 0);
        for (double y = 0; y <= 7; y += 0.3) {
            Location l = t.clone().add(0, y, 0);
            Fx.dot(l, false);
            Fx.dot(l, true);
        }
        for (int sign = -1; sign <= 1; sign += 2) {
            double phi = Math.toRadians(40 * sign);
            for (int d = -70; d <= 70; d += 5) {
                double a = Math.toRadians(d);
                double h = Math.sin(a) * 3.4;
                Location l = t.clone().add(Math.cos(phi) * h, 4.1 + Math.cos(a) * 1.5, Math.sin(phi) * h);
                Fx.dot(l, d % 10 == 0);
                Fx.dot(l, true);
            }
        }
        Fx.ring(t, 1.5, 24, l -> Fx.dot(l, true));
        Fx.blood(e.getLocation().add(0, 1, 0), 15, 0.4);
        w.playSound(t, Sound.ENTITY_PLAYER_ATTACK_SWEEP, 1f, 0.6f);
        e.damage(6, p);
    }

    /** 6. Blutrausch: 8 Sekunden Lebensraub, Tempo und Stärke, rote Klingen drehen sich um dich am Boden. */
    static boolean rush(SeelenPlugin plugin, Player p) {
        World w = p.getWorld();
        plugin.setRush(p.getUniqueId(), System.currentTimeMillis() + 8000L);
        p.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 160, 1, false, false, false));
        p.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, 160, 0, false, false, false));
        w.playSound(p.getLocation(), Sound.ENTITY_RAVAGER_ROAR, 1.5f, 0.6f);
        p.sendActionBar(Component.text("Blutrausch: Lebensraub aktiv", NamedTextColor.DARK_RED));
        new BukkitRunnable() {
            int age = 0;
            @Override public void run() {
                if (age >= 160 || !p.isOnline() || p.isDead()) { cancel(); return; }
                Location base = p.getLocation();
                double spin = age * 0.03;
                for (int k = 0; k < 8; k++) {   // 8 gezackte Klingen, strahlenförmig um den Spieler
                    double a = k * Math.PI / 4 + spin;
                    double dx = Math.cos(a), dz = Math.sin(a);
                    for (double r = 1.0; r <= 4.5; r += 0.3) {
                        double wig = Math.sin(r * 3 + k) * 0.12;
                        Location l = base.clone().add(dx * r - dz * wig, 0.1, dz * r + dx * wig);
                        Fx.dot(l, ((int) (r * 3)) % 2 == 0);
                    }
                }
                if (age % 4 == 0) Fx.blood(base.clone().add(0, 0.2, 0), 3, 0.3);
                age += 2;
            }
        }.runTaskTimer(plugin, 0L, 2L);
        return true;
    }

    /** 7. Blutsturm: Blutwelle um dich, verletzt Gegner, lässt sie bluten und heilt dich. */
    static boolean bloodNova(SeelenPlugin plugin, Player p) {
        World w = p.getWorld();
        Location c = p.getLocation().add(0, 0.2, 0);
        w.playSound(c, Sound.ENTITY_GENERIC_EXPLODE, 2f, 0.5f);
        w.playSound(c, Sound.ENTITY_WARDEN_SONIC_BOOM, 1f, 1.2f);
        double healed = 0;
        for (LivingEntity e : w.getNearbyLivingEntities(c, 9)) {
            if (!Fx.valid(plugin, p, e)) continue;
            e.damage(14, p);
            e.addPotionEffect(new PotionEffect(PotionEffectType.WITHER, 60, 0, false, true, true));
            Vector v = e.getLocation().toVector().subtract(c.toVector());
            if (v.lengthSquared() < 1e-4) v = new Vector(0, 1, 0);
            e.setVelocity(v.normalize().multiply(1.2).setY(0.4));
            Fx.blood(e.getLocation().add(0, 1, 0), 30, 0.5);
            healed = Math.min(10, healed + 2);
        }
        if (healed > 0) plugin.heal(p, healed);
        new BukkitRunnable() {
            int age = 0;
            @Override public void run() {
                if (age > 10) { cancel(); return; }
                double r = 1 + age * 0.85;
                Fx.ring(c, r, 48, l -> Fx.blood(l, 2, 0.05));
                Fx.ring(c.clone().add(0, 0.6, 0), r * 0.9, 36, l -> Fx.shadow(l, 1, 0.05));
                age++;
            }
        }.runTaskTimer(plugin, 0L, 1L);
        return true;
    }

    /** 8. Blutschild: rotierende rote Ringe außerhalb des Spielers. Weniger Schaden, fängt Projektile ab, stößt Gegner weg. */
    static boolean shield(SeelenPlugin plugin, Player p) {
        World w = p.getWorld();
        p.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, 160, 1, false, false, true));
        p.addPotionEffect(new PotionEffect(PotionEffectType.ABSORPTION, 160, 1, false, false, true));
        w.playSound(p.getLocation(), Sound.BLOCK_BEACON_ACTIVATE, 2f, 0.5f);
        p.sendActionBar(Component.text("Blutschild aktiv", NamedTextColor.DARK_RED));
        double[] heights = {0.15, 0.9, 1.7};
        double[] radii = {3.2, 3.5, 3.0};
        new BukkitRunnable() {
            int age = 0;
            @Override public void run() {
                if (age >= 160 || !p.isOnline() || p.isDead()) { cancel(); return; }
                Location c = p.getLocation();
                double spin = age * 0.12;
                for (int i = 0; i < 3; i++) {
                    for (int k = 0; k < 40; k++) {
                        double a = spin * (i % 2 == 0 ? 1 : -1) + k * (Math.PI * 2 / 40);
                        double r = radii[i] + Math.sin(a * 3 + age * 0.1) * 0.1;
                        Location l = c.clone().add(Math.cos(a) * r, heights[i] + Math.sin(a * 2) * 0.15, Math.sin(a) * r);
                        Fx.dot(l, (k + i) % 2 == 0);
                    }
                }
                for (Entity e : w.getNearbyEntities(c, 4, 4, 4)) {
                    if (e instanceof Projectile pr) {
                        boolean own = pr.getShooter() instanceof Player sp && sp.equals(p);
                        if (!own && pr.getLocation().distanceSquared(c) <= 3.8 * 3.8) {
                            Fx.blood(pr.getLocation(), 6, 0.15);
                            pr.remove();
                        }
                    } else if (e instanceof LivingEntity le && Fx.valid(plugin, p, le)
                            && le.getLocation().distanceSquared(c) <= 3.6 * 3.6) {
                        Vector v = le.getLocation().toVector().subtract(c.toVector());
                        if (v.lengthSquared() < 1e-4) v = new Vector(0, 0.1, 0);
                        le.setVelocity(v.normalize().multiply(0.6).setY(0.2));
                        if (age % 10 == 0) le.damage(2, p);
                    }
                }
                age++;
            }
        }.runTaskTimer(plugin, 0L, 1L);
        return true;
    }

    /** 9. Schattenform: Du verschwindest, springst als Schatten von Gegner zu Gegner und hinterlässt Nachbilder und rote Schnitte. */
    static boolean shadowForm(SeelenPlugin plugin, Player p) {
        World w = p.getWorld();
        Location start = p.getLocation().clone();
        List<LivingEntity> found = new ArrayList<>();
        for (LivingEntity e : w.getNearbyLivingEntities(start, 14)) {
            if (Fx.valid(plugin, p, e)) found.add(e);
        }
        if (found.isEmpty()) {
            p.sendActionBar(Component.text("Keine Ziele in der Nähe", NamedTextColor.GRAY));
            return false;
        }
        found.sort(java.util.Comparator.<LivingEntity>comparingDouble(e -> e.getLocation().distanceSquared(start)));
        List<LivingEntity> targets = found.size() > 6 ? new ArrayList<>(found.subList(0, 6)) : found;
        int strikes = Math.max(5, Math.min(8, targets.size() * 2));   // auch bei wenigen Zielen mehrere Hiebe
        int total = 10 + strikes * 6 + 10;
        p.addPotionEffect(new PotionEffect(PotionEffectType.INVISIBILITY, total + 10, 0, false, false, false));
        p.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, total + 10, 4, false, false, false));
        Fx.afterimage(start, start.getYaw());
        Fx.shadow(start.clone().add(0, 1, 0), 60, 0.5);
        w.playSound(start, Sound.ENTITY_ENDERMAN_TELEPORT, 1.5f, 0.5f);
        new BukkitRunnable() {
            int age = 0, done = 0;
            @Override public void run() {
                if (!p.isOnline() || p.isDead()) { end(); return; }
                if (age >= 10 && (age - 10) % 6 == 0 && done < strikes) {
                    LivingEntity t = null;
                    for (int i = 0; i < targets.size() && t == null; i++) {
                        LivingEntity cand = targets.get((done + i) % targets.size());
                        if (cand.isValid() && !cand.isDead()) t = cand;
                    }
                    if (t == null) { end(); return; }
                    hit(t);
                    done++;
                }
                if (age >= total) { end(); return; }
                age++;
            }

            void hit(LivingEntity t) {
                Location from = p.getLocation();
                Fx.afterimage(from, from.getYaw());
                Location tl = t.getLocation();
                Vector off = from.toVector().subtract(tl.toVector());
                off.setY(0);
                if (off.lengthSquared() < 1e-4) off = new Vector(1, 0, 0);
                off.normalize().multiply(1.6);
                Location to = tl.clone().add(off);
                if (!to.getBlock().isPassable() || !to.clone().add(0, 1, 0).getBlock().isPassable()) to = tl.clone();
                to.setDirection(tl.toVector().subtract(to.toVector()));
                Fx.line(from.clone().add(0, 1, 0), to.clone().add(0, 1, 0), 0.4);   // Spur des Sprungs
                p.teleport(to);
                Fx.afterimage(to, to.getYaw());
                Location mid = tl.clone().add(0, 1, 0);
                ThreadLocalRandom r = ThreadLocalRandom.current();
                for (int i = 0; i < 3; i++) {   // lange rote Schnitte durch das Ziel
                    double yaw = r.nextDouble(0, Math.PI * 2), pitch = r.nextDouble(-1.0, 1.0);
                    Vector d = new Vector(Math.cos(yaw) * Math.cos(pitch), Math.sin(pitch), Math.sin(yaw) * Math.cos(pitch));
                    Fx.line(mid.clone().add(d.clone().multiply(-4.5)), mid.clone().add(d.clone().multiply(4.5)), 0.3);
                }
                w.spawnParticle(Particle.SWEEP_ATTACK, mid, 1);
                Fx.blood(mid, 15, 0.4);
                w.playSound(mid, Sound.ENTITY_PLAYER_ATTACK_SWEEP, 1.2f, 0.6f);
                t.damage(7, p);
                t.setVelocity(new Vector(0, 0.7, 0));
            }

            void end() {
                cancel();
                p.removePotionEffect(PotionEffectType.INVISIBILITY);
                p.removePotionEffect(PotionEffectType.RESISTANCE);
                Fx.shadow(p.getLocation().add(0, 1, 0), 40, 0.4);
                w.playSound(p.getLocation(), Sound.ENTITY_ENDERMAN_TELEPORT, 1f, 1.2f);
            }
        }.runTaskTimer(plugin, 0L, 1L);
        return true;
    }
}
