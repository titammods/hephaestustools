package com.titammods.hephaestus_tools.api;

import com.titammods.hephaestus_tools.materials.Material;
import com.titammods.hephaestus_tools.table.ToolRole;
import com.titammods.hephaestus_tools.table.ToolUpgrade;
import com.titammods.hephaestus_tools.tables.layout.ToolLayout;
import com.titammods.hephaestus_tools.tools.modifier.ModifierEffect;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

public interface ToolsExtension {

    default void layouts(Consumer<ToolLayout> out) {}

    default void upgrades(List<ToolUpgrade> registry) {}

    default void roles(BiConsumer<Item, Set<ToolRole>> out) {}

    default void incompatibleUpgrades(BiConsumer<String, Set<String>> out) {}

    default void masteryPaths(BiConsumer<String, List<String>> out) {}

    default void modifierEffects(BiConsumer<ResourceLocation, ModifierEffect> out) {}

    default void creativeTabItems(Collection<Material> materials, Consumer<ItemStack> out) {}

    default void partItems(Consumer<Item> out) {}
}
