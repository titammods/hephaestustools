package com.titammods.hephaestus_tools.api.item;

import com.titammods.hephaestus_tools.effect.ToolEffects;
import com.titammods.hephaestus_tools.materials.Material;
import com.titammods.hephaestus_tools.materials.MaterialId;
import com.titammods.hephaestus_tools.materials.MaterialManager;
import com.titammods.hephaestus_tools.materials.trait.ToolTraits;
import com.titammods.hephaestus_tools.materials.trait.ToolTraits.TraitInstance;
import com.titammods.hephaestus_tools.tools.helper.ToolBuildHandler;
import com.titammods.hephaestus_tools.tools.nbt.ToolConstructionData;
import com.titammods.hephaestus_tools.tools.nbt.ToolStack;
import com.titammods.hephaestus_tools.tools.nbt.ToolPropertiesData;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import org.jspecify.annotations.Nullable;

import java.util.List;

public interface IModifiable {

    default boolean recalculate(ItemStack stack, ToolConstructionData construction, int hash) {
        return false;
    }

    default int fingerprint(List<MaterialId> materials) {
        return 0;
    }

    default @Nullable List<StatRow> statRows(ItemStack stack, ToolPropertiesData properties) {
        return null;
    }

    default @Nullable List<Component> tooltipStats(ItemStack stack, ToolPropertiesData properties, boolean detailed) {
        return null;
    }

    default List<TraitInstance> partTraits(MaterialId material, int index) {
        List<Item> parts = ToolBuildHandler.getToolParts((Item) this);
        return ToolTraits.ofPart(material, ToolBuildHandler.partRole(parts, index));
    }

    default int repairPerMaterial(ItemStack tool, LivingEntity repairer, int base) {
        return Math.max(1, ToolEffects.modifyRepair(repairer, tool, base));
    }

    default boolean isRepairMaterial(ItemStack tool, ItemStack stack) {
        Material material = MaterialManager.getInstance().getMaterial(ToolStack.getMaterial(tool, 0));
        return material != null && material.ingredient().test(stack);
    }
}
