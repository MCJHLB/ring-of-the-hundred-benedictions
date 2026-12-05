package com.kaleblangley.ring_of_the_hundred_benedictions;

import com.kaleblangley.ring_of_the_hundred_benedictions.client.config.ClientConfigScreen;
import com.kaleblangley.ring_of_the_hundred_benedictions.config.ModConfig;
import com.kaleblangley.ring_of_the_hundred_benedictions.init.ModBlock;
import com.kaleblangley.ring_of_the_hundred_benedictions.init.ModEffect;
import com.kaleblangley.ring_of_the_hundred_benedictions.init.ModItem;
import com.kaleblangley.ring_of_the_hundred_benedictions.init.ModSound;
import com.kaleblangley.ring_of_the_hundred_benedictions.init.ModTab;
import com.kaleblangley.ring_of_the_hundred_benedictions.network.ModNetwork;
import me.shedaniel.autoconfig.AutoConfig;
import me.shedaniel.autoconfig.serializer.Toml4jConfigSerializer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod("ring_of_the_hundred_benedictions")
public class RingOfTheHundredBenedictions {
   public static final String MODID = "ring_of_the_hundred_benedictions";
   public static final Logger LOGGER = LoggerFactory.getLogger("ring_of_the_hundred_benedictions");

   public RingOfTheHundredBenedictions() {
      IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
      AutoConfig.register(ModConfig.class, Toml4jConfigSerializer::new);
      if (net.minecraftforge.fml.ModList.get().isLoaded("foodstats")) {
         LOGGER.warn("[AHB] 检测到 foodstats：两者的食物永久加成会重复叠加，已自动关闭「饕餮之力」");
         ModConfig config = AutoConfig.getConfigHolder(ModConfig.class).getConfig();
         if (config.enableTaotieMight) {
            config.enableTaotieMight = false;
            AutoConfig.getConfigHolder(ModConfig.class).save();
         }
      }
      DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> ClientConfigScreen::register);
      ModNetwork.register();
      ModBlock.BLOCKS.register(modEventBus);
      ModEffect.MOB_EFFECTS.register(modEventBus);
      ModItem.ITEMS.register(modEventBus);
      ModSound.SOUND_EVENTS.register(modEventBus);
      ModTab.TAB.register(modEventBus);
   }
}
