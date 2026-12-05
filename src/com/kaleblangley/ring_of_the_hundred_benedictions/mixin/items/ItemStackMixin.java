package com.kaleblangley.ring_of_the_hundred_benedictions.mixin.items;

import com.kaleblangley.ring_of_the_hundred_benedictions.capability.CurseMaxSizeProvider;
import com.kaleblangley.ring_of_the_hundred_benedictions.capability.ICurseMaxSize;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.capabilities.CapabilityProvider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 只读能力值，不做任何配置类/物品类的联动调用。
 * 上限的具体数值由 RingUtil.backpackLimitSizeModify 写入能力时决定，
 * 这里仅做防御性 clamp，避免旧存档里残留的 Integer.MAX_VALUE 变成 2147481657。
 * 注意：此方法会在区块反序列化等底层路径上被调用，绝不能访问 ModConfigManager 之类的
 * 需要 Cloth Config 初始化的类，否则会在世界加载阶段触发类初始化死锁（2.1.3 的教训）。
 */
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
      int curseMaxSize = this.getCapability(CurseMaxSizeProvider.CURSE_MAX_SIZE)
         .map(ICurseMaxSize::getCurseMaxSize)
         .orElse(0);

      if (curseMaxSize <= 0) {
         return;
      }

      cir.setReturnValue(Math.max(1, Math.min(1024, curseMaxSize)));
   }
}