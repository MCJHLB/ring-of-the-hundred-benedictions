package com.kaleblangley.ring_of_the_hundred_benedictions.mixin;

import com.kaleblangley.ring_of_the_hundred_benedictions.advancement.CurseAdvancementManager;
import com.kaleblangley.ring_of_the_hundred_benedictions.config.ModConfigManager;
import com.kaleblangley.ring_of_the_hundred_benedictions.util.RingUtil;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraftforge.event.ForgeEventFactory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = {RandomizableContainerBlockEntity.class}, priority = 1100)
public class RandomizableContainerMixin {
   @Shadow
   @Nullable
   protected ResourceLocation f_59605_;

   @Inject(
      method = {"unpackLootTable"},
      at = {@At("HEAD")}
   )
   private void ring_of_the_hundred_benedictions$incompetentThief(@Nullable Player pPlayer, CallbackInfo ci) {
      if (pPlayer != null) {
         if (!pPlayer.m_9236_().f_46443_) {
            if (this.f_59605_ != null) {
               if (RingUtil.configAndRing(pPlayer, ModConfigManager.getConfig().enableIncompetentThief)) {
                  String lootTablePath = this.f_59605_.m_135815_();
                  Level level = pPlayer.m_9236_();
                  RandomizableContainerBlockEntity self = (RandomizableContainerBlockEntity)(Object)this;
                  BlockPos pos = self.m_58899_();
                  for (net.minecraft.world.entity.Entity e : level.m_45976_(net.minecraft.world.entity.Mob.class, pPlayer.m_20191_().m_82400_(10.0))) {
                     net.minecraft.world.phys.Vec3 away = e.m_20182_().m_82546_(pPlayer.m_20182_());
                     if (away.m_82556_() < 1.0E-4) {
                        away = new net.minecraft.world.phys.Vec3(1.0, 0.0, 0.0);
                     }

                     net.minecraft.world.phys.Vec3 dir = away.m_82541_();
                     net.minecraft.world.entity.Mob mob = (net.minecraft.world.entity.Mob)e;
                     mob.m_20334_(dir.f_82479_ * 1.2, 0.4, dir.f_82481_ * 1.2);
                     mob.m_6710_(pPlayer);
                  }

                  CurseAdvancementManager.trigger(pPlayer, "incompetent_thief");
               }
            }
         }
      }
   }
}
