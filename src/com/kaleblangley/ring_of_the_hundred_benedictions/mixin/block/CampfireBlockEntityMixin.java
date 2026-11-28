package com.kaleblangley.ring_of_the_hundred_benedictions.mixin.block;

import com.kaleblangley.ring_of_the_hundred_benedictions.event.PlayerEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.CampfireBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = {CampfireBlockEntity.class}, priority = 1100)
public class CampfireBlockEntityMixin {
   @Redirect(require = 0, 
      method = {"cookTick"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/Containers;dropItemStack(Lnet/minecraft/world/level/Level;DDDLnet/minecraft/world/item/ItemStack;)V"
      )
   )
   private static void ring_of_the_hundred_benedictions$terribleCook(Level level, double x, double y, double z, ItemStack result) {
      ItemStack converted = PlayerEvent.maybeConvertTerribleCook(level, BlockPos.m_274561_(x, y, z), result);
      Containers.m_18992_(level, x, y, z, converted);
   }
}
