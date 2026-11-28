package com.kaleblangley.ring_of_the_hundred_benedictions.mixin.block;

import com.kaleblangley.ring_of_the_hundred_benedictions.advancement.CurseAdvancementManager;
import com.kaleblangley.ring_of_the_hundred_benedictions.config.ModConfigManager;
import com.kaleblangley.ring_of_the_hundred_benedictions.util.RingUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RespawnAnchorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = {RespawnAnchorBlock.class}, priority = 1100)
public class RespawnAnchorBlockMixin {
   @Redirect(require = 0, 
      method = {"use"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/item/ItemStack;shrink(I)V"
      )
   )
   private void ring_of_the_hundred_benedictions$cafeteriaLady(
      ItemStack stack, int original, BlockState pState, Level pLevel, BlockPos pPos, Player pPlayer, InteractionHand pHand, BlockHitResult pHit
   ) {
      if (RingUtil.configAndRing(pPlayer, ModConfigManager.getConfig().enableCafeteriaLady)) {
         int cost = 1;
         stack.m_41774_(cost);
         if (cost != original) {
            CurseAdvancementManager.trigger(pPlayer, "cafeteria_lady");
         }
      } else {
         stack.m_41774_(original);
      }
   }
}
