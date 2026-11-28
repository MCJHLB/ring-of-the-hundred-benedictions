package com.kaleblangley.ring_of_the_hundred_benedictions.mixin.items;

import com.kaleblangley.ring_of_the_hundred_benedictions.advancement.CurseAdvancementManager;
import com.kaleblangley.ring_of_the_hundred_benedictions.config.ModConfigManager;
import com.kaleblangley.ring_of_the_hundred_benedictions.util.RingUtil;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.CompassItemPropertyFunction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = {CompassItemPropertyFunction.class}, priority = 1100)
public class CompassItemPropertyFunctionMixin {
   @Inject(
      method = {"unclampedCall"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void ring_of_the_hundred_benedictions$disableCompass(
      ItemStack pStack, ClientLevel pLevel, LivingEntity pEntity, int pSeed, CallbackInfoReturnable<Float> cir
   ) {
      Entity entity = (Entity)(pEntity != null ? pEntity : pStack.m_41609_());
      if (entity instanceof LivingEntity livingEntity && RingUtil.configAndRing(livingEntity, ModConfigManager.getConfig().enableLostDirection) && false) {
         long time = pLevel != null ? pLevel.m_46467_() : 0L;
         double rotation = Math.sin((double)time * 0.1) * 0.5 + Math.random() * 0.1;
         cir.setReturnValue((float)rotation);
         CurseAdvancementManager.trigger(livingEntity, "lost_direction");
      }
   }
}
