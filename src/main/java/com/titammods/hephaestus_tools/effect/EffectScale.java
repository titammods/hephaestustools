package com.titammods.hephaestus_tools.effect;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;

public interface EffectScale {

    Codec<EffectScale> CODEC = EffectRegistries.SCALES.codec();

    MapCodec<? extends EffectScale> codec();

    float value(EffectContext context);
}
