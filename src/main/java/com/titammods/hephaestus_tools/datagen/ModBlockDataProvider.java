package com.titammods.hephaestus_tools.datagen;

import com.titammods.hephaestus_tools.HephaestusTools;
import com.titammods.titamlib.datagen.DataJson;
import com.titammods.titamlib.datagen.JsonProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;

import java.util.List;

public class ModBlockDataProvider extends JsonProvider {

    public ModBlockDataProvider(PackOutput output) {
        super(output, HephaestusTools.MOD_ID, "Hephaestus Tools - Block Loot and Tags");
    }

    @Override
    protected void gather() {
        String table = ref("arsenal_table");
        data("loot_table/blocks", "arsenal_table", DataJson.blockSelfDrop(table));
        data("tags/block", ResourceLocation.withDefaultNamespace("mineable/pickaxe"), DataJson.tag(List.of(table)));
    }
}
