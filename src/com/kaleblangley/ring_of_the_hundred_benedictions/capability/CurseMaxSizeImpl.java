package com.kaleblangley.ring_of_the_hundred_benedictions.capability;

import net.minecraft.nbt.CompoundTag;
import net.minecraftforge.common.util.INBTSerializable;

public class CurseMaxSizeImpl implements ICurseMaxSize, INBTSerializable<CompoundTag> {
   private int curseMaxSize = 0;

   @Override
   public int getCurseMaxSize() {
      return this.curseMaxSize;
   }

   @Override
   public void setCurseMaxSize(int curseMaxSize) {
      this.curseMaxSize = curseMaxSize;
   }

   public CompoundTag serializeNBT() {
      CompoundTag sizeTag = new CompoundTag();
      sizeTag.m_128405_("ring_of_the_hundred_benedictions:maxSize", this.curseMaxSize);
      return sizeTag;
   }

   public void deserializeNBT(CompoundTag nbt) {
      this.curseMaxSize = nbt.m_128451_("ring_of_the_hundred_benedictions:maxSize");
   }
}
