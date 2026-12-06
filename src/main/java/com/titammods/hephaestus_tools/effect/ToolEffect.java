package com.titammods.hephaestus_tools.effect;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.titammods.hephaestus_tools.tools.modifier.ModifierStatContext;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;

public interface ToolEffect {

    Codec<ToolEffect> CODEC = EffectRegistries.EFFECT_TYPE_REGISTRY.byNameCodec()
            .dispatch(ToolEffect::codec, Function.identity());

    MapCodec<? extends ToolEffect> codec();

    default void modifyStats(ModifierStatContext stats, int level) {}

    default float modifyBreakSpeed(EffectContext context, float speed, int level) {
        return speed;
    }

    default float modifyDamage(EffectContext context, float amount, int level) {
        return amount;
    }

    default void afterHit(EffectContext context, HitDetails hit, int level) {}

    default void modifyKillDrops(EffectContext context, LivingEntity victim, Collection<ItemEntity> drops, int level) {}

    default int modifyWear(EffectContext context, int amount, WearCause cause, int level) {
        return amount;
    }

    default float brokenEfficiency(int level) {
        return 0f;
    }

    default int modifyRepair(EffectContext context, int amount, int level) {
        return amount;
    }

    default Optional<ItemUse> itemUse(int level) {
        return Optional.empty();
    }

    default boolean canStartUse(EffectContext context, int level) {
        return true;
    }

    default void useTick(EffectContext context, int remaining, int level) {}

    default void finishUse(EffectContext context, int level) {}

    default void inventoryTick(EffectContext context, int level) {}

    default boolean ticksWhileBroken() {
        return false;
    }

    default void modifyDrops(EffectContext context, List<ItemEntity> drops, int level) {}

    default float modifyIncomingDamage(EffectContext context, DamageSource source, float amount, int level) {
        return amount;
    }

    default void wornTick(EffectContext context, int level) {}
}