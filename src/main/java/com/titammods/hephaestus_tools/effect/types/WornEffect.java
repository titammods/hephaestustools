package com.titammods.hephaestus_tools.effect.types;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.titammods.hephaestus_tools.effect.EffectContext;
import com.titammods.hephaestus_tools.effect.ToolEffect;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;

public record WornEffect(Holder<MobEffect> effect, int amplifier) implements ToolEffect {

    private static final int DURATION = 260;
    private static final int REFRESH_BELOW = 220;

    public static final MapCodec<WornEffect> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    BuiltInRegistries.MOB_EFFECT.holderByNameCodec().fieldOf("effect").forGetter(WornEffect::effect),
                    Codec.intRange(0, 255).optionalFieldOf("amplifier", 0).forGetter(WornEffect::amplifier)
            ).apply(instance, WornEffect::new));

    @Override
    public MapCodec<WornEffect> codec() {
        return CODEC;
    }

    @Override
    public void wornTick(EffectContext context, int level) {
        LivingEntity wearer = context.holder();
        if (wearer.level().isClientSide() || wearer.tickCount % 20 != 0) return;
        int amp = Math.max(0, amplifier + level - 1);
        MobEffectInstance current = wearer.getEffect(effect);
        if (current != null && current.getAmplifier() > amp) return;
        if (current != null && current.getAmplifier() == amp && current.getDuration() > REFRESH_BELOW) return;
        wearer.addEffect(new MobEffectInstance(effect, DURATION, amp, true, false, true));
    }
}
