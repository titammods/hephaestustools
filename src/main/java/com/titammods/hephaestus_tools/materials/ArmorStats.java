package com.titammods.hephaestus_tools.materials;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.titammods.hephaestus_tools.materials.trait.TraitEntry;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

import java.util.List;
import java.util.Optional;

public record ArmorStats(
        int durability,
        float armor,
        float toughness,
        float knockbackResistance,
        int enchantability,
        String traitId,
        Optional<List<TraitEntry>> traits
) {
    public static final Codec<ArmorStats> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.INT.optionalFieldOf("durability", 1).forGetter(ArmorStats::durability),
            Codec.FLOAT.optionalFieldOf("armor", 0f).forGetter(ArmorStats::armor),
            Codec.FLOAT.optionalFieldOf("toughness", 0f).forGetter(ArmorStats::toughness),
            Codec.FLOAT.optionalFieldOf("knockback_resistance", 0f).forGetter(ArmorStats::knockbackResistance),
            Codec.INT.optionalFieldOf("enchantability", 0).forGetter(ArmorStats::enchantability),
            Codec.STRING.optionalFieldOf("trait", "").forGetter(ArmorStats::traitId),
            TraitEntry.CODEC.listOf().optionalFieldOf("traits").forGetter(ArmorStats::traits)
    ).apply(instance, ArmorStats::new));

    private static final StreamCodec<ByteBuf, Optional<List<TraitEntry>>> TRAITS_STREAM_CODEC =
            ByteBufCodecs.optional(TraitEntry.STREAM_CODEC.apply(ByteBufCodecs.list()));

    public static final StreamCodec<RegistryFriendlyByteBuf, ArmorStats> STREAM_CODEC =
            StreamCodec.of(
                    (buf, s) -> {
                        buf.writeVarInt(s.durability);
                        buf.writeFloat(s.armor);
                        buf.writeFloat(s.toughness);
                        buf.writeFloat(s.knockbackResistance);
                        buf.writeVarInt(s.enchantability);
                        buf.writeUtf(s.traitId != null ? s.traitId : "");
                        TRAITS_STREAM_CODEC.encode(buf, s.traits);
                    },
                    buf -> new ArmorStats(
                            buf.readVarInt(),
                            buf.readFloat(),
                            buf.readFloat(),
                            buf.readFloat(),
                            buf.readVarInt(),
                            buf.readUtf(),
                            TRAITS_STREAM_CODEC.decode(buf)
                    )
            );

    public List<TraitEntry> traitEntries() {
        if (traits.isPresent()) return traits.get();
        return DefinitionId.resolve(traitId).map(id -> List.of(new TraitEntry(id, 1))).orElse(List.of());
    }
}
