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
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public interface IModifiable {

    enum StatProfile { TOOL, ARMOR }

    default StatProfile statProfile() {
        return StatProfile.TOOL;
    }

    default boolean recalculate(ItemStack stack, ToolConstructionData construction, int hash) {
        return false;
    }

    default int fingerprint(List<MaterialId> materials) {
        return 0;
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
