package com.kaleblangley.ring_of_the_hundred_benedictions.mirage;

import java.util.List;

public final class MirageTemplateData {
   private final long hash;
   private final int sizeX;
   private final int sizeY;
   private final int sizeZ;
   private final List<Integer> palette;
   private final List<MirageTemplateData.Block> blocks;

   public MirageTemplateData(int sizeX, int sizeY, int sizeZ, List<Integer> palette, List<MirageTemplateData.Block> blocks) {
      this.sizeX = Math.max(1, sizeX);
      this.sizeY = Math.max(1, sizeY);
      this.sizeZ = Math.max(1, sizeZ);
      this.palette = List.copyOf(palette);
      this.blocks = List.copyOf(blocks);
      this.hash = this.calculateHash();
   }

   public long hash() {
      return this.hash;
   }

   public int sizeX() {
      return this.sizeX;
   }

   public int sizeY() {
      return this.sizeY;
   }

   public int sizeZ() {
      return this.sizeZ;
   }

   public List<Integer> palette() {
      return this.palette;
   }

   public List<MirageTemplateData.Block> blocks() {
      return this.blocks;
   }

   private long calculateHash() {
      long value = -3750763034362895579L;
      value = mix(value, (long)(Object)this.sizeX);
      value = mix(value, (long)(Object)this.sizeY);
      value = mix(value, (long)(Object)this.sizeZ);

      for (int stateId : this.palette) {
         value = mix(value, (long)stateId);
      }

      for (MirageTemplateData.Block block : this.blocks) {
         value = mix(value, (long)block.x());
         value = mix(value, (long)block.y());
         value = mix(value, (long)block.z());
         value = mix(value, (long)block.paletteIndex());
      }

      return value;
   }

   private static long mix(long value, long input) {
      value ^= input;
      value *= 1099511628211L;
      return Long.rotateLeft(value, 7);
   }

   public static record Block(int x, int y, int z, int paletteIndex) {
   }
}
