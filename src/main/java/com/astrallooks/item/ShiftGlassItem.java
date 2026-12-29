package com.astrallooks.item;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

import java.util.List;

public class ShiftGlassItem extends Item {
    public ShiftGlassItem(Properties properties) { super(properties); }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (attacker instanceof Player player && !player.level().isClientSide) {
            int phase = stack.getOrCreateTag().getInt("Phase") % 3 + 1;
            stack.getOrCreateTag().putInt("Phase", phase);
            target.hurt(attacker.damageSources().playerAttack(player), phase == 3 ? 7.0F : 2.0F);
            if (phase == 1) target.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                    net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN, 50, 0));
            if (phase == 2) {
                target.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                        net.minecraft.world.effect.MobEffects.BLINDNESS, 35, 0));
                target.knockback(0.55F, attacker.getX() - target.getX(), attacker.getZ() - target.getZ());
            }
            player.displayClientMessage(Component.literal("§6Абразивный разлом §7— фаза " + phase), true);
        }
        return true;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            boolean ash = !stack.getOrCreateTag().getBoolean("AshMode");
            stack.getOrCreateTag().putBoolean("AshMode", ash);
            player.displayClientMessage(Component.literal(ash ? "§8Зола: защитный режим" : "§eКварц: атакующий режим"), true);
            if (ash) stack.getOrCreateTag().putInt("StoredShield", 0);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, net.minecraft.world.entity.Entity entity, int slot, boolean selected) {
        super.inventoryTick(stack, level, entity, slot, selected);
        if (selected && entity instanceof Player player && !level.isClientSide
                && stack.getOrCreateTag().getBoolean("AshMode")) {
            // A small defensive aura while held; the full Z vortex is planned for a later pass.
            if (player.tickCount % 40 == 0) player.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                    net.minecraft.world.effect.MobEffects.DAMAGE_RESISTANCE, 25, 0));
        }
    }
}
