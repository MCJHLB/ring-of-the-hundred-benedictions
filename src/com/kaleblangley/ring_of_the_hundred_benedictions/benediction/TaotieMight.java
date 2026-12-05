package com.kaleblangley.ring_of_the_hundred_benedictions.benediction;

import com.kaleblangley.ring_of_the_hundred_benedictions.RingOfTheHundredBenedictions;
import com.kaleblangley.ring_of_the_hundred_benedictions.advancement.CurseAdvancementManager;
import com.kaleblangley.ring_of_the_hundred_benedictions.api.event.EatEvent;
import com.kaleblangley.ring_of_the_hundred_benedictions.config.ModConfig;
import com.kaleblangley.ring_of_the_hundred_benedictions.config.ModConfigManager;
import com.kaleblangley.ring_of_the_hundred_benedictions.util.RingUtil;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.event.TickEvent.PlayerTickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * 第 101 个神祝：饕餮之力。
 * 功能移植自同版本整合包内的 foodstats（食物增强）：吃下越多种类的食物，
 * 累积的“饱食见识”越多，永久获得最大生命、护甲与攻击力加成。
 * 进度保存在玩家持久化数据里，摘下戒指后加成暂时失效，重新戴上即可恢复。
 */
@EventBusSubscriber(
   modid = RingOfTheHundredBenedictions.MODID,
   bus = Bus.FORGE
)
public final class TaotieMight {
   public static final String ID = "taotie_might";
   private static final String NBT_EATEN = "AHB_TaotieEaten";
   private static final String NBT_APPLIED = "AHB_TaotieApplied";
   private static final UUID HEALTH_MODIFIER = UUID.fromString("b1a5e0c2-3f4d-4c7b-9a11-6d2f8e0c5a71");
   private static final UUID ARMOR_MODIFIER = UUID.fromString("c2b6f1d3-4a5e-4d8c-8b22-7e3a9f1d6b82");
   private static final UUID ATTACK_MODIFIER = UUID.fromString("d3c7a2e4-5b6f-4e9d-9c33-8f4b0a2e7c93");

   private TaotieMight() {
   }

   @SubscribeEvent
   public static void onEat(EatEvent event) {
      if (!(event.getEntity() instanceof ServerPlayer player)) {
         return;
      }
      if (!RingUtil.configAndRing(player, ModConfigManager.getConfig().enableTaotieMight)) {
         return;
      }
      ResourceLocation foodId = ForgeRegistries.ITEMS.getKey(event.getItem());
      if (foodId == null) {
         return;
      }
      CompoundTag data = player.getPersistentData();
      String eaten = data.m_128461_(NBT_EATEN);
      String key = foodId.toString();
      if (("|" + eaten + "|").contains("|" + key + "|")) {
         recompute(player);
         return;
      }
      String updated = eaten.isEmpty() ? key : eaten + "|" + key;
      int before = stacksOf(eaten);
      int after = stacksOf(updated);
      data.m_128359_(NBT_EATEN, updated);
      recompute(player);
      if (after > before) {
         player.m_213846_(Component.m_237115_("message.ring_of_the_hundred_benedictions.taotie"));
         CurseAdvancementManager.trigger(player, ID);
      }
   }

   @SubscribeEvent
   public static void onPlayerTick(PlayerTickEvent event) {
      if (event.phase != Phase.END || !(event.player instanceof ServerPlayer player)) {
         return;
      }
      if (player.f_19797_ % 40 != 0) {
         return;
      }
      recompute(player);
   }

   private static int stacksOf(String eaten) {
      if (eaten == null || eaten.isEmpty()) {
         return 0;
      }
      ModConfig config = ModConfigManager.getConfig();
      int perBonus = Math.max(1, config.taotieUniqueFoodsPerBonus);
      int uniqueFoods = eaten.split("\\|").length;
      return Math.min(Math.max(0, config.taotieMaxStacks), uniqueFoods / perBonus);
   }

   private static void recompute(Player player) {
      ModConfig config = ModConfigManager.getConfig();
      CompoundTag data = player.getPersistentData();
      boolean active = RingUtil.configAndRing(player, config.enableTaotieMight);
      int desired = active ? stacksOf(data.m_128461_(NBT_EATEN)) : 0;
      if (desired == data.m_128451_(NBT_APPLIED)) {
         return;
      }
      updateModifier(player.m_21051_(Attributes.f_22276_), HEALTH_MODIFIER, "taotie_health", desired, config.taotieHealthBonus);
      updateModifier(player.m_21051_(Attributes.f_22281_), ATTACK_MODIFIER, "taotie_attack", desired, config.taotieAttackBonus);
      Attribute armor = ForgeRegistries.ATTRIBUTES.getValue(new ResourceLocation("minecraft", "generic.armor"));
      if (armor != null) {
         updateModifier(player.m_21051_(armor), ARMOR_MODIFIER, "taotie_armor", desired, config.taotieArmorBonus);
      }
      data.m_128405_(NBT_APPLIED, desired);
      if (player.m_21223_() > player.m_21233_()) {
         player.m_21153_(player.m_21233_());
      }
   }

   private static void updateModifier(AttributeInstance attribute, UUID id, String name, int stacks, double perStack) {
      if (attribute == null) {
         return;
      }
      if (attribute.m_22111_(id) != null) {
         attribute.m_22120_(id);
      }
      if (stacks <= 0 || perStack == 0.0) {
         return;
      }
      attribute.m_22118_(new AttributeModifier(id, name, perStack * (double)stacks, Operation.ADDITION));
   }
}