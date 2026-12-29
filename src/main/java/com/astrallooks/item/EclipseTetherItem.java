package com.astrallooks.item;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class EclipseTetherItem extends Item {
    public EclipseTetherItem(Properties properties) { super(properties); }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (attacker instanceof Player player && !player.level().isClientSide) {
            int phase = stack.getOrCreateTag().getInt("Phase") % 3 + 1;
            stack.getOrCreateTag().putInt("Phase", phase);
            target.hurt(attacker.damageSources().playerAttack(player), phase == 3 ? 10.0F : 4.0F);
            if (phase == 1) {
                target.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                        net.minecraft.world.effect.MobEffects.GLOWING, 100, 0));
            } else if (phase == 2) {
                target.knockback(1.0F, target.getX() - attacker.getX(), target.getZ() - attacker.getZ());
                target.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                        net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN, 50, 1));
            } else {
                target.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                        net.minecraft.world.effect.MobEffects.LEVITATION, 35, 0));
                target.level().getEntitiesOfClass(LivingEntity.class, target.getBoundingBox().inflate(4.0),
                        e -> e != attacker && e != target && e.isAlive()).forEach(e -> {
                    e.hurt(attacker.damageSources().playerAttack(player), 5.0F);
                    e.knockback(0.8F, e.getX() - target.getX(), e.getZ() - target.getZ());
                });
            }
            player.displayClientMessage(Component.literal("§5Маятник сингулярности — фаза " + phase), true);
        }
        return true;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            long now = level.getGameTime();
            long ready = stack.getOrCreateTag().getLong("DashReady");
            if (now >= ready) {
                stack.getOrCreateTag().putLong("DashReady", now + 100);
                LivingEntity target = level.getEntitiesOfClass(LivingEntity.class,
                        player.getBoundingBox().inflate(9), e -> e != player && e.isAlive())
                        .stream().min(java.util.Comparator.comparingDouble(player::distanceToSqr)).orElse(null);
                if (target != null) {
                    target.hurt(player.damageSources().playerAttack(player), 4.0F);
                    target.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                            net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN, 40, 2));
                    target.knockback(1.1F, target.getX() - player.getX(), target.getZ() - player.getZ());
                    player.displayClientMessage(Component.literal("§5Векторный рывок: цель захвачена"), true);
                } else {
                    player.displayClientMessage(Component.literal("§5Векторный рывок: рядом нет цели"), true);
                }
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    public static void activateZ(ServerPlayer player, ItemStack stack) {
        long now = player.level().getGameTime();
        long ready = stack.getOrCreateTag().getLong("ZReady");
        if (now < ready) {
            player.displayClientMessage(Component.literal("§7Астро-паутина перезаряжается"), true);
            return;
        }
        stack.getOrCreateTag().putLong("ZReady", now + 560);
        var targets = player.level().getEntitiesOfClass(LivingEntity.class,
                player.getBoundingBox().inflate(8.0), e -> e != player && e.isAlive());
        for (LivingEntity e : targets) {
            e.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                    net.minecraft.world.effect.MobEffects.GLOWING, 120, 0));
            e.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                    net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN, 100, 1));
            e.hurt(player.damageSources().playerAttack(player), 3.0F);
            double dx = player.getX() - e.getX();
            double dz = player.getZ() - e.getZ();
            e.knockback(0.55F, -dx, -dz);
        }
        player.displayClientMessage(Component.literal("§5Астро-паутина: цели захвачены!"), true);
    }
}
