package com.kaleblangley.ring_of_the_hundred_benedictions.util;

import com.kaleblangley.ring_of_the_hundred_benedictions.capability.CurseMaxSizeProvider;
import com.kaleblangley.ring_of_the_hundred_benedictions.config.ModConfigManager;
import com.kaleblangley.ring_of_the_hundred_benedictions.init.ModItem;
import com.kaleblangley.ring_of_the_hundred_benedictions.item.CursedRing;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.registries.ForgeRegistries;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;

public class RingUtil {
   public static boolean configAndRing(LivingEntity livingEntity, boolean config) {
      return isEquipRing(livingEntity) && config;
   }

   public static boolean configAndRing(Item item, boolean config) {
      return isRing(item) && config;
   }

   public static boolean configAndRing(ItemStack itemStack, boolean config) {
      return isRing(itemStack) && config;
   }

   public static boolean isEquipRing(LivingEntity livingEntity) {
      Optional<ICuriosItemHandler> curiosInventory = CuriosApi.getCuriosInventory(livingEntity).resolve();
      boolean blessed = curiosInventory.<Boolean>map(iCuriosItemHandler -> iCuriosItemHandler.isEquipped((Item)ModItem.RING.get())).orElse(false);
      if (!blessed) {
         return false;
      }

      return !hasRivalRing(curiosInventory.orElse(null));
   }

   private static boolean hasRivalRing(ICuriosItemHandler handler) {
      if (handler == null) {
         return false;
      }

      var equipped = handler.getEquippedCurios();
      for (int slot = 0; slot < equipped.getSlots(); slot++) {
         ItemStack stack = equipped.getStackInSlot(slot);
         if (!stack.m_41619_()) {
            ResourceLocation key = ForgeRegistries.ITEMS.getKey(stack.m_41720_());
            if (key != null && key.m_135827_().equals("ring_of_the_hundred_curses")) {
               return true;
            }
         }
      }

      return false;
   }

   public static boolean isRing(Item item) {
      return item instanceof CursedRing;
   }

   public static boolean isRing(ItemStack itemStack) {
      return isRing(itemStack.m_41720_());
   }

   public static boolean isInWaterOrAtSurface(Player player) {
      if (player.m_20072_()) {
         return true;
      } else {
         Level level = player.m_9236_();
         BlockPos feetPos = BlockPos.m_274561_(player.m_20185_(), player.m_20186_() - 0.05, player.m_20189_());
         if (!level.m_8055_(feetPos).m_60812_(level, feetPos).m_83281_()) {
            return false;
         } else {
            FluidState feetFluid = level.m_6425_(feetPos);
            if (feetFluid.m_205070_(FluidTags.f_13131_)) {
               return true;
            } else {
               BlockPos belowPos = feetPos.m_7495_();
               FluidState belowFluid = level.m_6425_(belowPos);
               if (!belowFluid.m_205070_(FluidTags.f_13131_)) {
                  return false;
               } else {
                  double surfaceY = (double)((float)belowPos.m_123342_() + belowFluid.m_76155_(level, belowPos));
                  double distanceFromSurface = player.m_20186_() - surfaceY;
                  return distanceFromSurface >= -0.1 && distanceFromSurface <= 1.0;
               }
            }
         }
      }
   }

   public static void backpackLimitSizeModify(LivingEntity livingEntity, ItemStack itemStack) {
      if (configAndRing(livingEntity, ModConfigManager.getConfig().enableBackpackLimit)) {
         setCurseMaxSizeCapability(itemStack, Math.max(64, Math.min(1024, ModConfigManager.getConfig().maxStackSize)));
      } else {
         setCurseMaxSizeCapability(itemStack, 0);
      }
   }

   public static void setCurseMaxSizeCapability(ItemStack itemStack, int size) {
      itemStack.getCapability(CurseMaxSizeProvider.CURSE_MAX_SIZE).ifPresent(iCurseMaxSize -> iCurseMaxSize.setCurseMaxSize(size));
   }
}
