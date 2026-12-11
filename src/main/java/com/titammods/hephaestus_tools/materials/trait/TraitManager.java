package com.titammods.hephaestus_tools.materials.trait;

import com.titammods.hephaestus_tools.HephaestusTools;
import com.titammods.titamlib.data.SyncedJsonManager;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;

import java.util.Map;
import java.util.Optional;

public class TraitManager {

    private static final TraitManager INSTANCE = new TraitManager();

    private final SyncedJsonManager<ResourceLocation, TraitDefinition> data = SyncedJsonManager
            .byFileId(ResourceLocation.fromNamespaceAndPath(HephaestusTools.MOD_ID, "traits"), "hephaestus_tools/traits",
                    TraitDefinition.CODEC, ByteBufCodecs.fromCodecWithRegistries(TraitDefinition.CODEC))
            .onReplace(ToolTraits::invalidate)
            .build();

    private TraitManager() {}

    public static TraitManager getInstance() {
        return INSTANCE;
    }

    public static void register(IEventBus modBus) {
        INSTANCE.data.register(modBus);
    }

    public Optional<TraitDefinition> get(ResourceLocation id) {
        return data.find(id);
    }

    public Map<ResourceLocation, TraitDefinition> all() {
        return data.all();
    }

    public int fingerprint(ResourceLocation id) {
        return data.fingerprint(id).orElse(0);
    }
}
