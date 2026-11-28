package com.kaleblangley.ring_of_the_hundred_benedictions.init;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class ModTab {
   public static final DeferredRegister<CreativeModeTab> TAB = DeferredRegister.create(Registries.f_279569_, "ring_of_the_hundred_benedictions");
   public static final RegistryObject<CreativeModeTab> CURSED_RING_TAB = TAB.register(
      "cursed_ring_tab",
      () -> CreativeModeTab.builder()
            .withTabsBefore(new ResourceKey[]{CreativeModeTabs.f_256797_})
            .m_257941_(((Item)ModItem.RING.get()).m_41466_())
            .m_257737_(() -> ((Item)ModItem.RING.get()).m_7968_())
            .m_257501_((parameters, output) -> {
               output.m_246326_((ItemLike)ModItem.RING.get());
            })
            .m_257652_()
   );
}
