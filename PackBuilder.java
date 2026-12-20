package de.seelen;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/** Erzeugt das Resource Pack (Item-Modell "seelen:seelenwaffe") komplett im Speicher aus den Modell-Teilen. */
public final class PackBuilder {
    private PackBuilder() {}

    /** Ein Quader des Modells in Blöcken (Mitte und Größe). mat = black, stone oder red. */
    public record Box(double cx, double cy, double cz, double sx, double sy, double sz, String mat) {}

    public static byte[] build(List<Box> boxes) throws Exception {
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        try (ZipOutputStream z = new ZipOutputStream(bos)) {
            put(z, "pack.mcmeta", "{\"pack\":{\"description\":\"\u00a74Seelenwaffe \u00a77- Modell\",\"min_format\":84,\"max_format\":200}}");
            put(z, "assets/seelen/items/seelenwaffe.json", "{\"model\":{\"type\":\"minecraft:model\",\"model\":\"seelen:item/seelenwaffe\"}}");
            put(z, "assets/seelen/models/item/seelenwaffe.json", modelJson(boxes));
        }
        return bos.toByteArray();
    }

    private static void put(ZipOutputStream z, String name, String content) throws Exception {
        z.putNextEntry(new ZipEntry(name));
        z.write(content.getBytes(StandardCharsets.UTF_8));
        z.closeEntry();
    }

    private static String n(double v) { return String.format(Locale.ROOT, "%.4f", v); }

    static String modelJson(List<Box> boxes) {
        double ymin = Double.MAX_VALUE;
        for (Box b : boxes) ymin = Math.min(ymin, (b.cy() - b.sy() / 2) * 16);
        double ox = 3.0, oy = 0.5 - ymin, oz = 8.0; // Griffende unten links, Modell leicht schräg wie ein Sprite-Schwert
        String[] faces = {"north", "south", "east", "west", "up", "down"};
        StringBuilder sb = new StringBuilder();
        sb.append("{\"textures\":{\"black\":\"minecraft:block/black_concrete\",\"stone\":\"minecraft:block/deepslate_tiles\","
                + "\"red\":\"minecraft:block/red_concrete\",\"particle\":\"minecraft:block/black_concrete\"},"
                + "\"gui_light\":\"front\",\"elements\":[");
        boolean first = true;
        for (Box b : boxes) {
            if (!first) sb.append(',');
            first = false;
            sb.append("{\"from\":[").append(n((b.cx() - b.sx() / 2) * 16 + ox)).append(',')
              .append(n((b.cy() - b.sy() / 2) * 16 + oy)).append(',')
              .append(n((b.cz() - b.sz() / 2) * 16 + oz)).append("],\"to\":[")
              .append(n((b.cx() + b.sx() / 2) * 16 + ox)).append(',')
              .append(n((b.cy() + b.sy() / 2) * 16 + oy)).append(',')
              .append(n((b.cz() + b.sz() / 2) * 16 + oz)).append("],")
              .append("\"rotation\":{\"origin\":[3,0.5,8],\"axis\":\"z\",\"angle\":-45},\"faces\":{");
            String face = "{\"texture\":\"#" + b.mat() + "\"" + ("red".equals(b.mat()) ? ",\"light_emission\":15" : "") + "}";
            for (int i = 0; i < faces.length; i++) {
                if (i > 0) sb.append(',');
                sb.append('"').append(faces[i]).append("\":").append(face);
            }
            sb.append("}}");
        }
        sb.append("],\"display\":{"
                + "\"thirdperson_righthand\":{\"rotation\":[0,-90,55],\"translation\":[0,4,0.5],\"scale\":[0.85,0.85,0.85]},"
                + "\"thirdperson_lefthand\":{\"rotation\":[0,90,-55],\"translation\":[0,4,0.5],\"scale\":[0.85,0.85,0.85]},"
                + "\"firstperson_righthand\":{\"rotation\":[0,-90,25],\"translation\":[1.13,3.2,1.13],\"scale\":[0.55,0.55,0.55]},"
                + "\"firstperson_lefthand\":{\"rotation\":[0,90,-25],\"translation\":[1.13,3.2,1.13],\"scale\":[0.55,0.55,0.55]},"
                + "\"gui\":{\"rotation\":[0,0,0],\"translation\":[-3.7,-2.1,0],\"scale\":[0.62,0.62,0.62]},"
                + "\"ground\":{\"rotation\":[0,0,0],\"translation\":[0,2,0],\"scale\":[0.5,0.5,0.5]},"
                + "\"fixed\":{\"rotation\":[0,180,0],\"translation\":[-3.7,-2.1,0],\"scale\":[0.62,0.62,0.62]}}}");
        return sb.toString();
    }
}
