package com.kaleblangley.ring_of_the_hundred_benedictions.util;

import com.kaleblangley.ring_of_the_hundred_benedictions.advancement.CurseAdvancementManager;
import com.kaleblangley.ring_of_the_hundred_benedictions.config.ModConfigManager;
import com.kaleblangley.ring_of_the_hundred_benedictions.init.ModItem;
import java.util.List;
import java.util.UUID;
import net.minecraft.advancements.Advancement;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.registries.ForgeRegistries;
import top.theillusivec4.curios.api.SlotContext;

/**
 * 2.1.0 新增机制集中实现：槽位限制、神祝触发门槛、效果回收、怪物减速、传送门缓降清理、初始装备。
 */
public final class BenedictionSupport {
   public static final String RING_SLOT = "ring";
   private static final UUID SLOW_HOSTILE_UUID = UUID.fromString("8a1f3c52-4d77-4bb1-9c2e-1f0d5b7a9c31");
   private static final String STARTER_TAG = "AhbStarterGiven";

   private BenedictionSupport() {
   }

   /** 只允许放进戒指槽 */
   public static boolean isRingSlot(SlotContext slotContext) {
      return slotContext != null && RING_SLOT.equals(slotContext.identifier());
   }

   /** 成就对象缓存：避免每 tick 都构造 ResourceLocation 并查注册表（省内存也省 CPU） */
   private static final java.util.Map<String, Advancement> ADVANCEMENT_CACHE = new java.util.concurrent.ConcurrentHashMap<>();

   private static Advancement advancement(ServerPlayer player, String id) {
      Advancement cached = ADVANCEMENT_CACHE.get(id);
      if (cached != null) {
         return cached;
      }
      Advancement found = player.f_8924_.m_129889_().m_136041_(
         new ResourceLocation("ring_of_the_hundred_benedictions", "benedictions/" + id)
      );
      if (found != null) {
         ADVANCEMENT_CACHE.put(id, found);
      }
      return found;
   }

   /** 该神祝是否已触发（成就已完成） */
   public static boolean isUnlocked(LivingEntity entity, String id) {
      if (!(entity instanceof ServerPlayer player)) {
         return false;
      }
      Advancement advancement = advancement(player, id);
      return advancement != null && player.m_8960_().m_135996_(advancement).m_8193_();
   }

   /** 未触发则不计入生效；未安装对应成就时按已解锁处理，避免旧存档失效 */
   public static boolean isGateOpen(LivingEntity entity, String id) {
      if (!(entity instanceof ServerPlayer player)) {
         return false;
      }
      Advancement advancement = advancement(player, id);
      if (advancement == null) {
         return true;
      }
      return player.m_8960_().m_135996_(advancement).m_8193_();
   }

   /** 服务器重载（/reload、换存档）时清空缓存，避免拿到失效对象 */
   public static void clearCaches() {
      ADVANCEMENT_CACHE.clear();
   }

   /** 回收本模组授予的药水效果，避免摘下戒指后残留 */
   public static void clearGrantedEffects(LivingEntity entity) {
      if (entity == null || entity.m_9236_().f_46443_) {
         return;
      }
      MobEffect[] granted = new MobEffect[]{
         MobEffects.f_19614_, // 发光
         MobEffects.f_19613_, // 抗性提升
         MobEffects.f_19612_, // 生命恢复
         MobEffects.f_19611_, // 伤害吸收
         MobEffects.f_19610_, // 力量
         MobEffects.f_19618_, // 缓降
         MobEffects.f_19600_  // 饱和
      };
      for (MobEffect effect : granted) {
         if (effect != null) {
            entity.m_21195_(effect);
         }
      }
   }

   /** 敌对生物与对自己有仇恨的中立生物移动速度下降；离开范围或条件失效后自动恢复 */
   public static void tickSlowHostiles(Player player) {
      Level level = player.m_9236_();
      if (level.f_46443_) {
         return;
      }
      boolean active = RingUtil.isEquipRing(player) && ModConfigManager.getConfig().enableWorldAgainst;
      double range = 16.0;
      AABB box = player.m_20191_().m_82400_(range * 2.0);
      for (Mob mob : level.m_6443_(Mob.class, box, mob -> mob.m_6084_())) {
         boolean shouldSlow = active
            && mob.m_20270_(player) <= range
            && (mob instanceof Enemy || mob.m_5448_() == player);
         AttributeInstance speed = mob.m_21051_(Attributes.f_22279_);
         if (speed == null) {
            continue;
         }
         if (shouldSlow) {
            if (speed.m_22111_(SLOW_HOSTILE_UUID) == null) {
               speed.m_22118_(new AttributeModifier(SLOW_HOSTILE_UUID, "ahb_slow_hostile", -0.3, Operation.MULTIPLY_TOTAL));
            }
         } else if (speed.m_22111_(SLOW_HOSTILE_UUID) != null) {
            speed.m_22120_(SLOW_HOSTILE_UUID);
         }
      }
   }

   /** 离开范围后恢复怪物速度 */
   public static void releaseSlowHostiles(Mob mob) {
      AttributeInstance speed = mob.m_21051_(Attributes.f_22279_);
      if (speed != null && speed.m_22111_(SLOW_HOSTILE_UUID) != null) {
         speed.m_22120_(SLOW_HOSTILE_UUID);
      }
   }

   /** 与传送门手枪/沉浸式传送门共存：接触传送门时清掉缓降，离开后由神祝重新授予 */
   public static void clearSlowFallingInPortal(Player player) {
      if (player.m_9236_().f_46443_ || !RingUtil.isEquipRing(player)) {
         return;
      }
      if (player.m_21023_(MobEffects.f_19618_)) {
         var state = player.m_9236_().m_8055_(player.m_20183_());
         Block block = state.m_60734_();
         ResourceLocation key = ForgeRegistries.BLOCKS.getKey(block);
         if (key != null && key.m_135815_().contains("portal")) {
            player.m_21195_(MobEffects.f_19618_);
         }
      }
   }

   /** 首次进入世界：发放神祝之戒与启示录 */
   public static void giveStarterKit(ServerPlayer player) {
      if (player.getPersistentData().m_128471_(STARTER_TAG)) {
         return;
      }
      player.getPersistentData().m_128379_(STARTER_TAG, true);
      ItemStack ring = new ItemStack((net.minecraft.world.item.Item)ModItem.RING.get());
      if (!player.m_150109_().m_36054_(ring)) {
         player.m_9236_().m_7967_(new ItemEntity(player.m_9236_(), player.m_20185_(), player.m_20186_(), player.m_20189_(), ring));
      }
      // 启示录手册：仅在安装 Patchouli 时发放，使用 Patchouli 自己的手册物品
      if (net.minecraftforge.fml.ModList.get().isLoaded("patchouli")) {
         net.minecraft.world.item.Item guide = ForgeRegistries.ITEMS.getValue(new ResourceLocation("patchouli", "guide_book"));
         if (guide != null) {
            ItemStack book = new ItemStack(guide);
            net.minecraft.nbt.CompoundTag tag = book.m_41784_();
            tag.m_128359_("patchouli:book", "ring_of_the_hundred_benedictions:benedictions");
            book.m_41751_(tag);
            if (!player.m_150109_().m_36054_(book)) {
               player.m_9236_().m_7967_(new ItemEntity(player.m_9236_(), player.m_20185_(), player.m_20186_(), player.m_20189_(), book));
            }
         }
      }
      CurseAdvancementManager.trigger(player, "fragile_life");
   }

   /** 已触发某神祝（供发光等效果使用） */
   public static boolean fired(LivingEntity entity, String id) {
      return isGateOpen(entity, id);
   }
}