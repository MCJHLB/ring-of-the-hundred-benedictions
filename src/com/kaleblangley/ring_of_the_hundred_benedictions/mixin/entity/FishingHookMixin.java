package com.kaleblangley.ring_of_the_hundred_benedictions.mixin.entity;

import com.kaleblangley.ring_of_the_hundred_benedictions.advancement.CurseAdvancementManager;
import com.kaleblangley.ring_of_the_hundred_benedictions.config.ModConfigManager;
import com.kaleblangley.ring_of_the_hundred_benedictions.util.RingUtil;
import javax.annotation.Nullable;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.level.storage.loot.LootParams.Builder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = {FishingHook.class}, priority = 1100)
public abstract class FishingHookMixin {
   @Shadow
   @Nullable
   public abstract Player m_37168_();

   @Redirect(require = 0, 
      method = {"retrieve"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/level/storage/loot/LootParams$Builder;withLuck(F)Lnet/minecraft/world/level/storage/loot/LootParams$Builder;"
      )
   )
   private Builder ring_of_the_hundred_benedictions$abandonedByPoseidon(Builder builder, float originalLuck) {
      Player player = this.m_37168_();
      if (player != null && RingUtil.configAndRing(player, ModConfigManager.getConfig().enableAbandonedByPoseidon)) {
         float bonus = Math.abs(ModConfigManager.getConfig().abandonedByPoseidonLuckPenalty);
         float modifiedLuck = originalLuck + bonus;
         if (modifiedLuck != originalLuck) {
            CurseAdvancementManager.trigger(player, "abandoned_by_poseidon");
         }

         return builder.m_287239_(modifiedLuck);
      } else {
         return builder.m_287239_(originalLuck);
      }
   }
}
