package com.example;

import net.fabricmc.fabric.api.loot.v3.FabricLootTableBuilder;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer;
import net.minecraft.world.level.storage.loot.functions.SetItemDamageFunction;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;

public final class FishingLoot {

    private static final ResourceKey<LootTable> JUNK = key("gameplay/fishing/junk");
    private static final ResourceKey<LootTable> TREASURE = key("gameplay/fishing/treasure");

    private static ResourceKey<LootTable> key(String path) {
        return ResourceKey.create(Registries.LOOT_TABLE,
                Identifier.fromNamespaceAndPath("minecraft", path));
    }

    private static LootPoolEntryContainer.Builder<?> item(Item item, int weight) {
        return LootItem.lootTableItem(item).setWeight(weight);
    }

    public static void register() {
        LootTableEvents.MODIFY.register((tableKey, builder, source, registries) -> {
            if (!source.isBuiltin()) return;
            FabricLootTableBuilder table = (FabricLootTableBuilder) builder;

            if (JUNK.equals(tableKey)) {
                table.modifyPools(pool -> {
                    pool.add(item(Items.SEAGRASS, 8));
                    pool.add(item(Items.KELP, 8));
                    pool.add(item(Items.SEA_PICKLE, 4));
                    pool.add(item(Items.CLAY_BALL, 6));
                    pool.add(item(Items.GRAVEL, 5));
                    pool.add(item(Items.GLASS_BOTTLE, 4));
                });
            }

            if (TREASURE.equals(tableKey)) {
                table.modifyPools(pool -> {
                    pool.add(item(Items.PRISMARINE_SHARD, 3));
                    pool.add(item(Items.PRISMARINE_CRYSTALS, 2));
                    pool.add(item(Items.EXPERIENCE_BOTTLE, 2));
                    pool.add(item(Items.SPONGE, 1));
                    pool.add(item(Items.HEART_OF_THE_SEA, 1));
                    pool.add(
                        LootItem.lootTableItem(Items.TRIDENT)
                        .setWeight(1)
                        .apply(SetItemDamageFunction.setDamage(
                        UniformGenerator.between(0.55F, 0.75F)
                       ))
                    );

                    pool.add(item(Items.IRON_INGOT, 1));
                    pool.add(item(Items.GOLD_INGOT, 1));
                    pool.add(item(Items.DIAMOND, 1));
                    pool.add(item(Items.EMERALD, 1));

                    pool.add(item(Items.NAUTILUS_SHELL, 2));
                });
            }
        });
    }

    private FishingLoot() {}
}
