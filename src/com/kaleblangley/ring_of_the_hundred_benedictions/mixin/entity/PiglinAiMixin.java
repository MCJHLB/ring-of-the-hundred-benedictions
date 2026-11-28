package com.kaleblangley.ring_of_the_hundred_benedictions.mixin.entity;

import com.kaleblangley.ring_of_the_hundred_benedictions.advancement.CurseAdvancementManager;
import com.kaleblangley.ring_of_the_hundred_benedictions.config.ModConfigManager;
import com.kaleblangley.ring_of_the_hundred_benedictions.util.RingUtil;
import java.util.Optional;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.entity.monster.piglin.PiglinAi;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = {PiglinAi.class}, priority = 1100)
public class PiglinAiMixin {
   @Inject(
      method = {"stopHoldingOffHandItem"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void ring_of_the_hundred_benedictions$unfairTrader(Piglin pPiglin, boolean pShouldBarter, CallbackInfo ci) {
      if (pShouldBarter) {
         if (pPiglin.m_34667_()) {
            if (pPiglin.m_21120_(InteractionHand.OFF_HAND).isPiglinCurrency()) {
               Optional<Player> nearestPlayer = pPiglin.m_6274_().m_21952_(MemoryModuleType.f_26368_);
               if (!nearestPlayer.isEmpty()) {
                  Player player = nearestPlayer.get();
                  if (RingUtil.configAndRing(player, ModConfigManager.getConfig().enableUnfairTrader)) {
                     if (pPiglin.m_9236_().f_46441_.m_188500_() < ModConfigManager.getConfig().unfairTraderChance) {
                        net.minecraft.world.item.Item goldIngot = net.minecraftforge.registries.ForgeRegistries.ITEMS
                         .getValue(new net.minecraft.resources.ResourceLocation("minecraft", "gold_ingot"));
                      if (goldIngot != null) {
                         player.m_150109_().m_36054_(new net.minecraft.world.item.ItemStack(goldIngot, 1));
                      }
                        CurseAdvancementManager.trigger(player, "unfair_trader");
                     }
                  }
               }
            }
         }
      }
   }
}
