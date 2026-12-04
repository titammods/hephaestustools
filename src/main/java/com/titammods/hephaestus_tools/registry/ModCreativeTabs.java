package com.titammods.hephaestus_tools.registry;

import com.titammods.hephaestus_tools.compat.neovitae.NeoVitaeCompat;
import com.titammods.hephaestus_tools.HephaestusTools;
import com.titammods.hephaestus_tools.materials.MaterialStats;
import com.titammods.hephaestus_tools.materials.MaterialManager;
import com.titammods.hephaestus_tools.tools.helper.ToolBuildHandler;
import com.titammods.hephaestus_tools.tools.part.ArmorPartItem;
import com.titammods.hephaestus_tools.tools.part.ToolPartItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class ModCreativeTabs {

    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, HephaestusTools.MOD_ID);

    public static final Supplier<CreativeModeTab> TOOLS_TAB = TABS.register("tools",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.hephaestus_tools.tools"))
                    .icon(() -> new ItemStack(ModBlocks.ARSENAL_TABLE.get()))
                    .displayItems((params, output) -> {
                        List<Item> tools = new ArrayList<>(List.of(
                                ModItems.PICKAXE.get(), ModItems.SLEDGE_HAMMER.get(),
                                ModItems.MATTOCK.get(), ModItems.PAXEL.get(), ModItems.EXCAVATOR.get(), ModItems.HAND_AXE.get(),
                                ModItems.BROAD_AXE.get(), ModItems.KAMA.get(), ModItems.SCYTHE.get(),
                                ModItems.DAGGER.get(), ModItems.SWORD.get(), ModItems.CLEAVER.get(), ModItems.MACE.get(), ModItems.SPEAR.get(), ModItems.BOW.get()
                        ));
                        tools.addAll(NeoVitaeCompat.tools());

                        var materials = MaterialManager.getInstance().getAllMaterials();

                        if (materials.isEmpty()) {
                            for (var tool : tools) output.accept(tool);
                        } else {
                            for (var tool : tools) {
                                for (var material : materials) {
                                    if (material.headStats() == null
                                            || material.headStats().equals(MaterialStats.EMPTY)) {
                                        continue;
                                    }
                                    ItemStack built = ToolBuildHandler.buildSingleMaterial(tool, material.id());
                                    output.accept(built);
                                }
                            }
                        }

                        List<Item> partItems = new ArrayList<>(List.of(
                                ModItems.PICK_HEAD.get(), ModItems.HAMMER_HEAD.get(),
                                ModItems.SMALL_AXE_HEAD.get(), ModItems.BROAD_AXE_HEAD.get(),
                                ModItems.ADZE_HEAD.get(), ModItems.LARGE_PLATE.get(),
                                ModItems.SMALL_BLADE.get(), ModItems.LARGE_BLADE.get(),
                                ModItems.TOOL_HANDLE.get(), ModItems.TOUGH_HANDLE.get(),
                                ModItems.TOOL_BINDING.get(), ModItems.TOUGH_BINDING.get(),
                                ModItems.MACE_HEAD.get(), ModItems.SPEAR_HEAD.get(),
                                ModItems.BOW_LIMB.get(), ModItems.BOWSTRING.get()
                        ));
                        partItems.addAll(NeoVitaeCompat.parts());
                        if (materials.isEmpty()) {
                            for (var part : partItems) output.accept(part);
                        } else {
                            for (var part : partItems) {
                                if (!(part instanceof ToolPartItem partItem)) {
                                    output.accept(part);
                                    continue;
                                }
                                for (var material : materials) {
                                    boolean head = material.headStats() != null
                                            && !material.headStats().equals(MaterialStats.EMPTY);
                                    MaterialStats own = material.getStatsForSlot(partItem.getPartSlot());
                                    if (!head && (own == null || own.equals(MaterialStats.emptyFor(partItem.getPartSlot())))) {
                                        continue;
                                    }
                                    output.accept(partItem.withMaterial(material.id()));
                                }
                            }
                        }
                        for (var armorPart : ModItems.ARMOR_PARTS) {
                            ArmorPartItem item = armorPart.get();
                            if (materials.isEmpty()) {
                                output.accept(item);
                                continue;
                            }
                            for (var material : materials) {
                                if (material.armorStats(item.getArmorType()).isPresent()) {
                                    output.accept(item.withMaterial(material.id()));
                                }
                            }
                        }
                        output.accept(ModItems.PATTERN.get());
                        output.accept(ModItems.FORGE_KEY.get());
                        for (var armorItem : List.of(ModItems.PLATE_HELMET.get(), ModItems.PLATE_CHESTPLATE.get(),
                                ModItems.PLATE_LEGGINGS.get(), ModItems.PLATE_BOOTS.get())) {
                            if (materials.isEmpty()) {
                                output.accept(armorItem);
                                continue;
                            }
                            for (var material : materials) {
                                if (material.armorStats(armorItem.getArmorType()).isPresent()) {
                                    output.accept(ToolBuildHandler.buildSingleMaterial(armorItem, material.id()));
                                }
                            }
                        }
                        for (var cast : ModItems.CASTS) output.accept(cast.get());
                        for (var cast : NeoVitaeCompat.casts()) output.accept(cast);
                        output.accept(ModBlocks.ARSENAL_TABLE.get());
                    })
                    .build()
    );
}