package com.kaleblangley.ring_of_the_hundred_benedictions.client.screen;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import java.io.File;

public class NoticeScreen extends Screen {
   private static final String[] LINES = {
      "§6§l神祝之戒 · 使用声明",
      "",
      "§7本模组允许一切免费整合包使用。",
      "§7若有非免费整合包（整合包作者未在任何地方注明",
      "§7“该整合包免费”、“若你是购买获得，你被骗了”等话语）",
      "§7使用本模组，欢迎举报。",
      "",
      "§7举报网址：§f（待补充，暂时留空）",
      "",
      "§7现作者：M_JLB（与 MC 百科中发布本模组之人为同一人）",
      "§7原作：Ring of the Hundred Curses，原作者 KalebLangly",
      "§7许可证：GPL-3.0（见包内 LICENSE）",
      "",
      "§e【关闭】"
   };

   public NoticeScreen() {
      super(Component.m_237115_("notice.ring_of_the_hundred_benedictions.title"));
   }

   @Override
   protected void m_7856_() {
   }

   @Override
   public void m_88315_(GuiGraphics g, int mx, int my, float pt) {
      super.m_88315_(g, mx, my, pt);
      int y = 48;
      for (String line : this.LINES) {
         g.m_280653_(this.f_96547_, Component.m_237115_(line), 24, y, 0xFFFFFF);
         y += 15;
      }
   }

   @Override
   public boolean m_7933_(int x, int y, int button) {
      this.closeNotice();
      return true;
   }

   @Override
   public void m_7379_() {
      this.closeNotice();
   }

   private void closeNotice() {
      try {
         File flag = new File(Minecraft.m_91087_().f_91069_, "ring_notice_shown.txt");
         if (!flag.exists()) {
            flag.createNewFile();
         }
      } catch (Exception ignored) {
      }
      Minecraft.m_91087_().m_91152_(null);
   }
}
