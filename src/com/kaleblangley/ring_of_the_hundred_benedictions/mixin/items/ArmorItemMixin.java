package com.kaleblangley.ring_of_the_hundred_benedictions.mixin.items;

import com.kaleblangley.ring_of_the_hundred_benedictions.advancement.CurseAdvancementManager;
import com.kaleblangley.ring_of_the_hundred_benedictions.config.ModConfigManager;
import com.kaleblangley.ring_of_the_hundred_benedictions.util.RingUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = {ArmorItem.class}, priority = 1100)
public abstract class ArmorItemMixin {
   @Inject(
      method = {"use"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void ring_of_the_hundred_benedictions$lavishTasteUse(
      Level level, Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResultHolder<ItemStack>> cir
   ) {
      if (RingUtil.configAndRing(player, ModConfigManager.getConfig().enableLavishTaste)) {
         ItemStack stack = player.m_21120_(hand);
         if (!ring_of_the_hundred_benedictions$hasTrim(stack)) {
            cir.setReturnValue(InteractionResultHolder.m_19100_(stack));
            CurseAdvancementManager.trigger(player, "lavish_taste");
         }
      }
   }

   @Unique
   private static boolean ring_of_the_hundred_benedictions$hasTrim(ItemStack stack) {
      CompoundTag tag = stack.m_41783_();
      return tag != null && tag.m_128441_("Trim");
   }
}
