package com.kaleblangley.ring_of_the_hundred_benedictions.capability;

import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.INBTSerializable;
import net.minecraftforge.common.util.LazyOptional;
import org.jetbrains.annotations.NotNull;

public class CurseMaxSizeProvider implements ICapabilityProvider, INBTSerializable<CompoundTag> {
   public static final Capability<ICurseMaxSize> CURSE_MAX_SIZE = CapabilityManager.get(new CapabilityToken<ICurseMaxSize>() {
   });
   private final CurseMaxSizeImpl instance = new CurseMaxSizeImpl();
   private final LazyOptional<ICurseMaxSize> optional = LazyOptional.of(() -> this.instance);

   @NotNull
   public <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, Direction side) {
      return cap == CURSE_MAX_SIZE ? this.optional.cast() : LazyOptional.empty();
   }

   public CompoundTag serializeNBT() {
      return this.instance.serializeNBT();
   }

   public void deserializeNBT(CompoundTag tag) {
      this.instance.deserializeNBT(tag);
   }
}
