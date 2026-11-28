package com.kaleblangley.ring_of_the_hundred_benedictions.effect;

import com.kaleblangley.ring_of_the_hundred_benedictions.config.ModConfigManager;
import com.kaleblangley.ring_of_the_hundred_benedictions.init.ModDamageTypes;
import com.kaleblangley.ring_of_the_hundred_benedictions.init.ModEffect;
import com.kaleblangley.ring_of_the_hundred_benedictions.util.RingUtil;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public class BleedingEffect extends MobEffect {
   public BleedingEffect() {
      super(MobEffectCategory.HARMFUL, 9109504);
   }

   public boolean m_6584_(int duration, int amplifier) {
      int interval = Math.max(1, ModConfigManager.getConfig().bleedingWoundInterval);
      return duration > 0 && duration % interval == 0;
   }

   public void m_6742_(LivingEntity entity, int amplifier) {
      if (!entity.m_9236_().f_46443_) {
         if (entity instanceof Player player && !RingUtil.configAndRing(player, ModConfigManager.getConfig().enableBleedingWound)) {
            entity.m_21195_((MobEffect)ModEffect.BLEEDING.get());
            return;
         }

         float damage = Math.max(0.0F, ModConfigManager.getConfig().bleedingWoundDamage);
         if (!(damage <= 0.0F) && entity.m_6084_()) {
            int amplifierMultiplier = Math.max(1, amplifier + 1);
            entity.m_6469_(ModDamageTypes.bleeding(entity), damage * (float)amplifierMultiplier);
         }
      }
   }
}
