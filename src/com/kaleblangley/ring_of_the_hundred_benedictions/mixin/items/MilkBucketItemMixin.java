package com.kaleblangley.ring_of_the_hundred_benedictions.mixin.items;

import com.kaleblangley.ring_of_the_hundred_benedictions.advancement.CurseAdvancementManager;
import com.kaleblangley.ring_of_the_hundred_benedictions.config.ModConfigManager;
import com.kaleblangley.ring_of_the_hundred_benedictions.util.RingUtil;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MilkBucketItem;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = {MilkBucketItem.class}, priority = 1100)
public class MilkBucketItemMixin {
   @Inject(
      method = {"finishUsingItem"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void ring_of_the_hundred_benedictions$onFinishUsingMilk(
      ItemStack stack, Level level, LivingEntity entityLiving, CallbackInfoReturnable<ItemStack> cir
   ) {
      if (!level.f_46443_ && entityLiving instanceof Player player && RingUtil.configAndRing(player, ModConfigManager.getConfig().enableLactoseIntolerance)) {
         if (entityLiving instanceof ServerPlayer serverPlayer) {
            CriteriaTriggers.f_10592_.m_23682_(serverPlayer, stack);
            serverPlayer.m_36246_(Stats.f_12982_.m_12902_((MilkBucketItem)(Object)this));
         }

         if (entityLiving instanceof Player && !((Player)entityLiving).m_150110_().f_35937_) {
            stack.m_41774_(1);
         }

         java.util.List<net.minecraft.world.effect.MobEffectInstance> active = new java.util.ArrayList<>(
            (java.util.Collection<net.minecraft.world.effect.MobEffectInstance>)(java.util.Collection<?>)entityLiving.m_21220_());
         for (net.minecraft.world.effect.MobEffectInstance inst : active) {
            if (!inst.m_19544_().m_8093_()) {
               entityLiving.m_21195_(inst.m_19544_());
            }
         }

         cir.setReturnValue(stack.m_41619_() ? new ItemStack(Items.f_42446_) : stack);
         CurseAdvancementManager.trigger(player, "lactose_intolerance");
      }
   }
}

