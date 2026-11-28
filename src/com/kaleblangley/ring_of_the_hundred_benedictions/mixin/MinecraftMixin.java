package com.kaleblangley.ring_of_the_hundred_benedictions.mixin;

import com.kaleblangley.ring_of_the_hundred_benedictions.advancement.CurseAdvancementManager;
import com.kaleblangley.ring_of_the_hundred_benedictions.config.ModConfigManager;
import com.kaleblangley.ring_of_the_hundred_benedictions.util.RingUtil;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = {Minecraft.class}, priority = 1100)
public class MinecraftMixin {
   @Shadow
   @Nullable
   public LocalPlayer f_91074_;

   @Inject(
      method = {"startAttack"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/multiplayer/MultiPlayerGameMode;attack(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/entity/Entity;)V"
      )},
      cancellable = true
   )
   private void ring_of_the_hundred_benedictions$cancelAttack(CallbackInfoReturnable<Boolean> cir) {
      if (false && this.f_91074_ != null && this.f_91074_.m_36403_(0.0F) < 1.0F && RingUtil.configAndRing(this.f_91074_, ModConfigManager.getConfig().enableFullPower)) {
         cir.cancel();
         CurseAdvancementManager.trigger(this.f_91074_, "full_power");
      }
   }
}
