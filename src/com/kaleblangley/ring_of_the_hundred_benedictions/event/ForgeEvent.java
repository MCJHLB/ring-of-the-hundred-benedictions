package com.kaleblangley.ring_of_the_hundred_benedictions.event;

import com.kaleblangley.ring_of_the_hundred_benedictions.capability.CurseMaxSizeProvider;
import com.kaleblangley.ring_of_the_hundred_benedictions.capability.CustomsClearanceProvider;
import com.kaleblangley.ring_of_the_hundred_benedictions.init.ModItem;
import com.kaleblangley.ring_of_the_hundred_benedictions.item.CursedRing;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;

@EventBusSubscriber(
   modid = "ring_of_the_hundred_benedictions",
   bus = Bus.FORGE
)
public class ForgeEvent {
   @SubscribeEvent
   public static void giveFirstRing(PlayerLoggedInEvent event) {
      if (event.getEntity() instanceof ServerPlayer player) {
         if (!player.getPersistentData().m_128471_("FirstRingGiven")) {
            ItemStack ring = new ItemStack((ItemLike)ModItem.RING.get());
            if (!player.m_36356_(ring) && !ring.m_41619_()) {
               player.m_36176_(ring, false);
            }

            player.getPersistentData().m_128379_("FirstRingGiven", true);
         }
      }
   }

   @SubscribeEvent
   public static void attachCapability(AttachCapabilitiesEvent<ItemStack> event) {
      event.addCapability(new ResourceLocation("ring_of_the_hundred_benedictions", "curse_max_size"), new CurseMaxSizeProvider());
   }

   @SubscribeEvent
   public static void attachPlayerCapability(AttachCapabilitiesEvent<Entity> event) {
      if (event.getObject() instanceof Player) {
         event.addCapability(new ResourceLocation("ring_of_the_hundred_benedictions", "customs_clearance"), new CustomsClearanceProvider());
      }
   }

   @SubscribeEvent(
      priority = EventPriority.LOW
   )
   public static void ringTooltip(ItemTooltipEvent event) {
      List<Component> toolTips = event.getToolTip();
      MutableComponent slot = Component.m_237115_("curios.tooltip.slot").m_130940_(ChatFormatting.GOLD);
      MutableComponent identifier = Component.m_237115_("curios.identifier.ring").m_130940_(ChatFormatting.YELLOW);
      if (event.getItemStack().m_41720_() instanceof CursedRing) {
         toolTips.add(Component.m_237115_("message.ring_of_the_hundred_benedictions.description_1"));
         toolTips.add(slot.m_130946_(" ").m_7220_(identifier));
      }
   }
}
