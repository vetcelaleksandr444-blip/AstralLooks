package com.astrallooks;

import com.astrallooks.network.ModNetwork;
import com.astrallooks.registry.ModItems;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(AstralLooks.MOD_ID)
public class AstralLooks {
    public static final String MOD_ID = "astrallooks";

    public AstralLooks() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ModItems.ITEMS.register(bus);
        bus.addListener(this::addCreative);
        ModNetwork.register();
    }

    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.COMBAT) {
            event.accept(ModItems.SHIFT_GLASS);
            event.accept(ModItems.ECLIPSE_TETHER);
        }
    }
}
