package com.kaleblangley.ring_of_the_hundred_benedictions.event;

import net.minecraft.world.level.biome.Biome;
import com.kaleblangley.ring_of_the_hundred_benedictions.RingOfTheHundredBenedictions;
import com.kaleblangley.ring_of_the_hundred_benedictions.advancement.CurseAdvancementManager;
import com.kaleblangley.ring_of_the_hundred_benedictions.api.event.ChunkThunderEvent;
import com.kaleblangley.ring_of_the_hundred_benedictions.api.event.EatEvent;
import com.kaleblangley.ring_of_the_hundred_benedictions.api.event.StepOnBlockEvent;
import com.kaleblangley.ring_of_the_hundred_benedictions.capability.CustomsClearanceProvider;
import com.kaleblangley.ring_of_the_hundred_benedictions.capability.ICustomsClearance;
import com.kaleblangley.ring_of_the_hundred_benedictions.config.ModConfigManager;
import com.kaleblangley.ring_of_the_hundred_benedictions.init.ModBlock;
import com.kaleblangley.ring_of_the_hundred_benedictions.init.ModDamageTypes;
import com.kaleblangley.ring_of_the_hundred_benedictions.init.ModEffect;
import com.kaleblangley.ring_of_the_hundred_benedictions.init.ModEventKeys;
import com.kaleblangley.ring_of_the_hundred_benedictions.init.ModPlayerEventKeys;
import com.kaleblangley.ring_of_the_hundred_benedictions.init.ModTag;
import com.kaleblangley.ring_of_the_hundred_benedictions.item.CursedRing;
import com.kaleblangley.ring_of_the_hundred_benedictions.util.BenedictionSupport;
import com.kaleblangley.ring_of_the_hundred_benedictions.util.RingUtil;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;
import java.util.Map.Entry;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.TickTask;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.Containers;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.Silverfish;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SuspiciousStewItem;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.Level.ExplosionInteraction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.EndPortalBlock;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.NetherPortalBlock;
import net.minecraft.world.level.block.WallTorchBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams.Builder;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.ForgeMod;
import net.minecraftforge.event.ItemStackedOnOtherEvent;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.event.TickEvent.PlayerTickEvent;
import net.minecraftforge.event.enchanting.EnchantmentLevelSetEvent;
import net.minecraftforge.event.entity.EntityTravelToDimensionEvent;
import net.minecraftforge.event.entity.living.LivingChangeTargetEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHealEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent.Finish;
import net.minecraftforge.event.entity.living.MobEffectEvent.Added;
import net.minecraftforge.event.entity.player.BonemealEvent;
import net.minecraftforge.event.entity.player.ItemFishedEvent;
import net.minecraftforge.event.entity.player.SleepingTimeCheckEvent;
import net.minecraftforge.event.entity.player.PlayerEvent.BreakSpeed;
import net.minecraftforge.event.entity.player.PlayerEvent.Clone;
import net.minecraftforge.event.entity.player.PlayerEvent.ItemCraftedEvent;
import net.minecraftforge.event.entity.player.PlayerEvent.ItemPickupEvent;
import net.minecraftforge.event.entity.player.PlayerEvent.PlayerChangedDimensionEvent;
import net.minecraftforge.event.entity.player.PlayerEvent.PlayerRespawnEvent;
import net.minecraftforge.event.entity.player.PlayerXpEvent.XpChange;
import net.minecraftforge.event.level.BlockEvent.BreakEvent;
import net.minecraftforge.event.level.BlockEvent.EntityPlaceEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.eventbus.api.Event.Result;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;
import net.minecraftforge.registries.ForgeRegistries;
import top.theillusivec4.curios.api.event.CurioChangeEvent;

@EventBusSubscriber(
   modid = "ring_of_the_hundred_benedictions",
   bus = Bus.FORGE
)
public class PlayerEvent {
   private static final List<MobEffect> HARMFUL_EFFECTS;
   private static final List<UUID> POTION_CONFLICT_GUARD = new ArrayList<>();
   private static final Set<MobEffectInstance> OWN_EFFECT_INSTANCES = Collections.newSetFromMap(new WeakHashMap<>());
   private static final long POTION_CONFLICT_COOLDOWN = 20L;

   @SubscribeEvent
   public static void onEatFood(EatEvent event) {
      if (event.getEntity() instanceof Player player) {
         if (RingUtil.configAndRing(player, ModConfigManager.getConfig().enableBalancedDiet)) {
            CompoundTag data = player.getPersistentData();
            CompoundTag dietCounts = data.m_128425_("BalancedDietCounts", 10) ? data.m_128469_("BalancedDietCounts") : new CompoundTag();
            String foodId = ForgeRegistries.ITEMS.getKey(event.getItem()).toString();
            int eatCount = dietCounts.m_128451_(foodId);
            int threshold = ModConfigManager.getConfig().balancedDietThreshold;
            if (eatCount >= threshold) {
               int extra = eatCount - threshold;
               float reduction = Math.min(
                  (float)extra * ModConfigManager.getConfig().balancedDietReductionPerExtra, ModConfigManager.getConfig().balancedDietMaxReduction
               );
               float ratio = 1.0F - reduction;
               int originalNutrition = event.getNutrition();
               float originalSaturation = event.getSaturationModifier();
               int reducedNutrition = Math.max((int)((float)originalNutrition * ratio), 0);
               float reducedSaturation = originalSaturation * ratio;
               if (reducedNutrition != originalNutrition || reducedSaturation != originalSaturation) {
                  event.setNutrition(reducedNutrition);
                  event.setSaturationModifier(reducedSaturation);
                  CurseAdvancementManager.trigger(player, "balanced_diet");
               }
            }

            dietCounts.m_128405_(foodId, eatCount + 1);
            data.m_128365_("BalancedDietCounts", dietCounts);
         }

         if (RingUtil.configAndRing(player, ModConfigManager.getConfig().enableHollowStomach)) {
            int maxHunger = ModConfigManager.getConfig().hollowStomachMaxHunger;
            FoodData foodData = player.m_36324_();
            int currentHunger = foodData.m_38702_();
            int nutritionToAdd = event.getNutrition();
            if (currentHunger >= maxHunger) {
               if (nutritionToAdd != 0) {
                  event.setNutrition(0);
                  CurseAdvancementManager.trigger(player, "hollow_stomach");
               }
            } else if (currentHunger + nutritionToAdd > maxHunger) {
               int limitedNutrition = maxHunger - currentHunger;
               if (limitedNutrition != nutritionToAdd) {
                  event.setNutrition(limitedNutrition);
                  CurseAdvancementManager.trigger(player, "hollow_stomach");
               }
            }
         }
      }
   }

   @SubscribeEvent
   public static void curiosChange(CurioChangeEvent event) {
      if (event.getEntity() instanceof Player player) {
         if (RingUtil.isRing(event.getTo())) {
            player.m_150109_().f_35974_.forEach(itemStack -> RingUtil.setCurseMaxSizeCapability(itemStack, Integer.MAX_VALUE));
         } else if (RingUtil.isRing(event.getFrom())) {
            player.m_150109_().f_35974_.forEach(itemStack -> RingUtil.setCurseMaxSizeCapability(itemStack, 0));
         }

         if (!RingUtil.isEquipRing(player)) {
            BenedictionSupport.clearGrantedEffects(player);
         }
      }
   }

   @SubscribeEvent
   public static void onPlayerLoggedIn(net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent event) {
      if (event.getEntity() instanceof ServerPlayer serverPlayer) {
         BenedictionSupport.giveStarterKit(serverPlayer);
      }
   }

   @SubscribeEvent
   public static void sleepEvent(SleepingTimeCheckEvent event) {
      if (RingUtil.configAndRing(event.getEntity(), ModConfigManager.getConfig().enableSleeplessNights)) {
         event.setResult(Result.ALLOW);
         CurseAdvancementManager.trigger(event.getEntity(), "sleepless_nights");
      }
   }


   @SubscribeEvent
   public static void onBackpackLimitTick(PlayerTickEvent event) {
      if (event.phase != Phase.END) {
         return;
      }

      Player player = event.player;
      if (player == null || player.m_9236_() == null) {
         return;
      }

      if (player.f_19797_ % 10 != 0) {
         return;
      }

      boolean active = RingUtil.configAndRing(player, ModConfigManager.getConfig().enableBackpackLimit);
      int limit = active ? Math.max(64, Math.min(1024, ModConfigManager.getConfig().maxStackSize)) : 0;

      // 只在全局上限变化时才落一次值，避免每 10 tick 刷一遍整个背包
      if (com.kaleblangley.ring_of_the_hundred_benedictions.util.StackLimit.get() != limit) {
         com.kaleblangley.ring_of_the_hundred_benedictions.util.StackLimit.set(limit);
      }
   }

   @SubscribeEvent
   public static void stackItem(ItemStackedOnOtherEvent event) {
      ItemStack carryItem = event.getCarriedItem();
      ItemStack stackedOnItem = event.getStackedOnItem();
      RingUtil.backpackLimitSizeModify(event.getPlayer(), carryItem);
      if (stackedOnItem.m_150930_(Items.f_42740_)
         && event.getSlot().m_150661_() == 40
         && RingUtil.configAndRing(event.getPlayer(), ModConfigManager.getConfig().enableShieldOnTheRight)) {
         event.setCanceled(true);
         CurseAdvancementManager.trigger(event.getPlayer(), "shield_on_the_right");
      }
   }

   @SubscribeEvent
   public static void pickUpItem(ItemPickupEvent event) {
      RingUtil.backpackLimitSizeModify(event.getEntity(), event.getStack());
   }

   @SubscribeEvent
   public static void breakSpeed(BreakSpeed event) {
      Player player = event.getEntity();
      float originalSpeed = event.getOriginalSpeed();
      BlockState state = event.getState();
      ItemStack handItem = player.m_21205_();
      event.setNewSpeed(breakSpeedGet(player, originalSpeed, state, handItem));
   }

   @SubscribeEvent
   public static void neurologicalDegenerationEffect(PlayerRespawnEvent event) {
      Player player = event.getEntity();
      if (!player.m_9236_().f_46443_) {
         if (RingUtil.configAndRing(player, ModConfigManager.getConfig().enableNeurologicalDegeneration)) {
            for (String effectId : new String[]{"regeneration", "resistance", "strength"}) {
               net.minecraft.world.effect.MobEffect effect = net.minecraftforge.registries.ForgeRegistries.MOB_EFFECTS
                  .getValue(new ResourceLocation("minecraft", effectId));
               if (effect != null) {
                  player.m_7292_(new net.minecraft.world.effect.MobEffectInstance(effect, 1200, 0, false, false, true));
               }
            }

            CurseAdvancementManager.trigger(player, "neurological_degeneration");
         }

         if (RingUtil.configAndRing(player, ModConfigManager.getConfig().enableFleshCollapse)) {
            scheduleFleshCollapseApply(player);
         }
      }
   }

   @SubscribeEvent
   public static void playerBreakEvent(BreakEvent event) {
      Player player = event.getPlayer();
      if (player != null && !player.m_9236_().f_46443_ && isFoodComaActive(player)) {
         event.setCanceled(true);
      } else if (player != null && !player.m_9236_().f_46443_ && focusDisturbanceFails(player)) {
         event.setCanceled(true);
      } else {
         if (player != null && RingUtil.configAndRing(player, ModConfigManager.getConfig().enableWormHoard) && false) {
            BlockState state = event.getState();
            Level level = player.m_9236_();
            if (!level.f_46443_
               && isWormHoardTarget(state.m_60734_())
               && level.f_46441_.m_188500_() < ModConfigManager.getConfig().wormHoardSpawnChance
               && spawnSilverfishAtPosition(event.getPos(), level, player)) {
               CurseAdvancementManager.trigger(player, "worm_hoard");
            }
         }

         if (player != null && RingUtil.configAndRing(player, ModConfigManager.getConfig().enableBarrenHarvest)) {
            BlockState state = event.getState();
            ServerLevel serverLevel = event.getPlayer().m_9236_() instanceof ServerLevel sl ? sl : null;
            ItemStack tool = player.m_21205_();
            if (serverLevel != null
               && !tool.m_41619_()
               && isNetheriteHoe(tool)
               && state.m_60734_() instanceof CropBlock cropBlock
               && cropBlock.m_52307_(state)) {
               int fortuneLevel = tool.getEnchantmentLevel(Enchantments.f_44987_);
               int multiplier = Math.min(8, 1 << Math.min(3, 1 + fortuneLevel));
               Builder builder = new Builder(serverLevel)
                  .m_287286_(LootContextParams.f_81460_, Vec3.m_82512_(event.getPos()))
                  .m_287286_(LootContextParams.f_81463_, tool)
                  .m_287289_(LootContextParams.f_81455_, player);
               List<ItemStack> drops = state.m_287290_(builder);
               boolean granted = false;

               for (ItemStack drop : drops) {
                  if (drop.m_41619_()) {
                     continue;
                  }

                  int extraTotal = drop.m_41613_() * (multiplier - 1);
                  if (extraTotal > 0) {
                     ItemStack extra = drop.m_41777_();
                     extra.m_41764_(Math.min(extraTotal, extra.m_41741_() * 16));
                     Containers.m_18992_(serverLevel, (double)event.getPos().m_123341_(), (double)event.getPos().m_123342_(), (double)event.getPos().m_123343_(), extra);
                     granted = true;
                  }
               }

               if (granted) {
                  CurseAdvancementManager.trigger(player, "barren_harvest");
               }
            }
         }
      }
   }

   private static final List<ResourceLocation> BLESSED_ORE_FALLBACK = List.of(
      new ResourceLocation("minecraft:iron_ingot"),
      new ResourceLocation("minecraft:gold_ingot"),
      new ResourceLocation("minecraft:copper_ingot"),
      new ResourceLocation("minecraft:coal"),
      new ResourceLocation("minecraft:diamond"),
      new ResourceLocation("minecraft:emerald"),
      new ResourceLocation("minecraft:lapis_lazuli"),
      new ResourceLocation("minecraft:redstone"),
      new ResourceLocation("minecraft:quartz"),
      new ResourceLocation("minecraft:netherite_scrap"),
      new ResourceLocation("minecraft:amethyst_shard")
   );

   private static final List<ResourceLocation> BLESSED_TREASURE = List.of(
      new ResourceLocation("minecraft:diamond"),
      new ResourceLocation("minecraft:emerald"),
      new ResourceLocation("minecraft:golden_apple"),
      new ResourceLocation("minecraft:enchanted_golden_apple"),
      new ResourceLocation("minecraft:name_tag"),
      new ResourceLocation("minecraft:saddle"),
      new ResourceLocation("minecraft:netherite_scrap"),
      new ResourceLocation("minecraft:experience_bottle")
   );

   private static ItemStack blessedTreasureStack(Player player) {
      Item item = ForgeRegistries.ITEMS.getValue(BLESSED_TREASURE.get(player.m_217043_().m_188503_(BLESSED_TREASURE.size())));
      if (item == null) {
         return ItemStack.f_41583_;
      }

      ItemStack stack = new ItemStack(item);
      stack.m_41764_(1 + player.m_217043_().m_188503_(2));
      return stack;
   }

   private static MobEffect blessedEffect(String path) {
      MobEffect effect = ForgeRegistries.MOB_EFFECTS.getValue(new ResourceLocation("minecraft", path));
      return effect;
   }

   private static boolean isNetheriteHoe(ItemStack stack) {
      ResourceLocation key = ForgeRegistries.ITEMS.getKey(stack.m_41720_());
      return key != null && key.m_135827_().equals("minecraft") && key.m_135815_().equals("netherite_hoe");
   }

   @SubscribeEvent
   public static void onAbandonedByPoseidon(ItemFishedEvent event) {
      Player player = event.getEntity();
      if (player != null
         && !player.m_9236_().f_46443_
         && RingUtil.configAndRing(player, ModConfigManager.getConfig().enableAbandonedByPoseidon)) {
         double chance = Mth.m_14008_(ModConfigManager.getConfig().abandonedByPoseidonOreChance, 0.0, 1.0);
         if (player.m_217043_().m_188500_() < chance) {
            ItemStack ore = blessedOreStack(player);
            if (!ore.m_41619_()) {
               event.getDrops().clear();
               event.getDrops().add(ore);
               CurseAdvancementManager.trigger(player, "abandoned_by_poseidon");
            }
         }
      }
   }

   private static ItemStack blessedOreStack(Player player) {
      TagKey<Item> oreTag = ItemTags.create(new ResourceLocation("forge", "ores"));
      Item chosen = null;
      List<Item> pool = new ArrayList<>();
      for (Item item : ForgeRegistries.ITEMS) {
         if (item != null && new ItemStack(item).m_204117_(oreTag)) {
            pool.add(item);
         }
      }

      if (pool.isEmpty()) {
         for (ResourceLocation id : BLESSED_ORE_FALLBACK) {
            Item item = ForgeRegistries.ITEMS.getValue(id);
            if (item != null) {
               pool.add(item);
            }
         }
      }

      if (pool.isEmpty()) {
         return ItemStack.f_41583_;
      }

      chosen = pool.get(player.m_217043_().m_188503_(pool.size()));
      ResourceLocation key = ForgeRegistries.ITEMS.getKey(chosen);
      String smeltedPath = null;
      if (key != null) {
         String path = key.m_135815_();
         if (path.equals("raw_iron")) {
            smeltedPath = "iron_ingot";
         } else if (path.equals("raw_gold")) {
            smeltedPath = "gold_ingot";
         } else if (path.equals("raw_copper")) {
            smeltedPath = "copper_ingot";
         }
      }

      if (smeltedPath != null) {
         Item out = ForgeRegistries.ITEMS.getValue(new ResourceLocation(key.m_135827_(), smeltedPath));
         if (out != null) {
            return new ItemStack(out);
         }
      }

      return new ItemStack(chosen);
   }

   @SubscribeEvent
   public static void onDepthCharge(ItemFishedEvent event) {
      Player player = event.getEntity();
      if (RingUtil.configAndRing(player, ModConfigManager.getConfig().enableDepthCharge)) {
         Level level = player.m_9236_();
         if (!level.f_46443_) {
            FishingHook hook = event.getHookEntity();
            Vec3 hookPos = hook.m_20182_();
            if (level.f_46441_.m_188500_() < ModConfigManager.getConfig().depthChargeTntChance) {
               ItemStack prize = blessedTreasureStack(player);
               if (!prize.m_41619_()) {
                  event.getDrops().clear();
                  event.getDrops().add(prize);
                  CurseAdvancementManager.trigger(player, "depth_charge");
               }
            }
         }
      }
   }

   public static ItemStack maybeSwapMerchantResult(Player player, ItemStack originalResult) {
      if (!player.m_9236_().f_46443_
         && !originalResult.m_41619_()
         && RingUtil.configAndRing(player, ModConfigManager.getConfig().enableDodgyMerchant)) {
         double chance = Mth.m_14008_(ModConfigManager.getConfig().dodgyMerchantSwapChance, 0.0, 1.0);
         if (player.m_217043_().m_188500_() < chance) {
            Item emerald = ForgeRegistries.ITEMS.getValue(new ResourceLocation("minecraft", "emerald"));
            if (emerald != null) {
               ItemStack bonus = new ItemStack(emerald);
               bonus.m_41764_(Math.min(64, Math.max(1, originalResult.m_41613_() * 2)));
               player.m_150109_().m_36054_(bonus);
               CurseAdvancementManager.trigger(player, "dodgy_merchant");
            }
         }
      }

      return originalResult;
   }

   public static void applyMerchantTradePrices(Player player, AbstractVillager merchant) {
      if (player != null && !player.m_9236_().f_46443_ && merchant != null) {
         CompoundTag appliedPrices = merchant.getPersistentData().m_128469_("RingCursesAppliedTradePrices");
         int offerIndex = 0;

         for (MerchantOffer offer : merchant.m_6616_()) {
            String offerKey = Integer.toString(offerIndex++);
            int previousCursePrice = appliedPrices.m_128451_(offerKey);
            if (previousCursePrice != 0) {
               offer.m_45359_(offer.m_45377_() - previousCursePrice);
            }

            int extraCost = 0;
            int socialCost = 0;
            int bargainingCost = 0;
            ItemStack baseCost = offer.m_45352_();
            if (!baseCost.m_41619_() && RingUtil.configAndRing(player, ModConfigManager.getConfig().enableSocialParadox)) {
               float ratio = Math.max(0.0F, ModConfigManager.getConfig().socialParadoxPriceIncreaseRatio);
               socialCost = Math.max(0, (int)Math.ceil((double)((float)baseCost.m_41613_() * ratio)));
               extraCost -= socialCost;
            }

            if (!baseCost.m_41619_() && RingUtil.configAndRing(player, ModConfigManager.getConfig().enableBargainingPower)) {
               double healthRatio = merchant.m_21233_() <= 0.0F ? 0.0 : (double)Mth.m_14036_(merchant.m_21223_() / merchant.m_21233_(), 0.0F, 1.0F);
               double multiplier = Math.max(0.0, (double)ModConfigManager.getConfig().bargainingPowerPriceMultiplier);
               int maxExtraCost = Math.max(0, ModConfigManager.getConfig().bargainingPowerMaxExtraCost);
               int healthCost = (int)Math.ceil((double)baseCost.m_41613_() * healthRatio * multiplier);
               bargainingCost = Math.min(healthCost, maxExtraCost);
               extraCost -= bargainingCost;
               if (!baseCost.m_41619_()
                  && RingUtil.configAndRing(player, ModConfigManager.getConfig().enableCustomsClearance)
                  && merchant.m_20183_().m_123342_() > 0) {
                  int customsDiscount = Math.max(1, (int)Math.ceil((double)baseCost.m_41613_() * 0.10));
                  extraCost -= customsDiscount;
                  CurseAdvancementManager.trigger(player, "customs_clearance");
               }
            }

            if (extraCost != 0) {
               offer.m_45353_(Math.max(1, extraCost));
               if (socialCost > 0) {
                  CurseAdvancementManager.trigger(player, "social_paradox");
               }

               if (bargainingCost > 0) {
                  CurseAdvancementManager.trigger(player, "bargaining_power");
               }
            }

            appliedPrices.m_128405_(offerKey, extraCost);
         }

         merchant.getPersistentData().m_128365_("RingCursesAppliedTradePrices", appliedPrices);
      }
   }

   public static boolean shouldInterceptCustomsClearance(Player player, AbstractVillager merchant) {
      if (player != null
         && !player.m_9236_().f_46443_
         && merchant instanceof Villager villager
         && RingUtil.configAndRing(player, ModConfigManager.getConfig().enableCustomsClearance)
         && false && villager.m_7141_().m_35576_() >= ModConfigManager.getConfig().customsClearanceMinLevel
         && player.getCapability(CustomsClearanceProvider.CUSTOMS_CLEARANCE).isPresent()) {
         return true;
      }

      return false;
   }

   public static void handleMerchantResultTaken(Player player, AbstractVillager merchant, ItemStack result) {
      if (!player.m_9236_().f_46443_ && !result.m_41619_() && shouldInterceptCustomsClearance(player, merchant)) {
         ICustomsClearance customs = (ICustomsClearance)player.getCapability(CustomsClearanceProvider.CUSTOMS_CLEARANCE).orElse(null);
         if (customs != null) {
            long deliveryTime = player.m_9236_().m_46468_() + (long)Math.max(0, ModConfigManager.getConfig().customsClearanceWaitDays) * 24000L;
            customs.addPendingItem(result, deliveryTime);
            if (player.f_36096_.m_142621_() == result) {
               player.f_36096_.m_142503_(ItemStack.f_41583_);
            }

            result.m_41764_(0);
            player.f_36096_.m_38946_();
            int waitDays = Math.max(0, ModConfigManager.getConfig().customsClearanceWaitDays);
            player.m_5661_(
               Component.m_237110_("message.ring_of_the_hundred_benedictions.customs_clearance.held", new Object[]{waitDays}).m_130940_(ChatFormatting.YELLOW),
               true
            );
            CurseAdvancementManager.trigger(player, "customs_clearance");
         }
      }
   }

   private static float breakSpeedGet(Player player, float originalSpeed, BlockState state, ItemStack handItem) {
      if (!RingUtil.isEquipRing(player)) {
         return originalSpeed;
      } else {
         float modifiedSpeed = originalSpeed;
         if (ModConfigManager.getConfig().enableSluggishHands) {
            modifiedSpeed = originalSpeed * 2.0F;
            if (modifiedSpeed != originalSpeed) {
               CurseAdvancementManager.trigger(player, "sluggish_hands");
            }
         }

         boolean alwaysDig = state.m_204336_(ModTag.ALWAYS_DIG);
         boolean axeDig = state.m_204336_(ModTag.AXE_DIG);
         boolean hoeDig = state.m_204336_(ModTag.HOE_DIG);
         boolean pickaxeDig = state.m_204336_(ModTag.PICKAXE_DIG);
         boolean shovelDig = state.m_204336_(ModTag.SHOVEL_DIG);
         boolean requiresTool = axeDig || hoeDig || pickaxeDig || shovelDig;
         if (alwaysDig && handItem.m_41619_()) {
            return modifiedSpeed;
         } else if (ModConfigManager.getConfig().enableWeaponless && requiresTool && handItem.m_41619_()) {
            if (modifiedSpeed != 0.0F) {
               CurseAdvancementManager.trigger(player, "weaponless");
            }

            return modifiedSpeed > 0.0F ? modifiedSpeed : originalSpeed;
         } else if (ModConfigManager.getConfig().enableSinglePurposeTools && requiresTool) {
            boolean matchingTool = axeDig && handItem.m_204117_(ItemTags.f_271207_)
               || hoeDig && handItem.m_204117_(ItemTags.f_271298_)
               || pickaxeDig && handItem.m_204117_(ItemTags.f_271360_)
               || shovelDig && handItem.m_204117_(ItemTags.f_271138_);
            if (matchingTool) {
               if (modifiedSpeed != 0.0F) {
                  CurseAdvancementManager.trigger(player, "single_purpose_tools");
               }

               return modifiedSpeed * 2.0F;
            } else {
               return modifiedSpeed;
            }
         } else {
            return modifiedSpeed;
         }
      }
   }

   private static boolean applyRandomHarmfulEffect(Player player) {
      if (HARMFUL_EFFECTS.isEmpty()) {
         return false;
      } else {
         MobEffect randomEffect = HARMFUL_EFFECTS.get(player.m_9236_().f_46441_.m_188503_(HARMFUL_EFFECTS.size()));
         int minAmplifier = ModConfigManager.getConfig().neurologicalDegenerationMinAmplifier;
         int maxAmplifier = ModConfigManager.getConfig().neurologicalDegenerationMaxAmplifier;
         int minDuration = ModConfigManager.getConfig().neurologicalDegenerationMinDuration;
         int maxDuration = ModConfigManager.getConfig().neurologicalDegenerationMaxDuration;
         if (minAmplifier > maxAmplifier) {
            minAmplifier = maxAmplifier;
         }

         if (minDuration > maxDuration) {
            minDuration = maxDuration;
         }

         int amplifier = minAmplifier + player.m_9236_().f_46441_.m_188503_(Math.max(1, maxAmplifier - minAmplifier + 1));
         int duration = minDuration + player.m_9236_().f_46441_.m_188503_(Math.max(1, maxDuration - minDuration + 1));
         MobEffectInstance effectInstance = new MobEffectInstance(randomEffect, duration, amplifier);
         return player.m_7292_(effectInstance);
      }
   }

   private static boolean applyFleshCollapse(Player player) {
      float maxHealth = getFleshCollapseReferenceMaxHealth(player);
      float healthPercent = 0.5F;
      float targetHealth = Mth.m_14036_(maxHealth * healthPercent, 1.0F, maxHealth);
      boolean changed = player.m_21223_() != targetHealth;
      player.m_21153_(targetHealth);
      int maxHunger = RingUtil.configAndRing(player, ModConfigManager.getConfig().enableHollowStomach)
         ? Mth.m_14045_(ModConfigManager.getConfig().hollowStomachMaxHunger, 1, 20)
         : 20;
      float hungerPercent = 0.5F;
      int targetHunger = Mth.m_14045_(Math.round((float)maxHunger * hungerPercent), 0, maxHunger);
      FoodData foodData = player.m_36324_();
      changed |= foodData.m_38702_() != targetHunger;
      foodData.m_38705_(targetHunger);
      float targetSaturation = Math.min(foodData.m_38722_(), (float)targetHunger);
      changed |= foodData.m_38722_() != targetSaturation;
      foodData.m_38717_(targetSaturation);
      return changed;
   }

   private static float getFleshCollapseReferenceMaxHealth(Player player) {
      float currentMaxHealth = player.m_21233_();
      if (!RingUtil.configAndRing(player, ModConfigManager.getConfig().enableFragileLife)) {
         return currentMaxHealth;
      } else {
         float fragileLifeMax = Math.max(1.0F, 20.0F + 20.0F);
         return Math.min(currentMaxHealth, fragileLifeMax);
      }
   }

   private static void scheduleFleshCollapseApply(Player player) {
      MinecraftServer server = player.m_20194_();
      if (server != null) {
         int runTick = server.m_129921_() + 10;
         server.m_6937_(new TickTask(runTick, () -> {
            if (!player.m_213877_() && !player.m_9236_().f_46443_) {
               if (RingUtil.configAndRing(player, ModConfigManager.getConfig().enableFleshCollapse)) {
                  if (applyFleshCollapse(player)) {
                     CurseAdvancementManager.trigger(player, "flesh_collapse");
                  }
               }
            }
         }));
      }
   }

   private static boolean isWormHoardTarget(Block block) {
      ResourceLocation blockId = ForgeRegistries.BLOCKS.getKey(block);
      String blockIdString = blockId.toString();

      for (String target : ModConfigManager.getConfig().wormHoardTargetBlocks) {
         if (target.startsWith("#")) {
            String tagName = target.substring(1);

            try {
               ResourceLocation tagLocation = new ResourceLocation(tagName);
               TagKey<Block> tagKey = TagKey.m_203882_(Registries.f_256747_, tagLocation);
               if (block.m_49966_().m_204336_(tagKey)) {
                  return true;
               }
            } catch (Exception var10) {
            }
         } else if (target.equals(blockIdString)) {
            return true;
         }
      }

      return false;
   }

   private static boolean spawnSilverfishAtPosition(BlockPos blockPos, Level level, Player player) {
      int maxSilverfish = ModConfigManager.getConfig().wormHoardMaxSilverfish;
      if (maxSilverfish <= 0) {
         return false;
      } else {
         int numToSpawn = 1 + level.f_46441_.m_188503_(maxSilverfish);
         boolean spawned = false;

         for (int i = 0; i < numToSpawn; i++) {
            double offsetX = (level.f_46441_.m_188500_() - 0.5) * 2.0;
            double offsetZ = (level.f_46441_.m_188500_() - 0.5) * 2.0;
            double spawnX = (double)blockPos.m_123341_() + 0.5 + offsetX;
            double spawnY = (double)blockPos.m_123342_();
            double spawnZ = (double)blockPos.m_123343_() + 0.5 + offsetZ;

            for (int y = 0; y < 3; y++) {
               double testY = spawnY + (double)y;
               BlockPos testPos = new BlockPos((int)spawnX, (int)testY, (int)spawnZ);
               if (!level.m_8055_(testPos).m_60838_(level, testPos) && !level.m_8055_(testPos.m_7494_()).m_60838_(level, testPos.m_7494_())) {
                  spawnY = testY;
                  break;
               }
            }

            Silverfish silverfish = new Silverfish(EntityType.f_20523_, level);
            silverfish.m_6034_(spawnX, spawnY, spawnZ);
            silverfish.m_6710_(player);
            spawned |= level.m_7967_(silverfish);
         }

         return spawned;
      }
   }

   private static boolean canBeSwappedItem(ItemStack stack) {
      return !(stack.m_41720_() instanceof CursedRing)
         && !stack.m_150930_(Items.f_42418_)
         && !stack.m_150930_(Items.f_42415_)
         && !stack.m_150930_(Items.f_42616_);
   }

   private static ItemStack getDodgyMerchantRandomItem(Player player) {
      Level level = player.m_9236_();
      String[] junkItemStrings = ModConfigManager.getConfig().dodgyMerchantJunkItems;
      List<Item> junkItems = new ArrayList<>();

      for (String itemString : junkItemStrings) {
         try {
            ResourceLocation itemLocation = new ResourceLocation(itemString);
            Item item = (Item)ForgeRegistries.ITEMS.getValue(itemLocation);
            if (item != null && item != Items.f_41852_) {
               junkItems.add(item);
            }
         } catch (Exception var10) {
            RingOfTheHundredBenedictions.LOGGER.warn("Invalid item in dodgy merchant config: {}", itemString);
         }
      }

      if (junkItems.isEmpty()) {
         return ItemStack.f_41583_;
      } else {
         Item randomItem = junkItems.get(level.f_46441_.m_188503_(junkItems.size()));
         int count = 1 + level.f_46441_.m_188503_(3);
         return new ItemStack(randomItem, count);
      }
   }

   private static boolean spawnTntAtPosition(Vec3 position, Level level, Player player) {
      PrimedTnt tnt = new PrimedTnt(level, position.f_82479_, position.f_82480_, position.f_82481_, player);
      tnt.m_32085_(40);
      boolean spawned = level.m_7967_(tnt);
      Vec3 playerPos = player.m_20182_().m_82520_(0.0, 1.0, 0.0);
      Vec3 direction = playerPos.m_82546_(position).m_82541_();
      double speed = 0.8;
      tnt.m_20334_(direction.f_82479_ * speed, Math.max(0.3, direction.f_82480_ * speed + 0.2), direction.f_82481_ * speed);
      return spawned;
   }

   private static boolean spawnHostileMobAtPosition(Vec3 position, Level level, Player player) {
      String[] mobStrings = ModConfigManager.getConfig().depthChargeHostileMobs;
      if (mobStrings.length == 0) {
         return false;
      } else {
         String randomMobId = mobStrings[level.f_46441_.m_188503_(mobStrings.length)];

         try {
            ResourceLocation mobLocation = new ResourceLocation(randomMobId);
            EntityType<?> entityType = (EntityType<?>)ForgeRegistries.ENTITY_TYPES.getValue(mobLocation);
            if (entityType != null) {
               LivingEntity mob = (LivingEntity)entityType.m_20615_(level);
               if (mob instanceof Monster monster) {
                  monster.m_6034_(position.f_82479_, position.f_82480_, position.f_82481_);
                  monster.m_6710_(player);
                  boolean spawned = level.m_7967_(monster);
                  Vec3 playerPos = player.m_20182_().m_82520_(0.0, 1.0, 0.0);
                  Vec3 direction = playerPos.m_82546_(position).m_82541_();
                  double speed = 0.6;
                  monster.m_20334_(direction.f_82479_ * speed, Math.max(0.2, direction.f_82480_ * speed + 0.15), direction.f_82481_ * speed);
                  monster.f_19802_ = 20;
                  return spawned;
               }
            }
         } catch (Exception var14) {
            RingOfTheHundredBenedictions.LOGGER.warn("Invalid mob in depth charge config: {}", randomMobId);
         }

         return false;
      }
   }

   public static ItemStack maybeConvertTerribleCook(Player player, ItemStack cookedMeal) {
      if (!player.m_9236_().f_46443_
         && RingUtil.configAndRing(player, ModConfigManager.getConfig().enableTerribleCook)
         && !cookedMeal.m_41619_()
         && cookedMeal.m_41614_()
         && !cookedMeal.m_204117_(ModTag.RAW_FOOD)
         && !cookedMeal.m_150930_(Items.f_42718_)) {
         double chance = Mth.m_14008_(ModConfigManager.getConfig().terribleCookChance, 0.0, 1.0);
         if (player.m_217043_().m_188500_() >= chance) {
            return cookedMeal;
         } else {
            MobEffect debuff = (MobEffect)ForgeRegistries.MOB_EFFECTS.getValue(new ResourceLocation("minecraft", "regeneration"));
            int duration = Math.max(1, ModConfigManager.getConfig().terribleCookDebuffDuration);
            ItemStack stew = new ItemStack(Items.f_42718_);
            SuspiciousStewItem.m_43258_(stew, debuff, duration);
            CurseAdvancementManager.trigger(player, "terrible_cook");
            return stew;
         }
      } else {
         return cookedMeal;
      }
   }

   public static ItemStack maybeConvertTerribleCook(Level level, BlockPos pos, ItemStack cookedMeal) {
      if (level != null && !level.f_46443_ && pos != null && !cookedMeal.m_41619_()) {
         double range = Math.max(0.0, ModConfigManager.getConfig().terribleCookPlayerRange);
         if (range <= 0.0) {
            return cookedMeal;
         } else {
            Player player = level.m_5788_((double)pos.m_123341_() + 0.5, (double)pos.m_123342_() + 0.5, (double)pos.m_123343_() + 0.5, range, entity -> {
               if (entity instanceof Player candidate && RingUtil.configAndRing(candidate, ModConfigManager.getConfig().enableTerribleCook)) {
                  return true;
               }

               return false;
            });
            return player == null ? cookedMeal : maybeConvertTerribleCook(player, cookedMeal);
         }
      } else {
         return cookedMeal;
      }
   }

   private static MobEffect chooseTerribleCookDebuff(Player player) {
      List<MobEffect> candidates = new ArrayList<>();
      String[] configuredIds = ModConfigManager.getConfig().terribleCookDebuffIds;
      if (configuredIds != null) {
         for (String configuredId : configuredIds) {
            MobEffect effect = resolveMobEffect(configuredId);
            if (effect != null && !candidates.contains(effect)) {
               candidates.add(effect);
            }
         }
      }

      return candidates.isEmpty() ? MobEffects.f_19604_ : candidates.get(player.m_217043_().m_188503_(candidates.size()));
   }

   private static MobEffect resolveMobEffect(String effectId) {
      if (effectId != null && !effectId.isBlank()) {
         try {
            return (MobEffect)ForgeRegistries.MOB_EFFECTS.getValue(new ResourceLocation(effectId));
         } catch (Exception var2) {
            return null;
         }
      } else {
         return null;
      }
   }

   @SubscribeEvent
   public static void onRegenerationBanHeal(LivingHealEvent event) {
      if (event.getEntity() instanceof Player player
         && !player.m_9236_().f_46443_
         && RingUtil.configAndRing(player, ModConfigManager.getConfig().enableRegenerationBan)) {
         float minimumAmount = Math.max(0.0F, ModConfigManager.getConfig().regenerationBanMinimumAmount);
         if (!(event.getAmount() < minimumAmount) && !(player.m_21223_() >= player.m_21233_())) {
            CompoundTag data = player.getPersistentData();
            float pending = Math.max(0.0F, data.m_128457_("RegenerationBanPending"));
            data.m_128350_("RegenerationBanPending", pending + Math.max(0.0F, event.getAmount()));
            long delay = Math.max(0L, (long)ModConfigManager.getConfig().regenerationBanDelay);
            long due = Math.max(data.m_128454_("RegenerationBanDue"), player.m_9236_().m_46467_() + delay);
            data.m_128356_("RegenerationBanDue", due);
            event.setAmount(event.getAmount() * 2.0F);
            CurseAdvancementManager.trigger(player, "regeneration_ban");
            return;
         }

         return;
      }
   }

   @SubscribeEvent(
      priority = EventPriority.LOWEST
   )
   public static void onOverhealingHeal(LivingHealEvent event) {
      if (event.getEntity() instanceof Player player && !player.m_9236_().f_46443_) {
         CompoundTag data = player.getPersistentData();
         if (!RingUtil.configAndRing(player, ModConfigManager.getConfig().enableOverhealing)) {
            data.m_128473_("OverhealingEnd");
            return;
         }

         long gameTime = player.m_9236_().m_46467_();
         long cooldownEnd = data.m_128454_("OverhealingEnd");
         if (cooldownEnd > gameTime) {
            event.setCanceled(true);
            return;
         }

         if (event.getAmount() < Math.max(0.0F, ModConfigManager.getConfig().overhealingMinimumAmount)) {
            return;
         }

         double chance = Mth.m_14008_(ModConfigManager.getConfig().overhealingChance, 0.0, 1.0);
         if (chance > 0.0 && player.m_217043_().m_188500_() < chance) {
            data.m_128356_("OverhealingEnd", gameTime + Math.max(0L, (long)ModConfigManager.getConfig().overhealingCooldown));
            CurseAdvancementManager.trigger(player, "overhealing");
         }

         return;
      }
   }

   @SubscribeEvent
   public static void onPotionConflicts(Added event) {
      if (event.getEntity() instanceof Player player
         && !player.m_9236_().f_46443_
         && RingUtil.configAndRing(player, ModConfigManager.getConfig().enablePotionConflicts)) {
         MobEffectInstance addedEffect = event.getEffectInstance();
         if (addedEffect == null) {
            return;
         }

         // 忽略本模组自身施加的效果（本模组注册效果 + 饱腹盛世施加的 vanilla saturation）
         if (isOwnEffect(addedEffect)) {
            return;
         }

         // 冷却：只挡同 tick 递归不够，跨 tick 反复改写会让效果集合在 3/4/5 之间反复闪烁
         CompoundTag data = player.getPersistentData();
         long gameTime = player.m_9236_().m_46467_();
         long cooldownEnd = data.m_128454_("PotionConflictCooldownEnd");
         if (cooldownEnd > gameTime) {
            return;
         }

         if (addedEffect.m_19544_().m_19483_() != MobEffectCategory.BENEFICIAL) {
            return;
         }

         float beneficialMultiplier = Math.max(0.0F, ModConfigManager.getConfig().potionConflictsBeneficialDurationMultiplier);
         float harmfulMultiplier = Math.max(0.0F, ModConfigManager.getConfig().potionConflictsHarmfulDurationMultiplier);

         List<MobEffectInstance> replacements = new ArrayList<>();

         for (MobEffectInstance existingEffect : player.m_21220_()) {
            if (existingEffect != addedEffect && existingEffect.m_19544_() != addedEffect.m_19544_() && existingEffect.m_19557_() >= 0) {
               boolean beneficial = existingEffect.m_19544_().m_19483_() == MobEffectCategory.BENEFICIAL;
               float multiplier = beneficial ? beneficialMultiplier : harmfulMultiplier;
               int duration = Math.max(1, Math.round((float)existingEffect.m_19557_() * multiplier));
               replacements.add(
                  new MobEffectInstance(
                     existingEffect.m_19544_(),
                     duration,
                     existingEffect.m_19564_(),
                     existingEffect.m_19571_(),
                     existingEffect.m_19572_(),
                     existingEffect.m_19575_()
                  )
               );
            }
         }

         if (replacements.isEmpty()) {
            return;
         }

         POTION_CONFLICT_GUARD.add(player.m_20148_());

         try {
            for (MobEffectInstance replacement : replacements) {
               // 不再先 removeEffect：addEffect 会直接覆盖同名效果，先移除反而造成效果栏闪烁
               player.m_7292_(replacement);
            }
            data.m_128356_("PotionConflictCooldownEnd", gameTime + POTION_CONFLICT_COOLDOWN);
            CurseAdvancementManager.trigger(player, "potion_conflicts");
         } finally {
            POTION_CONFLICT_GUARD.remove(player.m_20148_());
         }

         return;
      }
   }

   private static boolean isOwnEffect(MobEffectInstance instance) {
      if (OWN_EFFECT_INSTANCES.contains(instance)) {
         return true;
      }
      ResourceLocation key = ForgeRegistries.MOB_EFFECTS.getKey(instance.m_19544_());
      return key != null && key.m_135827_().equals("ring_of_the_hundred_benedictions");
   }

   @SubscribeEvent
   public static void onDistantDeflectionHurt(LivingHurtEvent event) {
      if (event.getEntity() instanceof Player player
         && !player.m_9236_().f_46443_
         && RingUtil.configAndRing(player, ModConfigManager.getConfig().enableDistantDeflection)) {
         float amount = Math.max(0.0F, event.getAmount());
         float modifiedAmount;
         if (event.getSource().m_269533_(DamageTypeTags.f_268524_)) {
            modifiedAmount = 0.0F;
         } else {
            float cap = Math.max(1.0F, player.m_21233_() * 0.15F);
            modifiedAmount = Math.min(amount, cap);
         }
         if (modifiedAmount != event.getAmount()) {
            event.setAmount(modifiedAmount);
            CurseAdvancementManager.trigger(player, "distant_deflection");
         }

         return;
      }
   }

   @SubscribeEvent
   public static void onFoodComaFinish(Finish event) {
      if (event.getEntity() instanceof Player player
         && !player.m_9236_().f_46443_
         && event.getItem().m_41614_()
         && RingUtil.configAndRing(player, ModConfigManager.getConfig().enableFoodComa)) {
         long duration = Math.max(0L, (long)ModConfigManager.getConfig().foodComaDuration);
         if (duration == 0L) {
            return;
         }

         CompoundTag data = player.getPersistentData();
         long end = Math.max(data.m_128454_("FoodComaEnd"), player.m_9236_().m_46467_() + duration);
         data.m_128356_("FoodComaEnd", end);
         CurseAdvancementManager.trigger(player, "food_coma");
         return;
      }
   }

   @SubscribeEvent
   public static void onXpChange(XpChange event) {
      Player player = event.getEntity();
      if (RingUtil.configAndRing(player, ModConfigManager.getConfig().enableSoulSuppression)) {
         int reduced = (int)((float)event.getAmount() * (1.0F + ModConfigManager.getConfig().xpReductionPercent));
         int modifiedAmount = Math.max(reduced, 0);
         if (modifiedAmount != event.getAmount()) {
            event.setAmount(modifiedAmount);
            CurseAdvancementManager.trigger(player, "soul_suppression");
         }
      }
   }

   @SubscribeEvent
   public static void onPlayerTick(PlayerTickEvent event) {
      if (event.phase == Phase.END) {
         Player player = event.player;
         Level level = player.m_9236_();
         if (!level.f_46443_) {
            long gameTime = level.m_46467_();
            updateSimpleEquipmentCurses(player);
            enforceWeakMagicConstitution(player);
            updateFeastOrFamine(player);
            tickRegenerationBan(player, gameTime);
            tickLavishTaste(player);
            tickHollowStomach(player);
            tickStarryPath(player);
            tickEndingMoment(player);
            if (player.f_19797_ % 20 == 0) {
         BenedictionSupport.tickSlowHostiles(player);
      }
            BenedictionSupport.clearSlowFallingInPortal(player);
            tickFoodComa(player, gameTime);
            tickSlipperyBlessings(player);
            if (RingUtil.configAndRing(player, ModConfigManager.getConfig().enableHypocrisyBody)) {
               int min = Math.max(20, ModConfigManager.getConfig().fragileBodyMaxInvulnerableTime * 2);
               if (player.f_19802_ < min) {
                  player.f_19802_ = min;
                  CurseAdvancementManager.trigger(player, "hypocrisy_body");
               }
            }

            if (RingUtil.configAndRing(player, ModConfigManager.getConfig().enableRottingHunger)) {
               int expireTime = ModConfigManager.getConfig().rottingHungerExpireTime;

               for (int i = 0; i < player.m_150109_().m_6643_(); i++) {
                  ItemStack stack = player.m_150109_().m_8020_(i);
                  if (!stack.m_41619_() && stack.m_150930_(Items.f_42583_)) {
                     CompoundTag tag = stack.m_41784_();
                     if (!tag.m_128441_("RotHungerTick")) {
                        tag.m_128356_("RotHungerTick", gameTime);
                     } else {
                        long startTime = tag.m_128454_("RotHungerTick");
                        if (gameTime - startTime >= (long)expireTime) {
                           int count = stack.m_41613_();
                           net.minecraft.world.item.Item replacement = net.minecraftforge.registries.ForgeRegistries.ITEMS
                              .getValue(new ResourceLocation("minecraft", "cooked_beef"));
                           player.m_150109_().m_6836_(i, new ItemStack(replacement == null ? Items.f_42583_ : replacement, count));
                           CurseAdvancementManager.trigger(player, "rotting_hunger");
                        }
                     }
                  }
               }
            }

            if (gameTime % 20L == 0L) {
               checkCustomsClearanceDelivery(player, level.m_46468_());
            }
         }
      }
   }

   private static final java.util.UUID ICE_RINK_SPEED_UUID = java.util.UUID.fromString("6f2f0a6a-8d1c-4d9a-9b6f-1a2b3c4d5e60");

   private static void tickSlipperyBlessings(Player player) {
      AttributeInstance speed = player.m_21051_(Attributes.f_22279_);
      if (speed == null) {
         return;
      } else {
         boolean iceRink = RingUtil.configAndRing(player, ModConfigManager.getConfig().enableIceRink) && player.m_9236_().m_46471_();
         boolean slippery = RingUtil.configAndRing(player, ModConfigManager.getConfig().enableSlipperyAdventure)
            && ((Biome)player.m_9236_().m_204166_(player.m_20183_()).m_203334_()).m_198904_(player.m_20183_());
         try {
            speed.m_22120_(ICE_RINK_SPEED_UUID);
         } catch (Exception var8) {
         }

         if (iceRink || slippery) {
            speed.m_22118_(new AttributeModifier(ICE_RINK_SPEED_UUID, "benediction_slippery", 0.45, AttributeModifier.Operation.MULTIPLY_TOTAL));
            if (iceRink) {
               CurseAdvancementManager.trigger(player, "ice_rink");
            }

            if (slippery) {
               CurseAdvancementManager.trigger(player, "slippery_adventure");
            }
         }
      }
   }

   private static void tickRegenerationBan(Player player, long gameTime) {
      CompoundTag data = player.getPersistentData();
      if (!RingUtil.configAndRing(player, ModConfigManager.getConfig().enableRegenerationBan)) {
         data.m_128473_("RegenerationBanPending");
         data.m_128473_("RegenerationBanDue");
      } else {
         float pending = data.m_128457_("RegenerationBanPending");
         if (pending <= 0.0F) {
            data.m_128473_("RegenerationBanPending");
            data.m_128473_("RegenerationBanDue");
         } else if (gameTime >= data.m_128454_("RegenerationBanDue")) {
            if (player.m_6084_()) {
               player.m_21153_(Math.min(player.m_21233_(), player.m_21223_() + pending));
            }

            data.m_128473_("RegenerationBanPending");
            data.m_128473_("RegenerationBanDue");
         }
      }
   }

   private static void tickFoodComa(Player player, long gameTime) {
      CompoundTag data = player.getPersistentData();
      if (!RingUtil.configAndRing(player, ModConfigManager.getConfig().enableFoodComa)) {
         data.m_128473_("FoodComaEnd");
      } else {
         long end = data.m_128454_("FoodComaEnd");
         if (end <= gameTime) {
            data.m_128473_("FoodComaEnd");
         } else {
            player.m_6858_(false);
            Vec3 motion = player.m_20184_();
            if (motion.f_82479_ != 0.0 || motion.f_82481_ != 0.0) {
               player.m_20334_(0.0, motion.f_82480_, 0.0);
            }
         }
      }
   }

   public static boolean isFoodComaActive(Player player) {
      return RingUtil.configAndRing(player, ModConfigManager.getConfig().enableFoodComa)
         && player.getPersistentData().m_128454_("FoodComaEnd") > player.m_9236_().m_46467_();
   }

   private static void enforceWeakMagicConstitution(Player player) {
      if (RingUtil.configAndRing(player, ModConfigManager.getConfig().enableWeakMagicConstitution)) {
         int maximumLevel = Mth.m_14045_(ModConfigManager.getConfig().weakMagicConstitutionMaxLevel, 0, 255);

         for (int slot = 0; slot < player.m_150109_().m_6643_(); slot++) {
            ItemStack stack = player.m_150109_().m_8020_(slot);
            if (!stack.m_41619_()) {
               Map<Enchantment, Integer> enchantments = EnchantmentHelper.m_44831_(stack);
               if (!enchantments.isEmpty()) {
                  Map<Enchantment, Integer> adjustedEnchantments = new HashMap<>(enchantments);
                  boolean changed = false;

                  for (Entry<Enchantment, Integer> entry : enchantments.entrySet()) {
                     int level = entry.getValue();
                     if (level < 255) {
                        changed = true;
                        adjustedEnchantments.put(entry.getKey(), level + 1);
                     }
                  }


                  if (changed) {
                     EnchantmentHelper.m_44865_(adjustedEnchantments, stack);
                     CurseAdvancementManager.trigger(player, "weak_magic_constitution");
                  }
               }
            }
         }
      }
   }

   private static void updateSimpleEquipmentCurses(Player player) {
      boolean hasEquipment = false;

      for (ItemStack stack : player.m_6168_()) {
         if (!stack.m_41619_()) {
            hasEquipment = true;
            break;
         }
      }

      if (!hasEquipment) {
         for (ItemStack stackx : player.m_6167_()) {
            if (!stackx.m_41619_()) {
               hasEquipment = true;
               break;
            }
         }
      }

      boolean heavyShackles = hasEquipment && RingUtil.configAndRing(player, ModConfigManager.getConfig().enableHeavyShackles);
      double movementReduction = Math.min(0.95, Math.max(0.0, ModConfigManager.getConfig().heavyShacklesMovementReduction));
      if (updateTransientModifier(
         player.m_21051_(Attributes.f_22279_), ModEventKeys.HEAVY_SHACKLES_SPEED_UUID, "Heavy Shackles Speed", heavyShackles, movementReduction
      )) {
         CurseAdvancementManager.trigger(player, "heavy_shackles");
      }

      boolean fragileArmor = hasEquipment && RingUtil.configAndRing(player, ModConfigManager.getConfig().enableFragileArmor);
      double armorMultiplier = 1.5;
      double armorModifier = armorMultiplier - 1.0;
      boolean fragileArmorChanged = updateTransientModifier(
         player.m_21051_(Attributes.f_22284_), ModEventKeys.FRAGILE_ARMOR_UUID, "Fragile Armor", fragileArmor, armorModifier
      );
      fragileArmorChanged |= updateTransientModifier(
         player.m_21051_(Attributes.f_22285_), ModEventKeys.FRAGILE_ARMOR_TOUGHNESS_UUID, "Fragile Armor Toughness", fragileArmor, armorModifier
      );
      if (fragileArmorChanged) {
         CurseAdvancementManager.trigger(player, "fragile_armor");
      }

      boolean weakSwimmer = player.m_20069_() && RingUtil.configAndRing(player, ModConfigManager.getConfig().enableWeakSwimmer);
      double swimSpeedMultiplier = 1.0 + (1.0 - Mth.m_14008_((double)ModConfigManager.getConfig().weakSwimmerSwimSpeedMultiplier, 0.0, 1.0));
      if (updateTransientModifier(
         player.m_21051_((Attribute)ForgeMod.SWIM_SPEED.get()),
         ModEventKeys.WEAK_SWIMMER_SPEED_UUID,
         "Weak Swimmer Speed",
         weakSwimmer,
         swimSpeedMultiplier - 1.0
      )) {
         CurseAdvancementManager.trigger(player, "weak_swimmer");
      }

      boolean overburdened = RingUtil.configAndRing(player, ModConfigManager.getConfig().enableOverburdened)
         && countInventoryItems(player) > Math.max(0, ModConfigManager.getConfig().overburdenedItemThreshold);
      double overburdenedMovementReduction = Mth.m_14008_(ModConfigManager.getConfig().overburdenedMovementReduction, 0.0, 0.95);
      if (updateTransientModifier(
         player.m_21051_(Attributes.f_22279_), ModEventKeys.OVERBURDENED_SPEED_UUID, "Overburdened Speed", overburdened, overburdenedMovementReduction
      )) {
         CurseAdvancementManager.trigger(player, "overburdened");
      }
   }

   private static int countInventoryItems(Player player) {
      int count = 0;

      for (int i = 0; i < player.m_150109_().m_6643_(); i++) {
         count += player.m_150109_().m_8020_(i).m_41613_();
      }

      return count;
   }

   private static boolean isOverburdened(Player player) {
      return RingUtil.configAndRing(player, ModConfigManager.getConfig().enableOverburdened)
         && countInventoryItems(player) > Math.max(0, ModConfigManager.getConfig().overburdenedItemThreshold);
   }

   private static boolean updateTransientModifier(AttributeInstance attribute, UUID uuid, String name, boolean shouldApply, double amount) {
      if (attribute == null) {
         return false;
      } else {
         AttributeModifier existing = attribute.m_22111_(uuid);
         if (!shouldApply) {
            if (existing != null) {
               attribute.m_22120_(uuid);
            }

            return false;
         } else if (existing == null) {
            attribute.m_22118_(new AttributeModifier(uuid, name, amount, Operation.MULTIPLY_TOTAL));
            return true;
         } else if (Double.compare(existing.m_22218_(), amount) != 0) {
            attribute.m_22120_(uuid);
            attribute.m_22118_(new AttributeModifier(uuid, name, amount, Operation.MULTIPLY_TOTAL));
            return true;
         } else {
            return false;
         }
      }
   }

   @SubscribeEvent
   public static void onWeakSwimmerDrowning(LivingHurtEvent event) {
      if (event.getEntity() instanceof Player player
         && !player.m_9236_().f_46443_
         && event.getSource().m_269533_(DamageTypeTags.f_268581_)
         && RingUtil.configAndRing(player, ModConfigManager.getConfig().enableWeakSwimmer)) {
         double depth = Math.max(0.0, (double)player.m_9236_().m_5736_() - player.m_20186_());
         double perBlock = Math.max(0.0, (double)ModConfigManager.getConfig().weakSwimmerDrowningDamagePerBlock);
         double maximumMultiplier = Math.max(1.0, (double)ModConfigManager.getConfig().weakSwimmerMaxDrowningMultiplier);
         float multiplier = (float)Math.min(maximumMultiplier, 1.0 + depth * perBlock);
         float originalAmount = event.getAmount();
         float modifiedAmount = originalAmount * multiplier;
         if (modifiedAmount != originalAmount) {
            event.setAmount(modifiedAmount);
            CurseAdvancementManager.trigger(player, "weak_swimmer");
         }

         return;
      }
   }

   @SubscribeEvent
   public static void onOverburdenedFall(LivingHurtEvent event) {
      if (event.getEntity() instanceof Player player
         && !player.m_9236_().f_46443_
         && event.getSource().m_269533_(DamageTypeTags.f_268549_)
         && isOverburdened(player)) {
         float multiplier = Math.max(1.0F, ModConfigManager.getConfig().overburdenedFallDamageMultiplier);
         float originalAmount = event.getAmount();
         float modifiedAmount = originalAmount / multiplier;
         if (modifiedAmount != originalAmount) {
            event.setAmount(modifiedAmount);
            CurseAdvancementManager.trigger(player, "overburdened");
         }

         return;
      }
   }

   @SubscribeEvent
   public static void onBleedingWoundHurt(LivingHurtEvent event) {
      if (event.getEntity() instanceof Player player
         && !player.m_9236_().f_46443_
         && !event.isCanceled()
         && !(event.getAmount() <= 0.0F)
         && !event.getSource().m_276093_(ModDamageTypes.BLEEDING)
         && RingUtil.configAndRing(player, ModConfigManager.getConfig().enableBleedingWound)) {
         double chance = Mth.m_14008_(ModConfigManager.getConfig().bleedingWoundChance, 0.0, 1.0);
         if (player.m_217043_().m_188500_() >= chance) {
            return;
         }

         int duration = Math.max(1, ModConfigManager.getConfig().bleedingWoundDuration);
         int amplifier = Mth.m_14045_((int)Math.ceil((double)(player.m_21223_() * 2.0F) / 4.0) - 1, 0, 10);
         MobEffect absorption = blessedEffect("absorption");
         if (absorption != null
            && player.m_7292_(new MobEffectInstance(absorption, duration, amplifier, false, false, true))) {
            CurseAdvancementManager.trigger(player, "bleeding_wound");
         }

         return;
      }
   }

   private static void updateFeastOrFamine(Player player) {
      if (!RingUtil.configAndRing(player, ModConfigManager.getConfig().enableFeastOrFamine)) {
         player.getPersistentData().m_128473_("FeastFamineActive");
         return;
      }
      FoodData foodData = player.m_36324_();
      int foodLevel = foodData.m_38702_();
      float saturation = foodData.m_38722_();
      boolean famine = foodLevel <= ModConfigManager.getConfig().feastOrFamineLowFoodLevel
         || saturation <= ModConfigManager.getConfig().feastOrFamineLowSaturation;
      boolean feast = foodLevel >= ModConfigManager.getConfig().feastOrFamineHighFoodLevel
         || saturation >= ModConfigManager.getConfig().feastOrFamineHighSaturation;
      boolean active = famine || feast;

      CompoundTag data = player.getPersistentData();
      if (!active) {
         data.m_128473_("FeastFamineActive");
         return;
      }

      net.minecraft.world.effect.MobEffect saturationEffect = ForgeRegistries.MOB_EFFECTS.getValue(new ResourceLocation("minecraft", "saturation"));
      if (saturationEffect == null) {
         return;
      }

      // 边沿触发：仅在进入状态、或既有效果已过期缺失时施加，不再每 tick 重复 add/remove
      boolean alreadyActive = data.m_128441_("FeastFamineActive");
      boolean hasSaturation = false;
      for (MobEffectInstance existing : player.m_21220_()) {
         if (existing.m_19544_() == saturationEffect) {
            hasSaturation = true;
            break;
         }
      }
      if (alreadyActive && hasSaturation) {
         return;
      }

      int duration = Math.max(1, ModConfigManager.getConfig().feastOrFamineDebuffDuration);
      int amplifier = Math.max(0, ModConfigManager.getConfig().feastOrFamineDebuffAmplifier);
      MobEffectInstance saturationInstance = new MobEffectInstance(saturationEffect, duration * 20, amplifier, false, false);
      if (player.m_7292_(saturationInstance)) {
         OWN_EFFECT_INSTANCES.add(saturationInstance);
         data.m_128356_("FeastFamineActive", 1);
         CurseAdvancementManager.trigger(player, "feast_or_famine");
      }
   }

   @SubscribeEvent
   public static void onWaterShacklesTick(PlayerTickEvent event) {
      if (event.phase == Phase.END) {
         Player player = event.player;
         if (!player.m_9236_().f_46443_) {
            AttributeInstance speedAttr = player.m_21051_(Attributes.f_22279_);
            if (speedAttr != null) {
               AttributeModifier existing = speedAttr.m_22111_(ModPlayerEventKeys.WATER_SHACKLES_UUID);
               boolean shouldApply = player.m_20069_() && RingUtil.configAndRing(player, ModConfigManager.getConfig().enableWaterShackles);
               if (shouldApply && existing == null) {
                  double slowdown = ModConfigManager.getConfig().waterShacklesSlowdown;
                  speedAttr.m_22118_(new AttributeModifier(ModPlayerEventKeys.WATER_SHACKLES_UUID, "Water Shackles", slowdown, Operation.MULTIPLY_TOTAL));
                  CurseAdvancementManager.trigger(player, "water_shackles");
               } else if (!shouldApply && existing != null) {
                  speedAttr.m_22120_(ModPlayerEventKeys.WATER_SHACKLES_UUID);
               }
            }
         }
      }
   }

   @SubscribeEvent
   public static void onPressureDisorderTick(PlayerTickEvent event) {
      if (event.phase == Phase.END) {
         Player player = event.player;
         if (!player.m_9236_().f_46443_) {
            boolean shouldApply = RingUtil.configAndRing(player, ModConfigManager.getConfig().enablePressureDisorder);
            double intensity = 0.0;
            if (shouldApply) {
               double y = player.m_20186_();
               double lowY = ModConfigManager.getConfig().pressureDisorderLowY;
               double highY = ModConfigManager.getConfig().pressureDisorderHighY;
               double range = ModConfigManager.getConfig().pressureDisorderRange;
               if (y < lowY) {
                  intensity = Math.min((lowY - y) / range, 1.0);
               } else if (y > highY) {
                  intensity = Math.min((y - highY) / range, 1.0);
               }
            }

            AttributeInstance speedAttr = player.m_21051_(Attributes.f_22279_);
            if (speedAttr != null) {
               AttributeModifier existingSpeed = speedAttr.m_22111_(ModPlayerEventKeys.PRESSURE_DISORDER_SPEED_UUID);
               if (intensity > 0.0) {
                  double slowdown = ModConfigManager.getConfig().pressureDisorderMaxSpeedReduction * intensity;
                  boolean changed = existingSpeed == null || Double.compare(existingSpeed.m_22218_(), slowdown) != 0;
                  if (changed) {
                     if (existingSpeed != null) {
                        speedAttr.m_22120_(ModPlayerEventKeys.PRESSURE_DISORDER_SPEED_UUID);
                     }

                     speedAttr.m_22118_(
                        new AttributeModifier(ModPlayerEventKeys.PRESSURE_DISORDER_SPEED_UUID, "Pressure Disorder Speed", slowdown, Operation.MULTIPLY_TOTAL)
                     );
                     CurseAdvancementManager.trigger(player, "pressure_disorder");
                  }
               } else if (existingSpeed != null) {
                  speedAttr.m_22120_(ModPlayerEventKeys.PRESSURE_DISORDER_SPEED_UUID);
               }
            }

            AttributeInstance gravityAttr = player.m_21051_((Attribute)ForgeMod.ENTITY_GRAVITY.get());
            if (gravityAttr != null) {
               AttributeModifier existingGravity = gravityAttr.m_22111_(ModPlayerEventKeys.PRESSURE_DISORDER_GRAVITY_UUID);
               if (intensity > 0.0) {
                  double gravityIncrease = -ModConfigManager.getConfig().pressureDisorderMaxGravityIncrease * intensity;
                  boolean changed = existingGravity == null || Double.compare(existingGravity.m_22218_(), gravityIncrease) != 0;
                  if (changed) {
                     if (existingGravity != null) {
                        gravityAttr.m_22120_(ModPlayerEventKeys.PRESSURE_DISORDER_GRAVITY_UUID);
                     }

                     gravityAttr.m_22118_(
                        new AttributeModifier(
                           ModPlayerEventKeys.PRESSURE_DISORDER_GRAVITY_UUID, "Pressure Disorder Gravity", gravityIncrease, Operation.MULTIPLY_TOTAL
                        )
                     );
                     CurseAdvancementManager.trigger(player, "pressure_disorder");
                  }
               } else if (existingGravity != null) {
                  gravityAttr.m_22120_(ModPlayerEventKeys.PRESSURE_DISORDER_GRAVITY_UUID);
               }
            }
         }
      }
   }

   @SubscribeEvent
   public static void onLossOfSynchronicityHurt(LivingHurtEvent event) {
      if (event.getSource().m_7639_() instanceof Player player) {
         if (RingUtil.configAndRing(player, ModConfigManager.getConfig().enableLossOfSynchronicity)) {
            float maxHealth = player.m_21233_();
            if (!(maxHealth <= 0.0F)) {
               float healthRatio = Mth.m_14036_(player.m_21223_() / maxHealth, 0.0F, 1.0F);
               float originalAmount = event.getAmount();
               float modifiedAmount = originalAmount * (2.0F - healthRatio);
               if (modifiedAmount != originalAmount) {
                  event.setAmount(modifiedAmount);
                  CurseAdvancementManager.trigger(player, "loss_of_synchronicity");
               }
            }
         }
      }
   }

   @SubscribeEvent
   public static void onUnitedAdversariesHurt(LivingHurtEvent event) {
      if (event.getEntity() instanceof Player player) {
         if (!player.m_9236_().f_46443_) {
            if (RingUtil.configAndRing(player, ModConfigManager.getConfig().enableUnitedAdversaries)) {
               double range = Math.max(1.0, ModConfigManager.getConfig().unitedAdversariesRange);
               int hostileCount = player.m_9236_()
                  .m_6443_(Mob.class, player.m_20191_().m_82400_(range), mob -> mob instanceof Enemy && mob.m_6084_() && mob.m_5448_() == player)
                  .size();
               if (hostileCount > 0) {
                  float perMobBonus = Math.max(0.0F, ModConfigManager.getConfig().unitedAdversariesPerMobBonus);
                  float maxBonus = Math.max(0.0F, ModConfigManager.getConfig().unitedAdversariesMaxBonus);
                  float bonus = Math.min((float)hostileCount * perMobBonus, maxBonus);
                  float originalAmount = event.getAmount();
                  float modifiedAmount = originalAmount / (1.0F + bonus);
                  if (modifiedAmount != originalAmount) {
                     event.setAmount(modifiedAmount);
                     CurseAdvancementManager.trigger(player, "united_adversaries");
                  }
               }
            }
         }
      }
   }

   @SubscribeEvent
   public static void onStepOnBlock(StepOnBlockEvent event) {
      if (!event.getLevel().f_46443_) {
         if (event.getEntity() instanceof Player player) {
            if (event.getState().m_60734_() instanceof FarmBlock) {
               if (RingUtil.configAndRing(player, ModConfigManager.getConfig().enableClumsyFarmer)) {
                  if (event.getLevel().f_46441_.m_188500_() < ModConfigManager.getConfig().clumsyFarmerChance) {
                     boolean grown = false;
                     BlockPos center = event.getPos();

                     for (int dx = -3; dx <= 3; dx++) {
                        for (int dz = -3; dz <= 3; dz++) {
                           for (int dy = -1; dy <= 2; dy++) {
                              BlockPos pos = center.m_7918_(dx, dy, dz);
                              BlockState cropState = event.getLevel().m_8055_(pos);
                              if (cropState.m_60734_() instanceof CropBlock cropBlock
                                 && !cropBlock.m_52307_(cropState)
                                 && event.getLevel() instanceof ServerLevel serverLevel
                                 && cropState.m_60734_() instanceof net.minecraft.world.level.block.BonemealableBlock bonemeal
                                 && bonemeal.m_214167_(serverLevel, serverLevel.f_46441_, pos, cropState)) {
                                 bonemeal.m_214148_(serverLevel, serverLevel.f_46441_, pos, cropState);
                                 grown = true;
                              }
                           }
                        }
                     }

                     if (grown) {
                        CurseAdvancementManager.trigger(player, "clumsy_farmer");
                     }
                  }
               }
            }
         }
      }
   }

   @SubscribeEvent
   public static void onEnchantmentLevelSet(EnchantmentLevelSetEvent event) {
      Level level = event.getLevel();
      Player nearestPlayer = level.m_45924_(
         (double)event.getPos().m_123341_(), (double)event.getPos().m_123342_(), (double)event.getPos().m_123343_(), 8.0, false
      );
      if (nearestPlayer != null) {
         int originalLevel = event.getEnchantLevel();
         int newLevel = originalLevel;
         if (RingUtil.configAndRing(nearestPlayer, ModConfigManager.getConfig().enableWeakMagicConstitution)) {
            int maximumLevel = Mth.m_14045_(ModConfigManager.getConfig().weakMagicConstitutionMaxLevel, 0, 30);
            newLevel = Math.min(originalLevel, maximumLevel);
         }

         if (newLevel != originalLevel) {
            event.setEnchantLevel(newLevel);
            CurseAdvancementManager.trigger(nearestPlayer, "weak_magic_constitution");
         }
      }
   }

   @SubscribeEvent
   public static void onBonemeal(BonemealEvent event) {
      if (!event.getLevel().m_5776_()) {
         Player player = event.getEntity();
         if (RingUtil.configAndRing(player, ModConfigManager.getConfig().enableOverzealousGrowth)) {
            BlockPos pos = event.getPos();
            BlockState state = event.getLevel().m_8055_(pos);
            if (state.m_60734_() instanceof CropBlock cropBlock) {
               int currentAge = cropBlock.m_52305_(state);
               if (currentAge > 0) {
                  CompoundTag persistentData = player.getPersistentData();
                  CompoundTag growthCounts = persistentData.m_128441_("OverzealousGrowthCounts")
                     ? persistentData.m_128469_("OverzealousGrowthCounts")
                     : new CompoundTag();
                  String posKey = pos.m_123341_() + "," + pos.m_123342_() + "," + pos.m_123343_();
                  int fertCount = growthCounts.m_128451_(posKey);
                  double baseChance = ModConfigManager.getConfig().overzealousGrowthBaseChance;
                  double increment = ModConfigManager.getConfig().overzealousGrowthChanceIncrement;
                  double maxChance = ModConfigManager.getConfig().overzealousGrowthMaxChance;
                  double chance = Math.min(baseChance + (double)fertCount * increment, maxChance);
                  growthCounts.m_128405_(posKey, ++fertCount);
                  persistentData.m_128365_("OverzealousGrowthCounts", growthCounts);
                  if (player.m_9236_().f_46441_.m_188500_() < chance) {
                     if (state.m_60734_() instanceof net.minecraft.world.level.block.BonemealableBlock bonemealable) {
                        if (event.getLevel() instanceof net.minecraft.server.level.ServerLevel serverLevel) {
   bonemealable.m_214148_(serverLevel, player.m_9236_().f_46441_, pos, state);
}
                     }
                     event.setResult(Result.ALLOW);
                     CurseAdvancementManager.trigger(player, "overzealous_growth");
                  }
               }
            }
         }
      }
   }

   @SubscribeEvent
   public static void onBlockPlace(EntityPlaceEvent event) {
      if (event.getEntity() instanceof Player player) {
         if (!player.m_9236_().f_46443_) {
            if (isFoodComaActive(player)) {
               event.setCanceled(true);
            } else if (focusDisturbanceFails(player)) {
               event.setCanceled(true);
               CurseAdvancementManager.trigger(player, "focus_disturbance");
            } else if (RingUtil.configAndRing(player, ModConfigManager.getConfig().enableUnlitObjects) && false) {
               BlockState placedState = event.getPlacedBlock();
               Block placedBlock = placedState.m_60734_();
               BlockPos pos = event.getPos();
               Level level = (Level)event.getLevel();
               boolean extinguished = false;
               if (placedBlock == Blocks.f_50081_) {
                  level.m_7731_(pos, ((Block)ModBlock.EXTINGUISHED_TORCH.get()).m_49966_(), 3);
                  extinguished = true;
               } else if (placedBlock == Blocks.f_50082_) {
                  BlockState extinguishedState = (BlockState)((Block)ModBlock.EXTINGUISHED_WALL_TORCH.get())
                     .m_49966_()
                     .m_61124_(WallTorchBlock.f_58119_, (Direction)placedState.m_61143_(WallTorchBlock.f_58119_));
                  level.m_7731_(pos, extinguishedState, 3);
                  extinguished = true;
               } else if (placedBlock instanceof CampfireBlock) {
                  BlockState replacedState = event.getBlockSnapshot().getReplacedBlock();
                  boolean isNewPlacement = !(replacedState.m_60734_() instanceof CampfireBlock);
                  if (isNewPlacement && (Boolean)placedState.m_61143_(CampfireBlock.f_51227_)) {
                     level.m_7731_(pos, (BlockState)placedState.m_61124_(CampfireBlock.f_51227_, false), 3);
                     extinguished = true;
                  }
               }

               if (extinguished) {
                  CurseAdvancementManager.trigger(player, "unlit_objects");
               }
            }
         }
      }
   }

   @SubscribeEvent
   public static void onDeepSeaEntanglementTick(PlayerTickEvent event) {
      if (event.phase != Phase.END) {
         return;
      }

      Player player = event.player;
      if (player.m_9236_().f_46443_) {
         return;
      }

      if (RingUtil.configAndRing(player, ModConfigManager.getConfig().enableDeepSeaEntanglement)) {
         CompoundTag data = player.getPersistentData();
         if (data.m_128451_("DeepSeaEntanglementSwimTick") != 0) {
            data.m_128405_("DeepSeaEntanglementSwimTick", 0);
         }

         player.m_20301_(player.m_6062_());
      }
   }

   @SubscribeEvent
   public static void onTravelToDimension(EntityTravelToDimensionEvent event) {
      if (event.getEntity() instanceof Player player) {
         if (!player.m_9236_().f_46443_) {
            if (RingUtil.configAndRing(player, ModConfigManager.getConfig().enableShatteredPortal)) {
               if (event.getDimension() != player.m_9236_().m_46472_()) {
                  if (player.m_9236_() instanceof ServerLevel serverLevel) {
                     if (false && destroyPortalAt(serverLevel, player.m_20183_())) {
                        CurseAdvancementManager.trigger(player, "shattered_portal");
                     }
                  }
               }
            }
         }
      }
   }

   @SubscribeEvent
   public static void onPlayerChangedDimension(PlayerChangedDimensionEvent event) {
      Player player = event.getEntity();
      if (!player.m_9236_().f_46443_) {
         if (RingUtil.configAndRing(player, ModConfigManager.getConfig().enableShatteredPortal)) {
            if (player.m_9236_() instanceof ServerLevel serverLevel) {
               if (false && destroyPortalAt(serverLevel, player.m_20183_())) {
                  CurseAdvancementManager.trigger(player, "shattered_portal");
               }

               player.m_5661_(Component.m_237115_("message.ring_of_the_hundred_benedictions.shattered_portal").m_130940_(ChatFormatting.RED), true);
            }
         }
      }
   }

   private static boolean destroyPortalAt(ServerLevel level, BlockPos center) {
      int searchRadius = 5;
      List<BlockPos> portalBlocks = new ArrayList<>();
      List<BlockPos> frameBlocks = new ArrayList<>();
      boolean hasEndPortal = false;

      for (int x = -searchRadius; x <= searchRadius; x++) {
         for (int y = -searchRadius; y <= searchRadius; y++) {
            for (int z = -searchRadius; z <= searchRadius; z++) {
               BlockPos pos = center.m_7918_(x, y, z);
               BlockState state = level.m_8055_(pos);
               if (state.m_60734_() instanceof NetherPortalBlock) {
                  portalBlocks.add(pos);
               } else if (state.m_60734_() instanceof EndPortalBlock) {
                  portalBlocks.add(pos);
                  hasEndPortal = true;
               }
            }
         }
      }

      if (portalBlocks.isEmpty()) {
         return false;
      } else {
         for (BlockPos portalPos : portalBlocks) {
            for (BlockPos neighbor : BlockPos.m_121940_(portalPos.m_7918_(-1, -1, -1), portalPos.m_7918_(1, 1, 1))) {
               BlockState neighborState = level.m_8055_(neighbor);
               Block block = neighborState.m_60734_();
               if (hasEndPortal) {
                  if (block == Blocks.f_50258_) {
                     frameBlocks.add(neighbor.m_7949_());
                  }
               } else if (block == Blocks.f_50080_) {
                  frameBlocks.add(neighbor.m_7949_());
               }
            }
         }

         double centerX = 0.0;
         double centerY = 0.0;
         double centerZ = 0.0;

         for (BlockPos pos : portalBlocks) {
            centerX += (double)pos.m_123341_();
            centerY += (double)pos.m_123342_();
            centerZ += (double)pos.m_123343_();
         }

         centerX = centerX / (double)portalBlocks.size() + 0.5;
         centerY = centerY / (double)portalBlocks.size() + 0.5;
         centerZ = centerZ / (double)portalBlocks.size() + 0.5;

         for (BlockPos pos : portalBlocks) {
            level.m_7731_(pos, Blocks.f_50016_.m_49966_(), 3);
         }

         for (BlockPos pos : frameBlocks) {
            level.m_7731_(pos, Blocks.f_50016_.m_49966_(), 3);
         }

         level.m_254849_(null, centerX, centerY, centerZ, 2.0F, ExplosionInteraction.NONE);
         return true;
      }
   }

   @SubscribeEvent
   public static void onItemCrafted(ItemCraftedEvent event) {
      Player player = event.getEntity();
      if (!player.m_9236_().f_46443_
         && RingUtil.configAndRing(player, ModConfigManager.getConfig().enableFocusDisturbance)
         && player.m_217043_().m_188500_() < 0.5) {
         ItemStack crafted = event.getCrafting();
         crafted.m_41764_(Math.min(crafted.m_41741_(), crafted.m_41613_() * 2));
         CurseAdvancementManager.trigger(player, "focus_disturbance");
      }
   }

   private static boolean focusDisturbanceFails(Player player) {
      if (!RingUtil.configAndRing(player, ModConfigManager.getConfig().enableFocusDisturbance)) {
         return false;
      } else {
         double chance = Mth.m_14008_(ModConfigManager.getConfig().focusDisturbanceChance, 0.0, 1.0);
         return false;
      }
   }

   private static void checkCustomsClearanceDelivery(Player player, long gameTime) {
      CompoundTag persistentData = player.getPersistentData();
      ICustomsClearance customs = (ICustomsClearance)player.getCapability(CustomsClearanceProvider.CUSTOMS_CLEARANCE).orElse(null);
      if (customs != null) {
         migrateLegacyCustomsClearance(persistentData, customs);

         for (ICustomsClearance.PendingItem pendingItem : customs.takeDueItems(gameTime)) {
            ItemStack item = pendingItem.item();
            if (!item.m_41619_()) {
               if (!player.m_36356_(item)) {
                  player.m_36176_(item, false);
               }

               player.m_5661_(
                  Component.m_237115_("message.ring_of_the_hundred_benedictions.customs_clearance.delivered").m_130940_(ChatFormatting.GREEN), false
               );
            }
         }
      }
   }

   private static void migrateLegacyCustomsClearance(CompoundTag persistentData, ICustomsClearance customs) {
      if (persistentData.m_128425_("CustomsClearancePending", 9)) {
         ListTag pendingList = persistentData.m_128437_("CustomsClearancePending", 10);

         for (int i = 0; i < pendingList.size(); i++) {
            CompoundTag entry = pendingList.m_128728_(i);
            ItemStack item = ItemStack.m_41712_(entry.m_128469_("Item"));
            if (!item.m_41619_()) {
               customs.addPendingItem(item, entry.m_128454_("DeliveryTime"));
            }
         }

         persistentData.m_128473_("CustomsClearancePending");
      }
   }

   @SubscribeEvent(
      priority = EventPriority.LOW
   )
   public static void onTimeDistortion(PlayerChangedDimensionEvent event) {
      Player player = event.getEntity();
      if (!player.m_9236_().f_46443_) {
         if (RingUtil.configAndRing(player, ModConfigManager.getConfig().enableTimeDistortion)) {
            if (player.m_9236_() instanceof ServerLevel serverLevel) {
               if (false) {
                  int maxOffset = ModConfigManager.getConfig().timeDistortionMaxOffset;

                  for (int attempt = 0; attempt < 16; attempt++) {
                     double x = player.m_20185_() + (player.m_217043_().m_188500_() - 0.5) * 2.0 * (double)maxOffset;
                     double y = Mth.m_14008_(
                        player.m_20186_() + (double)player.m_217043_().m_188503_(16) - 8.0,
                        (double)serverLevel.m_141937_(),
                        (double)(serverLevel.m_141937_() + serverLevel.m_143344_() - 1)
                     );
                     double z = player.m_20189_() + (player.m_217043_().m_188500_() - 0.5) * 2.0 * (double)maxOffset;
                     if (player.m_20984_(x, y, z, true)) {
                        player.m_5661_(
                           Component.m_237115_("message.ring_of_the_hundred_benedictions.time_distortion").m_130940_(ChatFormatting.DARK_PURPLE), true
                        );
                        CurseAdvancementManager.trigger(player, "time_distortion");
                        break;
                     }
                  }
               }
            }
         }
      }
   }

   @SubscribeEvent
   public static void onChunkThunder(ChunkThunderEvent event) {
      Player player = event.getPlayer();
      if (RingUtil.configAndRing(player, ModConfigManager.getConfig().enableThunderboundOath)) {
         ServerLevel level = event.getLevel();
         int rarity = ModConfigManager.getConfig().thunderboundOathRarity;
         if (false) {
            LightningBolt bolt = (LightningBolt)EntityType.f_20465_.m_20615_(level);
            if (bolt != null) {
               bolt.m_20219_(player.m_20182_());
               if (level.m_7967_(bolt)) {
                  CurseAdvancementManager.trigger(player, "thunderbound_oath");
               }
            }
         }
      }
   }

   @SubscribeEvent
   public static void onPlayerDeathPTSD(LivingDeathEvent event) {
      if (event.getEntity() instanceof Player player) {
         if (RingUtil.configAndRing(player, ModConfigManager.getConfig().enablePTSD)) {
            if (event.getSource().m_7639_() instanceof LivingEntity killer) {
               ResourceLocation killerTypeKey = EntityType.m_20613_(killer.m_6095_());
               String killerType = killerTypeKey.toString();
               CompoundTag data = player.getPersistentData();
               ListTag traumaList = data.m_128425_("PTSDTraumaMobs", 9) ? data.m_128437_("PTSDTraumaMobs", 8) : new ListTag();

               for (int i = 0; i < traumaList.size(); i++) {
                  if (traumaList.m_128778_(i).equals(killerType)) {
                     return;
                  }
               }

               traumaList.add(StringTag.m_129297_(killerType));
               int max = ModConfigManager.getConfig().ptsdMaxTraumaCount;

               while (traumaList.size() > max) {
                  traumaList.remove(0);
               }

               data.m_128365_("PTSDTraumaMobs", traumaList);
            }
         }
      }
   }

   @SubscribeEvent
   public static void onPlayerClone(Clone event) {
      CompoundTag oldData = event.getOriginal().getPersistentData();
      CompoundTag newData = event.getEntity().getPersistentData();
      if (oldData.m_128425_("PTSDTraumaMobs", 9)) {
         newData.m_128365_("PTSDTraumaMobs", oldData.m_128437_("PTSDTraumaMobs", 8).m_6426_());
      }

      if (oldData.m_128425_("BalancedDietCounts", 10)) {
         newData.m_128365_("BalancedDietCounts", oldData.m_128469_("BalancedDietCounts").m_6426_());
      }

      if (oldData.m_128425_("ring_of_the_hundred_benedictions.phantom_gift_last_night", 4)) {
         newData.m_128356_(
            "ring_of_the_hundred_benedictions.phantom_gift_last_night", oldData.m_128454_("ring_of_the_hundred_benedictions.phantom_gift_last_night")
         );
      }

      if (oldData.m_128471_("FirstRingGiven")) {
         newData.m_128379_("FirstRingGiven", true);
      }

      event.getOriginal()
         .getCapability(CustomsClearanceProvider.CUSTOMS_CLEARANCE)
         .ifPresent(
            oldCustoms -> event.getEntity().getCapability(CustomsClearanceProvider.CUSTOMS_CLEARANCE).ifPresent(newCustoms -> newCustoms.copyFrom(oldCustoms))
         );
   }

   @SubscribeEvent
   public static void onPTSDTargeted(LivingChangeTargetEvent event) {
      if (event.getNewTarget() instanceof Player player) {
         if (!player.m_9236_().f_46443_) {
            if (RingUtil.configAndRing(player, ModConfigManager.getConfig().enablePTSD)) {
               CompoundTag data = player.getPersistentData();
               if (data.m_128425_("PTSDTraumaMobs", 9)) {
                  ListTag traumaList = data.m_128437_("PTSDTraumaMobs", 8);
                  String entityType = EntityType.m_20613_(event.getEntity().m_6095_()).toString();

                  for (int i = 0; i < traumaList.size(); i++) {
                     if (traumaList.m_128778_(i).equals(entityType)) {
                        if (applyPTSDDebuff(player)) {
                           CurseAdvancementManager.trigger(player, "ptsd");
                        }

                        return;
                     }
                  }
               }
            }
         }
      }
   }

   private static boolean applyPTSDDebuff(Player player) {
      int duration = ModConfigManager.getConfig().ptsdDebuffDuration;
      int amplifier = ModConfigManager.getConfig().ptsdDebuffAmplifier;
      boolean applied = false;

      for (String effectId : new String[]{"strength", "speed", "regeneration", "resistance"}) {
         net.minecraft.world.effect.MobEffect effect = net.minecraftforge.registries.ForgeRegistries.MOB_EFFECTS
            .getValue(new ResourceLocation("minecraft", effectId));
         if (effect != null) {
            applied |= player.m_7292_(new MobEffectInstance(effect, duration, amplifier, false, false, true));
         }
      }

      return applied;
   }

   static {
      List<MobEffect> effects = new ArrayList<>();

      for (MobEffect effect : ForgeRegistries.MOB_EFFECTS) {
         if (effect.m_19483_() == MobEffectCategory.HARMFUL && effect != MobEffects.f_19602_ && effect != MobEffects.f_19601_ && effect != MobEffects.f_19620_) {
            effects.add(effect);
         }
      }

      HARMFUL_EFFECTS = List.copyOf(effects);
   }

   private static net.minecraft.world.entity.ai.attributes.Attribute ring_of_the_hundred_benedictions$attr(String id) {
      return net.minecraftforge.registries.ForgeRegistries.ATTRIBUTES.getValue(new ResourceLocation("minecraft", id));
   }

   private static void tickLavishTaste(Player player) {
      boolean active = RingUtil.configAndRing(player, ModConfigManager.getConfig().enableLavishTaste);
      net.minecraft.world.entity.ai.attributes.Attribute armorAttr = ring_of_the_hundred_benedictions$attr("generic.armor");
      net.minecraft.world.entity.ai.attributes.Attribute toughAttr = ring_of_the_hundred_benedictions$attr("generic.armor_toughness");
      if (armorAttr == null || toughAttr == null) {
         return;
      }

      net.minecraft.world.entity.ai.attributes.AttributeInstance armorInst = player.m_21051_(armorAttr);
      net.minecraft.world.entity.ai.attributes.AttributeInstance toughInst = player.m_21051_(toughAttr);
      if (armorInst == null || toughInst == null) {
         return;
      }

      for (net.minecraft.world.entity.EquipmentSlot slot : net.minecraft.world.entity.EquipmentSlot.values()) {
         UUID armorId = UUID.nameUUIDFromBytes(("lavish_armor_" + slot.name()).getBytes());
         UUID toughId = UUID.nameUUIDFromBytes(("lavish_tough_" + slot.name()).getBytes());
         armorInst.m_22120_(armorId);
         toughInst.m_22120_(toughId);
         if (!active) {
            continue;
         }

         ItemStack stack = player.m_6844_(slot);
         if (stack.m_41619_() || !(stack.m_41720_() instanceof net.minecraft.world.item.ArmorItem armorItem)) {
            continue;
         }

         CompoundTag tag = stack.m_41783_();
         if (tag == null || !tag.m_128441_("Trim")) {
            continue;
         }

         armorInst.m_22118_(new net.minecraft.world.entity.ai.attributes.AttributeModifier(
            armorId, "Lavish Armor " + slot.name(), (double)armorItem.m_40404_(),
            net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADDITION));
         toughInst.m_22118_(new net.minecraft.world.entity.ai.attributes.AttributeModifier(
            toughId, "Lavish Toughness " + slot.name(), (double)armorItem.m_40405_(),
            net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADDITION));
      }
   }

   @SubscribeEvent
   public static void onMisstepPerilFall(LivingHurtEvent event) {
      if (!(event.getEntity() instanceof Player player)) {
         return;
      }

      if (!RingUtil.configAndRing(player, ModConfigManager.getConfig().enableMisstepPeril)) {
         return;
      }

      if (!event.getSource().m_269533_(net.minecraft.tags.DamageTypeTags.f_268549_)) {
         return;
      }

      CompoundTag data = player.getPersistentData();
      if (!data.m_128441_("MisstepSafeY")) {
         return;
      }

      double x = data.m_128459_("MisstepSafeX");
      double y = data.m_128459_("MisstepSafeY");
      double z = data.m_128459_("MisstepSafeZ");
      if (player instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
         serverPlayer.m_8999_(serverPlayer.m_284548_(), x, y, z, serverPlayer.m_146908_(), serverPlayer.m_146909_());
         event.setAmount(0.0F);
         net.minecraft.world.effect.MobEffect resistance = net.minecraftforge.registries.ForgeRegistries.MOB_EFFECTS
            .getValue(new ResourceLocation("minecraft", "resistance"));
         if (resistance != null) {
            player.m_7292_(new net.minecraft.world.effect.MobEffectInstance(resistance, 60, 0, false, false, true));
         }

         CurseAdvancementManager.trigger(player, "misstep_peril");
      }
   }
 
   @SubscribeEvent
   public static void onWeakenedStrikesHurt(LivingHurtEvent event) {
      if (event.getEntity() instanceof Player player
         && !player.m_9236_().f_46443_
         && RingUtil.configAndRing(player, ModConfigManager.getConfig().enableWeakenedStrikes)) {
         event.setAmount(event.getAmount() * 0.75F);
         CurseAdvancementManager.trigger(player, "weakened_strikes");
      }
   }

   @SubscribeEvent
   public static void onWormHoardLoot(LivingDeathEvent event) {
      LivingEntity victim = event.getEntity();
      if (victim instanceof Silverfish && event.getSource().m_7639_() instanceof Player player) {
         if (RingUtil.configAndRing(player, ModConfigManager.getConfig().enableWormHoard)) {
            Level level = victim.m_9236_();
            ItemStack gift;
            if (level.f_46441_.m_188503_(100) < 15) {
               gift = new ItemStack(Items.f_42594_);
            } else {
               String[] pool = {"minecraft:emerald", "minecraft:diamond", "minecraft:iron_ingot", "minecraft:gold_ingot", "minecraft:cooked_beef"};
               String key = pool[level.f_46441_.m_188503_(pool.length)];
               Item item = ForgeRegistries.ITEMS.getValue(new ResourceLocation(key));
               gift = new ItemStack(item == null ? Items.f_42583_ : item);
            }
            Containers.m_18992_(level, victim.m_20185_(), victim.m_20186_(), victim.m_20189_(), gift);
            CurseAdvancementManager.trigger(player, "worm_hoard");
         }
      }
   }

   private static void tickHollowStomach(Player player) {
      if (RingUtil.configAndRing(player, ModConfigManager.getConfig().enableHollowStomach)) {
         FoodData food = player.m_36324_();
         if (food.m_38702_() < 20) {
            food.m_38705_(Math.min(20, food.m_38702_() + 1));
         }
      }
   }

   private static void tickStarryPath(Player player) {
      if (!RingUtil.configAndRing(player, ModConfigManager.getConfig().enableStarryPath)
         || !BenedictionSupport.isGateOpen(player, "starry_path")) {
         return;
      }
      int tick = player.f_19797_;
      if (tick % 20 == 0) {
         MobEffect glowing = ForgeRegistries.MOB_EFFECTS.getValue(new ResourceLocation("minecraft", "glowing"));
         if (glowing != null) {
            player.m_7292_(new MobEffectInstance(glowing, 220, 0, false, false, true));
         }
      }
      if (tick % 2 != 0) {
         return;
      }
      if (!(player.m_9236_() instanceof net.minecraft.server.level.ServerLevel serverLevel)) {
         return;
      }

      // 以玩家朝向为轴：脚下向身后 10 格、向身前最多 5 区块，贴着地面铺一条彩虹光路
      float yaw = (float)Math.toRadians(player.m_146908_());
      double fx = -Math.sin(yaw);
      double fz = Math.cos(yaw);
      double lx = -fz;
      double lz = fx;
      double px = player.m_20185_();
      double pz = player.m_20189_();
      final int back = 10;
      final int forward = 80;
      final double halfWidth = 2.5;
      final double step = 1.5;
      int rowIndex = 0;
      int parity = tick / 2 & 1;

      for (double d = -back; d <= forward; d += step) {
         rowIndex++;
         if ((rowIndex & 1) != parity) {
            continue;
         }

         double fade = starryPathFade(d, back, forward);
         if (fade <= 0.05) {
            continue;
         }

         for (int lane = 0; lane < 4; lane++) {
            double u = lane / 3.0 * 2.0 - 1.0;
            if (serverLevel.f_46441_.m_188501_() > fade) {
               continue;
            }

            double wx = px + fx * d + lx * u * halfWidth;
            double wz = pz + fz * d + lz * u * halfWidth;
            int groundY = serverLevel.m_5452_(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, new net.minecraft.core.BlockPos((int)Math.floor(wx), 0, (int)Math.floor(wz))).m_123342_();
            double wy = groundY + 0.06;

            org.joml.Vector3f color = rainbowColor((u + 1.0) / 2.0);
            float scale = (float)(0.85 * (0.55 + 0.45 * fade));
            serverLevel.m_8767_(
               new net.minecraft.core.particles.DustParticleOptions(color, scale),
               wx,
               wy,
               wz,
               1,
               0.04,
               0.0,
               0.04,
               0.0
            );
         }

         if (serverLevel.f_46441_.m_188501_() < 0.12 * fade) {
            net.minecraft.core.particles.ParticleOptions star = particle("end_rod");
            if (star != null) {
               double wx = px + fx * d + lx * (serverLevel.f_46441_.m_188501_() * 2.0 - 1.0) * halfWidth;
               double wz = pz + fz * d + lz * (serverLevel.f_46441_.m_188501_() * 2.0 - 1.0) * halfWidth;
               int gy = serverLevel.m_5452_(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, new net.minecraft.core.BlockPos((int)Math.floor(wx), 0, (int)Math.floor(wz))).m_123342_();
               serverLevel.m_8767_(star, wx, gy + 0.15, wz, 1, 0.02, 0.01, 0.02, 0.0);
            }
         }
      }
   }

   /** 身后 10 格与前 2 区块内维持满亮，之后线性渐隐到第 5 区块消失。 */
   private static double starryPathFade(double d, int back, int forward) {
      if (d < 0.0) {
         return Math.max(0.0, 1.0 + d / back);
      }
      double full = 32.0;
      if (d <= full) {
         return 1.0;
      }
      double tail = Math.max(full + 1.0, forward);
      return Math.max(0.0, 1.0 - (d - full) / (tail - full));
   }

   /** 横向位置 0~1 映射到彩虹色。 */
   private static org.joml.Vector3f rainbowColor(double t) {
      double h = Math.max(0.0, Math.min(0.9999, t)) * 6.0;
      int sector = (int)h;
      double f = h - sector;
      double q = 1.0 - f;
      double r;
      double g;
      double b;
      switch (sector) {
         case 0 -> {
            r = 1.0;
            g = f;
            b = 0.0;
         }
         case 1 -> {
            r = q;
            g = 1.0;
            b = 0.0;
         }
         case 2 -> {
            r = 0.0;
            g = 1.0;
            b = f;
         }
         case 3 -> {
            r = 0.0;
            g = q;
            b = 1.0;
         }
         case 4 -> {
            r = f;
            g = 0.0;
            b = 1.0;
         }
         default -> {
            r = 1.0;
            g = 0.0;
            b = q;
         }
      }
      return new org.joml.Vector3f((float)r, (float)g, (float)b);
   }

   private static net.minecraft.core.particles.ParticleOptions PARTICLE_TRAIL;
   private static net.minecraft.core.particles.ParticleOptions PARTICLE_ORBIT;

   private static net.minecraft.core.particles.ParticleOptions particle(String id) {
      if ("end_rod".equals(id)) {
         if (PARTICLE_TRAIL == null) {
            PARTICLE_TRAIL = lookupParticle(id);
         }
         return PARTICLE_TRAIL;
      }
      if (PARTICLE_ORBIT == null) {
         PARTICLE_ORBIT = lookupParticle(id);
      }
      return PARTICLE_ORBIT;
   }

   private static net.minecraft.core.particles.ParticleOptions lookupParticle(String id) {
      net.minecraft.core.particles.ParticleType<?> type = ForgeRegistries.PARTICLE_TYPES.getValue(new ResourceLocation("minecraft", id));
      return type instanceof net.minecraft.core.particles.ParticleOptions options ? options : null;
   }

   private static void tickEndingMoment(Player player) {
      if (RingUtil.configAndRing(player, ModConfigManager.getConfig().enableEndingMoment)
         && player.m_9236_().m_46472_().toString().endsWith("the_end")) {
         MobEffect regen = ForgeRegistries.MOB_EFFECTS.getValue(new ResourceLocation("minecraft", "regeneration"));
         MobEffect absorption = ForgeRegistries.MOB_EFFECTS.getValue(new ResourceLocation("minecraft", "absorption"));
         MobEffect resistance = ForgeRegistries.MOB_EFFECTS.getValue(new ResourceLocation("minecraft", "resistance"));
         if (regen != null) {
            player.m_7292_(new MobEffectInstance(regen, 200, 0, false, false, true));
         }
         if (absorption != null) {
            player.m_7292_(new MobEffectInstance(absorption, 200, 1, false, false, true));
         }
         if (resistance != null) {
            player.m_7292_(new MobEffectInstance(resistance, 200, 0, false, false, true));
         }
      }
   }
}

