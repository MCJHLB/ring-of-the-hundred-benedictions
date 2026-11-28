package com.kaleblangley.ring_of_the_hundred_benedictions.config;

import me.shedaniel.autoconfig.AutoConfig;

public class ModConfigManager {
   private static final ModConfig CONFIG = (ModConfig)AutoConfig.getConfigHolder(ModConfig.class).getConfig();

   public static ModConfig getConfig() {
      return CONFIG;
   }
}
