package com.example.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.animal.Animal;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Animal.class)
public abstract class AnimalBreedMixin {

    @Unique
    private ServerPlayer luckbrew$breeder;

    @Inject(method = "spawnChildFromBreeding", at = @At("HEAD"))
    private void luckbrew$captureBreeder(ServerLevel level, Animal partner, CallbackInfo ci) {
        Animal self = (Animal) (Object) this;
        ServerPlayer player = self.getLoveCause();
        if (player == null) player = partner.getLoveCause();
        this.luckbrew$breeder = player;
    }

    @Inject(method = "spawnChildFromBreeding", at = @At("TAIL"))
    private void luckbrew$twinBaby(ServerLevel level, Animal partner, CallbackInfo ci) {
        ServerPlayer player = this.luckbrew$breeder;
        this.luckbrew$breeder = null;

        if (player == null) return;

        MobEffectInstance luck = player.getEffect(MobEffects.LUCK);
        if (luck == null) return;

        int luckLevel = luck.getAmplifier() + 1;
        float chance = 0.10F * luckLevel;
        if (level.getRandom().nextFloat() >= chance) return;

        Animal self = (Animal) (Object) this;
        AgeableMob twin = self.getBreedOffspring(level, partner);
        if (twin == null) return;

        twin.setBaby(true);
        twin.snapTo(self.getX(), self.getY(), self.getZ(), 0.0F, 0.0F);
        level.addFreshEntityWithPassengers(twin);
    }
}
