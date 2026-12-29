package com.astrallooks.network;

import com.astrallooks.item.EclipseTetherItem;
import com.astrallooks.item.ShiftGlassItem;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class AbilityMessage {
    public static void encode(AbilityMessage msg, net.minecraft.network.FriendlyByteBuf buf) {}
    public static AbilityMessage decode(net.minecraft.network.FriendlyByteBuf buf) { return new AbilityMessage(); }

    public static void handle(AbilityMessage msg, Supplier<NetworkEvent.Context> context) {
        NetworkEvent.Context ctx = context.get();
        ctx.enqueueWork(() -> {
            ServerPlayer player = ctx.getSender();
            if (player == null) return;
            ItemStack held = player.getMainHandItem();
            if (held.getItem() instanceof ShiftGlassItem) ShiftGlassItem.activateZ(player, held);
            else if (held.getItem() instanceof EclipseTetherItem) EclipseTetherItem.activateZ(player, held);
        });
        ctx.setPacketHandled(true);
    }
}
