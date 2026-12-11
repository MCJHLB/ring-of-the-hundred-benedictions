package com.kaleblangley.ring_of_the_hundred_benedictions.client.book;

import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;
import net.minecraftforge.registries.ForgeRegistries;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;

/**
 * 启示录章节门控：佩戴神祝之戒解锁「神祝」章节，佩戴百咒之戒解锁「恶咒」章节。
 * Patchouli 的 flag 是进程内内存表，章节的 canAdd() 只在书内容构建时判定一次，
 * 所以状态变化后需要重载一次书内容；未安装 Patchouli 时整段逻辑不执行。
 */
@EventBusSubscriber(modid = "ring_of_the_hundred_benedictions", value = Dist.CLIENT, bus = Bus.FORGE)
public final class BookChapterGate {
   static final String FLAG_BLESSINGS = "ahb_chapter_blessings";
   static final String FLAG_CURSES = "ahb_chapter_curses";
   private static int tick;
   private static Boolean lastBlessings;
   private static Boolean lastCurses;

   private BookChapterGate() {
   }

   @SubscribeEvent
   public static void onClientTick(TickEvent.ClientTickEvent event) {
      if (event.phase != TickEvent.Phase.END) {
         return;
      }
      boolean hasPatchouli = ModList.get().isLoaded("patchouli");
      if (!hasPatchouli) {
         return;
      }

      int now = ++tick;
      if (now % 40 == 0) {
         BookProgressSync.sync();
      }
      if (now % 20 != 0) {
         return;
      }
      LocalPlayer player = Minecraft.m_91087_().f_91074_;
      if (player == null) {
         return;
      }
      boolean blessings = holdsRingOf(player, "ring_of_the_hundred_benedictions");
      boolean curses = holdsRingOf(player, "ring_of_the_hundred_curses");
      if (lastBlessings != null && lastBlessings == blessings && lastCurses == curses) {
         return;
      }
      lastBlessings = blessings;
      lastCurses = curses;
      PatchouliBridge.apply(FLAG_BLESSINGS, blessings, FLAG_CURSES, curses);
   }

   private static boolean holdsRingOf(LocalPlayer player, String namespace) {
      Optional<ICuriosItemHandler> curios = CuriosApi.getCuriosInventory(player).resolve();
      if (curios.isEmpty()) {
         return false;
      }
      var equipped = curios.get().getEquippedCurios();
      for (int slot = 0; slot < equipped.getSlots(); slot++) {
         ItemStack stack = equipped.getStackInSlot(slot);
         if (stack.m_41619_()) {
            continue;
         }
         ResourceLocation key = ForgeRegistries.ITEMS.getKey(stack.m_41720_());
         if (key != null && key.m_135827_().equals(namespace)) {
            return true;
         }
      }
      return false;
   }
}