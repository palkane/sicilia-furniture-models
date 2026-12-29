package furniture;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Predicate;
import javax.imageio.ImageIO;

/** Builds every model and texture from the upstream sources. args: upstream folder, output resource pack. */
public final class Generate {
    private static final Gson GSON = new GsonBuilder().disableHtmlEscaping().create();
    private static final Map<String, Model> MODELS = new LinkedHashMap<>();

    public static void main(String[] args) throws IOException {
        Path in = Path.of(args[0]), assets = Path.of(args[1]).resolve("assets/minecraft");
        Model.source = in;
        seats();
        tables();
        storage();
        kitchen();
        bathroom();
        lights();
        small();
        for (var e : MODELS.entrySet()) {
            Path file = assets.resolve("models/siciliafurniture/" + e.getKey() + ".json");
            Files.createDirectories(file.getParent());
            Files.writeString(file, GSON.toJson(e.getValue().json()));
        }
        Path blocks = assets.resolve("textures/block/siciliafurniture");
        image(blocks.resolve("tv.png"), Art.television());
        image(blocks.resolve("toast_side.png"), Art.slice());
        image(blocks.resolve("mesh.png"), ImageIO.read(in.resolve("textures/mesh.png").toFile()));
        image(assets.resolve("textures/item/siciliafurniture/toast.png"), Art.toast());
        Path item = assets.resolve("models/siciliafurniture/toast.json");
        JsonObject flat = new JsonObject(), layers = new JsonObject();
        flat.addProperty("parent", "minecraft:item/generated");
        layers.addProperty("layer0", "minecraft:item/siciliafurniture/toast");
        flat.add("textures", layers);
        Files.createDirectories(item.getParent());
        Files.writeString(item, GSON.toJson(flat));
        System.out.println(MODELS.size() + " models");
    }

    private static void put(String name, Model model) { MODELS.put(name, model); }

    private static void seats() {
        put("sofa", oak("sofa_single").tint("white_wool", 0));
        for (String s : new String[] {"left", "middle", "right", "corner_left", "corner_right"}) put("sofa_" + s, oak("sofa_" + s).tint("white_wool", 0));
        put("grand_chair", Model.of("mcf12/grand_chair", "1", "white_wool").turn(2).tint("white_wool", 0));
        put("bar_stool", Model.of("mcf12/bar_stool", "1", "white_wool", "2", "light_gray_concrete", "3", "white_concrete", "4", "light_gray_concrete").turn(2)
                .tint("white_wool", 0).tint("white_terracotta", 0));
        put("lounge_chair", lounger());
    }

    private static void tables() {
        put("dining_table", oak("table_center").add(legs(b -> false)));
        put("dining_table_end", oak("table_center").add(legs(b -> b.from[2] < 8)));
        put("dining_table_middle", oak("table_center"));
        put("dining_table_corner", oak("table_center").add(legs(b -> b.from[2] < 8 || b.from[0] < 8)));
        put("coffee_table", oak("coffee_table_short_all"));
        put("coffee_table_end", oak("coffee_table_short_two"));
        put("coffee_table_middle", oak("coffee_table_short_none"));
        put("desk", oak("desk_single"));
        for (String s : new String[] {"left", "middle", "right"}) put("desk_" + s, oak("desk_" + s));
        put("outdoor_table", Model.of("mcf12/table_outdoor_single", "1", "stripped_spruce_log").turn(2));
    }

    private static void storage() {
        put("desk_cabinet", oak("desk_cabinet_single_closed"));
        put("desk_cabinet_open", oak("desk_cabinet_single_open"));
        put("bedside_cabinet", oak("bedside_cabinet_closed"));
        put("bedside_cabinet_open", oak("bedside_cabinet_open"));
        put("cabinet", oak("cabinet_closed"));
        put("cabinet_open", oak("cabinet_open"));
        put("wall_cabinet", Model.of("mcf12/wall_cabinet", "1", "oak_planks", "2", "gray_concrete").turn(1));
        put("bin", Model.of("mcf12/bin", "1", "white_concrete", "2", "light_gray_concrete").turn(1));
        put("mail_box", oak("mail_box"));
        put("mail_box_mail", oak("mail_box").box(4.4, 14, 8, 5, 20, 9, "light_gray_concrete").box(4.4, 18, 5, 5, 20.5, 8, "red_concrete"));
    }

    private static void kitchen() {
        put("kitchen_counter", counter("kitchen_counter_default"));
        put("kitchen_counter_corner_left", counter("kitchen_counter_left_corner"));
        put("kitchen_counter_corner_right", counter("kitchen_counter_right_corner"));
        put("kitchen_drawer", counter("kitchen_drawer_closed"));
        put("kitchen_drawer_open", counter("kitchen_drawer_open"));
        put("kitchen_sink", counter("kitchen_sink"));
        put("kitchen_sink_on", counter("kitchen_sink").add(Model.empty().box(2, 11, 2, 14, 12, 12, "water_still", "up").tint("water_still", 1)).add(stream(7.4, 8.6, 9.6, 10.8, 12, 20)));
        put("fridge", fridge("fridge_light_closed"));
        put("fridge_open", fridge("fridge_light_open"));
        for (String s : new String[] {"closed", "open"}) put(s.equals("open") ? "cooler_open" : "cooler",
                Model.of("mcf20/cooler_" + s, "color", "white_concrete", "inside", "quartz_block_bottom").turn(2).tint("white_concrete", 0));
        String[] metal = {"1", "white_concrete", "2", "gray_concrete", "3", "light_gray_concrete"};
        put("toaster", Model.of("mcf12/toaster", metal));
        put("toaster_on", Model.of("mcf12/toaster", metal)
                .box(6.55, 3, 5, 7.45, 7.6, 11, "siciliafurniture/toast_side").box(8.55, 3, 5, 9.45, 7.6, 11, "siciliafurniture/toast_side"));
        Model grate = Model.of("mcf20/grill", "color", "white_terracotta").turn(2).tint("white_terracotta", 0);
        put("grill", grate);
        put("grill_on", Model.empty().add(grate).box(2, 12, 2, 14, 13, 14, "magma", "up").glow(10));
        put("plate", Model.of("mcf12/plate", "1", "white_concrete"));
    }

    private static void bathroom() {
        String[] basin = {"1", "white_concrete", "2", "gray_concrete", "3", "light_gray_concrete", "4", "water_still"};
        put("basin", Model.of("mcf12/basin", basin).turn(1));
        put("basin_on", Model.of("mcf12/basin_filled", basin).turn(1).tint("water_still", 1));
        put("bath", bath().drop(b -> Model.uses(b, "water_still")));
        put("bath_on", bath());
        Model stall = Model.of("mcf12/shower").add(Model.of("mcf12/shower_head", "1", "light_gray_concrete", "2", "gray_concrete").move(0, 22, 0)).turn(1);
        put("shower", stall);
        put("shower_on", Model.empty().add(stall).add(stream(6, 6.5, 6, 6.5, 1, 24)).add(stream(9.5, 10, 7, 7.5, 1, 24)).add(stream(7, 7.5, 9.5, 10, 1, 24)));
        put("toilet", Model.of("mcf12/toilet", "0", "water_still", "1", "white_concrete", "2", "gray_concrete").turn(1).tint("water_still", 1));
    }

    private static void lights() {
        put("tv", television(-1));
        for (int i = 0; i < 3; i++) put("tv_ch" + (i + 1), television(i));
        put("floor_lamp", lamp(false));
        put("floor_lamp_on", lamp(true));
        put("ceiling_light", Model.of("mcf12/ceiling_light", "1", "gray_concrete", "2", "light_gray_concrete", "3", "white_stained_glass", "4", "white_stained_glass", "5", "white_stained_glass"));
        put("ceiling_light_on", Model.of("mcf12/ceiling_light", "1", "gray_concrete", "2", "light_gray_concrete", "3", "yellow_stained_glass", "4", "white_stained_glass", "5", "white_stained_glass")
                .swap("yellow_stained_glass", "ochre_froglight_top").glow("ochre_froglight_top", 15).glow("white_stained_glass", 10));
        put("wall_light", Model.of("mcf12/modern_light_off").stand().swap("white_stained_glass", "light_gray_concrete"));
        put("wall_light_on", Model.of("mcf12/modern_light_on").stand().swap("yellow_stained_glass", "ochre_froglight_top").glow("ochre_froglight_top", 15));
    }

    private static void small() {
        put("door_bell", Model.of("mcf12/door_bell", "1", "stripped_spruce_log", "2", "white_concrete").turn(1));
        put("door_bell_pressed", Model.of("mcf12/door_bell_pressed", "1", "stripped_spruce_log", "2", "white_concrete").turn(1));
    }

    private static Model oak(String name) {
        return Model.of("mcf20/" + name, "top", "stripped_spruce_log", "base", "oak_planks", "legs", "oak_planks", "door", "stripped_spruce_log",
                "draw", "stripped_oak_log", "draw_front", "stripped_spruce_log", "roof", "stripped_spruce_log", "box", "oak_planks", "support", "oak_log",
                "wool", "white_wool", "color", "white_terracotta").turn(2);
    }

    private static Model counter(String name) {
        return Model.of("mcf20/" + name, "top", "stripped_oak_log", "base", "white_concrete").retint(1, 0).turn(2);
    }

    private static Model fridge(String door) {
        Model low = Model.of("mcf20/freezer_light_closed"), high = Model.of("mcf20/" + door).move(0, 16, 0);
        return low.add(high).retint(-1, 0).tint("gray_concrete", -1).turn(2);
    }

    private static Model legs(Predicate<Model.Box> unwanted) {
        Model m = Model.empty();
        for (double x : new double[] {1, 12}) for (double z : new double[] {1, 12})
            m.box(x, 0, z, x + 3, 14, z + 3, "stripped_oak_log", "north", "east", "south", "west", "down");
        return m.drop(unwanted);
    }

    private static Model stream(double x1, double x2, double z1, double z2, double y1, double y2) {
        return Model.empty().box(x1, y1, z1, x2, y2, z2, "water_still", "north", "south", "east", "west").tint("water_still", 1);
    }

    private static Model bath() { return Model.of("mcf12/bath").turn(1).move(0, 0, 16).tint("water_still", 1); }

    private static Model lounger() {
        Model m = Model.empty();
        m.box(1, 4, 0, 15, 6, 20, "oak_planks");
        m.box(2, 6, 0.5, 14, 7.5, 19, "white_wool");
        m.box(1, 0, 1, 3, 4, 3, "oak_log").box(13, 0, 1, 15, 4, 3, "oak_log").box(1, 0, 17, 3, 4, 19, "oak_log").box(13, 0, 17, 15, 4, 19, "oak_log");
        m.box(1, 4.05, 18, 15, 5.95, 31.9, "oak_planks").tilt('x', -45, 8, 5, 19);
        m.box(2, 5.95, 18.5, 14, 7.45, 31, "white_wool").tilt('x', -45, 8, 5, 19);
        m.box(3, 7.4, 26, 13, 8.9, 30.5, "white_concrete").tilt('x', -45, 8, 5, 19);
        return m.tint("white_wool", 0);
    }

    private static Model television(int channel) {
        Model m = Model.of("mcf12/modern_tv");
        if (channel >= 0) {
            double u = channel % 2 * 5.5, v = channel / 2 * 6;
            m.box(-3, 4, 8.32, 19, 16, 8.4, "siciliafurniture/tv", "south").uv("south", u, v, u + 5.5, v + 6).glow(12);
        }
        return m.turn(2);
    }

    private static Model lamp(boolean on) {
        Model shade = Model.of("mcf12/lamp_top", "1", "white_wool", "support", "light_gray_concrete", "2", on ? "ochre_froglight_top" : "white_concrete").move(0, 16, 0).tint("white_wool", 0);
        if (on) shade.glow("white_wool", 13).glow("ochre_froglight_top", 15);
        return Model.of("mcf12/lamp_bottom", "0", "light_gray_concrete", "1", "gray_concrete").add(shade).turn(1);
    }

    private static void image(Path file, BufferedImage image) throws IOException {
        Files.createDirectories(file.getParent());
        ImageIO.write(image, "png", file.toFile());
    }
}
