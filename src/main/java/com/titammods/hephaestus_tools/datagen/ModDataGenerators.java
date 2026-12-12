package com.titammods.hephaestus_tools.datagen;

import com.titammods.hephaestus_tools.materials.tier.BuiltInTiers;
import com.titammods.hephaestus_tools.materials.tier.TierDefinition;
import com.titammods.hephaestus_tools.materials.trait.BuiltInTraits;
import com.titammods.hephaestus_tools.materials.trait.TraitDefinition;
import com.titammods.titamlib.datagen.CodecProvider;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.data.event.GatherDataEvent;

public class ModDataGenerators {

    private ModDataGenerators() {}

    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(ModDataGenerators::onGatherData);
    }

    private static void onGatherData(GatherDataEvent event) {
        DataGenerator gen = event.getGenerator();
        PackOutput output = gen.getPackOutput();
        boolean server = event.includeServer();
        gen.addProvider(server, new ModBlockDataProvider(output));
        gen.addProvider(server, new ModRecipeProvider(output));
        gen.addProvider(server, new PartCastingMeltingProvider(output));
        gen.addProvider(server, new CodecProvider<>(output, "Hephaestus Tools - Traits",
                "hephaestus_tools/traits", TraitDefinition.CODEC, BuiltInTraits::definitions));
        gen.addProvider(server, new CodecProvider<>(output, "Hephaestus Tools - Tiers",
                "hephaestus_tools/tiers", TierDefinition.CODEC, BuiltInTiers::definitions));
    }
}
