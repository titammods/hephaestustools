package com.titammods.hephaestus_tools.armor;

import com.titammods.hephaestus_tools.effect.ActiveEffect;
import com.titammods.hephaestus_tools.effect.EffectContext;
import com.titammods.hephaestus_tools.effect.ToolEffect;
import com.titammods.hephaestus_tools.materials.trait.ToolTraits.TraitInstance;
import com.titammods.hephaestus_tools.tools.nbt.ToolStack;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class ArmorEffects {

    public static final List<EquipmentSlot> ARMOR_SLOTS =
            List.of(EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET);

    private ArmorEffects() {}

    public static boolean isActive(ItemStack stack) {
        return stack.getItem() instanceof ModifiableArmorItem && ToolStack.isInitialized(stack) && !ToolStack.isBroken(stack);
    }

    public static List<ActiveEffect> collect(ItemStack stack) {
        if (!(stack.getItem() instanceof ModifiableArmorItem armor)) return List.of();
        List<ActiveEffect> out = new ArrayList<>();
        List<TraitInstance> traits = ArmorBuildHandler.traits(
                ArmorBuildHandler.partStats(ToolStack.getMaterials(stack), armor.getArmorType()));
        for (TraitInstance trait : traits) {
            for (ToolEffect effect : trait.definition().effects()) out.add(new ActiveEffect(effect, trait.level()));
        }
        out.addAll(ArmorModifiers.effects(ToolStack.getModifiers(stack)));
        return out;
    }

    private static EffectContext context(LivingEntity wearer, ItemStack stack, EquipmentSlot slot, DamageSource source) {
        LivingEntity attacker = source != null && source.getEntity() instanceof LivingEntity living ? living : null;
        return new EffectContext(wearer.level(), wearer, stack, attacker, null, null, slot);
    }

    public static float modifyIncomingDamage(LivingEntity wearer, DamageSource source, float amount) {
        for (EquipmentSlot slot : ARMOR_SLOTS) {
            ItemStack stack = wearer.getItemBySlot(slot);
            if (!isActive(stack)) continue;
            EffectContext context = context(wearer, stack, slot, source);
            for (ActiveEffect active : collect(stack)) {
                amount = Math.max(0f, active.effect().modifyIncomingDamage(context, source, amount, active.level()));
            }
        }
        return amount;
    }

    public static void wornTick(LivingEntity wearer) {
        for (EquipmentSlot slot : ARMOR_SLOTS) {
            ItemStack stack = wearer.getItemBySlot(slot);
            if (!isActive(stack)) continue;
            EffectContext context = context(wearer, stack, slot, null);
            for (ActiveEffect active : collect(stack)) active.effect().wornTick(context, active.level());
        }
    }
}
