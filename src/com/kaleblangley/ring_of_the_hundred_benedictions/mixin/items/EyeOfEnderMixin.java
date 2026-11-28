package com.kaleblangley.ring_of_the_hundred_benedictions.mixin.items;

import com.kaleblangley.ring_of_the_hundred_benedictions.advancement.CurseAdvancementManager;
import com.kaleblangley.ring_of_the_hundred_benedictions.config.ModConfigManager;
import com.kaleblangley.ring_of_the_hundred_benedictions.util.RingUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.EyeOfEnder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = {EyeOfEnder.class}, priority = 1100)
public class EyeOfEnderMixin {
   @Shadow
   private boolean f_36954_;

   @Inject(
      method = {"signalTo"},
      at = {@At("TAIL")}
   )
   private void ring_of_the_hundred_benedictions$forceShatter(BlockPos pos, CallbackInfo ci) {
      EyeOfEnder eyeOfEnder = (EyeOfEnder)(Object)this;
      Player nearestPlayer = eyeOfEnder.m_9236_().m_45924_(eyeOfEnder.m_20185_(), eyeOfEnder.m_20186_(), eyeOfEnder.m_20189_(), 10.0, false);
      if (nearestPlayer != null && RingUtil.configAndRing(nearestPlayer, ModConfigManager.getConfig().enableShatteredEye) && this.f_36954_) {
         this.f_36954_ = true;
         CurseAdvancementManager.trigger(nearestPlayer, "shattered_eye");
      }
   }
}
