package com.titammods.hephaestus_tools.armor;

import com.titammods.hephaestus_tools.effect.types.WearReductionEffect;
import com.titammods.hephaestus_tools.effect.types.IndestructibleEffect;
import com.titammods.hephaestus_tools.effect.ActiveEffect;
import com.titammods.hephaestus_tools.table.ToolXp;
import com.titammods.hephaestus_tools.materials.trait.ToolTraits.TraitInstance;
import com.titammods.hephaestus_tools.tools.helper.ToolTooltipBuilder;
import com.titammods.hephaestus_tools.tools.nbt.ToolStack;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.equipment.ArmorType;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import org.jetbrains.annotations.Nullable;

public class ModifiableArmorItem extends Item {

    private final ArmorType armorType;

    public ModifiableArmorItem(Properties props, ArmorType armorType) {
        super(props);
        this.armorType = armorType;
    }

    public ArmorType getArmorType() {
        return armorType;
    }

    @Override
    public int getMaxDamage(ItemStack stack) {
        if (!ToolStack.isInitialized(stack)) return super.getMaxDamage(stack);
        return ToolStack.getDurability(stack);
    }

    @Override
    public int getDamage(ItemStack stack) {
        if (!ToolStack.isInitialized(stack)) return super.getDamage(stack);
        return Math.min(ToolStack.getCurrentDamage(stack), getMaxDamage(stack));
    }

    @Override
    public void setDamage(ItemStack stack, int damage) {
        if (!ToolStack.isInitialized(stack)) {
            super.setDamage(stack, damage);
            return;
        }
        ToolStack.getProperties(stack);
        ArmorBuildHandler.setDamage(stack, armorType, damage);
    }

    @Override
    public <T extends LivingEntity> int damageItem(ItemStack stack, int amount, @Nullable T entity, Consumer<Item> onBroken) {
        if (!ToolStack.isInitialized(stack) || amount <= 0) return amount;
        if (ToolStack.isBroken(stack)) return 0;
        if (entity != null && entity.hasInfiniteMaterials()) return 0;
        float skip = 0f;
        for (ActiveEffect active : ArmorEffects.collect(stack)) {
            if (active.effect() instanceof IndestructibleEffect) return 0;
            if (active.effect() instanceof WearReductionEffect wear) skip += wear.chance().get(active.level());
        }
        if (skip > 0f && (entity != null ? entity.getRandom().nextFloat() : Math.random()) < skip) return 0;
        int remaining = getMaxDamage(stack) - getDamage(stack);
        if (amount < remaining) return amount;
        setDamage(stack, getMaxDamage(stack));
        if (entity != null) entity.onEquippedItemBroken(this, armorType.getSlot());
        return 0;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                Consumer<Component> tooltip, TooltipFlag flag) {
        if (!ToolStack.isInitialized(stack)) {
            tooltip.accept(Component.translatable("tooltip.hephaestus_tools.no_material")
                    .withStyle(ChatFormatting.GRAY));
            return;
        }

        for (TraitInstance trait : ArmorBuildHandler.traits(
                ArmorBuildHandler.partStats(ToolStack.getMaterials(stack), armorType))) {
            tooltip.accept(ToolTooltipBuilder.traitName(trait).withStyle(ChatFormatting.DARK_AQUA));
        }

        int lvl = ToolXp.getLevel(stack);
        Component rank = Component.translatable(ToolXp.rankKey(lvl));
        if (lvl >= ToolXp.MAX_LEVEL) {
            tooltip.accept(Component.empty().append(rank)
                    .append(Component.literal(" (Lv." + lvl + ") - MAX"))
                    .withStyle(ChatFormatting.AQUA));
        } else {
            int into = ToolXp.xpIntoLevel(stack);
            int need = ToolXp.xpForLevel(stack);
            tooltip.accept(Component.empty().append(rank)
                    .append(Component.literal(" (Lv." + lvl + ")"))
                    .withStyle(ChatFormatting.AQUA));
            tooltip.accept(Component.literal("XP: " + into + " / " + need)
                    .withStyle(ChatFormatting.DARK_AQUA));
        }

        List<Component> lines = new ArrayList<>();
        if (flag.hasShiftDown()) {
            lines.addAll(ToolTooltipBuilder.stats(stack, true));
            List<Component> mods = ToolTooltipBuilder.modifiers(stack, true);
            if (!mods.isEmpty()) {
                lines.add(Component.empty());
                lines.addAll(mods);
            }
        } else if (flag.hasControlDown()) {
            lines.addAll(ToolTooltipBuilder.components(stack, this));
        } else {
            lines.addAll(ToolTooltipBuilder.defaultInfo(stack));
        }
        lines.forEach(tooltip);
    }
}
