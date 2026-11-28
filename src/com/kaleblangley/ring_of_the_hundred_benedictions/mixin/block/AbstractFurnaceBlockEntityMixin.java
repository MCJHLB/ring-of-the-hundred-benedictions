package com.kaleblangley.ring_of_the_hundred_benedictions.mixin.block;

import com.kaleblangley.ring_of_the_hundred_benedictions.event.PlayerEvent;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = {AbstractFurnaceBlockEntity.class}, priority = 1100)
public abstract class AbstractFurnaceBlockEntityMixin {
   @Redirect(require = 0, 
      method = {"burn"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/item/crafting/Recipe;assemble(Lnet/minecraft/world/Container;Lnet/minecraft/core/RegistryAccess;)Lnet/minecraft/world/item/ItemStack;"
      )
   )
   private ItemStack ring_of_the_hundred_benedictions$terribleCook(Recipe recipe, Container container, RegistryAccess registryAccess) {
      ItemStack cookedMeal = recipe.m_5874_(container, registryAccess);
      AbstractFurnaceBlockEntity furnace = (AbstractFurnaceBlockEntity)(Object)this;
      Level level = furnace.m_58904_();
      return level != null && furnace.m_8020_(2).m_41619_() ? PlayerEvent.maybeConvertTerribleCook(level, furnace.m_58899_(), cookedMeal) : cookedMeal;
   }
}
