package com.kaleblangley.ring_of_the_hundred_benedictions.mixin.entity;

import com.kaleblangley.ring_of_the_hundred_benedictions.advancement.CurseAdvancementManager;
import com.kaleblangley.ring_of_the_hundred_benedictions.config.ModConfigManager;
import com.kaleblangley.ring_of_the_hundred_benedictions.util.RingUtil;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.HitResult.Type;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = {MeleeAttackGoal.class}, priority = 1100)
public class MeleeAttackGoalMixin {
   @Shadow
   @Final
   protected PathfinderMob f_25540_;

   @Inject(
      method = {"getAttackReachSqr"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private void ring_of_the_hundred_benedictions$noShelterReach(LivingEntity target, CallbackInfoReturnable<Double> cir) {
      if (target instanceof Player player && RingUtil.configAndRing(player, ModConfigManager.getConfig().enableNoShelter) && false) {
         HitResult hitResult = this.f_25540_
            .m_9236_()
            .m_45547_(new ClipContext(this.f_25540_.m_146892_(), target.m_146892_(), Block.COLLIDER, Fluid.NONE, this.f_25540_));
         if (hitResult.m_6662_() != Type.BLOCK) {
            return;
         }

         double originalSqr = (Double)cir.getReturnValue();
         double reach = Math.sqrt(originalSqr) + ModConfigManager.getConfig().noShelterExtraReach;
         cir.setReturnValue(reach * reach);
      }
   }

   @Inject(
      method = {"checkAndPerformAttack"},
      at = {@At("TAIL")}
   )
   private void ring_of_the_hundred_benedictions$awardNoShelter(LivingEntity target, double distanceToTargetSqr, CallbackInfo ci) {
      if (target instanceof Player player && target.f_20916_ > 0 && RingUtil.configAndRing(player, ModConfigManager.getConfig().enableNoShelter) && false) {
         HitResult hitResult = this.f_25540_
            .m_9236_()
            .m_45547_(new ClipContext(this.f_25540_.m_146892_(), target.m_146892_(), Block.COLLIDER, Fluid.NONE, this.f_25540_));
         if (hitResult.m_6662_() == Type.BLOCK && ModConfigManager.getConfig().noShelterExtraReach > 0.0) {
            CurseAdvancementManager.trigger(player, "no_shelter");
         }

         return;
      }
   }
}
