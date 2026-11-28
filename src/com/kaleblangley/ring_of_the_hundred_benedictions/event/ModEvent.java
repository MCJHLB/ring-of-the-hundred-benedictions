package com.kaleblangley.ring_of_the_hundred_benedictions.event;

import com.kaleblangley.ring_of_the_hundred_benedictions.capability.ICurseMaxSize;
import com.kaleblangley.ring_of_the_hundred_benedictions.capability.ICustomsClearance;
import com.kaleblangley.ring_of_the_hundred_benedictions.config.ModConfigManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;
import net.minecraftforge.event.entity.EntityAttributeModificationEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;
import net.minecraftforge.registries.ForgeRegistries;

@EventBusSubscriber(
   modid = "ring_of_the_hundred_benedictions",
   bus = Bus.MOD
)
public class ModEvent {
   @SubscribeEvent
   public static void registerCapabilities(RegisterCapabilitiesEvent event) {
      event.register(ICurseMaxSize.class);
      event.register(ICustomsClearance.class);
   }

   @SubscribeEvent
   public static void addAttribute(EntityAttributeModificationEvent event) {
      event.getTypes().forEach(entityType -> {
         if (!event.has(entityType, Attributes.f_22281_)) {
            event.add(entityType, Attributes.f_22281_, 1.0);
         }

         ResourceLocation entityId = ForgeRegistries.ENTITY_TYPES.getKey(entityType);
         if (entityId != null) {
            Double followRange = findConfiguredFollowRange(entityId.toString());
            if (followRange != null) {
               event.add(entityType, Attributes.f_22277_, followRange);
            }
         }
      });
   }

   private static Double findConfiguredFollowRange(String entityId) {
      for (String entry : ModConfigManager.getConfig().entityFollowRange) {
         if (entry != null) {
            String[] parts = entry.split("=", 2);
            if (parts.length == 2 && entityId.equals(parts[0].trim())) {
               try {
                  double range = Double.parseDouble(parts[1].trim());
                  if (Double.isFinite(range) && range >= 0.0) {
                     return range;
                  }
               } catch (NumberFormatException var8) {
               }
            }
         }
      }

      return null;
   }
}
