package com.astrallooks.client;

import com.astrallooks.AstralLooks;
import com.astrallooks.network.AbilityMessage;
import com.astrallooks.network.ModNetwork;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(modid = AstralLooks.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientKeys {
    private static final KeyMapping ABILITY = new KeyMapping(
            "key.astrallooks.ability", GLFW.GLFW_KEY_Z, "key.categories.astrallooks");

    @SubscribeEvent
    public static void registerKeys(RegisterKeyMappingsEvent event) {
        event.register(ABILITY);
    }

    @Mod.EventBusSubscriber(modid = AstralLooks.MOD_ID, value = Dist.CLIENT)
    public static final class ClientTick {
        @SubscribeEvent
        public static void onClientTick(TickEvent.ClientTickEvent event) {
            if (event.phase != TickEvent.Phase.END) return;
            while (ABILITY.consumeClick()) ModNetwork.CHANNEL.sendToServer(new AbilityMessage());
        }
    }

    private ClientKeys() {}
}
