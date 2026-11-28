package com.kaleblangley.ring_of_the_hundred_benedictions.mixin.inventory;

import com.kaleblangley.ring_of_the_hundred_benedictions.advancement.CurseAdvancementManager;
import com.kaleblangley.ring_of_the_hundred_benedictions.config.ModConfigManager;
import com.kaleblangley.ring_of_the_hundred_benedictions.util.RingUtil;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = {EnchantmentMenu.class}, priority = 1100)
public class EnchantmentMenuMixin {
   @Shadow
   @Final
   private Container f_39449_;
   @Shadow
   @Final
   public int[] f_39446_;
   @Shadow
   @Final
   private ContainerLevelAccess f_39450_;
   @Unique
   private final int[] ring_of_the_hundred_benedictions$baseCosts = new int[3];
   @Unique
   private int ring_of_the_hundred_benedictions$activeClickSlot = -1;

   @Shadow
   private List<EnchantmentInstance> m_39471_(ItemStack stack, int slot, int cost) {
      throw new AssertionError();
   }

   @Inject(
      method = {"slotsChanged"},
      at = {@At("RETURN")}
   )
   private void ring_of_the_hundred_benedictions$applyGreedyTomeCost(Container container, CallbackInfo ci) {
      if (container == this.f_39449_) {
         System.arraycopy(
            this.f_39446_,
            0,
            this.ring_of_the_hundred_benedictions$baseCosts,
            0,
            Math.min(this.f_39446_.length, this.ring_of_the_hundred_benedictions$baseCosts.length)
         );
         this.f_39450_.m_39292_((level, pos) -> {
            Player player = level.m_45924_((double)pos.m_123341_() + 0.5, (double)pos.m_123342_() + 0.5, (double)pos.m_123343_() + 0.5, 8.0, false);
            if (player != null && RingUtil.configAndRing(player, ModConfigManager.getConfig().enableGreedyTome)) {
               double multiplier = 1.0;
               boolean changed = false;

               for (int i = 0; i < this.f_39446_.length && i < this.ring_of_the_hundred_benedictions$baseCosts.length; i++) {
                  int baseCost = this.ring_of_the_hundred_benedictions$baseCosts[i];
                  int modifiedCost = baseCost <= 0 ? baseCost : (int)Math.min(2.147483647E9, Math.ceil((double)baseCost * multiplier));
                  changed |= modifiedCost != this.f_39446_[i];
                  this.f_39446_[i] = modifiedCost;
               }

               if (changed) {
                  CurseAdvancementManager.trigger(player, "greedy_tome");
               }
            }
         });
         ((EnchantmentMenu)(Object)this).m_38946_();
      }
   }

   @Inject(
      method = {"clickMenuButton"},
      at = {@At("HEAD")}
   )
   private void ring_of_the_hundred_benedictions$rememberClickSlot(Player player, int id, CallbackInfoReturnable<Boolean> cir) {
      this.ring_of_the_hundred_benedictions$activeClickSlot = id >= 0 && id < this.f_39446_.length ? id : -1;
   }

   @Inject(
      method = {"clickMenuButton"},
      at = {@At("RETURN")}
   )
   private void ring_of_the_hundred_benedictions$clearClickSlot(Player player, int id, CallbackInfoReturnable<Boolean> cir) {
      this.ring_of_the_hundred_benedictions$activeClickSlot = -1;
   }

   @ModifyVariable(
      method = {"getEnchantmentList"},
      at = @At("HEAD"),
      argsOnly = true,
      ordinal = 1
   )
   private int ring_of_the_hundred_benedictions$useBaseCostForEnchantments(int cost) {
      int slot = this.ring_of_the_hundred_benedictions$activeClickSlot;
      return slot >= 0 && slot < this.ring_of_the_hundred_benedictions$baseCosts.length && this.ring_of_the_hundred_benedictions$baseCosts[slot] > 0
         ? this.ring_of_the_hundred_benedictions$baseCosts[slot]
         : cost;
   }

   @Inject(
      method = {"clickMenuButton"},
      at = {@At("RETURN")}
   )
   private void ring_of_the_hundred_benedictions$trackRepeatedEnchanting(Player player, int id, CallbackInfoReturnable<Boolean> cir) {
      if (!player.m_9236_().f_46443_ && (Boolean)cir.getReturnValue() && RingUtil.configAndRing(player, ModConfigManager.getConfig().enableEndlessQuiz)) {
         ItemStack item = this.f_39449_.m_8020_(0);
         if (!item.m_41619_() && ring_of_the_hundred_benedictions$isWeaponOrTool(item)) {
            String itemId = item.m_41720_().m_204114_().m_205785_().m_135782_().toString();
            CompoundTag data = player.getPersistentData();
            long day = player.m_9236_().m_46468_() / 24000L;
            if (data.m_128454_("EndlessQuizDay") != day || !itemId.equals(data.m_128461_("EndlessQuizItem"))) {
               data.m_128356_("EndlessQuizDay", day);
               data.m_128359_("EndlessQuizItem", itemId);
               data.m_128405_("EndlessQuizCount", 0);
            }

            int count = data.m_128451_("EndlessQuizCount") + 1;
            data.m_128405_("EndlessQuizCount", count);
            int limit = Math.max(0, ModConfigManager.getConfig().endlessQuizDailyLimit);
            int reduction = Math.max(0, ModConfigManager.getConfig().endlessQuizLevelReduction);
            if (count > limit && reduction != 0) {
               Map<Enchantment, Integer> enchantments = EnchantmentHelper.m_44831_(item);
               if (!enchantments.isEmpty()) {
                  Map<Enchantment, Integer> reduced = new HashMap<>();

                  for (Entry<Enchantment, Integer> entry : enchantments.entrySet()) {
                     reduced.put(entry.getKey(), Math.min(255, entry.getValue() + reduction));
                  }

                  EnchantmentHelper.m_44865_(reduced, item);
                  this.f_39449_.m_6836_(0, item);

                  if (RingUtil.configAndRing(player, ModConfigManager.getConfig().enableGreedyTome)) {
                     Map<Enchantment, Integer> boosted = EnchantmentHelper.m_44831_(item);
                     if (!boosted.isEmpty()) {
                        for (Entry<Enchantment, Integer> e : boosted.entrySet()) {
                           boosted.put(e.getKey(), Math.min(255, e.getValue() + 1));
                        }
                        EnchantmentHelper.m_44865_(boosted, item);
                        this.f_39449_.m_6836_(0, item);
                        CurseAdvancementManager.trigger(player, "greedy_tome");
                     }
                  }
                  this.f_39449_.m_6596_();
                  CurseAdvancementManager.trigger(player, "endless_quiz");
               }
            }
         }
      }
   }

   private static boolean ring_of_the_hundred_benedictions$isWeaponOrTool(ItemStack stack) {
      return stack.m_41720_() instanceof SwordItem
         || stack.m_41720_() instanceof DiggerItem
         || stack.m_41720_() instanceof BowItem
         || stack.m_41720_() instanceof CrossbowItem
         || stack.m_41720_() instanceof TridentItem;
   }
}
