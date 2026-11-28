package com.kaleblangley.ring_of_the_hundred_benedictions.mixin;

import com.kaleblangley.ring_of_the_hundred_benedictions.advancement.CurseAdvancementManager;
import com.kaleblangley.ring_of_the_hundred_benedictions.api.event.EatEvent;
import com.kaleblangley.ring_of_the_hundred_benedictions.config.ModConfigManager;
import com.kaleblangley.ring_of_the_hundred_benedictions.util.RingUtil;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = {FoodData.class}, priority = 1100)
public abstract class FoodDataMixin {
   @Shadow
   public abstract void m_38707_(int var1, float var2);

   @Inject(
      method = {"eat(Lnet/minecraft/world/item/Item;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/LivingEntity;)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/food/FoodData;eat(IF)V"
      )},
      cancellable = true
   )
   public void ring_of_the_hundred_benedictions$modifyNutrition(
      Item pItem, ItemStack pStack, LivingEntity entity, CallbackInfo ci, @Local FoodProperties foodproperties
   ) {
      EatEvent eatEvent = new EatEvent(entity, pItem, pStack, foodproperties, foodproperties.m_38744_(), foodproperties.m_38745_());
      MinecraftForge.EVENT_BUS.post(eatEvent);
      if (!eatEvent.isCanceled()) {
         this.m_38707_(eatEvent.getNutrition(), eatEvent.getSaturationModifier());
         if (entity instanceof Player player
            && !player.m_9236_().f_46443_
            && RingUtil.configAndRing(player, ModConfigManager.getConfig().enableBalancedDiet)) {
            net.minecraft.nbt.CompoundTag data = player.getPersistentData();
            net.minecraft.resources.ResourceLocation foodId = net.minecraftforge.registries.ForgeRegistries.ITEMS.getKey(pItem);
            String foodKey = "Eat_" + (foodId == null ? "unknown" : foodId.toString());
            int streak = data.m_128451_(foodKey) + 1;
            data.m_128405_(foodKey, streak);
            if (streak >= 16) {
               data.m_128405_(foodKey, 0);
               net.minecraft.world.effect.MobEffect saturationEffect = net.minecraftforge.registries.ForgeRegistries.MOB_EFFECTS
                  .getValue(new net.minecraft.resources.ResourceLocation("minecraft", "saturation"));
               if (saturationEffect != null) {
                  player.m_7292_(new net.minecraft.world.effect.MobEffectInstance(
                     saturationEffect, 600, 0, false, false, true));
               }

               CurseAdvancementManager.trigger(player, "balanced_diet");
            }
         }
      }

      ci.cancel();
   }

   @Redirect(require = 0, 
      method = {"tick"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/entity/player/Player;isHurt()Z"
      )
   )
   private boolean ring_of_the_hundred_benedictions$preventNaturalRegen(Player player) {
      if (RingUtil.configAndRing(player, ModConfigManager.getConfig().enableSlowRecovery)) {
         if (player.m_36325_()) {
            CurseAdvancementManager.trigger(player, "slow_recovery");
         }

         return true;
      } else {
         return player.m_36325_();
      }
   }
}
