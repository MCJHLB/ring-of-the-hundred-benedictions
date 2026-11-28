package com.kaleblangley.ring_of_the_hundred_benedictions.mixin.inventory;

import com.kaleblangley.ring_of_the_hundred_benedictions.advancement.CurseAdvancementManager;
import com.kaleblangley.ring_of_the_hundred_benedictions.util.RingUtil;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(value = {InventoryMenu.class}, priority = 1100)
public class InventoryMenuMixin {
   @Shadow
   @Final
   private Player f_39703_;

   @ModifyVariable(
      method = {"quickMoveStack"},
      at = @At("STORE"),
      ordinal = 1
   )
   public ItemStack ring_of_the_hundred_benedictions$modifyItemSize(ItemStack itemStack) {
      ItemStack newItemStack = itemStack.m_41777_();
      int originalMaxStackSize = itemStack.m_41741_();
      RingUtil.backpackLimitSizeModify(this.f_39703_, newItemStack);
      if (newItemStack.m_41741_() < originalMaxStackSize) {
         CurseAdvancementManager.trigger(this.f_39703_, "backpack_limit");
      }

      return newItemStack;
   }
}
