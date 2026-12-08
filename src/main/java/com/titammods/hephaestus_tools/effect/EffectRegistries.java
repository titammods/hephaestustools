package com.titammods.hephaestus_tools.effect;

import com.titammods.hephaestus_tools.effect.types.WearReductionEffect;
import com.mojang.serialization.MapCodec;
import com.titammods.hephaestus_tools.HephaestusTools;
import com.titammods.hephaestus_tools.effect.conditions.EquippedCondition;
import com.titammods.hephaestus_tools.effect.conditions.TargetInTagCondition;
import com.titammods.hephaestus_tools.effect.conditions.TargetWetCondition;
import com.titammods.hephaestus_tools.effect.scales.ColdScale;
import com.titammods.hephaestus_tools.effect.scales.DepthScale;
import com.titammods.hephaestus_tools.effect.scales.DurabilityLeftScale;
import com.titammods.hephaestus_tools.effect.scales.TargetArmorScale;
import com.titammods.hephaestus_tools.effect.scales.WearScale;
import com.titammods.hephaestus_tools.effect.types.BonusDamageEffect;
import com.titammods.hephaestus_tools.effect.types.BreakSpeedEffect;
import com.titammods.hephaestus_tools.effect.types.BeheadEffect;
import com.titammods.hephaestus_tools.effect.types.DamageReductionEffect;
import com.titammods.hephaestus_tools.effect.types.IndestructibleEffect;
import com.titammods.hephaestus_tools.effect.types.ReflectDamageEffect;
import com.titammods.hephaestus_tools.effect.types.WornEffect;
import com.titammods.hephaestus_tools.effect.types.PullItemsEffect;
import com.titammods.hephaestus_tools.effect.types.RepairEffect;
import com.titammods.hephaestus_tools.effect.types.StatAddEffect;
import com.titammods.hephaestus_tools.effect.types.StatMultiplyEffect;
import net.minecraft.resources.Identifier;
import net.neoforged.bus.api.IEventBus;
import com.titammods.titamlib.registry.DispatchRegistry;

import java.util.function.Supplier;

public class EffectRegistries {

    public static final DispatchRegistry<ToolEffect> EFFECTS = DispatchRegistry.create(id("effect_type"), ToolEffect::codec);
    public static final DispatchRegistry<EffectScale> SCALES = DispatchRegistry.create(id("effect_scale"), EffectScale::codec);
    public static final DispatchRegistry<EffectCondition> CONDITIONS = DispatchRegistry.create(id("effect_condition"), EffectCondition::codec);

    public static final Supplier<MapCodec<StatAddEffect>> STAT_ADD = EFFECTS.register("stat_add", () -> StatAddEffect.CODEC);
    public static final Supplier<MapCodec<StatMultiplyEffect>> STAT_MULTIPLY = EFFECTS.register("stat_multiply", () -> StatMultiplyEffect.CODEC);
    public static final Supplier<MapCodec<BreakSpeedEffect>> BREAK_SPEED = EFFECTS.register("break_speed", () -> BreakSpeedEffect.CODEC);
    public static final Supplier<MapCodec<BonusDamageEffect>> BONUS_DAMAGE = EFFECTS.register("bonus_damage", () -> BonusDamageEffect.CODEC);
    public static final Supplier<MapCodec<RepairEffect>> REPAIR_OVER_TIME = EFFECTS.register("repair_over_time", () -> RepairEffect.CODEC);
    public static final Supplier<MapCodec<PullItemsEffect>> PULL_ITEMS = EFFECTS.register("pull_items", () -> PullItemsEffect.CODEC);
    public static final Supplier<MapCodec<BeheadEffect>> BEHEAD = EFFECTS.register("behead", () -> BeheadEffect.CODEC);
    public static final Supplier<MapCodec<IndestructibleEffect>> INDESTRUCTIBLE = EFFECTS.register("indestructible", () -> IndestructibleEffect.CODEC);
    public static final Supplier<MapCodec<DamageReductionEffect>> DAMAGE_REDUCTION = EFFECTS.register("damage_reduction", () -> DamageReductionEffect.CODEC);
    public static final Supplier<MapCodec<ReflectDamageEffect>> REFLECT_DAMAGE = EFFECTS.register("reflect_damage", () -> ReflectDamageEffect.CODEC);
    public static final Supplier<MapCodec<WornEffect>> WORN_EFFECT = EFFECTS.register("worn_effect", () -> WornEffect.CODEC);
    public static final Supplier<MapCodec<WearReductionEffect>> WEAR_REDUCTION = EFFECTS.register("wear_reduction", () -> WearReductionEffect.CODEC);

    public static final Supplier<MapCodec<DepthScale>> DEPTH = SCALES.register("depth", () -> DepthScale.CODEC);
    public static final Supplier<MapCodec<WearScale>> WEAR = SCALES.register("wear", () -> WearScale.CODEC);
    public static final Supplier<MapCodec<DurabilityLeftScale>> DURABILITY_LEFT = SCALES.register("durability_left", () -> DurabilityLeftScale.CODEC);
    public static final Supplier<MapCodec<ColdScale>> COLD = SCALES.register("cold", () -> ColdScale.CODEC);
    public static final Supplier<MapCodec<TargetArmorScale>> TARGET_ARMOR = SCALES.register("target_armor", () -> TargetArmorScale.CODEC);

    public static final Supplier<MapCodec<TargetInTagCondition>> TARGET_IN_TAG = CONDITIONS.register("target_in_tag", () -> TargetInTagCondition.CODEC);
    public static final Supplier<MapCodec<TargetWetCondition>> TARGET_WET = CONDITIONS.register("target_wet", () -> TargetWetCondition.CODEC);
    public static final Supplier<MapCodec<EquippedCondition>> EQUIPPED = CONDITIONS.register("equipped", () -> EquippedCondition.CODEC);

    private EffectRegistries() {}

    public static void register(IEventBus modBus) {
        EFFECTS.register(modBus);
        SCALES.register(modBus);
        CONDITIONS.register(modBus);
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(HephaestusTools.MOD_ID, path);
    }
}
