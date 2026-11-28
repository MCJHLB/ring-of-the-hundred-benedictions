package com.kaleblangley.ring_of_the_hundred_benedictions.mixin.inventory;

import com.kaleblangley.ring_of_the_hundred_benedictions.event.PlayerEvent;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.Merchant;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = {MerchantMenu.class}, priority = 1100)
public class MerchantMenuMixin {
   @Shadow
   @Final
   private Merchant f_40027_;

   @Shadow
   private void m_40077_() {
      throw new AssertionError();
   }

   @Inject(
      method = {"<init>(ILnet/minecraft/world/entity/player/Inventory;Lnet/minecraft/world/item/trading/Merchant;)V"},
      at = {@At("RETURN")}
   )
   private void ring_of_the_hundred_benedictions$applyTradePrices(int containerId, Inventory inventory, Merchant merchant, CallbackInfo ci) {
      if (merchant instanceof AbstractVillager villager) {
         PlayerEvent.applyMerchantTradePrices(inventory.f_35978_, villager);
      }
   }

   @Inject(
      method = {"quickMoveStack"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void ring_of_the_hundred_benedictions$confiscateCustomsResult(Player player, int slotId, CallbackInfoReturnable<ItemStack> cir) {
      if (slotId == 2 && !player.m_9236_().f_46443_) {
         Slot resultSlot = ((MerchantMenu)(Object)this).m_38853_(slotId);
         ItemStack result = resultSlot.m_7993_();
         if (!result.m_41619_()) {
            ItemStack originalResult = result.m_41777_();
            ItemStack swappedResult = PlayerEvent.maybeSwapMerchantResult(player, originalResult);
            boolean customsClearance = this.f_40027_ instanceof AbstractVillager
               && PlayerEvent.shouldInterceptCustomsClearance(player, (AbstractVillager)(Object)this.f_40027_);
            if (customsClearance || swappedResult != originalResult) {
               if (!customsClearance) {
                  resultSlot.m_269060_(swappedResult);
               } else {
                  ItemStack returnedResult = swappedResult.m_41777_();
                  resultSlot.m_269060_(ItemStack.f_41583_);
                  this.m_40077_();
                  resultSlot.m_142406_(player, swappedResult);
                  ((MerchantMenu)(Object)this).m_38946_();
                  cir.setReturnValue(returnedResult);
               }
            }
         }
      }
   }
}
