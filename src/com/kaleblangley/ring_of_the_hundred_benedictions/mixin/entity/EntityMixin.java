package com.kaleblangley.ring_of_the_hundred_benedictions.mixin.entity;

import com.kaleblangley.ring_of_the_hundred_benedictions.advancement.CurseAdvancementManager;
import com.kaleblangley.ring_of_the_hundred_benedictions.config.ModConfigManager;
import com.kaleblangley.ring_of_the_hundred_benedictions.util.RingUtil;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(value = {Entity.class}, priority = 1100)
public class EntityMixin {
   @ModifyConstant(
      method = {"getMaxAirSupply"},
      constant = {@Constant(
         intValue = 300
      )}
   )
   private int ring_of_the_hundred_benedictions$modifyMaxAirSupply(int originalValue) {
      Entity entity = (Entity)(Object)this;
      if (entity instanceof Player player && RingUtil.configAndRing(player, ModConfigManager.getConfig().enablePulmonaryFibrosis)) {
         int reduction = ModConfigManager.getConfig().pulmonaryFibrosisAirReduction;
         int modified = originalValue + Math.max(0, reduction);
         if (modified != originalValue) {
            CurseAdvancementManager.trigger(player, "pulmonary_fibrosis");
         }

         return modified;
      }

      return originalValue;
   }
}
