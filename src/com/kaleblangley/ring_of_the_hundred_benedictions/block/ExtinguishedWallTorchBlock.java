package com.kaleblangley.ring_of_the_hundred_benedictions.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.FireChargeItem;
import net.minecraft.world.item.FlintAndSteelItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.WallTorchBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;

public class ExtinguishedWallTorchBlock extends WallTorchBlock {
   public ExtinguishedWallTorchBlock(Properties pProperties) {
      super(pProperties, ParticleTypes.f_123762_);
   }

   public void m_214162_(BlockState pState, Level pLevel, BlockPos pPos, RandomSource pRandom) {
   }

   public InteractionResult m_6227_(BlockState pState, Level pLevel, BlockPos pPos, Player pPlayer, InteractionHand pHand, BlockHitResult pHit) {
      ItemStack stack = pPlayer.m_21120_(pHand);
      if (!(stack.m_41720_() instanceof FlintAndSteelItem) && !(stack.m_41720_() instanceof FireChargeItem)) {
         return InteractionResult.PASS;
      } else {
         if (!pLevel.f_46443_) {
            BlockState litState = (BlockState)Blocks.f_50082_.m_49966_().m_61124_(WallTorchBlock.f_58119_, (Direction)pState.m_61143_(WallTorchBlock.f_58119_));
            pLevel.m_7731_(pPos, litState, 11);
            pLevel.m_5594_(null, pPos, SoundEvents.f_11942_, SoundSource.BLOCKS, 1.0F, pLevel.m_213780_().m_188501_() * 0.4F + 0.8F);
            pLevel.m_142346_(pPlayer, GameEvent.f_157792_, pPos);
            if (stack.m_41720_() instanceof FlintAndSteelItem) {
               stack.m_41622_(1, pPlayer, p -> p.m_21190_(pHand));
            } else if (!pPlayer.m_150110_().f_35937_) {
               stack.m_41774_(1);
            }
         }

         return InteractionResult.m_19078_(pLevel.f_46443_);
      }
   }
}
