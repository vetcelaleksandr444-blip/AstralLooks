package com.astrallooks.registry;

import com.astrallooks.AstralLooks;
import com.astrallooks.item.EclipseTetherItem;
import com.astrallooks.item.ShiftGlassItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, AstralLooks.MOD_ID);

    public static final RegistryObject<Item> SHIFT_GLASS = ITEMS.register("shift_glass",
            () -> new ShiftGlassItem(new Item.Properties().stacksTo(1).durability(900)));
    public static final RegistryObject<Item> ECLIPSE_TETHER = ITEMS.register("eclipse_tether",
            () -> new EclipseTetherItem(new Item.Properties().stacksTo(1).durability(1100)));

    private ModItems() {}
}
