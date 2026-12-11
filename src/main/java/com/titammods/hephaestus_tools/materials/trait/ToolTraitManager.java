package com.titammods.hephaestus_tools.materials.trait;

import com.titammods.hephaestus_tools.HephaestusTools;
import com.titammods.titamlib.data.SyncedJsonManager;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ToolTraitManager {

    private static final ToolTraitManager INSTANCE = new ToolTraitManager();

    private final SyncedJsonManager<ResourceLocation, List<TraitEntry>> data = SyncedJsonManager
            .builder(ResourceLocation.fromNamespaceAndPath(HephaestusTools.MOD_ID, "tool_traits"), "hephaestus_tools/tool_traits",
                    ToolTraitDefinition.CODEC, ResourceLocation.STREAM_CODEC, TraitEntry.STREAM_CODEC.apply(ByteBufCodecs.list()))
            .collect((target, file, definition) -> target.merge(definition.tool(), List.copyOf(definition.traits()), ToolTraitManager::concat))
            .onReplace(ToolTraits::invalidate)
            .build();

    private ToolTraitManager() {}

    public static ToolTraitManager getInstance() {
        return INSTANCE;
    }

    public static void register(IEventBus modBus) {
        INSTANCE.data.register(modBus);
    }

    public List<TraitEntry> get(Item tool) {
        return data.getOrDefault(BuiltInRegistries.ITEM.getKey(tool), List.of());
    }

    public Map<ResourceLocation, List<TraitEntry>> all() {
        return data.all();
    }

    private static List<TraitEntry> concat(List<TraitEntry> first, List<TraitEntry> second) {
        List<TraitEntry> merged = new ArrayList<>(first.size() + second.size());
        merged.addAll(first);
        merged.addAll(second);
        return List.copyOf(merged);
    }
}
