package com.titammods.hephaestus_tools.datagen;

import com.titammods.hephaestus_tools.materials.tier.BuiltInTiers;
import com.titammods.hephaestus_tools.materials.tier.TierDefinition;
import com.titammods.hephaestus_tools.materials.trait.BuiltInTraits;
import com.titammods.hephaestus_tools.materials.trait.TraitDefinition;
import com.titammods.titamlib.datagen.CodecProvider;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.data.event.GatherDataEvent;

public class ModDataGenerators {

    private ModDataGenerators() {}

    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(ModDataGenerators::onClientData);
        modEventBus.addListener(ModDataGenerators::onServerData);
    }

    private static void onClientData(GatherDataEvent.Client event) {
        event.createProvider(ModItemModelProvider::new);
    }

    private static void onServerData(GatherDataEvent.Server event) {
        event.createProvider(ModBlockDataProvider::new);
        event.createProvider(ModRecipeProvider::new);
        event.createProvider(PartCastingMeltingProvider::new);
        event.createProvider(output -> new CodecProvider<>(output, "Hephaestus Tools - Traits",
                "hephaestus_tools/traits", TraitDefinition.CODEC, BuiltInTraits::definitions));
        event.createProvider(output -> new CodecProvider<>(output, "Hephaestus Tools - Tiers",
                "hephaestus_tools/tiers", TierDefinition.CODEC, BuiltInTiers::definitions));
    }
}
