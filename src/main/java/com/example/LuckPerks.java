package com.example;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.zombie.Drowned;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;

public final class LuckPerks {

    public static void register() {
        ServerLivingEntityEvents.AFTER_DEATH.register((victim, damageSource) -> {
            if (!(damageSource.getEntity() instanceof ServerPlayer player)) return;
            if (!(victim instanceof Drowned drowned)) return;
            if (!(victim.level() instanceof ServerLevel level)) return;

            if (!player.hasEffect(MobEffects.LUCK)) return;

            ItemStack heldTrident = drowned.getItemBySlot(EquipmentSlot.MAINHAND);

            if (!heldTrident.is(Items.TRIDENT)) return;

            int luckLevel = 1;
            var effect = player.getEffect(MobEffects.LUCK);
            if (effect != null) {
                luckLevel = effect.getAmplifier() + 1;
            }

            int looting = getLootingLevel(player);

            float chance = 0.12f + (looting * 0.03f) + ((luckLevel - 1) * 0.04f);

            if (level.getRandom().nextFloat() < chance) {
                ItemStack drop = heldTrident.copy();
                drowned.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);

                float remainingDurability = 0.20f + level.getRandom().nextFloat() * 0.20f;
                int damage = (int) (drop.getMaxDamage() * (1.0f - remainingDurability));
                drop.setDamageValue(Math.min(damage, drop.getMaxDamage() - 1));

                dropItem(level, drowned, drop);
            }
        });
    }

    private static int getLootingLevel(ServerPlayer player) {
        ItemStack weapon = player.getMainHandItem();
        ItemEnchantments enchants = weapon.get(DataComponents.ENCHANTMENTS);
        if (enchants == null) return 0;

        for (var holder : enchants.keySet()) {
            if (holder.is(Enchantments.LOOTING)) {
                return enchants.getLevel(holder);
            }
        }
        return 0;
    }

    private static void dropItem(ServerLevel level, LivingEntity victim, ItemStack stack) {
        ItemEntity entity = new ItemEntity(
                level,
                victim.getX(),
                victim.getY() + 0.5,
                victim.getZ(),
                stack
        );
        entity.setDefaultPickUpDelay();
        level.addFreshEntity(entity);
    }

    private LuckPerks() {}
}
