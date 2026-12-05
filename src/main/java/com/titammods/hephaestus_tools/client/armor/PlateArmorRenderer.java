package com.titammods.hephaestus_tools.client.armor;

import com.titammods.hephaestus_tools.client.ToolColorHandler;
import com.titammods.hephaestus_tools.registry.ModItems;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import org.jspecify.annotations.Nullable;

import java.util.IdentityHashMap;
import java.util.Map;

public class PlateArmorRenderer implements IClientItemExtensions {

    public static final PlateArmorRenderer INSTANCE = new PlateArmorRenderer();

    private static @Nullable EntityModelSet models;
    private static final Map<ModelLayerLocation, Map<Model, SyncedArmorModel>> CACHE = new IdentityHashMap<>();

    private PlateArmorRenderer() {}

    public static void bake(EntityModelSet modelSet) {
        models = modelSet;
        CACHE.clear();
    }

    private static @Nullable ModelLayerLocation layerFor(ItemStack stack) {
        if (stack.is(ModItems.PLATE_HELMET.get())) return PlateArmorModel.HELMET;
        if (stack.is(ModItems.PLATE_CHESTPLATE.get())) return PlateArmorModel.CHESTPLATE;
        if (stack.is(ModItems.PLATE_LEGGINGS.get())) return PlateArmorModel.LEGGINGS;
        if (stack.is(ModItems.PLATE_BOOTS.get())) return PlateArmorModel.BOOTS;
        return null;
    }

    @Override
    public Model getHumanoidArmorModel(ItemStack itemStack, EquipmentClientInfo.LayerType layerType, Model original) {
        ModelLayerLocation layer = layerFor(itemStack);
        EntityModelSet modelSet = models;
        if (layer == null || modelSet == null) return original;
        HumanoidModel<?> source = original instanceof HumanoidModel<?> humanoid ? humanoid : null;
        return CACHE.computeIfAbsent(layer, k -> new IdentityHashMap<>())
                .computeIfAbsent(original, k -> new SyncedArmorModel(modelSet.bakeLayer(layer), source));
    }

    @Override
    public int getArmorLayerTintColor(ItemStack stack, EquipmentClientInfo.Layer layer, int layerIdx, int fallbackColor) {
        return ToolColorHandler.INSTANCE.getAnimatedColor(stack, layerIdx) | 0xFF000000;
    }
}
