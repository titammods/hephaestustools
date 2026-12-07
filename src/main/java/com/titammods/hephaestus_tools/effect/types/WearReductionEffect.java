package com.titammods.hephaestus_tools.effect.types;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.titammods.hephaestus_tools.effect.LevelValue;
import com.titammods.hephaestus_tools.effect.ToolEffect;

public record WearReductionEffect(LevelValue chance) implements ToolEffect {

    public static final MapCodec<WearReductionEffect> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    LevelValue.CODEC.fieldOf("chance").forGetter(WearReductionEffect::chance)
            ).apply(instance, WearReductionEffect::new));

    @Override
    public MapCodec<WearReductionEffect> codec() {
        return CODEC;
    }
}
