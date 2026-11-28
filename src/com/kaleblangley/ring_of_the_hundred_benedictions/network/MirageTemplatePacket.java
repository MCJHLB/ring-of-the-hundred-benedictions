package com.kaleblangley.ring_of_the_hundred_benedictions.network;

import com.kaleblangley.ring_of_the_hundred_benedictions.client.mirage.MirageClientManager;
import com.kaleblangley.ring_of_the_hundred_benedictions.mirage.MirageTemplateData;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent.Context;

public final class MirageTemplatePacket {
   private static final int POSITION_BITS = 21;
   private static final long POSITION_MASK = 2097151L;
   private final MirageTemplateData template;

   public MirageTemplatePacket(MirageTemplateData template) {
      this.template = template;
   }

   public MirageTemplateData template() {
      return this.template;
   }

   public static void encode(MirageTemplatePacket packet, FriendlyByteBuf buffer) {
      buffer.writeLong(packet.template.hash());
      buffer.m_130130_(packet.template.sizeX());
      buffer.m_130130_(packet.template.sizeY());
      buffer.m_130130_(packet.template.sizeZ());
      buffer.m_130130_(packet.template.palette().size());

      for (int stateId : packet.template.palette()) {
         buffer.m_130130_(stateId);
      }

      buffer.m_130130_(packet.template.blocks().size());

      for (MirageTemplateData.Block block : packet.template.blocks()) {
         buffer.writeLong(packPosition(block.x(), block.y(), block.z()));
         buffer.m_130130_(block.paletteIndex());
      }
   }

   public static MirageTemplatePacket decode(FriendlyByteBuf buffer) {
      long expectedHash = buffer.readLong();
      int sizeX = buffer.m_130242_();
      int sizeY = buffer.m_130242_();
      int sizeZ = buffer.m_130242_();
      int paletteSize = Math.min(buffer.m_130242_(), 16384);
      List<Integer> palette = new ArrayList<>(paletteSize);

      for (int index = 0; index < paletteSize; index++) {
         palette.add(buffer.m_130242_());
      }

      int blockCount = Math.min(buffer.m_130242_(), 65536);
      List<MirageTemplateData.Block> blocks = new ArrayList<>(blockCount);

      for (int index = 0; index < blockCount; index++) {
         long packedPosition = buffer.readLong();
         int paletteIndex = buffer.m_130242_();
         int x = unpackPosition(packedPosition, 0);
         int y = unpackPosition(packedPosition, 1);
         int z = unpackPosition(packedPosition, 2);
         if (paletteIndex >= 0 && paletteIndex < palette.size()) {
            blocks.add(new MirageTemplateData.Block(x, y, z, paletteIndex));
         }
      }

      MirageTemplateData template = new MirageTemplateData(sizeX, sizeY, sizeZ, palette, blocks);
      return template.hash() != expectedHash
         ? new MirageTemplatePacket(new MirageTemplateData(1, 1, 1, List.of(), List.of()))
         : new MirageTemplatePacket(template);
   }

   public static void handle(MirageTemplatePacket packet, Supplier<Context> contextSupplier) {
      Context context = contextSupplier.get();
      context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> MirageClientManager.receiveTemplate(packet.template)));
      context.setPacketHandled(true);
   }

   private static long packPosition(int x, int y, int z) {
      return (long)x & 2097151L | ((long)y & 2097151L) << 21 | ((long)z & 2097151L) << 42;
   }

   private static int unpackPosition(long packed, int axis) {
      int value = (int)(packed >> 21 * axis & 2097151L);
      int signBit = 1048576;
      return (value & signBit) == 0 ? value : value | -2097152;
   }
}
