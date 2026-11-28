package com.kaleblangley.ring_of_the_hundred_benedictions.goal;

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

public class WorldAgainstMeleeAttackGoal extends MeleeAttackGoal {
   private static final double CONTACT_BUFFER = 0.15;
   private boolean noShelterReachApplied;

   public WorldAgainstMeleeAttackGoal(PathfinderMob mob, double speedModifier, boolean followingTargetEvenIfNotSeen) {
      super(mob, speedModifier, followingTargetEvenIfNotSeen);
   }

   protected double m_6639_(LivingEntity target) {
      double contactReach = (double)(this.f_25540_.m_20205_() + target.m_20205_()) * 0.5 + 0.15;
      this.noShelterReachApplied = false;
      if (target instanceof Player player && RingUtil.configAndRing(player, ModConfigManager.getConfig().enableNoShelter) && false) {
         HitResult hitResult = this.f_25540_
            .m_9236_()
            .m_45547_(new ClipContext(this.f_25540_.m_146892_(), target.m_146892_(), Block.COLLIDER, Fluid.NONE, this.f_25540_));
         if (hitResult.m_6662_() == Type.BLOCK) {
            contactReach += Math.max(0.0, ModConfigManager.getConfig().noShelterExtraReach);
            this.noShelterReachApplied = ModConfigManager.getConfig().noShelterExtraReach > 0.0;
         }
      }

      return contactReach * contactReach;
   }

   protected void m_6739_(LivingEntity target, double distanceToTargetSqr) {
      int previousHurtTime = target.f_20916_;
      super.m_6739_(target, distanceToTargetSqr);
      if (target instanceof Player player && target.f_20916_ > previousHurtTime) {
         CurseAdvancementManager.trigger(player, "world_against");
         if (this.noShelterReachApplied) {
            CurseAdvancementManager.trigger(player, "no_shelter");
         }
      }
   }
}
