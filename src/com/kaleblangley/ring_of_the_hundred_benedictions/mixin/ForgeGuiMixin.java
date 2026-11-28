package com.kaleblangley.ring_of_the_hundred_benedictions.mixin;

import com.kaleblangley.ring_of_the_hundred_benedictions.advancement.CurseAdvancementManager;
import com.kaleblangley.ring_of_the_hundred_benedictions.config.ModConfigManager;
import com.kaleblangley.ring_of_the_hundred_benedictions.util.RingUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(priority = 1100, 
   value = {ForgeGui.class},
   remap = false
)
public class ForgeGuiMixin {
   @Redirect(require = 0, 
      method = {"renderHealth"},
      at = @At(
         value = "INVOKE",
         target = "Ljava/lang/Math;max(FF)F"
      )
   )
   public float ring_of_the_hundred_benedictions$maxHealth(float a, float b) {
      return a;
   }

   @ModifyConstant(
      method = {"renderFood"},
      constant = {@Constant(
         intValue = 10
      )}
   )
   public int ring_of_the_hundred_benedictions$modifyFoodBarCount(int original) {
      Player player = Minecraft.m_91087_().f_91074_;
      if (player != null && RingUtil.configAndRing(player, ModConfigManager.getConfig().enableHollowStomach)) {
         int maxHunger = ModConfigManager.getConfig().hollowStomachMaxHunger;
         int modified = Math.max(1, (maxHunger + 1) / 2);
         if (modified != original) {
            CurseAdvancementManager.trigger(player, "hollow_stomach");
         }

         return modified;
      } else {
         return original;
      }
   }
}
