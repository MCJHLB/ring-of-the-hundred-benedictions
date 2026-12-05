package com.kaleblangley.ring_of_the_hundred_benedictions.mixin.items;

import com.kaleblangley.ring_of_the_hundred_benedictions.capability.CurseMaxSizeProvider;
import com.kaleblangley.ring_of_the_hundred_benedictions.capability.ICurseMaxSize;
import com.kaleblangley.ring_of_the_hundred_benedictions.config.ModConfigManager;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.capabilities.CapabilityProvider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = {ItemStack.class}, priority = 1100)
public class ItemStackMixin extends CapabilityProvider<ItemStack> {
   protected ItemStackMixin(Class<ItemStack> baseClass) {
      super(baseClass);
   }

   @Inject(
      method = {"getMaxStackSize"},
      at = {@At("HEAD")},
      cancellable = true
   )
   public void ring_of_the_hundred_benedictions$modifyStackSize(CallbackInfoReturnable<Integer> cir) {
      ItemStack self = (ItemStack)(Object)this;
      if (self.m_41619_()) {
         return;
      }

      // 不可堆叠物品（工具、护甲等）保持原样
      if (self.m_41720_().m_41459_() <= 1) {
         return;
      }

      int configured = ModConfigManager.getConfig().maxStackSize;
      int limit = Math.max(64, Math.min(1024, configured));
      int curseMaxSize = this.getCapability(CurseMaxSizeProvider.CURSE_MAX_SIZE)
         .map(ICurseMaxSize::getCurseMaxSize)
         .orElse(0);

      // 未佩戴戒指（能力值为 0）时维持原版上限
      if (curseMaxSize <= 0) {
         return;
      }

      // 旧版写入过 Integer.MAX_VALUE，这里统一 clamp，避免 2147481657 这类溢出显示
      cir.setReturnValue(Math.max(1, Math.min(limit, curseMaxSize)));
   }
}