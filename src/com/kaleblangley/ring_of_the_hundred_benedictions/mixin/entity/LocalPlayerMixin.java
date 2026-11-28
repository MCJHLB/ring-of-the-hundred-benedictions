package com.kaleblangley.ring_of_the_hundred_benedictions.mixin.entity;

import com.kaleblangley.ring_of_the_hundred_benedictions.advancement.CurseAdvancementManager;
import com.kaleblangley.ring_of_the_hundred_benedictions.config.ModConfigManager;
import com.kaleblangley.ring_of_the_hundred_benedictions.util.RingUtil;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = {LocalPlayer.class}, priority = 1100)
public class LocalPlayerMixin {
   @Inject(
      method = {"canStartSprinting"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void ring_of_the_hundred_benedictions$starryPath(CallbackInfoReturnable<Boolean> cir) {
      LocalPlayer player = (LocalPlayer)(Object)this;
      if (RingUtil.configAndRing(player, ModConfigManager.getConfig().enableStarryPath)) {
         Level level = player.m_9236_();
         BlockPos eyePos = BlockPos.m_274446_(player.m_146892_());
         int skyDarken = ring_of_the_hundred_benedictions$computeSkyDarken(level);
         int brightness = level.m_45524_(eyePos, skyDarken);
         if (brightness < ModConfigManager.getConfig().starryPathMinimumLightLevel) {
            CurseAdvancementManager.trigger(player, "starry_path");
         }
      }
   }

   @Unique
   private static int ring_of_the_hundred_benedictions$computeSkyDarken(Level level) {
      if (level.m_6042_().m_63967_()) {
         return 0;
      } else {
         double rainFactor = 1.0 - (double)(level.m_46722_(1.0F) * 5.0F) / 16.0;
         double thunderFactor = 1.0 - (double)(level.m_46661_(1.0F) * 5.0F) / 16.0;
         double timeFactor = 0.5 + 2.0 * Mth.m_14008_(Math.cos((double)(level.m_46942_(1.0F) * (float) (Math.PI * 2))), -0.25, 0.25);
         return (int)((1.0 - timeFactor * rainFactor * thunderFactor) * 11.0);
      }
   }
}
