package com.kaleblangley.ring_of_the_hundred_benedictions.mixin.inventory;

import com.kaleblangley.ring_of_the_hundred_benedictions.event.PlayerEvent;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.FurnaceResultSlot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = {FurnaceResultSlot.class}, priority = 1100)
public class FurnaceResultSlotMixin {
   @Shadow
   @Final
   private Player f_39539_;

   @Inject(
      method = {"remove"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private void ring_of_the_hundred_benedictions$terribleCook(int amount, CallbackInfoReturnable<ItemStack> cir) {
      ItemStack result = (ItemStack)cir.getReturnValue();
      if (!result.m_41619_()) {
         cir.setReturnValue(PlayerEvent.maybeConvertTerribleCook(this.f_39539_, result));
      }
   }
}
