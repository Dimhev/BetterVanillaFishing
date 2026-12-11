package com.example;

import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.FishingRodItem;
import net.minecraft.world.item.Item;

public final class ModItems {

    public static final ResourceKey<Item> FIRE_FISHING_ROD_KEY = ResourceKey.create(
            Registries.ITEM,
            LuckBrew.id("fire_fishing_rod")
    );

    public static final Item FIRE_FISHING_ROD = Registry.register(
            BuiltInRegistries.ITEM,
            FIRE_FISHING_ROD_KEY,
            new FishingRodItem(new Item.Properties().setId(FIRE_FISHING_ROD_KEY).durability(128))
    );

    public static void register() {
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(entries -> {
            entries.accept(FIRE_FISHING_ROD);
        });
    }

    private ModItems() {}
}
