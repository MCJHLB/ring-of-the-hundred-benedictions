package com.kaleblangley.ring_of_the_hundred_benedictions.mixin.inventory;

import com.kaleblangley.ring_of_the_hundred_benedictions.advancement.CurseAdvancementManager;
import com.kaleblangley.ring_of_the_hundred_benedictions.config.ModConfigManager;
import com.kaleblangley.ring_of_the_hundred_benedictions.util.RingUtil;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ResultSlot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = {ResultSlot.class}, priority = 1100)
public class ResultSlotMixin {
   @Inject(
      method = {"onTake"},
      at = {@At("TAIL")}
   )
   private void ring_of_the_hundred_benedictions$befuddledArtisan(Player player, ItemStack pStack, CallbackInfo ci) {
      if (!player.m_9236_().f_46443_) {
         if (RingUtil.configAndRing(player, ModConfigManager.getConfig().enableBefuddledArtisan)) {
            if (!(player.m_9236_().f_46441_.m_188500_() >= ModConfigManager.getConfig().befuddledArtisanChance)) {
               if (pStack.m_41763_()) {
                  int maxDamage = pStack.m_41776_();
                  int maximumAdditionalDamage = Math.max(1, (int)((double)maxDamage * ModConfigManager.getConfig().befuddledArtisanDurabilityLossPercent));
                  int damageAmount = 1 + player.m_9236_().f_46441_.m_188503_(maximumAdditionalDamage);
                  int modifiedDamage = Math.max(0, pStack.m_41773_() - damageAmount);
                  if (modifiedDamage != pStack.m_41773_()) {
                     pStack.m_41721_(modifiedDamage);
                     CurseAdvancementManager.trigger(player, "befuddled_artisan");
                  }
               } else if (pStack.m_41613_() > 1) {
                  int count = pStack.m_41613_();
                  int reduction = 1
                     + player.m_9236_().f_46441_.m_188503_(Math.max(1, (int)((double)count * ModConfigManager.getConfig().befuddledArtisanCountLossPercent)));
                  int modifiedCount = Math.min(pStack.m_41741_(), count + reduction);
                  if (modifiedCount != count) {
                     pStack.m_41764_(modifiedCount);
                     CurseAdvancementManager.trigger(player, "befuddled_artisan");
                  }
               }
            }
         }
      }
   }
}
