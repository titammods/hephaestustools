package com.titammods.hephaestus_tools.client.armor;

import com.titammods.hephaestus_tools.registry.ModItems;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import org.jspecify.annotations.Nullable;

public class PlateArmorRenderer implements IClientItemExtensions {

    public static final PlateArmorRenderer INSTANCE = new PlateArmorRenderer();

    private static @Nullable HumanoidModel<HumanoidRenderState> helmet;
    private static @Nullable HumanoidModel<HumanoidRenderState> chestplate;
    private static @Nullable HumanoidModel<HumanoidRenderState> leggings;
    private static @Nullable HumanoidModel<HumanoidRenderState> boots;

    private PlateArmorRenderer() {}

    public static void bake(EntityModelSet models) {
        helmet = new HumanoidModel<>(models.bakeLayer(PlateArmorModel.HELMET));
        chestplate = new HumanoidModel<>(models.bakeLayer(PlateArmorModel.CHESTPLATE));
        leggings = new HumanoidModel<>(models.bakeLayer(PlateArmorModel.LEGGINGS));
        boots = new HumanoidModel<>(models.bakeLayer(PlateArmorModel.BOOTS));
    }

    private static @Nullable HumanoidModel<HumanoidRenderState> modelFor(ItemStack stack) {
        if (stack.is(ModItems.PLATE_HELMET.get())) return helmet;
        if (stack.is(ModItems.PLATE_CHESTPLATE.get())) return chestplate;
        if (stack.is(ModItems.PLATE_LEGGINGS.get())) return leggings;
        if (stack.is(ModItems.PLATE_BOOTS.get())) return boots;
        return null;
    }

    @Override
    public Model getHumanoidArmorModel(ItemStack itemStack, EquipmentClientInfo.LayerType layerType, Model original) {
        HumanoidModel<HumanoidRenderState> model = modelFor(itemStack);
        return model != null ? model : original;
    }
}