package com.kaleblangley.ring_of_the_hundred_benedictions.mixin.entity;

import com.kaleblangley.ring_of_the_hundred_benedictions.advancement.CurseAdvancementManager;
import com.kaleblangley.ring_of_the_hundred_benedictions.config.ModConfigManager;
import com.kaleblangley.ring_of_the_hundred_benedictions.util.RingUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = {LivingEntity.class}, priority = 1100)
public class LivingEntityMixin {
   @Inject(
      method = {"getArmorValue"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private void ring_of_the_hundred_benedictions$modifyArmorValueByDurability(CallbackInfoReturnable<Integer> cir) {
      LivingEntity livingEntity = (LivingEntity)(Object)this;
      if (livingEntity instanceof Player player) {
         if (RingUtil.configAndRing(player, ModConfigManager.getConfig().enableDilapidatedWarrior)) {
            double originalArmorValue = (double)((Integer)cir.getReturnValue()).intValue();
            double fullArmorValue = 0.0;
            double effectiveArmorValue = 0.0;

            for (ItemStack armorStack : player.m_6168_()) {
               Item defense = armorStack.m_41720_();
               if (defense instanceof ArmorItem) {
                  ArmorItem armorItem = (ArmorItem)defense;
                  double defensex = (double)armorItem.m_40404_();
                  fullArmorValue += defensex;
                  if (armorStack.m_41763_() && armorStack.m_41776_() > 0) {
                     int remainingDurability = armorStack.m_41776_() - armorStack.m_41773_();
                     double durabilityRatio = Math.max(0.0, Math.min(1.0, (double)remainingDurability / (double)armorStack.m_41776_()));
                     effectiveArmorValue += defensex * (1.0 + (1.0 - durabilityRatio));
                  } else {
                     effectiveArmorValue += defensex;
                  }
               }
            }

            if (!(fullArmorValue <= 0.0)) {
               double nonArmorBonusValue = Math.max(0.0, originalArmorValue - fullArmorValue);
               double adjustedArmorValue = nonArmorBonusValue + effectiveArmorValue;
               if (adjustedArmorValue > originalArmorValue) {
                  cir.setReturnValue((int)Math.max(0L, Math.round(adjustedArmorValue)));
                  CurseAdvancementManager.trigger(player, "dilapidated_warrior");
               }
            }
         }
      }
   }

   @Inject(
      method = {"calculateFallDamage"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void ring_of_the_hundred_benedictions$fragileBodyCalculateFallDamage(float fallDistance, float damageMultiplier, CallbackInfoReturnable<Integer> cir) {
      LivingEntity livingEntity = (LivingEntity)(Object)this;
      if (livingEntity instanceof Player player) {
         if (RingUtil.configAndRing(player, ModConfigManager.getConfig().enableFragileBody)) {
            cir.setReturnValue(0);
            CurseAdvancementManager.trigger(player, "fragile_body");
            return;
         }
      }
   }

   @Inject(
      method = {"getDamageAfterArmorAbsorb"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void ring_of_the_hundred_benedictions$fragileBodyBypassArmor(DamageSource damageSource, float damageAmount, CallbackInfoReturnable<Float> cir) {
      LivingEntity livingEntity = (LivingEntity)(Object)this;
      if (ring_of_the_hundred_benedictions$isFragileBodyFall(livingEntity, damageSource)) {
         cir.setReturnValue(damageAmount);
         if (livingEntity instanceof Player player) {
            CurseAdvancementManager.trigger(player, "fragile_body");
         }
      }
   }

   @Inject(
      method = {"getDamageAfterMagicAbsorb"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void ring_of_the_hundred_benedictions$fragileBodyBypassMagic(DamageSource damageSource, float damageAmount, CallbackInfoReturnable<Float> cir) {
      LivingEntity livingEntity = (LivingEntity)(Object)this;
      if (ring_of_the_hundred_benedictions$isFragileBodyFall(livingEntity, damageSource)) {
         cir.setReturnValue(damageAmount);
         if (livingEntity instanceof Player player) {
            CurseAdvancementManager.trigger(player, "fragile_body");
         }
      }
   }

   @Unique
   private static boolean ring_of_the_hundred_benedictions$isFragileBodyFall(LivingEntity livingEntity, DamageSource damageSource) {
      if (!damageSource.m_269533_(DamageTypeTags.f_268549_)) {
         return false;
      } else {
         return livingEntity instanceof Player player ? RingUtil.configAndRing(player, ModConfigManager.getConfig().enableFragileBody) : false;
      }
   }
}

