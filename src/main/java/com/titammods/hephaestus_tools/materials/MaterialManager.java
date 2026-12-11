package com.titammods.hephaestus_tools.materials;

import com.titammods.hephaestus_tools.HephaestusTools;
import com.titammods.hephaestus_tools.materials.trait.ToolTraits;
import com.titammods.titamlib.data.SyncedJsonManager;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;

import javax.annotation.Nullable;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.OptionalInt;

public class MaterialManager {

    private static final MaterialManager INSTANCE = new MaterialManager();

    private final SyncedJsonManager<MaterialId, Material> data = SyncedJsonManager
            .builder(ResourceLocation.fromNamespaceAndPath(HephaestusTools.MOD_ID, "materials"), "hephaestus_tools/materials",
                    Material.CODEC, MaterialId.STREAM_CODEC, Material.STREAM_CODEC)
            .collect((target, file, material) -> target.put(material.id(), material))
            .onReplace(ToolTraits::invalidate)
            .build();

    private MaterialManager() {}

    public static MaterialManager getInstance() {
        return INSTANCE;
    }

    public static void register(IEventBus modBus) {
        INSTANCE.data.register(modBus);
    }

    public MaterialStats getStats(MaterialId id) {
        Material mat = data.get(id);
        return mat != null ? mat.headStats() : MaterialStats.EMPTY;
    }

    public MaterialStats getStatsForSlot(MaterialId id, int slot) {
        Material mat = data.get(id);
        return mat != null ? mat.getStatsForSlot(slot) : MaterialStats.emptyFor(slot);
    }

    @Nullable
    public Material getMaterial(MaterialId id) {
        return data.get(id);
    }

    public Collection<Material> getAllMaterials() {
        return data.all().values();
    }

    public Map<MaterialId, Material> copyOfMap() {
        return Map.copyOf(data.all());
    }

    public OptionalInt fingerprint(List<MaterialId> ids) {
        int hash = 1;
        for (MaterialId id : ids) {
            OptionalInt part = data.fingerprint(id);
            if (part.isEmpty()) return OptionalInt.empty();
            hash = 31 * hash + part.getAsInt();
        }
        return OptionalInt.of(hash);
    }
}
