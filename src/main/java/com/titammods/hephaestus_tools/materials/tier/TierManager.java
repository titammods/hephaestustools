package com.titammods.hephaestus_tools.materials.tier;

import com.titammods.hephaestus_tools.HephaestusTools;
import com.titammods.titamlib.data.SyncedJsonManager;
import net.minecraft.resources.Identifier;
import net.neoforged.bus.api.IEventBus;

import java.util.Map;
import java.util.Optional;

public class TierManager {

    private static final TierManager INSTANCE = new TierManager();

    private final SyncedJsonManager<Identifier, TierDefinition> data = SyncedJsonManager
            .byFileId(Identifier.fromNamespaceAndPath(HephaestusTools.MOD_ID, "tiers"), "hephaestus_tools/tiers",
                    TierDefinition.CODEC, TierDefinition.STREAM_CODEC)
            .build();

    private TierManager() {}

    public static TierManager getInstance() {
        return INSTANCE;
    }

    public static void register(IEventBus modBus) {
        INSTANCE.data.register(modBus);
    }

    public Optional<TierDefinition> get(Identifier id) {
        return data.find(id);
    }

    public Map<Identifier, TierDefinition> all() {
        return data.all();
    }

    public int fingerprint() {
        return data.fingerprint();
    }
}
