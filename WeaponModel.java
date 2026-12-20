package de.seelen;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.BlockDisplay;
import org.bukkit.entity.Display;
import org.bukkit.util.Transformation;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;

/**
 * Das Aussehen der Seelenwaffe, zusammengesetzt aus Block-Displays (kein Resource Pack nötig).
 * Nachgebaut nach den Bildern: lange schwarze Klinge, roter Streifen an der Kante,
 * gezackter Rücken, roter Griff und rote Akzente. Kurze, breite Klinge (kein Katana), zur Spitze schmaler, mit Hohlkehle, Zacken und gewickeltem Griff.
 * Koordinaten: y = entlang der Klinge (Spitze oben), x = Breite, z = Dicke. Einheit = Blöcke.
 */
public final class WeaponModel {
    private WeaponModel() {}

    private record Part(float cx, float cy, float cz, float sx, float sy, float sz, Material mat, boolean glow) {}

    private static final List<Part> PARTS = new ArrayList<>();

    static {
        Material black = Material.BLACK_CONCRETE;
        Material stone = Material.DEEPSLATE_TILES;
        Material red = Material.RED_CONCRETE;
        PARTS.add(new Part(-0.07f, 0.07f, 0f, 0.03f, 0.16f, 0.05f, black, false));
        PARTS.add(new Part(-0.04f, 0.155f, 0f, 0.09f, 0.03f, 0.05f, black, false));
        PARTS.add(new Part(0.06f, 0.03f, 0f, 0.03f, 0.1f, 0.05f, black, false));
        PARTS.add(new Part(0.035f, 0.095f, 0f, 0.08f, 0.03f, 0.05f, black, false));
        PARTS.add(new Part(0f, 0.34f, 0f, 0.07f, 0.46f, 0.06f, black, false));
        PARTS.add(new Part(0f, 0.16f, 0f, 0.095f, 0.025f, 0.065f, stone, false));
        PARTS.add(new Part(0f, 0.23f, 0f, 0.095f, 0.025f, 0.065f, stone, false));
        PARTS.add(new Part(0f, 0.3f, 0f, 0.095f, 0.025f, 0.065f, stone, false));
        PARTS.add(new Part(0f, 0.37f, 0f, 0.095f, 0.025f, 0.065f, stone, false));
        PARTS.add(new Part(0f, 0.44f, 0f, 0.095f, 0.025f, 0.065f, stone, false));
        PARTS.add(new Part(0f, 0.51f, 0f, 0.095f, 0.025f, 0.065f, stone, false));
        PARTS.add(new Part(-0.11f, 0.62f, 0f, 0.03f, 0.2f, 0.05f, black, false));
        PARTS.add(new Part(-0.085f, 0.715f, 0f, 0.06f, 0.025f, 0.05f, black, false));
        PARTS.add(new Part(-0.085f, 0.525f, 0f, 0.06f, 0.025f, 0.05f, black, false));
        PARTS.add(new Part(0.11f, 0.6f, 0f, 0.03f, 0.14f, 0.05f, black, false));
        PARTS.add(new Part(0.085f, 0.665f, 0f, 0.06f, 0.025f, 0.05f, black, false));
        PARTS.add(new Part(0.085f, 0.535f, 0f, 0.06f, 0.025f, 0.05f, black, false));
        PARTS.add(new Part(0f, 0.7f, 0f, 0.12f, 0.05f, 0.06f, stone, false));
        PARTS.add(new Part(0f, 1f, 0f, 0.17f, 0.56f, 0.05f, black, false));
        PARTS.add(new Part(0f, 1.4f, 0f, 0.16f, 0.26f, 0.05f, black, false));
        PARTS.add(new Part(0f, 1.6f, 0f, 0.13f, 0.16f, 0.05f, black, false));
        PARTS.add(new Part(0f, 1.72f, 0f, 0.09f, 0.1f, 0.05f, black, false));
        PARTS.add(new Part(0f, 1.8f, 0f, 0.05f, 0.08f, 0.05f, black, false));
        PARTS.add(new Part(0.045f, 1.05f, 0.026f, 0.05f, 0.62f, 0.01f, stone, false));
        PARTS.add(new Part(0.04f, 1.45f, 0.026f, 0.05f, 0.22f, 0.01f, stone, false));
        PARTS.add(new Part(-0.105f, 0.82f, 0f, 0.04f, 0.19f, 0.052f, red, true));
        PARTS.add(new Part(-0.12f, 1f, 0f, 0.04f, 0.19f, 0.052f, red, true));
        PARTS.add(new Part(-0.105f, 1.18f, 0f, 0.04f, 0.19f, 0.052f, red, true));
        PARTS.add(new Part(-0.12f, 1.36f, 0f, 0.04f, 0.19f, 0.052f, red, true));
        PARTS.add(new Part(-0.105f, 1.54f, 0f, 0.04f, 0.19f, 0.052f, red, true));
        PARTS.add(new Part(-0.035f, 0.85f, 0.027f, 0.028f, 0.12f, 0.01f, red, true));
        PARTS.add(new Part(0f, 0.925f, 0.027f, 0.1f, 0.024f, 0.01f, red, true));
        PARTS.add(new Part(0.035f, 1f, 0.027f, 0.028f, 0.12f, 0.01f, red, true));
        PARTS.add(new Part(0f, 1.075f, 0.027f, 0.1f, 0.024f, 0.01f, red, true));
        PARTS.add(new Part(-0.035f, 1.15f, 0.027f, 0.028f, 0.12f, 0.01f, red, true));
        PARTS.add(new Part(0f, 1.225f, 0.027f, 0.1f, 0.024f, 0.01f, red, true));
        PARTS.add(new Part(0.035f, 1.3f, 0.027f, 0.028f, 0.12f, 0.01f, red, true));
        PARTS.add(new Part(0f, 1.375f, 0.027f, 0.1f, 0.024f, 0.01f, red, true));
        PARTS.add(new Part(-0.035f, 1.45f, 0.027f, 0.028f, 0.12f, 0.01f, red, true));
        PARTS.add(new Part(0f, 1.525f, 0.027f, 0.1f, 0.024f, 0.01f, red, true));
        PARTS.add(new Part(0.035f, 1.6f, 0.027f, 0.028f, 0.12f, 0.01f, red, true));
        PARTS.add(new Part(0f, 1.675f, 0.027f, 0.1f, 0.024f, 0.01f, red, true));
        PARTS.add(new Part(0.05f, 1.62f, 0.027f, 0.03f, 0.03f, 0.01f, red, true));
        PARTS.add(new Part(-0.05f, 1.7f, 0f, 0.025f, 0.12f, 0.052f, red, true));
        PARTS.add(new Part(-0.035f, 1.8f, 0f, 0.02f, 0.06f, 0.052f, red, true));
    }

    /** Erzeugt alle Teile am selben Punkt. Klinge liegt schräg über dem Rücken. */
    public static List<BlockDisplay> spawnSheathed(Location loc, float scale, float rollDeg) {
        // Drehung in der Ebene des Rückens: 0 = Klinge nach oben, 90 = nach links, 135 = schräg nach rechts unten, 180 = gerade nach unten
        Quaternionf r = new Quaternionf().rotateZ((float) Math.toRadians(rollDeg));
        List<BlockDisplay> out = new ArrayList<>();
        for (Part p : PARTS) {
            Vector3f corner = new Vector3f(p.cx() - p.sx() / 2, p.cy() - p.sy() / 2, p.cz() - p.sz() / 2).mul(scale);
            Vector3f t = r.transform(corner, new Vector3f());
            Vector3f s = new Vector3f(p.sx(), p.sy(), p.sz()).mul(scale);
            BlockDisplay d = loc.getWorld().spawn(loc, BlockDisplay.class, e -> {
                e.setBlock(p.mat().createBlockData());
                e.setTransformation(new Transformation(t, new Quaternionf(r), s, new Quaternionf()));
                if (p.glow()) e.setBrightness(new Display.Brightness(15, 15));
                e.setPersistent(false);
                e.setTeleportDuration(2);
            });
            out.add(d);
        }
        return out;
    }

    /** Teile als reine Zahlen, daraus erzeugt PackBuilder das Item-Modell fürs Resource Pack. */
    public static List<PackBuilder.Box> boxes() {
        List<PackBuilder.Box> out = new ArrayList<>();
        for (Part p : PARTS) {
            String m = p.mat() == Material.RED_CONCRETE ? "red" : p.mat() == Material.DEEPSLATE_TILES ? "stone" : "black";
            out.add(new PackBuilder.Box(p.cx(), p.cy(), p.cz(), p.sx(), p.sy(), p.sz(), m));
        }
        return out;
    }
}
