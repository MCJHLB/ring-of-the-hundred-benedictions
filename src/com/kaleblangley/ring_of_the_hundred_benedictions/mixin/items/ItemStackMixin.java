package com.kaleblangley.ring_of_the_hundred_benedictions.mixin.items;

import com.kaleblangley.ring_of_the_hundred_benedictions.util.StackLimit;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 背包扩充：把堆叠上限真正抬到配置值。
 * 用 RETURN 注入改写原返回值，避免在 HEAD 里重复调用自身导致递归。
 * 只读一个静态整数，绝不在这一层访问配置类，否则区块反序列化时会炸类初始化。
 * 有耐久的物品（工具/武器/护甲）保持原上限，避免耐久条与堆叠逻辑打架。
 */
@Mixin(value = {ItemStack.class}, priority = 1100)
public abstract class ItemStackMixin {
   @Inject(
      method = {"getMaxStackSize"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private void ring_of_the_hundred_benedictions$modifyStackSize(CallbackInfoReturnable<Integer> cir) {
      int limit = StackLimit.get();
      if (limit <= 64) {
         return;
      }

      int vanilla = cir.getReturnValue();
      if (vanilla <= 1 || vanilla >= limit) {
         return;
      }

      ItemStack self = (ItemStack)(Object)this;
      if (self.m_41763_()) {
         return;
      }

      cir.setReturnValue(limit);
   }
}