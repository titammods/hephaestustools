package com.titammods.hephaestus_tools.client;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.titammods.hephaestus_tools.effect.ToolEffects;
import com.titammods.hephaestus_tools.tools.item.ToolItems;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.conditional.ConditionalItemModelProperty;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

public record BowPullProperty(float min) implements ConditionalItemModelProperty {

    public static final MapCodec<BowPullProperty> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.FLOAT.optionalFieldOf("min", 0.0F).forGetter(BowPullProperty::min)
    ).apply(instance, BowPullProperty::new));

    public static float pull(ItemStack stack, @Nullable LivingEntity owner) {
        if (owner == null || !owner.isUsingItem() || owner.getUseItem() != stack) return -1.0F;
        if (ToolEffects.itemUse(stack).isPresent()) return -1.0F;
        return Math.min(owner.getTicksUsingItem() * ToolItems.BowItem.drawSpeed(stack) / 20.0F, 1.0F);
    }

    @Override
    public boolean get(ItemStack itemStack, @Nullable ClientLevel level, @Nullable LivingEntity owner, int seed, ItemDisplayContext displayContext) {
        return pull(itemStack, owner) >= min;
    }

    @Override
    public MapCodec<BowPullProperty> type() {
        return MAP_CODEC;
    }
}
