package com.kaleblangley.ring_of_the_hundred_benedictions.mixin.block;

import com.kaleblangley.ring_of_the_hundred_benedictions.advancement.CurseAdvancementManager;
import com.kaleblangley.ring_of_the_hundred_benedictions.config.ModConfigManager;
import com.kaleblangley.ring_of_the_hundred_benedictions.init.ModTag;
import com.kaleblangley.ring_of_the_hundred_benedictions.util.RingUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = {BlockBehaviour.class}, priority = 1100)
public class BlockMixin {
   private static final float HURT_SPEED_THRESHOLD = 0.003F;

   @Inject(
      method = {"entityInside"},
      at = {@At("TAIL")}
   )
   private void ring_of_the_hundred_benedictions$onEntityInside(BlockState state, Level level, BlockPos pos, Entity entity, CallbackInfo ci) {
      if (entity instanceof Player player
         && RingUtil.configAndRing(player, ModConfigManager.getConfig().enableHostileFlora)
         && state.m_204336_(ModTag.HOSTILE_PLANTS)
         && !level.f_46443_
         && (entity.f_19790_ != entity.m_20185_() || entity.f_19792_ != entity.m_20189_())) {
         double d0 = Math.abs(entity.m_20185_() - entity.f_19790_);
         double d1 = Math.abs(entity.m_20189_() - entity.f_19792_);
         if (d0 >= 0.003F || d1 >= 0.003F) {
            ItemStack gift = new ItemStack(net.minecraft.world.item.Item.m_41439_(state.m_60734_()));
            if (!gift.m_41619_()) {
               gift.m_41764_(1 + level.f_46441_.m_188503_(3));
               if (!player.m_150109_().m_36054_(gift)) {
                  net.minecraft.world.Containers.m_18992_(level, player.m_20185_(), player.m_20186_(), player.m_20189_(), gift);
               }

               CurseAdvancementManager.trigger(player, "hostile_flora");
            }
         }
      }
   }
}
