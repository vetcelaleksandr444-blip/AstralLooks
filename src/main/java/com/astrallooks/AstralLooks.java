package com.astrallooks;

import com.astrallooks.registry.ModItems;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(AstralLooks.MOD_ID)
public class AstralLooks {
    public static final String MOD_ID = "astrallooks";

    public AstralLooks() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ModItems.ITEMS.register(bus);
    }
}
