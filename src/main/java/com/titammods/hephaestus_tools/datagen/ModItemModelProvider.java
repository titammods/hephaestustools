package com.titammods.hephaestus_tools.datagen;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.titammods.hephaestus_tools.HephaestusTools;
import com.titammods.titamlib.datagen.DataJson;
import com.titammods.titamlib.datagen.JsonProvider;
import net.minecraft.data.PackOutput;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ModItemModelProvider extends JsonProvider {

    private static final String NS = HephaestusTools.MOD_ID;
    private static final String PART_TINT = NS + ":part_material";
    private static final String MODIFIER_RENDERER = NS + ":tool_modifiers";
    private static final String HANDHELD = "minecraft:item/handheld";
    private static final String BOW_PULL = NS + ":bow_pull";
    private static final float[] PULL_STEPS = {0.0F, 0.65F, 0.9F};
    private static final String MODELS = "models/item";
    private static final String ITEMS = "items";

    public ModItemModelProvider(PackOutput output) {
        super(output, NS, "Hephaestus Tools - Item Models");
    }

    private static final Map<String, List<String>> TOOL_LAYERS = new LinkedHashMap<>();

    static {
        TOOL_LAYERS.put("pickaxe", List.of(
                "item/tool/pickaxe/handle",
                "item/tool/pickaxe/head",
                "item/tool/pickaxe/binding"));
        TOOL_LAYERS.put("sledge_hammer", List.of(
                "item/tool/sledge_hammer/handle",
                "item/tool/sledge_hammer/head",
                "item/tool/sledge_hammer/front",
                "item/tool/sledge_hammer/back"));
        TOOL_LAYERS.put("vein_hammer", List.of(
                "item/tool/vein_hammer/handle",
                "item/tool/vein_hammer/head",
                "item/tool/vein_hammer/front",
                "item/tool/vein_hammer/grip"));
        TOOL_LAYERS.put("mattock", List.of(
                "item/tool/mattock/handle",
                "item/tool/mattock/axe",
                "item/tool/mattock/pick"));
        TOOL_LAYERS.put("paxel", List.of(
                "item/tool/paxel/handle",
                "item/tool/paxel/head"));
        TOOL_LAYERS.put("excavator", List.of(
                "item/tool/excavator/handle",
                "item/tool/excavator/grip",
                "item/tool/excavator/binding",
                "item/tool/excavator/head"));
        TOOL_LAYERS.put("hand_axe", List.of(
                "item/tool/hand_axe/handle",
                "item/tool/hand_axe/head",
                "item/tool/hand_axe/binding"));
        TOOL_LAYERS.put("broad_axe", List.of(
                "item/tool/broad_axe/handle",
                "item/tool/broad_axe/blade",
                "item/tool/broad_axe/back",
                "item/tool/broad_axe/binding"));
        TOOL_LAYERS.put("kama", List.of(
                "item/tool/kama/handle",
                "item/tool/kama/head",
                "item/tool/kama/binding"));
        TOOL_LAYERS.put("scythe", List.of(
                "item/tool/scythe/handle",
                "item/tool/scythe/accessory",
                "item/tool/scythe/binding",
                "item/tool/scythe/head"));
        TOOL_LAYERS.put("dagger", List.of(
                "item/tool/dagger/handle",
                "item/tool/dagger/guard",
                "item/tool/dagger/crossguard",
                "item/tool/dagger/blade"));
        TOOL_LAYERS.put("sword", List.of(
                "item/tool/sword/handle",
                "item/tool/sword/blade",
                "item/tool/sword/guard"));
        TOOL_LAYERS.put("cleaver", List.of(
                "item/tool/cleaver/handle",
                "item/tool/cleaver/head",
                "item/tool/cleaver/shield",
                "item/tool/cleaver/guard"));
        TOOL_LAYERS.put("mace", List.of(
                "item/tool/mace/handle",
                "item/tool/mace/head"));
        TOOL_LAYERS.put("spear", List.of(
                "item/tool/spear/handle",
                "item/tool/spear/head",
                "item/tool/spear/binding"));
        TOOL_LAYERS.put("staff", List.of(
                "item/tool/staff/handle",
                "item/tool/staff/head",
                "item/tool/staff/binding",
                "item/tool/staff/orb"));
        TOOL_LAYERS.put("bow", List.of(
                "item/tool/bow/grip",
                "item/tool/bow/limb",
                "item/tool/bow/string"));
    }

    private static final Map<String, List<String>> WORKBENCH_LAYERS = new LinkedHashMap<>();

    static {
        WORKBENCH_LAYERS.put("hand_axe", List.of(
                "item/tool/hand_axe/handle",
                "item/tool/hand_axe/head",
                "item/tool/hand_axe/binding"));
    }

    private static final List<String> PARTS = List.of(
            "pick_head", "hammer_head", "small_axe_head", "broad_axe_head", "adze_head", "large_plate",
            "small_blade", "large_blade", "tool_handle", "tough_handle", "tool_binding", "tough_binding", "mace_head", "spear_head", "bow_limb", "bowstring", "staff_focus");

    private static final List<String> PLAIN_ITEMS = List.of(
            "pattern", "forge_key",
            "pick_head_cast", "hammer_head_cast", "small_axe_head_cast", "broad_axe_head_cast",
            "adze_head_cast", "large_plate_cast", "small_blade_cast", "large_blade_cast",
            "tool_handle_cast", "tough_handle_cast", "tool_binding_cast", "tough_binding_cast", "mace_head_cast", "spear_head_cast", "bow_limb_cast", "bowstring_cast", "staff_focus_cast");

    @Override
    protected void gather() {
        for (Map.Entry<String, List<String>> entry : TOOL_LAYERS.entrySet()) {
            String tool = entry.getKey();
            List<String> layers = entry.getValue();

            assets(MODELS, "tool/" + tool, layeredToolModel(layers));
            JsonObject overlay = particleModel(HANDHELD, particleLayer(layers));
            if (tool.equals("bow")) overlay.add("display", bowDisplay());
            assets(MODELS, "tool/" + tool + "_overlay", overlay);

            List<String> workbench = WORKBENCH_LAYERS.get(tool);
            if (workbench != null) assets(MODELS, "tool/workbench/" + tool, layeredToolModel(workbench));
            assets(ITEMS, tool, tool.equals("bow") ? bowClientItem(tool) : toolClientItem(tool));
        }

        for (String part : PARTS) {
            assets(ITEMS, part, DataJson.clientModel(ref("item/" + part), List.of(DataJson.tint(PART_TINT, 0))));
        }

        for (String plain : PLAIN_ITEMS) {
            assets(ITEMS, plain, DataJson.clientModel(ref("item/" + plain)));
        }

        assets(ITEMS, "arsenal_table", DataJson.clientModel(ref("item/arsenal_table")));
    }

    private JsonObject layeredToolModel(List<String> layers) {
        return DataJson.layeredModel(HANDHELD, layers.stream().map(this::ref).toList());
    }

    private static String particleLayer(List<String> layers) {
        for (String layer : layers) {
            if (!layer.endsWith("/binding") && !layer.endsWith("/handle")) return layer;
        }
        return layers.get(0);
    }

    private JsonObject particleModel(String parent, String texture) {
        return DataJson.model(parent, Map.of("particle", ref(texture)));
    }

    private JsonObject toolClientItem(String tool) {
        return DataJson.clientSpecial(ref("item/tool/" + tool + "_overlay"), MODIFIER_RENDERER);
    }

    private JsonObject bowClientItem(String tool) {
        JsonObject model = special(tool, 0);
        for (int i = 0; i < PULL_STEPS.length; i++) {
            JsonObject condition = new JsonObject();
            condition.addProperty("type", "minecraft:condition");
            condition.addProperty("property", BOW_PULL);
            condition.addProperty("min", PULL_STEPS[i]);
            condition.add("on_true", special(tool, i + 1));
            condition.add("on_false", model);
            model = condition;
        }
        JsonObject root = new JsonObject();
        root.add("model", model);
        return root;
    }

    private JsonObject special(String tool, int pull) {
        JsonObject renderer = new JsonObject();
        renderer.addProperty("type", MODIFIER_RENDERER);
        if (pull > 0) renderer.addProperty("pull", pull);
        JsonObject model = new JsonObject();
        model.addProperty("type", "minecraft:special");
        model.addProperty("base", ref("item/tool/" + tool + "_overlay"));
        model.add("model", renderer);
        return model;
    }

    private static JsonObject bowDisplay() {
        JsonObject display = new JsonObject();
        display.add("thirdperson_righthand", transform(-80, 260, -40, -1, -2, 2.5F, 0.9F));
        display.add("thirdperson_lefthand", transform(-80, -280, 40, -1, -2, 2.5F, 0.9F));
        display.add("firstperson_righthand", transform(0, -90, 25, 1.13F, 3.2F, 1.13F, 0.68F));
        display.add("firstperson_lefthand", transform(0, 90, -25, 1.13F, 3.2F, 1.13F, 0.68F));
        return display;
    }

    private static JsonObject transform(float rx, float ry, float rz, float tx, float ty, float tz, float scale) {
        JsonObject transform = new JsonObject();
        transform.add("rotation", vector(rx, ry, rz));
        transform.add("translation", vector(tx, ty, tz));
        transform.add("scale", vector(scale, scale, scale));
        return transform;
    }

    private static JsonArray vector(float x, float y, float z) {
        JsonArray array = new JsonArray();
        array.add(x);
        array.add(y);
        array.add(z);
        return array;
    }
}
