package com.kaleblangley.ring_of_the_hundred_benedictions.client.lang;

import com.kaleblangley.ring_of_the_hundred_benedictions.RingOfTheHundredBenedictions;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;

/**
 * 语言同步：跟随游戏语言，并在游戏内切换语言后强制重载全部资源包，
 * 让所有模组的语言文件（含本模组）按新语言重新加载，避免切换语言后残留旧文案。
 */
@EventBusSubscriber(modid = "ring_of_the_hundred_benedictions", value = Dist.CLIENT, bus = Bus.FORGE)
public final class LanguageSyncClient {
   private static String lastLanguage = null;
   private static boolean initialized = false;

   private LanguageSyncClient() {
   }

   @SubscribeEvent
   public static void onClientTick(TickEvent.ClientTickEvent event) {
      if (event.phase != TickEvent.Phase.END) {
         return;
      }
      Minecraft mc = Minecraft.m_91087_();
      if (mc == null || mc.f_91066_ == null) {
         return;
      }
      String current = mc.f_91066_.f_92123_;
      if (current == null) {
         return;
      }
      if (!initialized) {
         initialized = true;
         lastLanguage = current;
         RingOfTheHundredBenedictions.LOGGER.info("[AHB] 检测到游戏语言 {}，本模组语言将自动跟随", current);
         return;
      }
      if (!current.equals(lastLanguage)) {
         lastLanguage = current;
         RingOfTheHundredBenedictions.LOGGER.info("[AHB] 游戏语言切换为 {}，正在重载全部模组语言", current);
         try {
            mc.m_91391_();
         } catch (Throwable throwable) {
            RingOfTheHundredBenedictions.LOGGER.warn("[AHB] 语言重载失败：{}", throwable.toString());
         }
      }
   }
}