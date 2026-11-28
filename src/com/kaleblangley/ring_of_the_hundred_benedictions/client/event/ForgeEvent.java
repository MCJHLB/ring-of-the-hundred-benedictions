package com.kaleblangley.ring_of_the_hundred_benedictions.client.event;

import com.kaleblangley.ring_of_the_hundred_benedictions.client.advancement.CurseAdvancementClient;
import com.kaleblangley.ring_of_the_hundred_benedictions.config.ModConfigManager;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent.LoggingIn;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent.LoggingOut;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;

@EventBusSubscriber(
   modid = "ring_of_the_hundred_benedictions",
   bus = Bus.FORGE,
   value = {Dist.CLIENT}
)
public class ForgeEvent {
   @SubscribeEvent
   public static void resetCurseAdvancementRequests(LoggingIn event) {
      CurseAdvancementClient.reset();
   }

   @SubscribeEvent
   public static void clearCurseAdvancementRequests(LoggingOut event) {
      CurseAdvancementClient.reset();
   }

   @SubscribeEvent
   public static void rottingHungerTooltip(ItemTooltipEvent event) {
      ItemStack stack = event.getItemStack();
      if (ModConfigManager.getConfig().enableRottingHunger && stack.m_41614_() && !stack.m_150930_(Items.f_42583_)) {
         CompoundTag tag = stack.m_41783_();
         if (tag != null && tag.m_128441_("RotHungerTick")) {
            long startTime = tag.m_128454_("RotHungerTick");
            ClientLevel clientLevel = Minecraft.m_91087_().f_91073_;
            if (clientLevel != null) {
               long gameTime = clientLevel.m_46467_();
               int expireTime = ModConfigManager.getConfig().rottingHungerExpireTime;
               long remaining = (long)expireTime - (gameTime - startTime);
               if (remaining < 0L) {
                  remaining = 0L;
               }

               int totalSeconds = (int)(remaining / 20L);
               int minutes = totalSeconds / 60;
               int seconds = totalSeconds % 60;
               String timeStr = String.format("%02d:%02d", minutes, seconds);
               float ratio = (float)remaining / (float)expireTime;
               ChatFormatting color;
               if (ratio > 0.5F) {
                  color = ChatFormatting.GREEN;
               } else if (ratio > 0.2F) {
                  color = ChatFormatting.YELLOW;
               } else {
                  color = ChatFormatting.RED;
               }

               List<Component> toolTips = event.getToolTip();
               toolTips.add(
                  Component.m_237110_("message.ring_of_the_hundred_benedictions.freshness", new Object[]{Component.m_237113_(timeStr).m_130940_(color)})
               );
            }
         }
      }
   }
}
