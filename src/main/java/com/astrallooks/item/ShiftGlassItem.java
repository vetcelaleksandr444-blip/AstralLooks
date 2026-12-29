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
import net.minecraft.world.phys.AABB;

public class ShiftGlassItem extends Item {
    public ShiftGlassItem(Properties properties) { super(properties); }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (attacker instanceof Player player && !player.level().isClientSide) {
            int phase = stack.getOrCreateTag().getInt("Phase") % 3 + 1;
            stack.getOrCreateTag().putInt("Phase", phase);
            target.hurt(attacker.damageSources().playerAttack(player), phase == 3 ? 8.0F : 3.0F);
            if (phase == 1) target.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                    net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN, 60, 0));
            if (phase == 2) {
                target.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                        net.minecraft.world.effect.MobEffects.BLINDNESS, 50, 0));
                target.knockback(0.8F, attacker.getX() - target.getX(), attacker.getZ() - target.getZ());
            }
            if (phase == 3) {
                target.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                        net.minecraft.world.effect.MobEffects.WEAKNESS, 80, 1));
                target.level().getEntitiesOfClass(LivingEntity.class, target.getBoundingBox().inflate(3.0),
                        e -> e != attacker && e != target && e.isAlive()).forEach(e -> {
                    e.hurt(attacker.damageSources().playerAttack(player), 4.0F);
                    e.knockback(0.65F, e.getX() - target.getX(), e.getZ() - target.getZ());
                });
            }
            player.displayClientMessage(Component.literal("§6Абразивный разлом — фаза " + phase), true);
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
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    public static void activateZ(ServerPlayer player, ItemStack stack) {
        long now = player.level().getGameTime();
        long ready = stack.getOrCreateTag().getLong("ZReady");
        if (now < ready) {
            player.displayClientMessage(Component.literal("§7Песочный смерч перезаряжается"), true);
            return;
        }
        stack.getOrCreateTag().putLong("ZReady", now + 500);
        boolean ash = stack.getOrCreateTag().getBoolean("AshMode");
        AABB area = player.getBoundingBox().inflate(7.0);
        player.level().getEntitiesOfClass(LivingEntity.class, area,
                e -> e != player && e.isAlive()).forEach(e -> {
            e.hurt(player.damageSources().playerAttack(player), ash ? 3.0F : 6.0F);
            e.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                    net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN, 100, 1));
            double dx = player.getX() - e.getX();
            double dz = player.getZ() - e.getZ();
            e.knockback(0.75F, -dx, -dz);
        });
        if (ash) player.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                net.minecraft.world.effect.MobEffects.DAMAGE_RESISTANCE, 120, 1));
        player.displayClientMessage(Component.literal("§6Песочный смерч!"), true);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, net.minecraft.world.entity.Entity entity, int slot, boolean selected) {
        super.inventoryTick(stack, level, entity, slot, selected);
        if (selected && entity instanceof Player player && !level.isClientSide
                && stack.getOrCreateTag().getBoolean("AshMode") && player.tickCount % 40 == 0) {
            player.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                    net.minecraft.world.effect.MobEffects.DAMAGE_RESISTANCE, 25, 0));
        }
    }
}
