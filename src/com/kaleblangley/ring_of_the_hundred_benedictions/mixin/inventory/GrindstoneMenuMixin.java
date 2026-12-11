package com.kaleblangley.ring_of_the_hundred_benedictions.mixin.inventory;

import com.kaleblangley.ring_of_the_hundred_benedictions.advancement.CurseAdvancementManager;
import com.kaleblangley.ring_of_the_hundred_benedictions.config.ModConfigManager;
import com.kaleblangley.ring_of_the_hundred_benedictions.util.RingUtil;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.GrindstoneMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = {GrindstoneMenu.class}, priority = 1100)
public class GrindstoneMenuMixin {
   @Inject(
      method = {"createResult"},
      at = {@At("TAIL")}
   )
   private void ring_of_the_hundred_benedictions$grindingWear(CallbackInfo ci) {
      GrindstoneMenu menu = (GrindstoneMenu)(Object)this;
      // 只处理真正的砂轮：拆解台等继承 GrindstoneMenu 的机器不参与，避免"没碰砂轮却触发打磨修复"
      if (menu.getClass() != GrindstoneMenu.class) {
         return;
      }
      Slot resultSlot = menu.m_38853_(2);
      ItemStack result = resultSlot.m_7993_();
      if (!result.m_41619_() && result.m_41763_()) {
         Slot playerSlot = menu.m_38853_(3);
         if (playerSlot.f_40218_ instanceof Inventory playerInv) {
            Player player = playerInv.f_35978_;
            if (RingUtil.configAndRing(player, ModConfigManager.getConfig().enableGrindingWear)) {
               double lossPercent = ModConfigManager.getConfig().grindingWearDurabilityLossPercent;
               int durabilityLoss = (int)Math.ceil((double)result.m_41776_() * lossPercent);
               int newDamage = Math.max(0, result.m_41773_() - durabilityLoss);
               int modifiedDamage = Math.max(0, newDamage);
               if (modifiedDamage != result.m_41773_()) {
                  result.m_41721_(modifiedDamage);
                  CurseAdvancementManager.trigger(player, "grinding_wear");
               }
            }
         }
      }
   }
}
