package com.kaleblangley.ring_of_the_hundred_benedictions.mixin.block;

import com.kaleblangley.ring_of_the_hundred_benedictions.advancement.CurseAdvancementManager;
import com.kaleblangley.ring_of_the_hundred_benedictions.config.ModConfigManager;
import com.kaleblangley.ring_of_the_hundred_benedictions.util.RingUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.IceBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = {IceBlock.class}, priority = 1100)
public class IceBlockMixin {
   @Redirect(require = 0, 
      method = {"playerDestroy"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/level/Level;setBlockAndUpdate(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)Z"
      )
   )
   private boolean ring_of_the_hundred_benedictions$endNoWaterOnBreak(Level instance, BlockPos pos, BlockState state) {
      if (instance.m_46472_() == Level.f_46430_) {
         Player player = instance.m_6907_()
            .stream()
            .filter(p -> RingUtil.configAndRing(p, ModConfigManager.getConfig().enableEndWaterBan))
            .findFirst()
            .orElse(null);
         if (player != null) {
            boolean removed = instance.m_7471_(pos, false);
            if (removed) {
               CurseAdvancementManager.trigger(player, "end_water_ban");
            }

            return removed;
         }
      }

      return instance.m_46597_(pos, state);
   }

   @Redirect(require = 0, 
      method = {"melt"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/level/Level;setBlockAndUpdate(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)Z"
      )
   )
   private boolean ring_of_the_hundred_benedictions$endNoWaterOnMelt(Level instance, BlockPos pos, BlockState state) {
      if (instance.m_46472_() == Level.f_46430_) {
         Player player = instance.m_6907_()
            .stream()
            .filter(p -> RingUtil.configAndRing(p, ModConfigManager.getConfig().enableEndWaterBan))
            .findFirst()
            .orElse(null);
         if (player != null) {
            boolean removed = instance.m_7471_(pos, false);
            if (removed) {
               CurseAdvancementManager.trigger(player, "end_water_ban");
            }

            return removed;
         }
      }

      return instance.m_46597_(pos, state);
   }
}
