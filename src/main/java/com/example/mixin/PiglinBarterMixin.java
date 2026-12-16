package com.example.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.entity.monster.piglin.PiglinAi;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;

@Mixin(PiglinAi.class)
public abstract class PiglinBarterMixin {

    @Inject(method = "getBarterResponseItems", at = @At("RETURN"), cancellable = true)
    private static void luckbrew$luckBarter(Piglin piglin, CallbackInfoReturnable<List<ItemStack>> cir) {
        List<ItemStack> original = cir.getReturnValue();
        if (original == null || original.isEmpty()) return;

        if (!(piglin.level() instanceof ServerLevel level)) return;

        ServerPlayer lucky = null;
        double bestDist = 16.0 * 16.0;
        for (ServerPlayer p : level.players()) {
            double d = p.distanceToSqr(piglin);
            if (d <= bestDist) {
                bestDist = d;
                lucky = p;
            }
        }
        if (lucky == null) return;

        MobEffectInstance luck = lucky.getEffect(MobEffects.LUCK);
        if (luck == null) return;

        int luckLevel = luck.getAmplifier() + 1;
        List<ItemStack> result = new ArrayList<>(original);

        if (piglin.getRandom().nextFloat() < 0.10F * luckLevel) {
            for (ItemStack stack : original) {
                result.add(stack.copy());
            }
        }

        if (piglin.getRandom().nextFloat() < 0.005F * luckLevel) {
            result.add(new ItemStack(Items.ANCIENT_DEBRIS));
        }

        cir.setReturnValue(result);
    }
}
