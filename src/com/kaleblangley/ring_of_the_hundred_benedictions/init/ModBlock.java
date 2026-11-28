package com.kaleblangley.ring_of_the_hundred_benedictions.init;

import com.kaleblangley.ring_of_the_hundred_benedictions.block.ExtinguishedTorchBlock;
import com.kaleblangley.ring_of_the_hundred_benedictions.block.ExtinguishedWallTorchBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.material.PushReaction;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModBlock {
   public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, "ring_of_the_hundred_benedictions");
   public static final RegistryObject<Block> EXTINGUISHED_TORCH = BLOCKS.register(
      "extinguished_torch",
      () -> new ExtinguishedTorchBlock(Properties.m_284310_().m_60910_().m_60966_().m_60918_(SoundType.f_56736_).m_278166_(PushReaction.DESTROY))
   );
   public static final RegistryObject<Block> EXTINGUISHED_WALL_TORCH = BLOCKS.register(
      "extinguished_wall_torch",
      () -> new ExtinguishedWallTorchBlock(
            Properties.m_284310_().m_60910_().m_60966_().m_60918_(SoundType.f_56736_).lootFrom(EXTINGUISHED_TORCH).m_278166_(PushReaction.DESTROY)
         )
   );
}
