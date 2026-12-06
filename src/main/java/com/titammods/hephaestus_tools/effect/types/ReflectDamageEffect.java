package com.titammods.hephaestus_tools.effect.types;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.titammods.hephaestus_tools.effect.EffectContext;
import com.titammods.hephaestus_tools.effect.LevelValue;
import com.titammods.hephaestus_tools.effect.ToolEffect;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;

public record ReflectDamageEffect(LevelValue chance, LevelValue damage) implements ToolEffect {

    public static final MapCodec<ReflectDamageEffect> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    LevelValue.CODEC.fieldOf("chance").forGetter(ReflectDamageEffect::chance),
                    LevelValue.CODEC.fieldOf("damage").forGetter(ReflectDamageEffect::damage)
            ).apply(instance, ReflectDamageEffect::new));

    @Override
    public MapCodec<ReflectDamageEffect> codec() {
        return CODEC;
    }

    @Override
    public float modifyIncomingDamage(EffectContext context, DamageSource source, float amount, int level) {
        if (!(context.level() instanceof ServerLevel serverLevel)) return amount;
        if (!(source.getEntity() instanceof LivingEntity attacker) || source.getDirectEntity() != attacker) return amount;
        LivingEntity wearer = context.holder();
        if (attacker == wearer || wearer.getRandom().nextFloat() >= chance.get(level)) return amount;
        attacker.hurtServer(serverLevel, serverLevel.damageSources().thorns(wearer), damage.get(level));
        serverLevel.playSound(null, wearer.getX(), wearer.getY(), wearer.getZ(),
                SoundEvents.THORNS_HIT, wearer.getSoundSource(), 1f, 1f);
        return amount;
    }
}
