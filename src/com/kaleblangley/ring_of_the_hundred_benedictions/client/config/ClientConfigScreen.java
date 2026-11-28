package com.kaleblangley.ring_of_the_hundred_benedictions.client.config;

import com.kaleblangley.ring_of_the_hundred_benedictions.config.ModConfig;
import me.shedaniel.autoconfig.AutoConfig;
import net.minecraft.client.gui.screens.Screen;
import net.minecraftforge.client.ConfigScreenHandler.ConfigScreenFactory;
import net.minecraftforge.fml.ModLoadingContext;

public final class ClientConfigScreen {
   private ClientConfigScreen() {
   }

   public static void register() {
      ModLoadingContext.get().registerExtensionPoint(ConfigScreenFactory.class, () -> new ConfigScreenFactory((mc, parent) -> getConfigScreen(parent)));
   }

   private static Screen getConfigScreen(Screen parent) {
      return (Screen)AutoConfig.getConfigScreen(ModConfig.class, parent).get();
   }
}
