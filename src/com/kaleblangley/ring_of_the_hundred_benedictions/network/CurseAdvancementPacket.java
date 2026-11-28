package com.kaleblangley.ring_of_the_hundred_benedictions.network;

import com.kaleblangley.ring_of_the_hundred_benedictions.advancement.CurseAdvancementManager;
import com.kaleblangley.ring_of_the_hundred_benedictions.util.RingUtil;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent.Context;

public final class CurseAdvancementPacket {
   private final String curseId;

   public CurseAdvancementPacket(String curseId) {
      this.curseId = curseId;
   }

   public static void encode(CurseAdvancementPacket packet, FriendlyByteBuf buffer) {
      buffer.m_130072_(packet.curseId, 64);
   }

   public static CurseAdvancementPacket decode(FriendlyByteBuf buffer) {
      return new CurseAdvancementPacket(buffer.m_130136_(64));
   }

   public static void handle(CurseAdvancementPacket packet, Supplier<Context> contextSupplier) {
      Context context = contextSupplier.get();
      ServerPlayer player = context.getSender();
      if (player != null) {
         context.enqueueWork(() -> {
            if (CurseAdvancementManager.isEnabled(packet.curseId) && RingUtil.isEquipRing(player) && CurseAdvancementManager.isKnownCurse(packet.curseId)) {
               CurseAdvancementManager.award(player, packet.curseId);
            }
         });
      }

      context.setPacketHandled(true);
   }
}
