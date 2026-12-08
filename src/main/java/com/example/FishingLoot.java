package com.example;

import net.fabricmc.fabric.api.loot.v3.FabricLootTableBuilder;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.minecraft.advancements.predicates.LocationPredicate;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer;
import net.minecraft.world.level.storage.loot.functions.SetEnchantmentsFunction;
import net.minecraft.world.level.storage.loot.functions.SetItemDamageFunction;
import net.minecraft.world.level.storage.loot.predicates.LocationCheck;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.predicates.WeatherCheck;
import net.minecraft.world.level.storage.loot.providers.number.floats.ContextFloatProviders;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;

public final class FishingLoot {

    private static final ResourceKey<LootTable> JUNK =
            key("gameplay/fishing/junk");

    private static final ResourceKey<LootTable> TREASURE =
            key("gameplay/fishing/treasure");

    private static ResourceKey<LootTable> key(String path) {
        return ResourceKey.create(
                Registries.LOOT_TABLE,
                Identifier.fromNamespaceAndPath("minecraft", path)
        );
    }

    private static LootItemCondition.Builder inBiome(
            HolderLookup.Provider registries,
            TagKey<Biome> tag
    ) {
        return LocationCheck.checkLocation(
                LocationPredicate.Builder.location().setBiomes(
                        registries.lookupOrThrow(Registries.BIOME)
                                .getOrThrow(tag)
                )
        );
    }

    private static LootItemCondition.Builder inBiome(
            HolderLookup.Provider registries,
            ResourceKey<Biome> biome
    ) {
        return LocationCheck.checkLocation(
                LocationPredicate.Builder.inBiome(
                        registries.lookupOrThrow(Registries.BIOME)
                                .getOrThrow(biome)
                )
        );
    }

    private static LootPoolEntryContainer.Builder<?> item(
            Item item,
            int weight
    ) {
        return LootItem.lootTableItem(item)
                .setWeight(weight);
    }

    public static void register() {
        LootTableEvents.MODIFY.register((tableKey, builder, source, registries) -> {
            if (!source.isBuiltin()) return;

            FabricLootTableBuilder table = (FabricLootTableBuilder) builder;

            if (JUNK.equals(tableKey)) {
                table.modifyPools(pool -> {
                    pool.add(item(Items.SEAGRASS, 8)
                            .when(inBiome(registries, BiomeTags.IS_OCEAN)));

                    pool.add(item(Items.KELP, 8)
                            .when(inBiome(registries, BiomeTags.IS_OCEAN)));

                    pool.add(item(Items.SEA_PICKLE, 4)
                            .when(inBiome(registries, Biomes.WARM_OCEAN)));

                    pool.add(item(Items.CLAY_BALL, 6)
                            .when(inBiome(registries, BiomeTags.IS_RIVER)));

                    pool.add(item(Items.GRAVEL, 5));

                    pool.add(item(Items.GLASS_BOTTLE, 4)
                            .when(WeatherCheck.weather().setRaining(true)));
                });

            } else if (TREASURE.equals(tableKey)) {
                table.modifyPools(pool -> {
                    pool.add(item(Items.PRISMARINE_SHARD, 3)
                            .when(inBiome(registries, BiomeTags.IS_OCEAN)));

                    pool.add(item(Items.PRISMARINE_CRYSTALS, 2)
                            .when(inBiome(registries, BiomeTags.IS_OCEAN)));

                    pool.add(item(Items.EXPERIENCE_BOTTLE, 2));

                    pool.add(item(Items.SPONGE, 1)
                            .when(inBiome(registries, BiomeTags.IS_DEEP_OCEAN)));

                    pool.add(item(Items.HEART_OF_THE_SEA, 1)
                            .when(inBiome(registries, BiomeTags.IS_DEEP_OCEAN)));

                    pool.add(LootItem.lootTableItem(Items.TRIDENT)
                            .setWeight(1)
                            .apply(SetItemDamageFunction.setDamage(
                                    ContextFloatProviders.between(0.35F, 0.75F)
                            ))
                            .apply(new SetEnchantmentsFunction.Builder()
                                    .withEnchantment(
                                            registries.lookupOrThrow(Registries.ENCHANTMENT)
                                                    .getOrThrow(Enchantments.CHANNELING),
                                            ContextIntProviders.exactly(1)
                                    )
                                    .when(WeatherCheck.weather().setThundering(true))
                                    .when(LootItemRandomChanceCondition.randomChance(0.25F))
                            ));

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
