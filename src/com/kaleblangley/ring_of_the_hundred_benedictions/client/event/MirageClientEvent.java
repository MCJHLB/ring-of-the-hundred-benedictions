package com.kaleblangley.ring_of_the_hundred_benedictions.client.event;

import com.kaleblangley.ring_of_the_hundred_benedictions.client.mirage.MirageClientManager;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.TickEvent.ClientTickEvent;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;

@EventBusSubscriber(
   modid = "ring_of_the_hundred_benedictions",
   bus = Bus.FORGE,
   value = {Dist.CLIENT}
)
public final class MirageClientEvent {
   private MirageClientEvent() {
   }

   @SubscribeEvent
   public static void onClientTick(ClientTickEvent event) {
      if (event.phase == Phase.END) {
         MirageClientManager.tick();
      }
   }

   @SubscribeEvent
   public static void onRenderLevel(RenderLevelStageEvent event) {
      MirageClientManager.render(event);
   }
}
