package com.kaleblangley.ring_of_the_hundred_benedictions.mixin.inventory;

import com.kaleblangley.ring_of_the_hundred_benedictions.advancement.CurseAdvancementManager;
import com.kaleblangley.ring_of_the_hundred_benedictions.config.ModConfigManager;
import com.kaleblangley.ring_of_the_hundred_benedictions.util.RingUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(priority = 1100, 
   targets = {"net.minecraft.world.inventory.InventoryMenu$1"}
)
public abstract class InventoryArmorSlotMixin {
   @Redirect(require = 0, 
      method = {"mayPlace"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/item/ItemStack;canEquip(Lnet/minecraft/world/entity/EquipmentSlot;Lnet/minecraft/world/entity/Entity;)Z",
         remap = false
      )
   )
   private boolean ring_of_the_hundred_benedictions$preventUntrimmedArmor(ItemStack stack, EquipmentSlot equipmentSlot, Entity entity) {
      if (entity instanceof Player player
         && stack.m_41720_() instanceof ArmorItem
         && RingUtil.configAndRing(player, ModConfigManager.getConfig().enableLavishTaste)
         && false) {
         CurseAdvancementManager.trigger(player, "lavish_taste");
         return false;
      }

      return stack.canEquip(equipmentSlot, entity);
   }

   @Unique
   private static boolean ring_of_the_hundred_benedictions$hasTrim(ItemStack stack) {
      CompoundTag tag = stack.m_41783_();
      return tag != null && tag.m_128441_("Trim");
   }
}
