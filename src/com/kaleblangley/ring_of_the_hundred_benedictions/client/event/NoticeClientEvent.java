package com.kaleblangley.ring_of_the_hundred_benedictions.client.event;

import com.kaleblangley.ring_of_the_hundred_benedictions.client.screen.NoticeScreen;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent.ClientTickEvent;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;

import java.io.File;

@EventBusSubscriber(
   modid = "ring_of_the_hundred_benedictions",
   bus = Bus.FORGE,
   value = {Dist.CLIENT}
)
public final class NoticeClientEvent {
   private NoticeClientEvent() {
   }

   @SubscribeEvent
   public static void onClientTick(ClientTickEvent event) {
      if (event.phase != Phase.END) {
         return;
      }
      Minecraft mc = Minecraft.m_91087_();
      if (mc.f_91074_ == null) {
         return;
      }
      if (mc.f_91080_ instanceof NoticeScreen) {
         return;
      }
      File flag = new File(mc.f_91069_, "ring_notice_shown.txt");
      if (!flag.exists()) {
         mc.m_91152_(new NoticeScreen());
      }
   }
}
