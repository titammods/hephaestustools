package com.titammods.hephaestus_tools.tools.part;

import com.titammods.hephaestus_tools.materials.ArmorStats;
import com.titammods.hephaestus_tools.materials.Material;
import com.titammods.hephaestus_tools.materials.MaterialId;
import com.titammods.hephaestus_tools.materials.MaterialManager;
import com.titammods.hephaestus_tools.materials.trait.TraitEntry;
import com.titammods.hephaestus_tools.materials.trait.TraitManager;
import com.titammods.hephaestus_tools.materials.trait.ToolTraits;
import com.titammods.hephaestus_tools.materials.trait.ToolTraits.TraitInstance;
import com.titammods.hephaestus_tools.tools.helper.ToolTooltipBuilder;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.equipment.ArmorType;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;

public class ArmorPartItem extends ToolPartItem {

    private static final DecimalFormat DECIMAL = new DecimalFormat("#.##");
    private static final int C_DURABILITY = 0x47CC47;
    private static final int C_ARMOR = 0x8FB8E8;
    private static final int C_TOUGHNESS = 0x6FD3C8;
    private static final int C_KNOCKBACK = 0xC8A86F;

    private final ArmorType armorType;

    public ArmorPartItem(Properties props, ArmorType armorType) {
        super(props, 0);
        this.armorType = armorType;
    }

    public ArmorType getArmorType() {
        return armorType;
    }

    public Optional<ArmorStats> getStats(MaterialId id) {
        if (id == null || id.isEmpty()) return Optional.empty();
        Material material = MaterialManager.getInstance().getMaterial(id);
        return material == null ? Optional.empty() : material.armorStats(armorType);
    }

    public boolean accepts(MaterialId id) {
        return getStats(id).isPresent();
    }

    public static List<TraitInstance> traits(ArmorStats stats) {
        Map<Identifier, Integer> levels = new LinkedHashMap<>();
        for (TraitEntry trait : stats.traitEntries()) levels.merge(trait.id(), trait.level(), Integer::sum);
        List<TraitInstance> out = new ArrayList<>();
        levels.forEach((id, level) -> TraitManager.getInstance().get(id).ifPresent(definition ->
                out.add(new TraitInstance(id, definition, Math.min(level, definition.maxLevel())))));
        return out;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                Consumer<Component> tooltip, TooltipFlag flag) {
        MaterialId mat = getMaterial(stack);
        if (mat.isEmpty()) {
            tooltip.accept(Component.translatable("tooltip.hephaestus_tools.part.no_material")
                    .withStyle(ChatFormatting.GRAY));
            return;
        }

        Material material = MaterialManager.getInstance().getMaterial(mat);
        int color = material != null ? material.color() & 0xFFFFFF : 0xFFFFFF;
        tooltip.accept(Component.translatable("tooltip.hephaestus_tools.material",
                        Component.translatable(mat.translationKey())
                                .withStyle(s -> s.withColor(color)))
                .withStyle(ChatFormatting.GRAY));

        Optional<ArmorStats> found = getStats(mat);
        if (found.isEmpty()) {
            tooltip.accept(Component.translatable("tooltip.hephaestus_tools.armor_part.no_stats")
                    .withStyle(ChatFormatting.RED));
            return;
        }
        ArmorStats stats = found.get();

        boolean shift = flag.hasShiftDown();
        for (TraitInstance trait : traits(stats)) {
            tooltip.accept(ToolTooltipBuilder.traitName(trait).withStyle(ChatFormatting.DARK_AQUA));
            if (shift) {
                tooltip.accept(Component.literal("  ")
                        .append(Component.translatable(ToolTraits.descriptionKey(trait.id()))
                                .withStyle(ChatFormatting.DARK_GRAY)));
            }
        }

        tooltip.accept(Component.empty());
        if (!shift) {
            tooltip.accept(ToolTooltipBuilder.holdShift());
            return;
        }
        tooltip.accept(line("durability", stats.durability(), C_DURABILITY));
        tooltip.accept(line("armor", stats.armor(), C_ARMOR));
        if (stats.toughness() != 0f) tooltip.accept(line("armor_toughness", stats.toughness(), C_TOUGHNESS));
        if (stats.knockbackResistance() != 0f)
            tooltip.accept(line("knockback_resistance", stats.knockbackResistance(), C_KNOCKBACK));
        tooltip.accept(line("enchantability", stats.enchantability(), 0xFFFFFF));
    }

    private static Component line(String key, float value, int rgb) {
        MutableComponent v = Component.literal(DECIMAL.format(value));
        return Component.translatable("tool_stat.hephaestus_tools." + key).withStyle(ChatFormatting.GRAY)
                .append(v.withStyle(s -> s.withColor(rgb)));
    }
}
