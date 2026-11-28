package com.kaleblangley.ring_of_the_hundred_benedictions.init;

import com.kaleblangley.ring_of_the_hundred_benedictions.item.CursedRing;
import net.minecraft.core.Direction;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.StandingAndWallBlockItem;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModItem {
   public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, "ring_of_the_hundred_benedictions");
   public static final RegistryObject<Item> RING = ITEMS.register("ring_of_the_hundred_benedictions", CursedRing::new);
   public static final RegistryObject<Item> EXTINGUISHED_TORCH = ITEMS.register(
      "extinguished_torch",
      () -> new StandingAndWallBlockItem(
            (Block)ModBlock.EXTINGUISHED_TORCH.get(), (Block)ModBlock.EXTINGUISHED_WALL_TORCH.get(), new Properties(), Direction.DOWN
         )
   );
}
