package com.kaleblangley.ring_of_the_hundred_benedictions.item;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import com.kaleblangley.ring_of_the_hundred_benedictions.advancement.CurseAdvancementManager;
import com.kaleblangley.ring_of_the_hundred_benedictions.config.ModConfigManager;
import com.kaleblangley.ring_of_the_hundred_benedictions.util.BenedictionSupport;
import com.kaleblangley.ring_of_the_hundred_benedictions.util.RingUtil;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;
import top.theillusivec4.curios.api.type.capability.ICurio.DropRule;

public class CursedRing extends Item implements ICurioItem {
   public CursedRing() {
      super(new Properties().m_41487_(1).m_41499_(0));
   }

   public void curioTick(SlotContext slotContext, ItemStack stack) {
   }

   public void onEquip(SlotContext slotContext, ItemStack prevStack, ItemStack stack) {

      if (ModConfigManager.getConfig().enableFragileLife) {
         CurseAdvancementManager.trigger(slotContext.entity(), "fragile_life");
      }
   }

   public void onUnequip(SlotContext slotContext, ItemStack newStack, ItemStack stack) {
   }

   public boolean canEquip(SlotContext slotContext, ItemStack stack) {
      if (!BenedictionSupport.isRingSlot(slotContext)) {
         return false;
      }
      LivingEntity livingEntity = slotContext.entity();
      if (RingUtil.isEquipRing(livingEntity) && livingEntity instanceof ServerPlayer serverPlayer) {
         serverPlayer.m_213846_(Component.m_237115_("message.ring_of_the_hundred_benedictions.same"));
         return false;
      } else {
         return true;
      }
   }

   public boolean canUnequip(SlotContext slotContext, ItemStack stack) {
      return slotContext.entity() instanceof Player player && player.m_7500_();
   }

   @NotNull
   public DropRule getDropRule(SlotContext slotContext, DamageSource source, int lootingLevel, boolean recentlyHit, ItemStack stack) {
      return DropRule.ALWAYS_KEEP;
   }

   public Multimap<Attribute, AttributeModifier> getAttributeModifiers(SlotContext slotContext, UUID uuid, ItemStack stack) {
      HashMultimap<Attribute, AttributeModifier> attributes = HashMultimap.create();
      AttributeModifier modifier = new AttributeModifier(
         UUID.fromString("3f2c4a78-91b5-4d3f-9e8a-7c6e5f1b2d4a"), "reducesHealth", 20.0, Operation.ADDITION
      );
      if (ModConfigManager.getConfig().enableFragileLife) {
         attributes.put(Attributes.f_22276_, modifier);
      }

      return attributes;
   }

   public List<Component> getSlotsTooltip(List<Component> tooltips, ItemStack stack) {
      return new ArrayList<>();
   }

   public void m_7373_(@NotNull ItemStack itemStack, @Nullable Level level, @NotNull List<Component> componentList, @NotNull TooltipFlag tooltipFlag) {
   }

   public List<Component> getAttributesTooltip(List<Component> tooltips, ItemStack stack) {
      return new ArrayList<>();
   }
}
