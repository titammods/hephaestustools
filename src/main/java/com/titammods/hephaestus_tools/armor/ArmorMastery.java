package com.titammods.hephaestus_tools.armor;

import com.titammods.hephaestus_tools.HephaestusTools;
import com.titammods.hephaestus_tools.table.MasteryLevel;
import com.titammods.hephaestus_tools.table.ToolXp;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;

import java.util.ArrayList;
import java.util.List;

public class ArmorMastery {

    private static final Identifier STRIDE = id("armor_mastery.stride");
    private static final Identifier ANCHOR = id("armor_mastery.anchor");
    private static final Identifier WAVEWALKER = id("armor_mastery.wavewalker");
    private static final String IRON_WILL_KEY = "hephaestus_tools_iron_will";
    private static final String SECOND_WIND_KEY = "hephaestus_tools_second_wind";
    private static final String RETALIATION_KEY = "hephaestus_tools_retaliation";

    private ArmorMastery() {}

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(HephaestusTools.MOD_ID, path);
    }

    private static float byTier(int tier, float t1, float t2, float t3) {
        return tier >= 3 ? t3 : tier == 2 ? t2 : tier == 1 ? t1 : 0f;
    }

    public static int tier(LivingEntity wearer, EquipmentSlot slot, String mastery) {
        ItemStack stack = wearer.getItemBySlot(slot);
        if (!ArmorEffects.isActive(stack) || !mastery.equals(MasteryLevel.path(stack))) return 0;
        return MasteryLevel.tier(stack);
    }

    public static void awardXp(ServerPlayer player, float damage) {
        int xp = Math.max(1, Math.round(damage * 1.5f));
        for (EquipmentSlot slot : ArmorEffects.ARMOR_SLOTS) {
            ItemStack stack = player.getItemBySlot(slot);
            if (ArmorEffects.isActive(stack)) ToolXp.addXp(stack, player, xp);
        }
    }

    public static float modifyIncomingDamage(LivingEntity wearer, DamageSource source, float amount) {
        int bastion = tier(wearer, EquipmentSlot.CHEST, "bastion");
        if (bastion > 0 && wearer.isCrouching()) amount *= 1f - byTier(bastion, 0.10f, 0.20f, 0.30f);
        int featherstep = tier(wearer, EquipmentSlot.FEET, "featherstep");
        if (featherstep > 0 && source.is(DamageTypeTags.IS_FALL)) amount *= 1f - byTier(featherstep, 0.20f, 0.35f, 0.50f);
        return amount;
    }

    public static boolean tryEvade(LivingEntity wearer, DamageSource source) {
        int evasion = tier(wearer, EquipmentSlot.LEGS, "evasion");
        if (evasion <= 0 || !(source.getDirectEntity() instanceof LivingEntity) || source.is(DamageTypeTags.BYPASSES_INVULNERABILITY))
            return false;
        if (wearer.getRandom().nextFloat() >= byTier(evasion, 0.05f, 0.08f, 0.12f)) return false;
        wearer.level().playSound(null, wearer.getX(), wearer.getY(), wearer.getZ(),
                SoundEvents.PLAYER_ATTACK_NODAMAGE, wearer.getSoundSource(), 1f, 1.2f);
        return true;
    }

    public static float modifyOutgoingDamage(Player attacker, DamageSource source, float amount) {
        if (source.getDirectEntity() != attacker) return amount;
        CompoundTag data = attacker.getPersistentData();
        long until = data.getLongOr(RETALIATION_KEY, 0L);
        if (until <= 0 || attacker.level().getGameTime() > until) return amount;
        data.remove(RETALIATION_KEY);
        int retaliation = tier(attacker, EquipmentSlot.CHEST, "retaliation");
        return retaliation > 0 ? amount * (1f + byTier(retaliation, 0.20f, 0.35f, 0.50f)) : amount;
    }

    public static void afterDamage(ServerPlayer player, DamageSource source) {
        long now = player.level().getGameTime();
        CompoundTag data = player.getPersistentData();
        if (tier(player, EquipmentSlot.CHEST, "retaliation") > 0 && source.getDirectEntity() instanceof LivingEntity attacker
                && attacker != player) {
            data.putLong(RETALIATION_KEY, now + 60);
        }
        float health = player.getHealth() / player.getMaxHealth();
        int ironWill = tier(player, EquipmentSlot.HEAD, "iron_will");
        if (ironWill > 0 && health <= 0.30f && now >= data.getLongOr(IRON_WILL_KEY, 0L)) {
            player.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, ironWill >= 2 ? 120 : 80, ironWill >= 3 ? 1 : 0));
            data.putLong(IRON_WILL_KEY, now + (long) byTier(ironWill, 1200, 900, 600));
        }
        int secondWind = tier(player, EquipmentSlot.CHEST, "second_wind");
        if (secondWind > 0 && health <= 0.25f && now >= data.getLongOr(SECOND_WIND_KEY, 0L)) {
            player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, (int) byTier(secondWind, 80, 120, 160), 1));
            data.putLong(SECOND_WIND_KEY, now + 1800);
        }
    }

    public static void onFall(ServerPlayer player, float distance) {
        int stomp = tier(player, EquipmentSlot.FEET, "stomp");
        if (stomp <= 0 || distance <= 3f || !(player.level() instanceof ServerLevel level)) return;
        double radius = byTier(stomp, 2.5f, 3.0f, 3.5f);
        float damage = (distance - 3f) * byTier(stomp, 0.30f, 0.45f, 0.60f);
        DamageSource source = level.damageSources().mobAttack(player);
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(radius))) {
            if (entity != player && entity.isAlive()) entity.hurtServer(level, source, damage);
        }
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.MACE_SMASH_GROUND, player.getSoundSource(), 0.8f, 1f);
    }

    public static void tick(ServerPlayer player) {
        int stride = tier(player, EquipmentSlot.LEGS, "stride");
        applyTransient(player, Attributes.MOVEMENT_SPEED, STRIDE, stride > 0 && player.isSprinting(),
                byTier(stride, 0.05f, 0.10f, 0.15f), AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
        int anchor = tier(player, EquipmentSlot.LEGS, "anchor");
        applyTransient(player, Attributes.KNOCKBACK_RESISTANCE, ANCHOR, anchor > 0 && player.isCrouching(),
                byTier(anchor, 0.10f, 0.20f, 0.30f), AttributeModifier.Operation.ADD_VALUE);
        int wave = tier(player, EquipmentSlot.FEET, "wavewalker");
        applyTransient(player, Attributes.WATER_MOVEMENT_EFFICIENCY, WAVEWALKER, wave > 0 && player.isInWater(),
                byTier(wave, 0.20f, 0.40f, 0.60f), AttributeModifier.Operation.ADD_VALUE);

        if (player.tickCount % 20 != 0) return;
        int clarity = tier(player, EquipmentSlot.HEAD, "clarity");
        if (clarity > 0) speedUpHarmful(player, (int) byTier(clarity, 5, 10, 15));
        int vigilance = tier(player, EquipmentSlot.HEAD, "vigilance");
        if (vigilance > 0 && player.level() instanceof ServerLevel level) {
            double radius = byTier(vigilance, 8f, 12f, 16f);
            for (Mob mob : level.getEntitiesOfClass(Mob.class, new AABB(player.blockPosition()).inflate(radius))) {
                if (mob.getTarget() == player) mob.addEffect(new MobEffectInstance(MobEffects.GLOWING, 30, 0, true, false));
            }
        }
    }

    private static void speedUpHarmful(LivingEntity entity, int extraTicks) {
        List<MobEffectInstance> harmful = new ArrayList<>();
        for (MobEffectInstance instance : entity.getActiveEffects()) {
            if (!instance.getEffect().value().isBeneficial() && !instance.isInfiniteDuration()
                    && instance.getDuration() > extraTicks + 20) harmful.add(instance);
        }
        for (MobEffectInstance instance : harmful) {
            Holder<MobEffect> effect = instance.getEffect();
            entity.removeEffect(effect);
            entity.addEffect(new MobEffectInstance(effect, instance.getDuration() - extraTicks, instance.getAmplifier(),
                    instance.isAmbient(), instance.isVisible(), instance.showIcon()));
        }
    }

    private static void applyTransient(LivingEntity entity, Holder<Attribute> attribute, Identifier id, boolean active,
                                   float amount, AttributeModifier.Operation operation) {
        AttributeInstance instance = entity.getAttribute(attribute);
        if (instance == null) return;
        AttributeModifier current = instance.getModifier(id);
        if (!active) {
            if (current != null) instance.removeModifier(id);
            return;
        }
        if (current != null && current.amount() == amount) return;
        if (current != null) instance.removeModifier(id);
        instance.addTransientModifier(new AttributeModifier(id, amount, operation));
    }
}
