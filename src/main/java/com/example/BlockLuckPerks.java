package com.example;

import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.block.Blocks;

public final class BlockLuckPerks {

    public static void register() {
        PlayerBlockBreakEvents.AFTER.register((level, player, pos, state, blockEntity) -> {
            if (!(level instanceof ServerLevel serverLevel)) return;

            MobEffectInstance luck = player.getEffect(MobEffects.LUCK);
            if (luck == null) return;

            if (hasSilkTouch(player.getMainHandItem())) return;

            int luckLevel = luck.getAmplifier() + 1;

            if (state.is(BlockTags.LEAVES)) {
                if (serverLevel.getRandom().nextFloat() < 0.02F * luckLevel) {
                    dropAt(serverLevel, pos, new ItemStack(Items.APPLE));
                }
            } else if (state.is(Blocks.GRAVEL)) {
                if (serverLevel.getRandom().nextFloat() < 0.08F * luckLevel) {
                    dropAt(serverLevel, pos, new ItemStack(Items.FLINT));
                }
            }
        });
    }

    private static boolean hasSilkTouch(ItemStack tool) {
        ItemEnchantments enchants = tool.get(DataComponents.ENCHANTMENTS);
        if (enchants == null) return false;
        for (var holder : enchants.keySet()) {
            if (holder.is(Enchantments.SILK_TOUCH)) return true;
        }
        return false;
    }

    private static void dropAt(ServerLevel level, BlockPos pos, ItemStack stack) {
        ItemEntity item = new ItemEntity(
                level,
                pos.getX() + 0.5,
                pos.getY() + 0.5,
                pos.getZ() + 0.5,
                stack
        );
        item.setDefaultPickUpDelay();
        level.addFreshEntity(item);
    }

    private BlockLuckPerks() {}
}
