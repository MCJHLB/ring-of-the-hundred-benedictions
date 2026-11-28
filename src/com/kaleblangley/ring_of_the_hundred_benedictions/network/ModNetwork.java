package com.kaleblangley.ring_of_the_hundred_benedictions.network;

import java.util.Optional;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

public final class ModNetwork {
   private static final String PROTOCOL_VERSION = "1";
   public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
      new ResourceLocation("ring_of_the_hundred_benedictions", "main"), () -> "1", "1"::equals, "1"::equals
   );
   private static int nextMessageId;

   private ModNetwork() {
   }

   public static void register() {
      CHANNEL.registerMessage(
         nextMessageId++,
         MirageTemplatePacket.class,
         MirageTemplatePacket::encode,
         MirageTemplatePacket::decode,
         MirageTemplatePacket::handle,
         Optional.of(NetworkDirection.PLAY_TO_CLIENT)
      );
      CHANNEL.registerMessage(
         nextMessageId++,
         MirageInstancePacket.class,
         MirageInstancePacket::encode,
         MirageInstancePacket::decode,
         MirageInstancePacket::handle,
         Optional.of(NetworkDirection.PLAY_TO_CLIENT)
      );
      CHANNEL.registerMessage(
         nextMessageId++,
         CurseAdvancementPacket.class,
         CurseAdvancementPacket::encode,
         CurseAdvancementPacket::decode,
         CurseAdvancementPacket::handle,
         Optional.of(NetworkDirection.PLAY_TO_SERVER)
      );
   }
}
