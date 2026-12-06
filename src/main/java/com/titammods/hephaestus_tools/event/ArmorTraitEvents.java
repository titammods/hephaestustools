package com.titammods.hephaestus_tools.event;

import com.titammods.hephaestus_tools.HephaestusTools;
import com.titammods.hephaestus_tools.armor.ArmorEffects;
import com.titammods.hephaestus_tools.armor.ArmorMastery;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

@EventBusSubscriber(modid = HephaestusTools.MOD_ID)
public class ArmorTraitEvents {

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        LivingEntity target = event.getEntity();
        if (target.level().isClientSide() || event.getAmount() <= 0) return;
        if (ArmorMastery.tryEvade(target, event.getSource())) {
            event.setCanceled(true);
            return;
        }
        float amount = event.getAmount();
        if (event.getSource().getEntity() instanceof Player attacker)
            amount = ArmorMastery.modifyOutgoingDamage(attacker, event.getSource(), amount);
        amount = ArmorEffects.modifyIncomingDamage(target, event.getSource(), amount);
        amount = ArmorMastery.modifyIncomingDamage(target, event.getSource(), amount);
        event.setAmount(amount);
    }

    @SubscribeEvent
    public static void onDamageTaken(LivingDamageEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || event.getHealthDamage() <= 0) return;
        ArmorMastery.awardXp(player, event.getHealthDamage());
        ArmorMastery.afterDamage(player, event.getSource());
    }

    @SubscribeEvent
    public static void onFall(LivingFallEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) ArmorMastery.onFall(player, (float) event.getDistance());
    }

    @SubscribeEvent
    public static void onEntityTick(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof LivingEntity living) || living.level().isClientSide()) return;
        ArmorEffects.wornTick(living);
        if (living instanceof ServerPlayer player) ArmorMastery.tick(player);
    }
}