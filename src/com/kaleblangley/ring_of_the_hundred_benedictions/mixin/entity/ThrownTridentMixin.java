package com.kaleblangley.ring_of_the_hundred_benedictions.mixin.entity;

import com.kaleblangley.ring_of_the_hundred_benedictions.advancement.CurseAdvancementManager;
import com.kaleblangley.ring_of_the_hundred_benedictions.config.ModConfigManager;
import com.kaleblangley.ring_of_the_hundred_benedictions.util.RingUtil;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrownTrident;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = {ThrownTrident.class}, priority = 1100)
public abstract class ThrownTridentMixin {
   @Shadow
   private boolean f_37556_;
   @Shadow
   private ItemStack f_37555_;

   @Inject(
      method = {"playerTouch"},
      at = {@At("HEAD")}
   )
   private void ring_of_the_hundred_benedictions$friendOrFoe(Player player, CallbackInfo ci) {
      if (!player.m_9236_().f_46443_) {
         if (this.f_37556_) {
            if (RingUtil.configAndRing(player, ModConfigManager.getConfig().enableFriendOrFoe)) {
               int loyaltyLevel = EnchantmentHelper.m_44928_(this.f_37555_);
               if (loyaltyLevel > 0) {
                  double chance = ModConfigManager.getConfig().friendOrFoeChance;
                  if (player.m_217043_().m_188500_() < chance) {
                     float damage = ModConfigManager.getConfig().friendOrFoeDamage;
                     ThrownTrident trident = (ThrownTrident)(Object)this;
                     net.minecraft.world.entity.LivingEntity target = player.m_9236_()
                        .m_6443_(net.minecraft.world.entity.LivingEntity.class, player.m_20191_().m_82400_(8.0),
                           e -> e != player && e instanceof net.minecraft.world.entity.monster.Enemy && e.m_6084_())
                        .stream()
                        .findFirst()
                        .orElse(null);

                     if (target != null && target.m_6469_(player.m_269291_().m_269525_(trident, null), damage)) {
                        CurseAdvancementManager.trigger(player, "friend_or_foe");
                     }
                  }
               }
            }
         }
      }
   }
}
