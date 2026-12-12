package com.titammods.hephaestus_tools.tools.item;

import com.titammods.hephaestus_tools.api.event.ToolTraitTooltipEvent;
import com.titammods.hephaestus_tools.effect.ItemUse;
import com.titammods.hephaestus_tools.effect.ToolEffects;
import com.titammods.hephaestus_tools.effect.WearCause;
import com.titammods.hephaestus_tools.event.MasteryEvents;
import com.titammods.hephaestus_tools.event.MasteryInteract;
import com.titammods.hephaestus_tools.materials.MaterialId;
import com.titammods.hephaestus_tools.materials.trait.ToolTraits.TraitInstance;
import com.titammods.hephaestus_tools.materials.trait.ToolTraits;
import com.titammods.hephaestus_tools.registry.ModComponents;
import com.titammods.hephaestus_tools.table.ToolXp;
import com.titammods.hephaestus_tools.tools.aoe.PlayerBlockBreaks;
import com.titammods.hephaestus_tools.tools.helper.ToolDurability;
import com.titammods.hephaestus_tools.tools.helper.ToolEnchantments;
import com.titammods.hephaestus_tools.tools.helper.ToolTooltipBuilder;
import com.titammods.hephaestus_tools.tools.nbt.ToolConstructionData;
import com.titammods.hephaestus_tools.tools.nbt.ToolPropertiesData;
import com.titammods.hephaestus_tools.tools.nbt.ToolStack;
import com.titammods.hephaestus_tools.tools.stat.ToolStats;
import com.titammods.hephaestus_tools.api.item.IModifiable;
import com.titammods.titamlib.tooltip.KeyedTooltip;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.UseOnContext;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.common.ItemAbility;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.UseAnim;
import net.neoforged.neoforge.common.NeoForge;

import javax.annotation.Nullable;
import java.util.function.Consumer;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

public abstract class ModifiableItem extends Item implements IModifiable {

    private static final ResourceLocation ATTACK_DAMAGE_ID = Item.BASE_ATTACK_DAMAGE_ID;
    private static final ResourceLocation ATTACK_SPEED_ID = Item.BASE_ATTACK_SPEED_ID;

    public ModifiableItem(Properties properties) {
        super(properties);
    }

    public abstract Set<ToolCategory> categories();

    public TagKey<Block> getToolBlockTag() {
        for (ToolCategory c : ToolCategory.values()) {
            if (categories().contains(c)) return c.tag;
        }
        return BlockTags.MINEABLE_WITH_PICKAXE;
    }

    @Override
    public boolean canPerformAction(ItemStack stack, ItemAbility ability) {
        if (!ToolStack.isUsable(stack)) return false;
        if (ability == ItemAbilities.HOE_TILL && MasteryInteract.isCultivator(stack)) return true;
        if (ability == ItemAbilities.SWORD_DIG && categories().contains(ToolCategory.SWORD)) return true;
        for (ToolCategory c : categories()) {
            if (c.ability != null && c.ability == ability) return true;
        }
        return false;
    }

    protected boolean effectiveOn(BlockState state) {
        if (categories().contains(ToolCategory.SWORD)
                && (state.is(Blocks.COBWEB) || state.is(BlockTags.SWORD_EFFICIENT))) return true;
        for (ToolCategory c : categories()) if (state.is(c.tag)) return true;
        return false;
    }

    @Override
    public boolean supportsEnchantment(ItemStack stack, Holder<Enchantment> enchantment) {
        return !ToolEnchantments.isBanned(enchantment) && super.supportsEnchantment(stack, enchantment);
    }

    @Override
    public boolean isPrimaryItemFor(ItemStack stack, Holder<Enchantment> enchantment) {
        return !ToolEnchantments.isBanned(enchantment) && super.isPrimaryItemFor(stack, enchantment);
    }

    @Override
    public boolean isEnchantable(ItemStack stack) {
        return !stack.isEmpty() && ToolStack.isInitialized(stack);
    }

    @Override
    public int getEnchantmentValue() {
        return 14;
    }

    public int getEnchantmentValue(ItemStack stack) {
        return ToolStack.getEnchantability(stack);
    }

    @Override
    public int getMaxDamage(ItemStack stack) {
        return ToolStack.getDurability(stack);
    }

    @Override
    public int getDamage(ItemStack stack) {
        return ToolStack.getCurrentDamage(stack);
    }

    @Override
    public boolean shouldCauseBlockBreakReset(ItemStack oldStack, ItemStack newStack) {
        return !newStack.is(oldStack.getItem()) || !sameIgnoringWear(oldStack, newStack);
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        if (slotChanged || !newStack.is(oldStack.getItem())) return oldStack != newStack;
        return !sameIgnoringWear(oldStack, newStack);
    }

    private static boolean sameIgnoringWear(ItemStack a, ItemStack b) {
        DataComponentMap ca = a.getComponents(), cb = b.getComponents();
        Set<DataComponentType<?>> keys = new HashSet<>(ca.keySet());
        keys.addAll(cb.keySet());
        keys.remove(DataComponents.DAMAGE);
        keys.remove(ModComponents.TOOL_CONSTRUCTION.get());
        for (DataComponentType<?> key : keys) if (!Objects.equals(ca.get(key), cb.get(key))) return false;
        ToolConstructionData da = a.get(ModComponents.TOOL_CONSTRUCTION.get()), db = b.get(ModComponents.TOOL_CONSTRUCTION.get());
        if (da == null || db == null) return da == db;
        return da.broken() == db.broken() && da.withDamage(0).equals(db.withDamage(0));
    }

    @Override
    public void setDamage(ItemStack stack, int damage) {
        ToolStack.setDamage(stack, damage);
    }

    @Override
    public boolean isDamageable(ItemStack stack) {
        return ToolStack.isInitialized(stack);
    }

    @Override
    public <T extends LivingEntity> int damageItem(ItemStack stack, int amount, @Nullable T entity, Consumer<Item> onBroken) {
        WearCause cause = ToolDurability.takeCause();
        if (ToolStack.isInitialized(stack) && ToolStack.getProperties(stack).getStat(ToolStats.INDESTRUCTIBLE, 0f) > 0f) return 0;
        if (ToolStack.isBroken(stack) && ToolStack.isUsable(stack)) return 0;
        int wear = super.damageItem(stack, amount, entity, onBroken);
        if (entity == null || entity.hasInfiniteMaterials() || !stack.isDamageableItem()) return wear;
        return ToolEffects.modifyWear(entity, stack, wear, cause);
    }

    public float getAttackDamageBonus() { return 0f; }

    public float getAttackDamageMultiplier() { return 1.0f; }

    public float getBaseAttackSpeed() { return -1f; }

    @Override
    public ItemAttributeModifiers getDefaultAttributeModifiers(ItemStack stack) {
        if (!ToolStack.isInitialized(stack)) {
            return ItemAttributeModifiers.EMPTY;
        }

        ToolPropertiesData props = ToolStack.getProperties(stack);
        float attackDamage = Math.max(0f, props.getAttackDamage()) * ToolStack.efficiency(stack);
        float attackSpeed  = props.getAttackSpeed();

        return ItemAttributeModifiers.builder()
                .add(Attributes.ATTACK_DAMAGE,
                        new AttributeModifier(ATTACK_DAMAGE_ID, attackDamage,
                                AttributeModifier.Operation.ADD_VALUE),
                        EquipmentSlotGroup.MAINHAND)
                .add(Attributes.ATTACK_SPEED,
                        new AttributeModifier(ATTACK_SPEED_ID, attackSpeed - 4.0f,
                                AttributeModifier.Operation.ADD_VALUE),
                        EquipmentSlotGroup.MAINHAND)
                .build();
    }

    @Override
    public float getDestroySpeed(ItemStack stack, BlockState state) {
        if (!ToolStack.isInitialized(stack)) return 1.0f;
        float efficiency = ToolStack.efficiency(stack);
        if (efficiency <= 0f) return 0.0f;
        float speed = ToolStack.getMiningSpeed(stack) * efficiency;
        if (categories().contains(ToolCategory.SWORD) && state.is(Blocks.COBWEB))
            return Math.max(15.0f, speed);
        return effectiveOn(state) ? speed : 1.0f;
    }

    @Override
    public boolean isCorrectToolForDrops(ItemStack stack, BlockState state) {
        if (!ToolStack.isUsable(stack)) return false;
        if (!effectiveOn(state)) return false;
        return ToolStack.getProperties(stack).getHarvestTier().canHarvest(state);
    }

    @Override
    public boolean mineBlock(ItemStack stack, Level level, BlockState state,
                             BlockPos pos, LivingEntity entity) {
        if (level instanceof ServerLevel serverLevel && state.getDestroySpeed(level, pos) > 0
                && !MasteryEvents.sparesAoeWear(stack, entity)) {
            ToolDurability.hurt(stack, 1, serverLevel, entity,
                    PlayerBlockBreaks.isBreaking() ? WearCause.AREA_BLOCK : WearCause.BLOCK);
        }
        return true;
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (attacker.level() instanceof ServerLevel serverLevel) {
            ToolDurability.hurt(stack, 1, serverLevel, attacker, WearCause.ATTACK);
        }
        return true;
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return stack.isEnchanted();
    }

    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        return MasteryInteract.useFirst(context);
    }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        ItemStack stack = ctx.getItemInHand();
        if (!ToolStack.isUsable(stack)) return InteractionResult.PASS;

        Level level = ctx.getLevel();
        BlockPos pos = ctx.getClickedPos();
        BlockState state = level.getBlockState(pos);

        BlockState modified = null;
        ItemAbility ability = null;
        if (MasteryInteract.isCultivator(stack) && ctx.getClickedFace() != Direction.DOWN) {
            modified = state.getToolModifiedState(ctx, ItemAbilities.HOE_TILL, false);
            if (modified != null) ability = ItemAbilities.HOE_TILL;
        }
        for (ToolCategory c : ToolCategory.values()) {
            if (modified != null) break;
            if (!categories().contains(c) || !c.modifiesBlockOnUse()) continue;
            ItemAbility a = c.ability;
            if (a != ItemAbilities.AXE_STRIP
                    && (ctx.getClickedFace() == Direction.DOWN || !level.getBlockState(pos.above()).isAir())) continue;
            BlockState mod = state.getToolModifiedState(ctx, a, false);
            if (mod != null) { modified = mod; ability = a; break; }
        }
        if (modified == null) return InteractionResult.PASS;

        Player player = ctx.getPlayer();
        level.playSound(player, pos,
                ability == ItemAbilities.AXE_STRIP ? SoundEvents.AXE_STRIP
                        : ability == ItemAbilities.HOE_TILL ? SoundEvents.HOE_TILL : SoundEvents.SHOVEL_FLATTEN,
                SoundSource.BLOCKS, 1.0f, 1.0f);
        if (!level.isClientSide) {
            level.setBlock(pos, modified, 11);
            if (player != null && !MasteryInteract.isTilling() && level instanceof ServerLevel serverLevel) {
                ToolDurability.hurt(stack, 1, serverLevel, player, WearCause.USE);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (ToolEffects.canStartUse(player, held, hand)) {
            player.startUsingItem(hand);
            return InteractionResultHolder.consume(held);
        }
        return super.use(level, player, hand);
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return ToolEffects.itemUse(stack).map(ItemUse::animation).orElseGet(() -> super.getUseAnimation(stack));
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity user) {
        return ToolEffects.itemUse(stack).map(ItemUse::duration).orElseGet(() -> super.getUseDuration(stack, user));
    }

    @Override
    public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int ticksRemaining) {
        ToolEffects.useTick(entity, stack, ticksRemaining);
        super.onUseTick(level, entity, stack, ticksRemaining);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (ToolEffects.finishUse(entity, stack)) return stack;
        return super.finishUsingItem(stack, level, entity);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        if (!ToolStack.isInitialized(stack)) {
            tooltip.add(Component.translatable("tooltip.hephaestus_tools.no_material")
                    .withStyle(ChatFormatting.GRAY));
            return;
        }

        appendTrait(stack, tooltip);

        NeoForge.EVENT_BUS.post(new ToolTraitTooltipEvent(stack, tooltip::add));

        int lvl = ToolXp.getLevel(stack);
        Component rank = Component.translatable(ToolXp.rankKey(lvl));
        if (lvl >= ToolXp.MAX_LEVEL) {
            tooltip.add(Component.empty().append(rank)
                    .append(Component.literal(" (Lv." + lvl + ") - MAX"))
                    .withStyle(ChatFormatting.AQUA));
        } else {
            int into = ToolXp.xpIntoLevel(stack);
            int need = ToolXp.xpForLevel(stack);
            tooltip.add(Component.empty().append(rank)
                    .append(Component.literal(" (Lv." + lvl + ")"))
                    .withStyle(ChatFormatting.AQUA));
            tooltip.add(Component.literal("XP: " + into + " / " + need)
                    .withStyle(ChatFormatting.DARK_AQUA));
        }

        Map<ResourceLocation, Integer> bonus = ToolEnchantments.bonusLevels(stack, context.registries());
        tooltip.addAll(KeyedTooltip.select(flag,
                () -> KeyedTooltip.join(ToolTooltipBuilder.stats(stack, true, bonus), ToolTooltipBuilder.modifiers(stack, true, bonus)),
                () -> ToolTooltipBuilder.components(stack, this),
                () -> ToolTooltipBuilder.defaultInfo(stack, bonus)));
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
        super.inventoryTick(stack, level, entity, slotId, isSelected);
        if (level.isClientSide) return;
        ToolEnchantments.stripBanned(stack);
        ToolStack.refreshIfStale(stack);
        if (!(entity instanceof Player player) || !ToolStack.isInitialized(stack)) return;
        EquipmentSlot slot = isSelected ? EquipmentSlot.MAINHAND
                : player.getOffhandItem() == stack ? EquipmentSlot.OFFHAND : null;
        ToolEffects.inventoryTick(stack, (ServerLevel) level, player, slot);
    }

    @Override
    public Component getName(ItemStack stack) {
        return super.getName(stack);
    }

    private static Component materialName(MaterialId id) {
        return Component.translatable(id.translationKey());
    }

    private static void appendTrait(ItemStack stack, List<Component> tooltip) {
        for (TraitInstance trait : ToolTraits.collect(stack)) {
            tooltip.add(ToolTooltipBuilder.traitName(trait)
                    .withStyle(ChatFormatting.DARK_AQUA));
        }
    }

    @Override
    public void onCraftedBy(ItemStack stack, Level level, Player player) {
        if (ToolStack.isInitialized(stack) && stack.get(ModComponents.TOOL_PROPERTIES.get()) == null) {
            ToolStack.recalculate(stack);
        }
    }
}
