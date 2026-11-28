package com.kaleblangley.ring_of_the_hundred_benedictions.mixin.items;

import com.kaleblangley.ring_of_the_hundred_benedictions.advancement.CurseAdvancementManager;
import com.kaleblangley.ring_of_the_hundred_benedictions.config.ModConfigManager;
import com.kaleblangley.ring_of_the_hundred_benedictions.util.RingUtil;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = {BucketItem.class}, priority = 1100)
public class BucketItemMixin {
   @Inject(
      method = {"emptyContents(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/phys/BlockHitResult;Lnet/minecraft/world/item/ItemStack;)Z"},
      at = {@At("HEAD")},
      cancellable = true,
      remap = false
   )
   private void ring_of_the_hundred_benedictions$endWaterBan(
      @Nullable Player pPlayer,
      Level pLevel,
      BlockPos pPos,
      @Nullable BlockHitResult pResult,
      @Nullable ItemStack container,
      CallbackInfoReturnable<Boolean> cir
   ) {
      if (pLevel.m_46472_() == Level.f_46429_ && pPlayer != null
      && RingUtil.configAndRing(pPlayer, ModConfigManager.getConfig().enableEndWaterBan)) {
   cir.setReturnValue(false);
} else if (pLevel.m_46472_() == Level.f_46430_) {
         Fluid fluid = ((BucketItem)(Object)this).getFluid();
         if (fluid.m_205067_(FluidTags.f_13131_)) {
            Player cursedPlayer = pPlayer;
            boolean shouldEvaporate;
            if (pPlayer != null) {
               shouldEvaporate = RingUtil.configAndRing(pPlayer, ModConfigManager.getConfig().enableEndWaterBan);
            } else {
               cursedPlayer = pLevel.m_6907_()
                  .stream()
                  .filter(p -> RingUtil.configAndRing(p, ModConfigManager.getConfig().enableEndWaterBan))
                  .findFirst()
                  .orElse(null);
               shouldEvaporate = cursedPlayer != null;
            }

            if (shouldEvaporate) {
               int i = pPos.m_123341_();
               int j = pPos.m_123342_();
               int k = pPos.m_123343_();
               pLevel.m_5594_(
                  pPlayer, pPos, SoundEvents.f_11937_, SoundSource.BLOCKS, 0.5F, 2.6F + (pLevel.f_46441_.m_188501_() - pLevel.f_46441_.m_188501_()) * 0.8F
               );

               for (int l = 0; l < 8; l++) {
                  pLevel.m_7106_(ParticleTypes.f_123755_, (double)i + Math.random(), (double)j + Math.random(), (double)k + Math.random(), 0.0, 0.0, 0.0);
               }

               cir.setReturnValue(true);
               if (cursedPlayer != null) {
                  CurseAdvancementManager.trigger(cursedPlayer, "end_water_ban");
               }
            }
         }
      }
   }
}
