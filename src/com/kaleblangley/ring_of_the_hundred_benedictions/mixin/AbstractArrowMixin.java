package com.kaleblangley.ring_of_the_hundred_benedictions.mixin;

import com.kaleblangley.ring_of_the_hundred_benedictions.advancement.CurseAdvancementManager;
import com.kaleblangley.ring_of_the_hundred_benedictions.config.ModConfigManager;
import com.kaleblangley.ring_of_the_hundred_benedictions.util.RingUtil;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(value = {AbstractArrow.class}, priority = 1100)
public class AbstractArrowMixin {
   @ModifyArg(
      method = {"shoot(DDDFF)V"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/entity/projectile/Projectile;shoot(DDDFF)V"
      ),
      index = 4
   )
   public float ring_of_the_hundred_benedictions$increaseInaccuracy(float inaccuracy) {
      AbstractArrow arrow = (AbstractArrow)(Object)this;
      if (arrow.m_19749_() instanceof Player player && RingUtil.configAndRing(player, ModConfigManager.getConfig().enableOutlineMaster)) {
         float modifiedInaccuracy = 0.0F;
         if (modifiedInaccuracy != inaccuracy) {
            CurseAdvancementManager.trigger(player, "outline_master");
         }

         return modifiedInaccuracy;
      }

      return inaccuracy;
   }
}
