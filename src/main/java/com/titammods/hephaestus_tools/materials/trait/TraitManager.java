package com.titammods.hephaestus_tools.materials.trait;

import com.titammods.hephaestus_tools.HephaestusTools;
import com.titammods.titamlib.data.SyncedJsonManager;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.Identifier;
import net.neoforged.bus.api.IEventBus;

import java.util.Map;
import java.util.Optional;

public class TraitManager {

    private static final TraitManager INSTANCE = new TraitManager();

    private final SyncedJsonManager<Identifier, TraitDefinition> data = SyncedJsonManager
            .byFileId(Identifier.fromNamespaceAndPath(HephaestusTools.MOD_ID, "traits"), "hephaestus_tools/traits",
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

    public Optional<TraitDefinition> get(Identifier id) {
        return data.find(id);
    }

    public Map<Identifier, TraitDefinition> all() {
        return data.all();
    }

    public int fingerprint(Identifier id) {
        return data.fingerprint(id).orElse(0);
    }
}
