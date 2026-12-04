package com.titammods.hephaestus_tools.armor;

import com.titammods.hephaestus_tools.HephaestusTools;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;

import java.util.EnumMap;
import java.util.Map;

public class PlateArmor {

    public static final ResourceKey<EquipmentAsset> ASSET =
            ResourceKey.create(EquipmentAssets.ROOT_ID, Identifier.fromNamespaceAndPath(HephaestusTools.MOD_ID, "plate"));

    public static final TagKey<Item> REPAIR =
            TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(HephaestusTools.MOD_ID, "plate_repair"));

    public static final ArmorMaterial MATERIAL = new ArmorMaterial(
            15,
            defense(2, 6, 5, 2),
            9,
            SoundEvents.ARMOR_EQUIP_IRON,
            0F,
            0F,
            REPAIR,
            ASSET);

    private PlateArmor() {}

    private static Map<ArmorType, Integer> defense(int helmet, int chestplate, int leggings, int boots) {
        Map<ArmorType, Integer> map = new EnumMap<>(ArmorType.class);
        map.put(ArmorType.HELMET, helmet);
        map.put(ArmorType.CHESTPLATE, chestplate);
        map.put(ArmorType.LEGGINGS, leggings);
        map.put(ArmorType.BOOTS, boots);
        return map;
    }
}
