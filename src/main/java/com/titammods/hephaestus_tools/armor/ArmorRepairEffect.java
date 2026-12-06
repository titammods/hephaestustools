package com.titammods.hephaestus_tools.armor;

import com.mojang.serialization.MapCodec;
import com.titammods.hephaestus_tools.effect.EffectContext;
import com.titammods.hephaestus_tools.effect.ToolEffect;
import net.minecraft.world.item.ItemStack;

public record ArmorRepairEffect(int interval) implements ToolEffect {

    @Override
    public MapCodec<ArmorRepairEffect> codec() {
        return MapCodec.unit(this);
    }

    @Override
    public void wornTick(EffectContext context, int level) {
        ItemStack stack = context.tool();
        int every = Math.max(20, interval / Math.max(1, level));
        if (context.holder().tickCount % every != 0 || !stack.isDamaged()) return;
        stack.setDamageValue(stack.getDamageValue() - 1);
    }
}
