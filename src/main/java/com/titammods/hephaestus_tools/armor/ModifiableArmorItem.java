package com.titammods.hephaestus_tools.armor;

import com.titammods.hephaestus_tools.table.ToolXp;
import com.titammods.hephaestus_tools.table.ToolMastery;
import com.titammods.hephaestus_tools.materials.Material;
import com.titammods.hephaestus_tools.materials.MaterialId;
import com.titammods.hephaestus_tools.materials.MaterialManager;
import com.titammods.hephaestus_tools.materials.trait.ToolTraits;
import com.titammods.hephaestus_tools.materials.trait.ToolTraits.TraitInstance;
import com.titammods.hephaestus_tools.tools.helper.ToolTooltipBuilder;
import com.titammods.hephaestus_tools.tools.nbt.ToolPropertiesData;
import com.titammods.hephaestus_tools.tools.nbt.ToolStack;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.equipment.ArmorType;

import java.util.LinkedHashSet;
import java.util.Set;
import java.util.function.Consumer;
import org.jetbrains.annotations.Nullable;

public class ModifiableArmorItem extends Item {

    private static final int C_DURABILITY = 0x47CC47;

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

        if (ToolStack.isBroken(stack)) {
            tooltip.accept(Component.translatable("tooltip.hephaestus_tools.broken").withStyle(ChatFormatting.RED));
        }

        int level = ToolXp.getLevel(stack);
        tooltip.accept(Component.translatable("tooltip.hephaestus_tools.level", level,
                Component.translatable(ToolXp.rankKey(level))).withStyle(ChatFormatting.GOLD));
        String mastery = ToolMastery.selected(stack);
        if (!mastery.isEmpty()) {
            tooltip.accept(Component.translatable("mastery.hephaestus_tools." + mastery).withStyle(ChatFormatting.LIGHT_PURPLE));
        }

        Set<MaterialId> shown = new LinkedHashSet<>(ToolStack.getMaterials(stack));
        for (MaterialId id : shown) {
            if (id == null || id.isEmpty()) continue;
            Material material = MaterialManager.getInstance().getMaterial(id);
            int color = material != null ? material.color() & 0xFFFFFF : 0xFFFFFF;
            tooltip.accept(Component.translatable("tooltip.hephaestus_tools.material",
                            Component.translatable(id.translationKey()).withStyle(s -> s.withColor(color)))
                    .withStyle(ChatFormatting.GRAY));
        }

        boolean shift = flag.hasShiftDown();
        for (TraitInstance trait : ArmorBuildHandler.traits(
                ArmorBuildHandler.partStats(ToolStack.getMaterials(stack), armorType))) {
            tooltip.accept(ToolTooltipBuilder.traitName(trait).withStyle(ChatFormatting.DARK_AQUA));
            if (shift) {
                tooltip.accept(Component.literal("  ")
                        .append(Component.translatable(ToolTraits.descriptionKey(trait.id()))
                                .withStyle(ChatFormatting.DARK_GRAY)));
            }
        }

        for (Component line : ToolTooltipBuilder.modifiers(stack, shift)) tooltip.accept(line);

        if (!shift) {
            tooltip.accept(ToolTooltipBuilder.holdShift());
            return;
        }
        ToolPropertiesData properties = ToolStack.getProperties(stack);
        int max = properties.getDurability();
        int current = Math.max(0, max - stack.getDamageValue());
        tooltip.accept(Component.translatable("tool_stat.hephaestus_tools.durability").withStyle(ChatFormatting.GRAY)
                .append(Component.literal(current + " / " + max).withStyle(s -> s.withColor(C_DURABILITY))));
        tooltip.accept(Component.translatable("tool_stat.hephaestus_tools.enchantability").withStyle(ChatFormatting.GRAY)
                .append(Component.literal(String.valueOf(properties.getEnchantability())).withStyle(ChatFormatting.WHITE)));
    }
}
