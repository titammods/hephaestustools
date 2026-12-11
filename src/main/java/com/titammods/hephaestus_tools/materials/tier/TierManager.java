package com.titammods.hephaestus_tools.materials.tier;

import com.titammods.hephaestus_tools.HephaestusTools;
import com.titammods.titamlib.data.SyncedJsonManager;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;

import java.util.Map;
import java.util.Optional;

public class TierManager {

    private static final TierManager INSTANCE = new TierManager();

    private final SyncedJsonManager<ResourceLocation, TierDefinition> data = SyncedJsonManager
            .byFileId(ResourceLocation.fromNamespaceAndPath(HephaestusTools.MOD_ID, "tiers"), "hephaestus_tools/tiers",
                    TierDefinition.CODEC, TierDefinition.STREAM_CODEC)
            .build();

    private TierManager() {}

    public static TierManager getInstance() {
        return INSTANCE;
    }

    public static void register(IEventBus modBus) {
        INSTANCE.data.register(modBus);
    }

    public Optional<TierDefinition> get(ResourceLocation id) {
        return data.find(id);
    }

    public Map<ResourceLocation, TierDefinition> all() {
        return data.all();
    }

    public int fingerprint() {
        return data.fingerprint();
    }
}
