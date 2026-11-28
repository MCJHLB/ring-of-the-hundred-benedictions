package com.kaleblangley.ring_of_the_hundred_benedictions.mixin.entity;

import com.kaleblangley.ring_of_the_hundred_benedictions.advancement.CurseAdvancementManager;
import com.kaleblangley.ring_of_the_hundred_benedictions.config.ModConfigManager;
import com.kaleblangley.ring_of_the_hundred_benedictions.util.RingUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlot.Type;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = {Player.class}, priority = 1100)
public class PlayerMixin {
   @Inject(
      method = {"setItemSlot"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void ring_of_the_hundred_benedictions$preventUntrimmedArmor(EquipmentSlot slot, ItemStack stack, CallbackInfo ci) {
      if (slot.m_20743_() == Type.ARMOR && !stack.m_41619_() && stack.m_41720_() instanceof ArmorItem) {
         Player player = (Player)(Object)this;
         if (RingUtil.configAndRing(player, ModConfigManager.getConfig().enableLavishTaste) && ring_of_the_hundred_benedictions$noTrimBlock()) {
            ci.cancel();
            CurseAdvancementManager.trigger(player, "lavish_taste");
         }
      }
   }

   @ModifyVariable(
      method = {"onEnchantmentPerformed"},
      at = @At("HEAD"),
      argsOnly = true,
      ordinal = 0
   )
   private int ring_of_the_hundred_benedictions$increaseGreedyTomeExperienceCost(int levels) {
      Player player = (Player)(Object)this;
      if (player.f_36096_ instanceof EnchantmentMenu && RingUtil.configAndRing(player, ModConfigManager.getConfig().enableGreedyTome)) {
         double multiplier = 1.0;
         int modifiedLevels = (int)Math.min(2.147483647E9, Math.ceil((double)levels * multiplier));
         if (modifiedLevels != levels) {
            CurseAdvancementManager.trigger(player, "greedy_tome");
         }

         return modifiedLevels;
      } else {
         return levels;
      }
   }

   @Inject(
      method = {"travel"},
      at = {@At("HEAD")}
   )
   private void ring_of_the_hundred_benedictions$forceDeepSeaSinking(Vec3 travelVector, CallbackInfo ci) {
      Player player = (Player)(Object)this;
      if (ring_of_the_hundred_benedictions$isExhaustedInWater(player)) {
         player.m_6862_(false);
         player.m_20282_(false);
         Vec3 motion = player.m_20184_();
         double sinkingSpeed = Math.max(0.01, ModConfigManager.getConfig().deepSeaEntanglementSinkingSpeed);
         if (motion.f_82480_ > -sinkingSpeed) {
            player.m_20334_(motion.f_82479_, -sinkingSpeed, motion.f_82481_);
            CurseAdvancementManager.trigger(player, "deep_sea_entanglement");
         }
      }
   }

   @ModifyVariable(
      method = {"travel"},
      at = @At("HEAD"),
      argsOnly = true
   )
   private Vec3 ring_of_the_hundred_benedictions$removeUpwardWaterInput(Vec3 travelVector) {
      Player player = (Player)(Object)this;
      if (!ring_of_the_hundred_benedictions$isExhaustedInWater(player)) {
         return travelVector;
      } else {
         double sinkingSpeed = Math.max(0.01, ModConfigManager.getConfig().deepSeaEntanglementSinkingSpeed);
         Vec3 modifiedVector = new Vec3(travelVector.f_82479_, Math.min(travelVector.f_82480_, -sinkingSpeed), travelVector.f_82481_);
         if (!modifiedVector.equals(travelVector)) {
            CurseAdvancementManager.trigger(player, "deep_sea_entanglement");
         }

         return modifiedVector;
      }
   }

   @Inject(
      method = {"travel"},
      at = {@At("RETURN")}
   )
   private void ring_of_the_hundred_benedictions$keepDeepSeaSinking(Vec3 travelVector, CallbackInfo ci) {
      Player player = (Player)(Object)this;
      if (ring_of_the_hundred_benedictions$isExhaustedInWater(player)) {
         Vec3 motion = player.m_20184_();
         double sinkingSpeed = Math.max(0.01, ModConfigManager.getConfig().deepSeaEntanglementSinkingSpeed);
         if (motion.f_82480_ > -sinkingSpeed) {
            player.m_20334_(motion.f_82479_, -sinkingSpeed, motion.f_82481_);
            CurseAdvancementManager.trigger(player, "deep_sea_entanglement");
         }
      }
   }

   @Unique
   private static boolean ring_of_the_hundred_benedictions$isExhaustedInWater(Player player) {
      if (!RingUtil.isInWaterOrAtSurface(player)) {
         return false;
      } else if (!RingUtil.configAndRing(player, ModConfigManager.getConfig().enableDeepSeaEntanglement)) {
         return false;
      } else {
         int maxSwimTicks = Math.max(1, ModConfigManager.getConfig().deepSeaEntanglementSwimTime * 20);
         return player.getPersistentData().m_128451_("DeepSeaEntanglementSwimTick") >= maxSwimTicks;
      }
   }

   @Unique
   private static boolean ring_of_the_hundred_benedictions$noTrimBlock() {
      return false;
   }

   @Unique
   private static boolean ring_of_the_hundred_benedictions$hasTrim(ItemStack stack) {
      CompoundTag tag = stack.m_41783_();
      return tag != null && tag.m_128441_("Trim");
   }
}
