package com.astrallooks.network;

import com.astrallooks.AstralLooks;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

public final class ModNetwork {
    private static final String VERSION = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(AstralLooks.MOD_ID, "main"),
            () -> VERSION, VERSION::equals, VERSION::equals);

    public static void register() {
        CHANNEL.registerMessage(0, AbilityMessage.class,
                AbilityMessage::encode, AbilityMessage::decode, AbilityMessage::handle);
    }

    private ModNetwork() {}
}
