package com.kaleblangley.ring_of_the_hundred_benedictions.client.advancement;

import com.kaleblangley.ring_of_the_hundred_benedictions.network.CurseAdvancementPacket;
import com.kaleblangley.ring_of_the_hundred_benedictions.network.ModNetwork;
import java.util.HashSet;
import java.util.Set;

public final class CurseAdvancementClient {
   private static final Set<String> REQUESTED = new HashSet<>();

   private CurseAdvancementClient() {
   }

   public static void request(String curseId) {
      if (REQUESTED.add(curseId)) {
         ModNetwork.CHANNEL.sendToServer(new CurseAdvancementPacket(curseId));
      }
   }

   public static void reset() {
      REQUESTED.clear();
   }
}
