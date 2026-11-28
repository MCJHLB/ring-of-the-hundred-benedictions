package com.kaleblangley.ring_of_the_hundred_benedictions.mixin.inventory;

import com.kaleblangley.ring_of_the_hundred_benedictions.event.PlayerEvent;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MerchantResultSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.Merchant;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = {MerchantResultSlot.class}, priority = 1100)
public class MerchantResultSlotMixin {
   @Shadow
   @Final
   private Player f_40079_;
   @Shadow
   @Final
   private Merchant f_40081_;

   @Shadow
   public void m_142406_(Player player, ItemStack result) {
      throw new AssertionError();
   }

   @Inject(
      method = {"remove"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private void ring_of_the_hundred_benedictions$dodgyMerchant(int amount, CallbackInfoReturnable<ItemStack> cir) {
      ItemStack result = (ItemStack)cir.getReturnValue();
      if (!result.m_41619_()) {
         ItemStack swappedResult = PlayerEvent.maybeSwapMerchantResult(this.f_40079_, result);
         if (this.f_40081_ instanceof AbstractVillager villager && PlayerEvent.shouldInterceptCustomsClearance(this.f_40079_, villager)) {
            this.m_142406_(this.f_40079_, swappedResult);
            cir.setReturnValue(ItemStack.f_41583_);
            return;
         }

         cir.setReturnValue(swappedResult);
      }
   }

   @Inject(
      method = {"onTake"},
      at = {@At("HEAD")}
   )
   private void ring_of_the_hundred_benedictions$customsClearance(Player player, ItemStack result, CallbackInfo ci) {
      if (this.f_40081_ instanceof AbstractVillager villager) {
         PlayerEvent.handleMerchantResultTaken(player, villager, result);
      }
   }
}
