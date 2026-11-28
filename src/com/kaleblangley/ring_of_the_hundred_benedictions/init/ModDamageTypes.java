package com.kaleblangley.ring_of_the_hundred_benedictions.init;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.LivingEntity;

public final class ModDamageTypes {
   public static final ResourceKey<DamageType> BLEEDING = ResourceKey.m_135785_(
      Registries.f_268580_, new ResourceLocation("ring_of_the_hundred_benedictions", "bleeding")
   );

   private ModDamageTypes() {
   }

   public static DamageSource bleeding(LivingEntity entity) {
      return new DamageSource(entity.m_9236_().m_9598_().m_175515_(Registries.f_268580_).m_246971_(BLEEDING));
   }
}
