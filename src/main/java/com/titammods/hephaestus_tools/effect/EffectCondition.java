package com.titammods.hephaestus_tools.effect;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;

public interface EffectCondition {

    Codec<EffectCondition> CODEC = EffectRegistries.CONDITIONS.codec();

    MapCodec<? extends EffectCondition> codec();

    boolean test(EffectContext context);
}
