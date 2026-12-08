package com.titammods.hephaestus_tools.tools.helper;

import net.minecraft.world.item.equipment.ArmorType;
import com.titammods.hephaestus_tools.tools.part.ArmorPartItem;
import com.titammods.hephaestus_tools.armor.ModifiableArmorItem;
import com.titammods.hephaestus_tools.materials.Material;
import com.titammods.hephaestus_tools.materials.MaterialId;
import com.titammods.hephaestus_tools.materials.MaterialManager;
import com.titammods.hephaestus_tools.materials.MaterialStats;
import com.titammods.hephaestus_tools.materials.trait.ToolTraits;
import com.titammods.hephaestus_tools.materials.trait.ToolTraits.TraitInstance;
import com.titammods.hephaestus_tools.tools.item.ModifiableSwordItem;
import com.titammods.hephaestus_tools.tools.modifier.ModifierEffects;
import com.titammods.hephaestus_tools.tools.nbt.ToolConstructionData;
import com.titammods.hephaestus_tools.tools.nbt.ToolPropertiesData;
import com.titammods.hephaestus_tools.tools.nbt.ToolStack;
import com.titammods.hephaestus_tools.tools.part.ToolPartItem;
import com.titammods.hephaestus_tools.tools.stat.HarvestTier;
import com.titammods.hephaestus_tools.tools.stat.ToolStats;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import com.titammods.titamlib.tooltip.KeyedTooltip;
import com.titammods.titamlib.tooltip.TooltipFormat;
import com.titammods.titamlib.tooltip.TooltipKey;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ToolTooltipBuilder {

    private ToolTooltipBuilder() {}

    private static final int C_DURABILITY    = 0x47CC47;
    private static final int C_ATTACK_DAMAGE = 0xD76464;
    private static final int C_ATTACK_SPEED  = 0x8547CC;
    private static final int C_MINING_SPEED  = 0x78A0CD;
    private static final int C_ARMOR         = 0x8FB8E8;
    private static final int C_TOUGHNESS     = 0x6FD3C8;
    private static final int C_KNOCKBACK     = 0xC8A86F;

    private static final Component HOLD_SHIFT = TooltipKey.SHIFT.hint("tooltip.hephaestus_tools.hold_shift");
    private static final Component HOLD_CTRL = TooltipKey.CTRL.hint("tooltip.hephaestus_tools.hold_ctrl");

    public static List<Component> defaultInfo(ItemStack stack) {
        return defaultInfo(stack, Map.of());
    }

    public static List<Component> defaultInfo(ItemStack stack, Map<Identifier, Integer> bonus) {
        List<Component> out = new ArrayList<>();
        if (!ToolStack.isInitialized(stack)) return out;

        if (ToolStack.isBroken(stack)) {
            out.add(prefix("durability").withStyle(ChatFormatting.GRAY).append(
                    Component.translatable("tooltip.hephaestus_tools.broken")
                            .withStyle(ChatFormatting.BOLD, ChatFormatting.DARK_RED)));
        } else {
            out.add(durabilityLine(stack));
        }

        out.addAll(modifiers(stack, false, bonus));
        out.addAll(KeyedTooltip.hints(HOLD_SHIFT, HOLD_CTRL));
        return out;
    }

    public static List<Component> stats(ItemStack stack, boolean detailed) {
        return stats(stack, detailed, Map.of());
    }

    public static List<Component> stats(ItemStack stack, boolean detailed, Map<Identifier, Integer> bonus) {
        List<Component> out = new ArrayList<>();
        if (!ToolStack.isInitialized(stack)) return out;

        ToolPropertiesData p = ToolStack.getProperties(stack);
        boolean weapon = stack.getItem() instanceof ModifiableSwordItem;

        out.add(durabilityLine(stack));

        if (stack.getItem() instanceof ModifiableArmorItem) {
            out.add(statLine("armor", num(p.getStat(ToolStats.ARMOR, 0f)), C_ARMOR));
            float toughness = p.getStat(ToolStats.ARMOR_TOUGHNESS, 0f);
            if (toughness > 0f) out.add(statLine("armor_toughness", num(toughness), C_TOUGHNESS));
            float knockback = p.getStat(ToolStats.KNOCKBACK_RESISTANCE, 0f);
            if (knockback > 0f) out.add(statLine("knockback_resistance", num(knockback), C_KNOCKBACK));
            if (detailed) {
                out.add(statLine("enchantability",
                        Component.literal(Integer.toString(p.getEnchantability())), 0xFFFFFF));
            }
            return out;
        }

        out.add(statLine("attack_damage", num(1.0f + p.getAttackDamage()), C_ATTACK_DAMAGE));
        out.add(statLine("attack_speed", num(p.getAttackSpeed()), C_ATTACK_SPEED));

        if (!weapon) {
            out.add(prefixLine("harvest_tier", tierName(p.getHarvestTier())));
            out.add(statLine("mining_speed", num(p.getMiningSpeed()), C_MINING_SPEED));
        }

        if (detailed) {
            out.add(statLine("enchantability",
                    Component.literal(Integer.toString(p.getEnchantability())), 0xFFFFFF));
            int fortune = (int) p.getStat(ToolStats.FORTUNE, 0f) + bonus.getOrDefault(ModifierEffects.FORTUNE, 0);
            if (fortune > 0)
                out.add(statLine("fortune", Component.literal("+" + fortune), 0xFFFFFF));
            int looting = (int) p.getStat(ToolStats.LOOTING, 0f) + bonus.getOrDefault(ModifierEffects.LOOTING, 0);
            if (looting > 0)
                out.add(statLine("looting", Component.literal("+" + looting), 0xFFFFFF));
            if (p.getStat(ToolStats.INDESTRUCTIBLE, 0f) > 0f)
                out.add(Component.translatable("tooltip.hephaestus_tools.indestructible")
                        .withStyle(ChatFormatting.AQUA));
        }
        return out;
    }

    public static List<Component> components(ItemStack stack, Item toolItem) {
        List<Component> out = new ArrayList<>();
        List<MaterialId> materials = ToolStack.getMaterials(stack);
        List<Item> parts = ToolBuildHandler.getToolParts(toolItem);
        if (materials.isEmpty() || parts.isEmpty()) {
            out.add(Component.translatable("tooltip.hephaestus_tools.no_material").withStyle(ChatFormatting.GRAY));
            return out;
        }

        MaterialManager mm = MaterialManager.getInstance();
        int count = Math.min(materials.size(), parts.size());
        for (int i = 0; i < count; i++) {
            MaterialId matId = materials.get(i);
            Item partItem = parts.get(i);
            if (!(partItem instanceof ToolPartItem part)) continue;

            Material material = mm.getMaterial(matId);
            int color = (material != null) ? (material.color() & 0xFFFFFF) : 0xFFFFFF;

            Component name = new ItemStack(partItem).getHoverName().copy()
                    .append(" (")
                    .append(Component.translatable(matId.translationKey()))
                    .append(")")
                    .withStyle(ChatFormatting.UNDERLINE)
                    .withStyle(s -> s.withColor(color));
            out.add(name);

            out.addAll(part instanceof ArmorPartItem armorPart
                    ? armorPartStats(matId, armorPart.getArmorType())
                    : partStats(matId, part.getPartSlot()));
            if (i != count - 1) out.add(Component.empty());
        }
        return out;
    }

    public static Component holdShift() {
        return HOLD_SHIFT;
    }

    public static MutableComponent traitName(TraitInstance trait) {
        MutableComponent name = Component.translatable(ToolTraits.nameKey(trait.id()));
        if (trait.level() > 1) {
            name.append(CommonComponents.SPACE).append(TooltipFormat.level(trait.level()));
        }
        return name;
    }

    public static List<Component> partStats(MaterialId matId, int slot) {
        List<Component> out = new ArrayList<>();
        MaterialStats st = MaterialManager.getInstance().getStatsForSlot(matId, slot);
        if (st == null) return out;
        switch (slot) {
            case 0 -> {
                out.add(statLine("durability", num(st.durability()), C_DURABILITY));
                out.add(statLine("attack_damage", num(st.attackDamage()), C_ATTACK_DAMAGE));
                out.add(statLine("mining_speed", num(st.miningSpeed()), C_MINING_SPEED));
                out.add(prefixLine("harvest_tier", tierName(st.tier())));
            }
            case 1 -> {
                ToolBuildHandler.SupportStats sup = ToolBuildHandler.supportStats(matId, 1);
                out.add(statLine("durability",
                        plus(sup.durability()).append(Component.literal(" "))
                                .append(pct(st.durabilityMult())), C_DURABILITY));
                out.add(statLine("mining_speed",
                        plus(sup.miningSpeed()).append(Component.literal(" "))
                                .append(pct(st.speedMult())), C_MINING_SPEED));
                out.add(statLine("attack_damage",
                        plus(sup.attackDamage()).append(Component.literal(" "))
                                .append(pct(st.damageMult())), C_ATTACK_DAMAGE));
                out.add(statLine("attack_speed", pct(st.attackSpeedMult()), C_ATTACK_SPEED));
                out.add(statLine("enchantability", plus(sup.enchantability()), 0xFFFFFF));
            }
            default -> {
                ToolBuildHandler.SupportStats sup = ToolBuildHandler.supportStats(matId, 2);
                out.add(statLine("durability", plus(sup.durability()), C_DURABILITY));
                out.add(statLine("mining_speed", plus(sup.miningSpeed()), C_MINING_SPEED));
                out.add(statLine("attack_damage", plus(sup.attackDamage()), C_ATTACK_DAMAGE));
                out.add(statLine("enchantability", plus(sup.enchantability()), 0xFFFFFF));
            }
        }
        return out;
    }

    public static List<Component> armorPartStats(MaterialId matId, ArmorType type) {
        List<Component> out = new ArrayList<>();
        Material material = MaterialManager.getInstance().getMaterial(matId);
        if (material == null) return out;
        material.armorStats(type).ifPresent(st -> {
            out.add(statLine("durability", num(st.durability()), C_DURABILITY));
            out.add(statLine("armor", num(st.armor()), C_ARMOR));
            if (st.toughness() > 0f) out.add(statLine("armor_toughness", num(st.toughness()), C_TOUGHNESS));
            if (st.knockbackResistance() > 0f)
                out.add(statLine("knockback_resistance", num(st.knockbackResistance()), C_KNOCKBACK));
            out.add(statLine("enchantability", num(st.enchantability()), 0xFFFFFF));
        });
        return out;
    }

    public static List<Component> modifiers(ItemStack stack, boolean detailed) {
        return modifiers(stack, detailed, Map.of());
    }

    public static List<Component> modifiers(ItemStack stack, boolean detailed, Map<Identifier, Integer> bonus) {
        List<Component> out = new ArrayList<>();
        if (!ToolStack.isInitialized(stack)) return out;

        Map<Identifier, Integer> remaining = new LinkedHashMap<>(bonus);
        for (ToolConstructionData.ModifierEntry mod : ToolStack.getModifiers(stack)) {
            Integer extra = remaining.remove(mod.id());
            addModifier(out, mod.id(), mod.level() + (extra == null ? 0 : extra), detailed);
        }
        remaining.forEach((id, extra) -> addModifier(out, id, extra, detailed));
        return out;
    }

    private static void addModifier(List<Component> out, Identifier id, int level, boolean detailed) {
        String base = "modifier." + id.getNamespace() + "." + id.getPath();

        MutableComponent line = Component.translatable(base).withStyle(ChatFormatting.GRAY);
        if (level > 1) {
            line.append(Component.literal(" ")).append(TooltipFormat.roman(level));
        }
        out.add(line);

        if (detailed) {
            out.add(TooltipFormat.description(Component.translatable(base + ".desc")));
        }
    }

    private static MutableComponent prefix(String statKey) {
        return Component.translatable("tool_stat.hephaestus_tools." + statKey);
    }

    private static Component statLine(String statKey, MutableComponent value, int rgb) {
        return TooltipFormat.labeled(prefix(statKey), value, rgb);
    }

    private static Component prefixLine(String statKey, Component value) {
        return TooltipFormat.labeled(prefix(statKey), value);
    }

    private static Component durabilityLine(ItemStack stack) {
        ToolPropertiesData p = ToolStack.getProperties(stack);
        int max = p.getDurability();
        int cur = Math.max(0, max - ToolStack.getCurrentDamage(stack));
        return TooltipFormat.fraction(prefix("durability"), cur, max);
    }

    private static MutableComponent num(float f) {
        return TooltipFormat.number(f);
    }

    private static MutableComponent plus(float value) {
        return TooltipFormat.signed(value);
    }

    private static MutableComponent pct(float mult) {
        return TooltipFormat.percent(mult);
    }

    private static Component tierName(HarvestTier tier) {
        return Component.translatable(tier.nameKey()).withStyle(ChatFormatting.WHITE);
    }
}
