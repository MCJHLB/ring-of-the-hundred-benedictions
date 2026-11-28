package com.kaleblangley.ring_of_the_hundred_benedictions.mixin.entity;

import com.kaleblangley.ring_of_the_hundred_benedictions.advancement.CurseAdvancementManager;
import com.kaleblangley.ring_of_the_hundred_benedictions.config.ModConfigManager;
import com.kaleblangley.ring_of_the_hundred_benedictions.util.RingUtil;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = {Player.class}, priority = 1100)
public class PlayerMisstepPerilMixin {
   @Inject(
      method = {"maybeBackOffFromEdge"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void ring_of_the_hundred_benedictions$onMaybeBackOffFromEdge(Vec3 vec, MoverType mover, CallbackInfoReturnable<Vec3> cir) {
      Player player = (Player)(Object)this;
      if (RingUtil.configAndRing(player, ModConfigManager.getConfig().enableMisstepPeril)) {
         ring_of_the_hundred_benedictions$storeSafeSpot(player);
         cir.setReturnValue(vec);
         CurseAdvancementManager.trigger(player, "misstep_peril");
      }
   }

   @org.spongepowered.asm.mixin.Unique
   private static void ring_of_the_hundred_benedictions$storeSafeSpot(Player player) {
      if (player.m_20096_()) {
         net.minecraft.nbt.CompoundTag data = player.getPersistentData();
         data.m_128347_("MisstepSafeX", player.m_20185_());
         data.m_128347_("MisstepSafeY", player.m_20186_());
         data.m_128347_("MisstepSafeZ", player.m_20189_());
      }
   }
}
