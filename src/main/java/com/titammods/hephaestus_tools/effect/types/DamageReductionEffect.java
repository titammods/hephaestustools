package com.titammods.hephaestus_tools.effect.types;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.titammods.hephaestus_tools.effect.EffectContext;
import com.titammods.hephaestus_tools.effect.LevelValue;
import com.titammods.hephaestus_tools.effect.ToolEffect;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;

import java.util.Optional;

public record DamageReductionEffect(LevelValue amount, Optional<TagKey<DamageType>> damageTag) implements ToolEffect {

    public static final MapCodec<DamageReductionEffect> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    LevelValue.CODEC.fieldOf("amount").forGetter(DamageReductionEffect::amount),
                    TagKey.codec(Registries.DAMAGE_TYPE).optionalFieldOf("damage_tag").forGetter(DamageReductionEffect::damageTag)
            ).apply(instance, DamageReductionEffect::new));

    public DamageReductionEffect(LevelValue amount) {
        this(amount, Optional.empty());
    }

    public DamageReductionEffect(LevelValue amount, TagKey<DamageType> damageTag) {
        this(amount, Optional.of(damageTag));
    }

    @Override
    public MapCodec<DamageReductionEffect> codec() {
        return CODEC;
    }

    @Override
    public float modifyIncomingDamage(EffectContext context, DamageSource source, float damage, int level) {
        if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return damage;
        if (damageTag.isPresent() && !source.is(damageTag.get())) return damage;
        return damage * (1f - Mth.clamp(amount.get(level), 0f, 0.9f));
    }
}
