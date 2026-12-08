package com.titammods.hephaestus_tools.datagen;

import com.google.gson.JsonObject;
import com.titammods.hephaestus_tools.HephaestusTools;
import com.titammods.titamlib.datagen.DataJson;
import com.titammods.titamlib.datagen.JsonProvider;
import net.minecraft.data.PackOutput;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ModRecipeProvider extends JsonProvider {

    private static final String FOLDER = "recipe";

    public ModRecipeProvider(PackOutput output) {
        super(output, HephaestusTools.MOD_ID, "Hephaestus Tools - Recipes");
    }

    private record Part(String name, String mod) {
        Part(String name) {
            this(name, "");
        }
    }

    private static final List<Part> PARTS = List.of(
            new Part("pick_head"),
            new Part("hammer_head"),
            new Part("small_axe_head"),
            new Part("broad_axe_head"),
            new Part("adze_head"),
            new Part("large_plate"),
            new Part("small_blade"),
            new Part("large_blade"),
            new Part("tool_handle"),
            new Part("tough_handle"),
            new Part("tool_binding"),
            new Part("tough_binding"),
            new Part("mace_head"),
            new Part("spear_head"),
            new Part("bow_limb"),
            new Part("bowstring"),
            new Part("staff_focus", "neovitae"),
            new Part("helmet_plating"),
            new Part("chestplate_plating"),
            new Part("leggings_plating"),
            new Part("boots_plating")
    );

    @Override
    protected void gather() {
        String pattern = ref("pattern");

        for (Part part : PARTS) {
            JsonObject components = new JsonObject();
            components.addProperty(ref("part_material"), ref("wood"));
            JsonObject recipe = DataJson.stonecutting(pattern, DataJson.item(ref(part.name()), 1, components));
            if (!part.mod().isEmpty()) DataJson.withConditions(recipe, List.of(DataJson.modLoaded(part.mod())));
            data(FOLDER, "wood_" + part.name(), recipe);
        }

        Map<String, String> tableKey = new LinkedHashMap<>();
        tableKey.put("m", "minecraft:anvil");
        tableKey.put("a", "minecraft:smithing_table");
        tableKey.put("s", "#minecraft:planks");
        data(FOLDER, "arsenal_table", DataJson.shaped(List.of("m  ", "sas", "sss"), tableKey,
                DataJson.item(ref("arsenal_table"), 1)));

        Map<String, String> patternKey = new LinkedHashMap<>();
        patternKey.put("m", "#c:rods/wooden");
        patternKey.put("s", "#minecraft:planks");
        data(FOLDER, "pattern", DataJson.shaped(List.of("ms", "sm"), patternKey, DataJson.item(pattern, 1)));

        data(FOLDER, "forge_key", DataJson.shapeless(
                List.of("#c:ingots/gold", "#c:nuggets/gold", "minecraft:tripwire_hook"),
                DataJson.item(ref("forge_key"), 1)));
    }
}
