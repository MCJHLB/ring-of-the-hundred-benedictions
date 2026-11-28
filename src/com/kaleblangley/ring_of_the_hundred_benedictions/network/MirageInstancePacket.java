package com.kaleblangley.ring_of_the_hundred_benedictions.network;

import com.kaleblangley.ring_of_the_hundred_benedictions.client.mirage.MirageClientManager;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent.Context;

public final class MirageInstancePacket {
   private final long instanceId;
   private final long templateHash;
   private final BlockPos origin;
   private final int rotation;
   private final int duration;
   private final int retreatCount;
   private final boolean dissolving;
   private final boolean remove;

   public MirageInstancePacket(
      long instanceId, long templateHash, BlockPos origin, int rotation, int duration, int retreatCount, boolean dissolving, boolean remove
   ) {
      this.instanceId = instanceId;
      this.templateHash = templateHash;
      this.origin = origin;
      this.rotation = rotation;
      this.duration = duration;
      this.retreatCount = retreatCount;
      this.dissolving = dissolving;
      this.remove = remove;
   }

   public long instanceId() {
      return this.instanceId;
   }

   public long templateHash() {
      return this.templateHash;
   }

   public BlockPos origin() {
      return this.origin;
   }

   public int rotation() {
      return this.rotation;
   }

   public int duration() {
      return this.duration;
   }

   public int retreatCount() {
      return this.retreatCount;
   }

   public boolean dissolving() {
      return this.dissolving;
   }

   public boolean remove() {
      return this.remove;
   }

   public static void encode(MirageInstancePacket packet, FriendlyByteBuf buffer) {
      buffer.writeLong(packet.instanceId);
      buffer.writeLong(packet.templateHash);
      buffer.m_130064_(packet.origin);
      buffer.m_130130_(packet.rotation);
      buffer.m_130130_(packet.duration);
      buffer.m_130130_(packet.retreatCount);
      buffer.writeBoolean(packet.dissolving);
      buffer.writeBoolean(packet.remove);
   }

   public static MirageInstancePacket decode(FriendlyByteBuf buffer) {
      return new MirageInstancePacket(
         buffer.readLong(),
         buffer.readLong(),
         buffer.m_130135_(),
         buffer.m_130242_(),
         buffer.m_130242_(),
         buffer.m_130242_(),
         buffer.readBoolean(),
         buffer.readBoolean()
      );
   }

   public static void handle(MirageInstancePacket packet, Supplier<Context> contextSupplier) {
      Context context = contextSupplier.get();
      context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> MirageClientManager.receiveInstance(packet)));
      context.setPacketHandled(true);
   }
}
