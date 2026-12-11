package com.kaleblangley.ring_of_the_hundred_benedictions.client.book;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

/**
 * 只在客户端加载：启动时就把章节 flag 注册成"未解锁"，
 * 让 Patchouli 在首次构建书内容时能查到这两个 flag，而不是当作未知 flag 丢章节。
 */
@EventBusSubscriber(modid = "ring_of_the_hundred_benedictions", value = Dist.CLIENT, bus = Bus.MOD)
public final class BookFlagRegistrar {
   private BookFlagRegistrar() {
   }

   @SubscribeEvent
   public static void onClientSetup(FMLClientSetupEvent event) {
      if (!ModList.get().isLoaded("patchouli")) {
         return;
      }
      try {
         PatchouliBridge.register(BookChapterGate.FLAG_BLESSINGS, BookChapterGate.FLAG_CURSES);
      } catch (Throwable ignored) {
      }
   }
}