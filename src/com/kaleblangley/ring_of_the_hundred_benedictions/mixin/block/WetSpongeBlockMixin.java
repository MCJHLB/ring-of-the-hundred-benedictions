package com.kaleblangley.ring_of_the_hundred_benedictions.mixin.block;

import com.kaleblangley.ring_of_the_hundred_benedictions.advancement.CurseAdvancementManager;
import com.kaleblangley.ring_of_the_hundred_benedictions.config.ModConfigManager;
import com.kaleblangley.ring_of_the_hundred_benedictions.util.RingUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.WetSpongeBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = {WetSpongeBlock.class}, priority = 1100)
public class WetSpongeBlockMixin {
   @Inject(
      method = {"onPlace"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void ring_of_the_hundred_benedictions$endWetSpongeDry(
      BlockState pState, Level pLevel, BlockPos pPos, BlockState pOldState, boolean pIsMoving, CallbackInfo ci
   ) {
      if (pLevel.m_46472_() == Level.f_46430_) {
         Player player = pLevel.m_6907_()
            .stream()
            .filter(p -> RingUtil.configAndRing(p, ModConfigManager.getConfig().enableEndWaterBan))
            .findFirst()
            .orElse(null);
         if (player != null) {
            pLevel.m_7731_(pPos, Blocks.f_50056_.m_49966_(), 3);
            pLevel.m_46796_(2009, pPos, 0);
            pLevel.m_5594_(null, pPos, SoundEvents.f_11937_, SoundSource.BLOCKS, 1.0F, (1.0F + pLevel.m_213780_().m_188501_() * 0.2F) * 0.7F);
            ci.cancel();
            CurseAdvancementManager.trigger(player, "end_water_ban");
         }
      }
   }
}
