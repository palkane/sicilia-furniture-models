package furniture;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

/** A baked item model: boxes with textures already resolved. The front of every finished model faces north. */
final class Model {
    static final String[] SIDES = {"north", "east", "south", "west", "up", "down"};
    static Path source;

    static final class Face {
        String texture;
        double[] uv;
        int rotation;
        int tint = -1;

        Face copy() {
            Face f = new Face();
            f.texture = texture;
            f.uv = uv.clone();
            f.rotation = rotation;
            f.tint = tint;
            return f;
        }
    }

    static final class Box {
        double[] from, to, origin;
        char axis;
        double angle;
        int light;
        final Map<String, Face> faces = new LinkedHashMap<>();

        Box copy() {
            Box b = new Box();
            b.from = from.clone();
            b.to = to.clone();
            b.origin = origin == null ? null : origin.clone();
            b.axis = axis;
            b.angle = angle;
            b.light = light;
            faces.forEach((k, v) -> b.faces.put(k, v.copy()));
            return b;
        }
    }

    final List<Box> boxes = new ArrayList<>();
    private final Map<String, String> keys = new LinkedHashMap<>();

    static Model empty() { return new Model(); }

    /** Reads an upstream model, e.g. {@code mcf20/sofa_single}; pairs are texture key, texture. */
    static Model of(String name, String... textures) {
        JsonObject json;
        try {
            json = JsonParser.parseString(Files.readString(source.resolve(name + ".json"))).getAsJsonObject();
        } catch (IOException e) {
            throw new IllegalStateException(name, e);
        }
        Model m = new Model();
        if (json.has("textures"))
            json.getAsJsonObject("textures").entrySet().forEach(e -> m.keys.put(e.getKey(), modern(e.getValue().getAsString())));
        for (int i = 0; i < textures.length; i += 2) m.keys.put(textures[i], modern(textures[i + 1]));
        for (JsonElement item : json.getAsJsonArray("elements")) {
            JsonObject e = item.getAsJsonObject();
            Box b = new Box();
            b.from = doubles(e.getAsJsonArray("from"));
            b.to = doubles(e.getAsJsonArray("to"));
            if (e.has("rotation")) {
                JsonObject r = e.getAsJsonObject("rotation");
                b.origin = doubles(r.getAsJsonArray("origin"));
                b.axis = r.get("axis").getAsString().charAt(0);
                b.angle = r.get("angle").getAsDouble();
            }
            for (var side : e.getAsJsonObject("faces").entrySet()) {
                JsonObject f = side.getValue().getAsJsonObject();
                Face face = new Face();
                face.texture = m.resolve(f.get("texture").getAsString(), name);
                face.uv = f.has("uv") ? doubles(f.getAsJsonArray("uv")) : project(side.getKey(), b.from, b.to);
                face.rotation = f.has("rotation") ? f.get("rotation").getAsInt() : 0;
                face.tint = f.has("tintindex") ? f.get("tintindex").getAsInt() : -1;
                b.faces.put(side.getKey(), face);
            }
            m.boxes.add(b);
        }
        return m;
    }

    private String resolve(String ref, String name) {
        for (int i = 0; ref.startsWith("#"); i++) {
            String next = keys.get(ref.substring(1));
            if (next == null || i > 8) throw new IllegalStateException(name + " " + ref);
            ref = next;
        }
        return ref;
    }

    static String modern(String t) {
        if (t.startsWith("#")) return t;
        String n = t.replace("minecraft:", "").replaceFirst("^blocks?/", "");
        if (n.startsWith("cfm:")) return "siciliafurniture/" + n.substring(n.lastIndexOf('/') + 1);
        n = n.replaceFirst("^concrete_silver$", "light_gray_concrete").replaceFirst("^concrete_(.+)$", "$1_concrete")
                .replaceFirst("^hardened_clay_stained_(.+)$", "$1_terracotta").replaceFirst("^wool_colored_(.+)$", "$1_wool")
                .replaceFirst("^planks_big_oak$", "dark_oak_planks").replaceFirst("^planks_(.+)$", "$1_planks")
                .replaceFirst("^log_(.+)$", "$1_log").replaceFirst("^glass_(.+)$", "$1_stained_glass");
        return switch (n) {
            case "stone_slab_top" -> "smooth_stone";
            case "anvil_base" -> "anvil";
            default -> n;
        };
    }

    Model add(Model other) {
        other.boxes.forEach(b -> boxes.add(b.copy()));
        return this;
    }

    Model box(double x1, double y1, double z1, double x2, double y2, double z2, String texture, String... sides) {
        Box b = new Box();
        b.from = new double[] {x1, y1, z1};
        b.to = new double[] {x2, y2, z2};
        for (String side : sides.length == 0 ? SIDES : sides) {
            Face f = new Face();
            f.texture = texture;
            f.uv = project(side, b.from, b.to);
            b.faces.put(side, f);
        }
        boxes.add(b);
        return this;
    }

    private Box last() { return boxes.getLast(); }

    Model tilt(char axis, double angle, double x, double y, double z) {
        last().axis = axis;
        last().angle = angle;
        last().origin = new double[] {x, y, z};
        return this;
    }

    Model uv(String side, double u1, double v1, double u2, double v2) {
        last().faces.get(side).uv = new double[] {u1, v1, u2, v2};
        return this;
    }

    Model glow(int level) {
        last().light = level;
        return this;
    }

    Model glow(String texture, int level) {
        for (Box b : boxes) if (b.faces.values().stream().anyMatch(f -> f.texture.equals(texture))) b.light = level;
        return this;
    }

    Model tint(String texture, int index) {
        for (Box b : boxes) for (Face f : b.faces.values()) if (f.texture.equals(texture)) f.tint = index;
        return this;
    }

    /** Renumbers upstream tint indexes; untinted faces are -1. */
    Model retint(int from, int to) {
        for (Box b : boxes) for (Face f : b.faces.values()) if (f.tint == from) f.tint = to;
        return this;
    }

    Model swap(String texture, String other) {
        for (Box b : boxes) for (Face f : b.faces.values()) if (f.texture.equals(texture)) f.texture = other;
        return this;
    }

    Model drop(Predicate<Box> unwanted) {
        boxes.removeIf(unwanted);
        return this;
    }

    static boolean uses(Box box, String texture) {
        return box.faces.values().stream().anyMatch(f -> f.texture.equals(texture));
    }

    Model move(double x, double y, double z) {
        double[] d = {x, y, z};
        for (Box b : boxes) for (int i = 0; i < 3; i++) {
            b.from[i] += d[i];
            b.to[i] += d[i];
            if (b.origin != null) b.origin[i] += d[i];
        }
        return this;
    }

    /** Quarter turns clockwise seen from above: what faced west faces north after one. */
    Model turn(int quarters) {
        for (int q = 0; q < quarters; q++) for (Box b : boxes) {
            double[] f = b.from, t = b.to;
            b.from = new double[] {16 - t[2], f[1], f[0]};
            b.to = new double[] {16 - f[2], t[1], t[0]};
            if (b.origin != null) b.origin = new double[] {16 - b.origin[2], b.origin[1], b.origin[0]};
            if (b.axis == 'x') b.axis = 'z';
            else if (b.axis == 'z') {
                b.axis = 'x';
                b.angle = -b.angle;
            }
            Map<String, Face> old = new LinkedHashMap<>(b.faces);
            b.faces.clear();
            old.forEach((side, face) -> {
                if (side.equals("up")) face.rotation = (face.rotation + 90) % 360;
                if (side.equals("down")) face.rotation = (face.rotation + 270) % 360;
                b.faces.put(switch (side) {
                    case "north" -> "east";
                    case "east" -> "south";
                    case "south" -> "west";
                    case "west" -> "north";
                    default -> side;
                }, face);
            });
        }
        return this;
    }

    /** Stands a floor model up against the south wall: its underside becomes its back. */
    Model stand() {
        for (Box b : boxes) {
            double[] f = b.from, t = b.to;
            b.from = new double[] {f[0], f[2], 16 - t[1]};
            b.to = new double[] {t[0], t[2], 16 - f[1]};
            if (b.origin != null) b.origin = new double[] {b.origin[0], b.origin[2], 16 - b.origin[1]};
            if (b.axis == 'y') {
                b.axis = 'z';
                b.angle = -b.angle;
            } else if (b.axis == 'z') b.axis = 'y';
            Map<String, Face> old = new LinkedHashMap<>(b.faces);
            b.faces.clear();
            old.forEach((side, face) -> {
                String to = switch (side) {
                    case "up" -> "north";
                    case "north" -> "down";
                    case "down" -> "south";
                    case "south" -> "up";
                    default -> side;
                };
                face.uv = project(to, b.from, b.to);
                face.rotation = 0;
                b.faces.put(to, face);
            });
        }
        return this;
    }

    static double[] project(String side, double[] f, double[] t) {
        double[] uv = switch (side) {
            case "up" -> new double[] {f[0], f[2], t[0], t[2]};
            case "down" -> new double[] {f[0], 16 - t[2], t[0], 16 - f[2]};
            case "north" -> new double[] {16 - t[0], 16 - t[1], 16 - f[0], 16 - f[1]};
            case "south" -> new double[] {f[0], 16 - t[1], t[0], 16 - f[1]};
            case "west" -> new double[] {f[2], 16 - t[1], t[2], 16 - f[1]};
            default -> new double[] {16 - t[2], 16 - t[1], 16 - f[2], 16 - f[1]};
        };
        for (int i = 0; i < 2; i++) {
            double size = Math.min(16, uv[i + 2] - uv[i]);
            double start = ((uv[i] % 16) + 16) % 16;
            if (start + size > 16) start = 16 - size;
            uv[i] = start;
            uv[i + 2] = start + size;
        }
        return uv;
    }

    double[] bounds() {
        double[] r = {99, 99, 99, -99, -99, -99};
        for (Box b : boxes) for (int i = 0; i < 3; i++) {
            r[i] = Math.min(r[i], b.from[i]);
            r[i + 3] = Math.max(r[i + 3], b.to[i]);
        }
        return r;
    }

    JsonObject json() {
        JsonObject root = new JsonObject();
        root.addProperty("parent", "minecraft:block/block");
        double[] at = bounds();
        double size = Math.max(16, Math.max(at[4] - at[1], Math.max(at[3] - at[0], at[5] - at[2]) * 1.15));
        double scale = round(0.625 * 16 / size);
        JsonObject gui = new JsonObject();
        gui.add("rotation", array(30, 225, 0));
        double cx = ((at[0] + at[3]) / 2 - 8) * scale, cy = ((at[1] + at[4]) / 2 - 8) * scale, cz = ((at[2] + at[5]) / 2 - 8) * scale;
        double a = Math.toRadians(225), sx = cx * Math.cos(a) + cz * Math.sin(a), sz = -cx * Math.sin(a) + cz * Math.cos(a);
        double p = Math.toRadians(30);
        gui.add("translation", array(round(-sx), round(-(cy * Math.cos(p) - sz * Math.sin(p))), 0));
        gui.add("scale", array(scale, scale, scale));
        JsonObject display = new JsonObject();
        display.add("gui", gui);
        root.add("display", display);
        Map<String, String> used = new LinkedHashMap<>();
        JsonArray elements = new JsonArray();
        for (Box b : boxes) {
            for (int i = 0; i < 3; i++)
                if (b.from[i] < -16 || b.to[i] > 32 || b.from[i] > b.to[i]) throw new IllegalStateException("box out of range " + java.util.Arrays.toString(b.from) + java.util.Arrays.toString(b.to));
            JsonObject e = new JsonObject();
            e.add("from", array(b.from));
            e.add("to", array(b.to));
            if (b.origin != null && b.angle != 0) {
                JsonObject r = new JsonObject();
                r.add("origin", array(b.origin));
                r.addProperty("axis", String.valueOf(b.axis));
                r.addProperty("angle", trim(b.angle));
                e.add("rotation", r);
            }
            if (b.light > 0) e.addProperty("light_emission", b.light);
            JsonObject faces = new JsonObject();
            b.faces.forEach((side, f) -> {
                String key = used.computeIfAbsent(f.texture, k -> String.valueOf(used.size()));
                JsonObject out = new JsonObject();
                out.add("uv", array(f.uv));
                if (f.rotation != 0) out.addProperty("rotation", f.rotation);
                out.addProperty("texture", "#" + key);
                if (f.tint >= 0) out.addProperty("tintindex", f.tint);
                faces.add(side, out);
            });
            e.add("faces", faces);
            elements.add(e);
        }
        JsonObject textures = new JsonObject();
        used.forEach((texture, key) -> textures.addProperty(key, "minecraft:block/" + texture));
        textures.addProperty("particle", "minecraft:block/" + used.keySet().iterator().next());
        root.add("textures", textures);
        root.add("elements", elements);
        return root;
    }

    int tints() {
        int max = -1;
        for (Box b : boxes) for (Face f : b.faces.values()) max = Math.max(max, f.tint);
        return max + 1;
    }

    static double round(double v) { return Math.round(v * 1000) / 1000.0; }

    private static Number trim(double v) {
        double r = round(v);
        return r == Math.rint(r) ? (Number) (int) r : (Number) r;
    }

    private static JsonArray array(double... values) {
        JsonArray a = new JsonArray();
        for (double v : values) a.add(trim(v));
        return a;
    }

    private static double[] doubles(JsonArray a) {
        double[] r = new double[a.size()];
        for (int i = 0; i < r.length; i++) r[i] = a.get(i).getAsDouble();
        return r;
    }
}
