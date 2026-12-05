package com.kaleblangley.ring_of_the_hundred_benedictions.event;

import com.kaleblangley.ring_of_the_hundred_benedictions.RingOfTheHundredBenedictions;
import com.kaleblangley.ring_of_the_hundred_benedictions.advancement.CurseAdvancementManager;
import com.kaleblangley.ring_of_the_hundred_benedictions.api.event.EatEvent;
import com.kaleblangley.ring_of_the_hundred_benedictions.config.ModConfigManager;
import com.kaleblangley.ring_of_the_hundred_benedictions.goal.WorldAgainstMeleeAttackGoal;
import com.kaleblangley.ring_of_the_hundred_benedictions.init.ModEventKeys;
import com.kaleblangley.ring_of_the_hundred_benedictions.init.ModSound;
import com.kaleblangley.ring_of_the_hundred_benedictions.init.ModTag;
import com.kaleblangley.ring_of_the_hundred_benedictions.mirage.MirageServerManager;
import com.kaleblangley.ring_of_the_hundred_benedictions.util.RingUtil;
import java.util.Iterator;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Endermite;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.Phantom;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ThrownEnderpearl;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.Tags.EntityTypes;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.event.TickEvent.PlayerTickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.ProjectileImpactEvent;
import net.minecraftforge.event.entity.living.AnimalTameEvent;
import net.minecraftforge.event.entity.living.LivingBreatheEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.ShieldBlockEvent;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent.Tick;
import net.minecraftforge.event.entity.living.LivingSwapItemsEvent.Hands;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.PlayerEvent.PlayerChangedDimensionEvent;
import net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent;
import net.minecraftforge.event.entity.player.PlayerEvent.PlayerRespawnEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;
import net.minecraftforge.registries.ForgeRegistries;

@EventBusSubscriber(
   modid = "ring_of_the_hundred_benedictions",
   bus = Bus.FORGE
)
public class EntityEvent {
   @SubscribeEvent
   public static void onMiragePlayerTick(PlayerTickEvent event) {
      if (event.phase == Phase.END && event.player instanceof ServerPlayer serverPlayer) {
         try {
            MirageServerManager.tick(serverPlayer);
         } catch (Throwable t) {
            org.slf4j.LoggerFactory.getLogger("ring_of_the_hundred_benedictions")
               .error("[AHB] 海市蜃楼 tick 异常（已隔离，不会中断服务器）", t);
         }
      }
   }

   @SubscribeEvent
   public static void onMiragePlayerRespawn(PlayerRespawnEvent event) {
      if (event.getEntity() instanceof ServerPlayer serverPlayer) {
         MirageServerManager.clear(serverPlayer);
      }
   }

   @SubscribeEvent
   public static void onMiragePlayerChangedDimension(PlayerChangedDimensionEvent event) {
      if (event.getEntity() instanceof ServerPlayer serverPlayer) {
         MirageServerManager.clear(serverPlayer);
      }
   }

   @SubscribeEvent
   public static void onMiragePlayerLoggedOut(PlayerLoggedOutEvent event) {
      if (event.getEntity() instanceof ServerPlayer serverPlayer) {
         MirageServerManager.forget(serverPlayer);
      }
   }

   @SubscribeEvent
   public static void entitySpawn(EntityJoinLevelEvent event) {
      Level level = event.getLevel();
      if (level.f_46443_) {
         return;
      }

      if (event.getEntity() instanceof Phantom phantom
         && ModConfigManager.getConfig().enablePhantomGift) {
         double r = 32.0;
         AABB box = new AABB(phantom.m_20185_() - r, phantom.m_20186_() - r, phantom.m_20189_() - r,
            phantom.m_20185_() + r, phantom.m_20186_() + r, phantom.m_20189_() + r);
         List<Player> nearby = level.m_142425_(EntityTypeTest.m_156916_(Player.class), box, player -> true);
         if (nearby.stream().anyMatch(RingUtil::isEquipRing)) {
            event.setCanceled(true);
            return;
         }
      }

      if (event.getEntity() instanceof LivingEntity livingEntity
         && livingEntity instanceof PathfinderMob mob
         && !(mob instanceof RangedAttackMob)
         && ModConfigManager.getConfig().enableWorldAgainst && false) {
         mob.f_21346_
            .m_25352_(0, new NearestAttackableTargetGoal(mob, Player.class, ModConfigManager.getConfig().entityAttackChange, true, false, entity -> {
               if (entity instanceof Player player && RingUtil.isEquipRing(player)) {
                  return true;
               }

               return false;
            }));
         mob.f_21345_.m_25352_(1, new WorldAgainstMeleeAttackGoal(mob, ModConfigManager.getConfig().entityAttackSpeed, true));
      }
   }

   private static boolean isSculkShrieker(Level level, BlockPos pos) {
      ResourceLocation key = ForgeRegistries.BLOCKS.getKey(level.m_8055_(pos).m_60734_());
      return key != null && key.m_135815_().equals("sculk_shrieker");
   }

   @SubscribeEvent
   public static void onDeafeningPlayerTick(PlayerTickEvent event) {

      if (event.phase == Phase.END) {
         Player player = event.player;
         Level level = player.m_9236_();
         if (!level.f_46443_ && !player.m_5833_() && RingUtil.configAndRing(player, ModConfigManager.getConfig().enableDeafening)) {
            int interval = Math.max(1, ModConfigManager.getConfig().deafeningCheckInterval);
            if (player.f_19797_ % interval == 0) {
               if (!ModConfigManager.getConfig().deafeningOnlyInDeepDark || level.m_204166_(player.m_20183_()).m_203565_(Biomes.f_220594_)) {
                  net.minecraft.world.phys.AABB scanBox = player.m_20191_().m_82400_(Math.max(4.0, ModConfigManager.getConfig().deafeningSearchRange));
                  for (net.minecraft.world.entity.item.ItemEntity shard : level.m_6443_(net.minecraft.world.entity.item.ItemEntity.class, scanBox, e -> e.m_6084_())) {
                     ItemStack shardStack = shard.m_32055_();
                     if (shardStack.m_41619_()) {
                        continue;
                     }

                     ResourceLocation shardKey = ForgeRegistries.ITEMS.getKey(shardStack.m_41720_());
                     if (shardKey == null || !shardKey.m_135815_().equals("echo_shard")) {
                        continue;
                     }

                     BlockPos shardPos = shard.m_20183_();
                     boolean onShrieker = isSculkShrieker(level, shardPos) || isSculkShrieker(level, shardPos.m_7495_());
                     if (!onShrieker) {
                        continue;
                     }

                     EntityType<?> wardenType = ForgeRegistries.ENTITY_TYPES.getValue(new ResourceLocation("minecraft", "warden"));
                     net.minecraft.world.entity.monster.warden.Warden warden = wardenType == null
                        ? null
                        : (net.minecraft.world.entity.monster.warden.Warden)wardenType.m_20615_(level);
                     if (warden == null) {
                        continue;
                     }

                     warden.m_7678_(shard.m_20185_(), shard.m_20186_(), shard.m_20189_(), level.m_213780_().m_188501_() * 360.0F, 0.0F);
                     if (level.m_7967_(warden)) {
                        shard.m_146870_();
                        CurseAdvancementManager.trigger(player, "deafening");
                     }
                  }
               }
            }
         }
      }
   }

   @SubscribeEvent
   public static void itemSwap(Hands event) {
      if (RingUtil.configAndRing(event.getEntity(), ModConfigManager.getConfig().enableShieldOnTheRight)
         && event.getItemSwappedToOffHand().m_150930_(Items.f_42740_)) {
         CurseAdvancementManager.trigger(event.getEntity(), "shield_on_the_right");
         if (event.isCanceled() && event.getEntity() instanceof Player player) {
            CurseAdvancementManager.trigger(player, "shield_on_the_right");
         }
      }
   }

   @SubscribeEvent
   public static void breathEvent(LivingBreatheEvent event) {
      if (event.getEntity() instanceof Player player) {
         if (RingUtil.configAndRing(player, ModConfigManager.getConfig().enableLackOfOxygen)) {
            event.setCanBreathe(true);
            event.setCanRefillAir(true);
            event.setConsumeAirAmount(0);
            if (player.m_9236_().f_46441_.m_188503_(200) == 0) {
               CurseAdvancementManager.trigger(player, "lack_of_oxygen");
            }
         }

         if (RingUtil.configAndRing(player, ModConfigManager.getConfig().enableOxygenDeprivation) && player.m_20142_()) {
            event.setCanBreathe(true);
            event.setCanRefillAir(true);
            event.setConsumeAirAmount(0);
            if (player.m_6062_() > player.m_20192_()) {
               player.m_20301_(player.m_6062_());
            }

            if (player.f_19797_ % 100 == 0) {
               CurseAdvancementManager.trigger(player, "oxygen_deprivation");
            }
         }
      }
   }

   @SubscribeEvent
   public static void eatFood(EatEvent event) {
      LivingEntity entity = event.getEntity();
      FoodProperties foodProperties = event.getFoodProperties();
      ItemStack itemStack = event.getItemStack();
      if (RingUtil.configAndRing(entity, ModConfigManager.getConfig().enableGreedyEating)) {
         int newNutrition = Math.min(40, (int)((float)foodProperties.m_38744_() * 2.0F));
         if (newNutrition != foodProperties.m_38744_()) {
            event.setNutrition(newNutrition);
            if (entity instanceof Player player) {
               CurseAdvancementManager.trigger(player, "greedy_eating");
            }
         }
      }

      if (itemStack.m_204117_(ModTag.RAW_FOOD) && RingUtil.configAndRing(entity, ModConfigManager.getConfig().enableWeakStomach)) {
         MobEffect effect = (MobEffect)ForgeRegistries.MOB_EFFECTS.getValue(new ResourceLocation("minecraft", "regeneration"));
         if (effect != null) {
            MobEffectInstance effectInstance = new MobEffectInstance(
               effect, ModConfigManager.getConfig().rawMeatDebuffDuration, ModConfigManager.getConfig().rawMeatDebuffAmplifier
            );
            if (entity.m_7292_(effectInstance) && entity instanceof Player player) {
               CurseAdvancementManager.trigger(player, "weak_stomach");
            }
         }
      }
   }

   @SubscribeEvent
   public static void weakwallEffect(Tick event) {
      if (event.getEntity() instanceof Player player && RingUtil.configAndRing(player, ModConfigManager.getConfig().enableWeakWall)) {
         ItemStack itemStack = event.getItem();
         if (itemStack.m_41720_() instanceof ShieldItem
            && !itemStack.m_41619_()
            && player.f_19797_ % ModConfigManager.getConfig().shieldDurabilityDrainInterval == 0) {
            for (net.minecraft.world.entity.Mob nearbyMob : player.m_9236_()
               .m_45976_(net.minecraft.world.entity.Mob.class, player.m_20191_().m_82400_(6.0))) {
               nearbyMob.m_6469_(player.m_269291_().m_269075_(player), 1.0F);
            }
            CurseAdvancementManager.trigger(player, "weak_wall");
         }
      }
   }

   @SubscribeEvent
   public static void hordeMindEffect(LivingDeathEvent event) {
      if (event.getSource().m_7639_() instanceof Player player && RingUtil.configAndRing(player, ModConfigManager.getConfig().enableHordeMind)) {
         LivingEntity deadEntity = event.getEntity();
         if (deadEntity instanceof Monster && deadEntity.m_9236_().f_46441_.m_188500_() < ModConfigManager.getConfig().hordeMindSpawnChance) {
            EntityType<?> golemType = ForgeRegistries.ENTITY_TYPES.getValue(new ResourceLocation("minecraft", "iron_golem"));
            if (golemType == null) {
               return;
            }

            net.minecraft.world.entity.Entity golem = golemType.m_20615_(deadEntity.m_9236_());
            if (golem == null) {
               return;
            }

            golem.m_6034_(deadEntity.m_20185_(), deadEntity.m_20186_(), deadEntity.m_20189_());
            if (deadEntity.m_9236_().m_7967_(golem)) {
               CurseAdvancementManager.trigger(player, "horde_mind");
            }
         }
      }
   }

   @SubscribeEvent
   public static void onRebornWrath(LivingDeathEvent event) {
      if (event.getEntity() instanceof Player player) {
         if (!player.m_9236_().f_46443_) {
            if (RingUtil.configAndRing(player, ModConfigManager.getConfig().enableRebornWrath)) {
               LivingEntity killer = resolveRebornWrathBoss(player, event);
               if (killer != null) {
                  event.setCanceled(true);
                  player.m_21153_(player.m_21233_());
                  player.m_36324_().m_38705_(20);
                  net.minecraft.world.effect.MobEffect strength = net.minecraftforge.registries.ForgeRegistries.MOB_EFFECTS
                     .getValue(new ResourceLocation("minecraft", "strength"));
                  if (strength != null) {
                     player.m_7292_(new MobEffectInstance(strength, 1200, 1, false, false, true));
                  }

                  CurseAdvancementManager.trigger(player, "reborn_wrath");
               }
            }
         }
      }
   }

   private static LivingEntity resolveRebornWrathBoss(Player player, LivingDeathEvent event) {
      if (event.getSource().m_7639_() instanceof LivingEntity sourceLiving && isRebornWrathBoss(sourceLiving)) {
         return sourceLiving;
      }

      Entity directEntity = event.getSource().m_7640_();
      if (directEntity instanceof LivingEntity directLiving && isRebornWrathBoss(directLiving)) {
         return directLiving;
      }

      if (directEntity instanceof Projectile projectile && projectile.m_19749_() instanceof LivingEntity owner && isRebornWrathBoss(owner)) {
         return owner;
      }

      LivingEntity lastHurtByMob = player.m_21188_();
      return lastHurtByMob != null && isRebornWrathBoss(lastHurtByMob) ? lastHurtByMob : null;
   }

   private static boolean isRebornWrathBoss(LivingEntity livingEntity) {
      EntityType<?> entityType = livingEntity.m_6095_();
      if (entityType.m_204039_(EntityTypes.BOSSES)) {
         return true;
      } else {
         ResourceLocation entityId = EntityType.m_20613_(entityType);

         for (String target : ModConfigManager.getConfig().rebornWrathBossTargets) {
            if (target.startsWith("#")) {
               try {
                  TagKey<EntityType<?>> tagKey = TagKey.m_203882_(Registries.f_256939_, new ResourceLocation(target.substring(1)));
                  if (entityType.m_204039_(tagKey)) {
                     return true;
                  }
               } catch (Exception var8) {
               }
            } else if (target.equals(entityId.toString())) {
               return true;
            }
         }

         return false;
      }
   }

   private static boolean empowerRebornWrathBoss(LivingEntity boss) {
      CompoundTag data = boss.getPersistentData();
      int maxStacks = Math.max(1, ModConfigManager.getConfig().rebornWrathMaxStacks);
      int stacks = Math.min(data.m_128451_("ring_of_the_hundred_benedictions.reborn_wrath_stacks") + 1, maxStacks);
      data.m_128405_("ring_of_the_hundred_benedictions.reborn_wrath_stacks", stacks);
      float healthBonusPerDeath = Math.max(0.0F, ModConfigManager.getConfig().rebornWrathHealthBonusPerDeath);
      float attackBonusPerDeath = Math.max(0.0F, ModConfigManager.getConfig().rebornWrathAttackBonusPerDeath);
      double totalHealthBonus = (double)(healthBonusPerDeath * (float)stacks);
      double totalAttackBonus = (double)(attackBonusPerDeath * (float)stacks);
      AttributeInstance maxHealth = boss.m_21051_(Attributes.f_22276_);
      if (maxHealth != null) {
         maxHealth.m_22120_(ModEventKeys.REBORN_WRATH_HEALTH_UUID);
         if (totalHealthBonus > 0.0) {
            maxHealth.m_22125_(new AttributeModifier(ModEventKeys.REBORN_WRATH_HEALTH_UUID, "Reborn Wrath Health", totalHealthBonus, Operation.MULTIPLY_TOTAL));
         }
      }

      AttributeInstance attackDamage = boss.m_21051_(Attributes.f_22281_);
      if (attackDamage != null) {
         attackDamage.m_22120_(ModEventKeys.REBORN_WRATH_ATTACK_UUID);
         if (totalAttackBonus > 0.0) {
            attackDamage.m_22125_(
               new AttributeModifier(ModEventKeys.REBORN_WRATH_ATTACK_UUID, "Reborn Wrath Attack", totalAttackBonus, Operation.MULTIPLY_TOTAL)
            );
         }
      }

      boss.m_21153_(boss.m_21233_());
      return stacks > 0 && (totalHealthBonus > 0.0 || totalAttackBonus > 0.0);
   }

   @SubscribeEvent
   public static void timeRiftEffect(ProjectileImpactEvent event) {
      if (event.getProjectile() instanceof ThrownEnderpearl enderpearl
         && enderpearl.m_19749_() instanceof Player player
         && RingUtil.configAndRing(player, ModConfigManager.getConfig().enableTimeRift)) {
         Level level = enderpearl.m_9236_();
         if (!level.f_46443_) {
            Vec3 impactPos = enderpearl.m_20182_();
            if (spawnEndermitesAtPosition(impactPos, level, player)) {
               CurseAdvancementManager.trigger(player, "time_rift");
            }
         }
      }
   }

   @SubscribeEvent
   public static void preventAnimalTaming(AnimalTameEvent event) {
      if (event.getTamer() instanceof Player) {
         Player player = event.getTamer();
         if (RingUtil.configAndRing(player, ModConfigManager.getConfig().enableLonelyMaster)) {
            event.setCanceled(true);
            CurseAdvancementManager.trigger(player, "lonely_master");
         }
      }
   }

   @SubscribeEvent
   public static void onShieldBlock(ShieldBlockEvent event) {
      if (event.getEntity() instanceof Player player
         && RingUtil.configAndRing(player, ModConfigManager.getConfig().enableMuscleWeakness)
         && player.m_217043_().m_188503_(100) < ModConfigManager.getConfig().muscleWeaknessChance) {
         net.minecraft.world.entity.Entity attacker = findDamageAttacker(event.getDamageSource());
         if (attacker instanceof LivingEntity livingAttacker && livingAttacker != player) {
            livingAttacker.m_6469_(player.m_269291_().m_269075_(player), event.getBlockedDamage());
         }

         player.m_9236_().m_7605_(player, (byte)30);
         CurseAdvancementManager.trigger(player, "muscle_weakness");
      }
   }

   @SubscribeEvent
   public static void lavaSacrificeEffect(LivingHurtEvent event) {
      if (event.getEntity() instanceof Player player) {
         if (RingUtil.configAndRing(player, ModConfigManager.getConfig().enableLavaSacrifice) && player.m_9236_().m_46472_() == Level.f_46429_) {
            if (player.m_21223_() < player.m_21233_() * 0.3F) {
               net.minecraft.world.entity.Entity attacker = findDamageAttacker(event.getSource());
               if (attacker instanceof LivingEntity living && living != player) {
                  living.m_6469_(player.m_269291_().m_269075_(player), Float.MAX_VALUE);
                  event.setAmount(0.0F);
                  CurseAdvancementManager.trigger(player, "lava_sacrifice");
               }
            }
         }

         if (RingUtil.configAndRing(player, ModConfigManager.getConfig().enableExposedWeakness) && player.m_6144_()) {
            float originalAmount = event.getAmount();
            float modifiedAmount = originalAmount * 2.0F;
            if (modifiedAmount != originalAmount) {
               event.setAmount(modifiedAmount);
               CurseAdvancementManager.trigger(player, "exposed_weakness");
            }
         }
      }

      if (findDamageAttacker(event.getSource()) instanceof Player player && RingUtil.configAndRing(player, ModConfigManager.getConfig().enableFreshWeapon)) {
         ItemStack weapon = player.m_21205_();
         if (weapon.m_41763_()) {
            int maxDamage = weapon.m_41776_();
            int currentDamage = weapon.m_41773_();
            float durabilityRatio = (float)(maxDamage - currentDamage) / (float)maxDamage;
            float originalAmount = event.getAmount();
            float modifiedAmount = originalAmount * (2.0F - Mth.m_14036_(durabilityRatio, 0.0F, 1.0F));
            if (modifiedAmount != originalAmount) {
               event.setAmount(modifiedAmount);
               CurseAdvancementManager.trigger(player, "fresh_weapon");
            }
         }
      }
   }

   private static boolean spawnEndermitesAtPosition(Vec3 position, Level level, Player player) {
      double spawnX = position.f_82479_;
      double spawnY = position.f_82480_;
      double spawnZ = position.f_82481_;

      for (int y = 0; y < 5; y++) {
         double testY = spawnY + (double)y - 2.0;
         BlockPos groundPos = new BlockPos((int)spawnX, (int)testY - 1, (int)spawnZ);
         BlockPos spawnPos = new BlockPos((int)spawnX, (int)testY, (int)spawnZ);
         if (level.m_8055_(groundPos).m_60838_(level, groundPos) && !level.m_8055_(spawnPos).m_60838_(level, spawnPos)) {
            spawnY = testY;
            break;
         }
      }

      Endermite endermite = new Endermite(EntityType.f_20567_, level);
      endermite.m_6034_(spawnX, spawnY, spawnZ);
      endermite.m_6710_((LivingEntity)null);
      endermite.m_21553_(true);
      return level.m_7967_(endermite);
   }

   @SubscribeEvent
   public static void onWeakenedStrikes(LivingHurtEvent event) {
      if (!(event.getEntity() instanceof Player)) {
         Player attacker = null;
         if (event.getSource().m_7639_() instanceof Player player) {
            attacker = player;
         } else if (event.getSource().m_7640_() instanceof Projectile projectile && projectile.m_19749_() instanceof Player player) {
            attacker = player;
         }

         if (attacker != null && RingUtil.configAndRing(attacker, ModConfigManager.getConfig().enableWeakenedStrikes) && false) {
            float multiplier = Math.max(0.0F, Math.min(1.0F, ModConfigManager.getConfig().weakenedStrikesDamageMultiplier));
            float originalAmount = event.getAmount();
            float modifiedAmount = originalAmount * multiplier;
            if (modifiedAmount != originalAmount) {
               event.setAmount(modifiedAmount);
               CurseAdvancementManager.trigger(attacker, "weakened_strikes");
            }
         }
      }
   }

   @SubscribeEvent
   public static void onPatternedAssault(LivingHurtEvent event) {
      if (!(event.getEntity() instanceof Player) && !event.getEntity().m_9236_().f_46443_) {
         LivingEntity target = event.getEntity();
         if (findDamageAttacker(event.getSource()) instanceof Player player
            && RingUtil.configAndRing(player, ModConfigManager.getConfig().enablePatternedAssault)
            && isPatternedAssaultTarget(target)) {
            String method = getPatternedAssaultMethod(event.getSource());
            CompoundTag allMethods = player.getPersistentData().m_128425_("PatternedAssaultMethods", 10)
               ? player.getPersistentData().m_128469_("PatternedAssaultMethods")
               : new CompoundTag();
            String targetKey = target.m_20148_().toString();
            CompoundTag previous = allMethods.m_128469_(targetKey);
            long gameTime = player.m_9236_().m_46467_();
            long resetAfter = (long)ModConfigManager.getConfig().patternedAssaultResetAfterTicks;
            boolean sameRecentMethod = previous.m_128425_("Method", 8)
               && previous.m_128461_("Method").equals(method)
               && (resetAfter <= 0L || gameTime - previous.m_128454_("GameTime") <= resetAfter);
            int repeatCount = previous.m_128451_("RepeatCount");
            if (sameRecentMethod && repeatCount + 1 < 3) {
               previous.m_128405_("RepeatCount", repeatCount + 1);
               previous.m_128359_("Method", method);
               previous.m_128356_("GameTime", gameTime);
               allMethods.m_128365_(targetKey, previous);
               player.getPersistentData().m_128365_("PatternedAssaultMethods", allMethods);
               CurseAdvancementManager.trigger(player, "patterned_assault");
               return;
            }

            previous.m_128405_("RepeatCount", 0);

            previous.m_128359_("Method", method);
            previous.m_128356_("GameTime", gameTime);
            allMethods.m_128365_(targetKey, previous);
            player.getPersistentData().m_128365_("PatternedAssaultMethods", allMethods);
            return;
         }
      }
   }

   private static boolean isPatternedAssaultTarget(LivingEntity target) {
      if (target.m_6095_().m_204039_(EntityTypes.BOSSES)) {
         return true;
      } else {
         ResourceLocation targetId = EntityType.m_20613_(target.m_6095_());
         String[] targets = ModConfigManager.getConfig().patternedAssaultTargets;
         if (targets == null) {
            return false;
         } else {
            for (String configuredTarget : targets) {
               if (configuredTarget != null && !configuredTarget.isBlank()) {
                  if (configuredTarget.startsWith("#")) {
                     try {
                        TagKey<EntityType<?>> tag = TagKey.m_203882_(Registries.f_256939_, new ResourceLocation(configuredTarget.substring(1)));
                        if (target.m_6095_().m_204039_(tag)) {
                           return true;
                        }
                     } catch (Exception var8) {
                     }
                  } else if (configuredTarget.equals(targetId.toString())) {
                     return true;
                  }
               }
            }

            return false;
         }
      }
   }

   private static String getPatternedAssaultMethod(DamageSource source) {
      if (source.m_269533_(DamageTypeTags.f_268524_)) {
         return "projectile";
      } else {
         String messageId = source.m_19385_();
         if (messageId.contains("magic") || messageId.equals("dragonBreath") || messageId.equals("sonic_boom")) {
            return "magic";
         } else if (source.m_269533_(DamageTypeTags.f_268745_)) {
            return "fire";
         } else if (source.m_269533_(DamageTypeTags.f_268415_)) {
            return "explosion";
         } else {
            return source.m_269533_(DamageTypeTags.f_268549_) ? "fall" : "melee";
         }
      }
   }

   @SubscribeEvent
   public static void onUnbalancedWeapon(LivingHurtEvent event) {
      if (!(event.getEntity() instanceof Player)) {
         Player attacker = null;
         if (event.getSource().m_7639_() instanceof Player player) {
            attacker = player;
         } else if (event.getSource().m_7640_() instanceof Projectile projectile && projectile.m_19749_() instanceof Player player) {
            attacker = player;
         }

         if (attacker != null && !attacker.m_21205_().m_41619_() && RingUtil.configAndRing(attacker, ModConfigManager.getConfig().enableUnbalancedWeapon)) {
            double chance = Math.max(0.0, Math.min(1.0, ModConfigManager.getConfig().unbalancedWeaponChance));
            if (!(attacker.m_217043_().m_188500_() >= chance)) {
               float multiplier = 2.0F;
               float originalAmount = event.getAmount();
               float modifiedAmount = originalAmount * multiplier;
               if (modifiedAmount != originalAmount) {
                  event.setAmount(modifiedAmount);
                  CurseAdvancementManager.trigger(attacker, "unbalanced_weapon");
               }
            }
         }
      }
   }

   @SubscribeEvent
   public static void onBloodAndFlesh(LivingHurtEvent event) {
      if (!(event.getEntity() instanceof Player player) || player.m_9236_().f_46443_) {
         return;
      }

      if (RingUtil.configAndRing(player, ModConfigManager.getConfig().enableBloodAndFlesh)) {
         float extraHealthPercent = Math.max(0.0F, ModConfigManager.getConfig().bloodAndFleshExtraDamagePercent);
         int bonus = (int)Math.ceil((double)(player.m_21233_() * extraHealthPercent));
         if (bonus > 0) {
            net.minecraft.world.effect.MobEffect absorption = ForgeRegistries.MOB_EFFECTS.getValue(
               new net.minecraft.resources.ResourceLocation("minecraft", "absorption")
            );
            if (absorption != null) {
               int amplifier = Math.max(0, bonus / 4);
               int duration = 60;
               int current = player.m_21124_(absorption) == null ? 0 : player.m_21124_(absorption).m_19557_();
               player.m_7292_(new net.minecraft.world.effect.MobEffectInstance(absorption, Math.max(duration, current), amplifier, false, false, true));
               CurseAdvancementManager.trigger(player, "blood_and_flesh");
            }
         }
      }
   }

   @SubscribeEvent
   public static void onJustifiedCombatBlessing(LivingHurtEvent event) {
      if (!(event.getEntity() instanceof Player player)) {
         return;
      }

      if (!RingUtil.configAndRing(player, ModConfigManager.getConfig().enableJustifiedCombat)) {
         return;
      }

      LivingEntity attacker = findDamageAttacker(event.getSource());
      if (attacker != null && attacker != player && attacker instanceof net.minecraft.world.entity.Mob
         && !hasJustifiedAttacker(player, attacker)) {
         // only mobs the player never struck first are blocked
         event.setAmount(0.0F);
         event.setCanceled(true);
         CurseAdvancementManager.trigger(player, "justified_combat");
      }
   }

   @SubscribeEvent
   public static void onPlayerHurt(LivingHurtEvent event) {
      if (event.getEntity() instanceof Player player && !player.m_9236_().f_46443_) {
         LivingEntity attacker = findDamageAttacker(event.getSource());
         if (attacker != null && attacker != player) {
            if (RingUtil.configAndRing(player, ModConfigManager.getConfig().enableJustifiedCombat)) {
               recordJustifiedAttacker(player, attacker);
            }

            return;
         }

         return;
      }
   }

   @SubscribeEvent
   public static void onCurseOfMisfortuneDrops(LivingDropsEvent event) {
      if (!event.getEntity().m_9236_().f_46443_ && !event.getDrops().isEmpty()) {
         if (findDamageAttacker(event.getSource()) instanceof Player player
            && RingUtil.configAndRing(player, ModConfigManager.getConfig().enableCurseOfMisfortune)) {
            int rolls = Math.max(1, ModConfigManager.getConfig().curseOfMisfortuneRolls);
            Iterator<ItemEntity> iterator = event.getDrops().iterator();
            boolean dropsChanged = false;

            while (iterator.hasNext()) {
               ItemEntity drop = iterator.next();
               ItemStack stack = drop.m_32055_();
               int originalCount = stack.m_41613_();
               if (originalCount <= 0) {
                  iterator.remove();
                  dropsChanged = true;
               } else {
                  int worstCount = originalCount;

                  for (int roll = 0; roll < rolls; roll++) {
                     worstCount = Math.max(worstCount, 1 + player.m_217043_().m_188503_(originalCount));
                  }

                  if (worstCount <= 0) {
                     iterator.remove();
                     dropsChanged = true;
                  } else if (worstCount != originalCount) {
                     stack.m_41764_(Math.min(stack.m_41741_(), worstCount));
                     dropsChanged = true;
                  }
               }
            }

            if (dropsChanged) {
               CurseAdvancementManager.trigger(player, "curse_of_misfortune");
            }

            return;
         }
      }
   }

   @SubscribeEvent
   public static void onJustifiedCombatTarget(net.minecraftforge.event.entity.living.LivingChangeTargetEvent event) {
      if (!(event.getNewTarget() instanceof Player player)) {
         return;
      }

      if (!(event.getEntity() instanceof net.minecraft.world.entity.Mob mob)) {
         return;
      }

      if (!RingUtil.configAndRing(player, ModConfigManager.getConfig().enableJustifiedCombat)) {
         return;
      }

      if (hasJustifiedAttacker(player, mob)) {
         return;
      }

      event.setNewTarget(null);
      CurseAdvancementManager.trigger(player, "justified_combat");
   }

   private static LivingEntity findDamageAttacker(DamageSource source) {
      Entity sourceEntity = source.m_7639_();
      if (sourceEntity instanceof LivingEntity) {
         return (LivingEntity)sourceEntity;
      } else {
         if (sourceEntity instanceof Projectile projectile) {
            Entity owner = projectile.m_19749_();
            if (owner instanceof LivingEntity) {
               return (LivingEntity)owner;
            }
         }

         Entity directEntity = source.m_7640_();
         if (directEntity instanceof LivingEntity) {
            return (LivingEntity)directEntity;
         } else {
            if (directEntity instanceof Projectile projectilex) {
               Entity var5 = projectilex.m_19749_();
               if (var5 instanceof LivingEntity) {
                  return (LivingEntity)var5;
               }
            }

            return null;
         }
      }
   }

   private static void recordJustifiedAttacker(Player player, LivingEntity attacker) {
      CompoundTag data = player.getPersistentData();
      ListTag attackers = data.m_128437_("ring_of_the_hundred_benedictions.justified_combat_attackers", 8);
      String attackerId = attacker.m_20148_().toString();

      for (int i = 0; i < attackers.size(); i++) {
         if (attackerId.equals(attackers.m_128778_(i))) {
            return;
         }
      }

      attackers.add(StringTag.m_129297_(attackerId));
      data.m_128365_("ring_of_the_hundred_benedictions.justified_combat_attackers", attackers);
   }

   private static boolean hasJustifiedAttacker(Player player, LivingEntity target) {
      ListTag attackers = player.getPersistentData().m_128437_("ring_of_the_hundred_benedictions.justified_combat_attackers", 8);
      String targetId = target.m_20148_().toString();

      for (int i = 0; i < attackers.size(); i++) {
         if (targetId.equals(attackers.m_128778_(i))) {
            return true;
         }
      }

      return false;
   }

   @SubscribeEvent
   public static void onPlayerAttack(AttackEntityEvent event) {
      Player player = event.getEntity();
      if (!player.m_9236_().f_46443_) {
         if (PlayerEvent.isFoodComaActive(player)) {
            event.setCanceled(true);
         } else {
            if (RingUtil.configAndRing(player, ModConfigManager.getConfig().enableFocusDisturbance)) {
               double chance = Math.max(0.0, Math.min(1.0, ModConfigManager.getConfig().focusDisturbanceChance));
               if (chance > 0.0 && player.m_217043_().m_188500_() < chance) {
                  net.minecraft.world.effect.MobEffect strength = ForgeRegistries.MOB_EFFECTS.getValue(new ResourceLocation("minecraft", "strength"));
                  if (strength != null) {
                     player.m_7292_(new MobEffectInstance(strength, 200, 1, false, false, true));
                  }

                  CurseAdvancementManager.trigger(player, "focus_disturbance");
               }
            }

            if (RingUtil.configAndRing(player, ModConfigManager.getConfig().enableJustifiedCombat)
               && event.getTarget() instanceof LivingEntity) {
               // 2.1.0：神祝版「正当战斗」不再限制目标，可攻击中立、友好生物以及史莱姆分裂体
               CurseAdvancementManager.trigger(player, "justified_combat");
            }
         }
      }
   }

   @SubscribeEvent
   public static void onEndingMomentPlayerTick(PlayerTickEvent event) {
      if (event.phase != Phase.END) {
         return;
      }

      Player player = event.player;
      Level level = player.m_9236_();
      if (level.f_46443_ || !RingUtil.isEquipRing(player) || !ModConfigManager.getConfig().enableEndingMoment) {
         return;
      }

      if (level.m_46472_() == Level.f_46430_ && player.f_19797_ % 40 == 0) {
         net.minecraft.world.effect.MobEffect regeneration = ForgeRegistries.MOB_EFFECTS.getValue(new ResourceLocation("minecraft", "regeneration"));
         net.minecraft.world.effect.MobEffect resistance = ForgeRegistries.MOB_EFFECTS.getValue(new ResourceLocation("minecraft", "resistance"));
         if (regeneration != null) {
            player.m_7292_(new MobEffectInstance(regeneration, 200, 1, false, false, true));
         }

         if (resistance != null) {
            player.m_7292_(new MobEffectInstance(resistance, 200, 1, false, false, true));
         }

         CurseAdvancementManager.trigger(player, "ending_moment");
      }
   }

   @SubscribeEvent
   public static void onDraconicFavorProjectile(ProjectileImpactEvent event) {
      net.minecraft.world.entity.projectile.Projectile projectile = event.getProjectile();
      if (projectile.m_9236_().f_46443_) {
         return;
      }

      if (!(event.getRayTraceResult() instanceof EntityHitResult hit)
         || !(hit.m_82443_() instanceof net.minecraft.world.entity.boss.enderdragon.EnderDragon dragon)) {
         return;
      }

      if (projectile.m_9236_().m_46472_() != Level.f_46430_) {
         return;
      }

      boolean white = projectile instanceof net.minecraft.world.entity.projectile.Snowball
         || projectile instanceof net.minecraft.world.entity.projectile.ThrownEgg;
      if (!white || !(projectile.m_19749_() instanceof Player player)
         || !RingUtil.configAndRing(player, ModConfigManager.getConfig().enableDraconicFavor)) {
         return;
      }

      dragon.m_6469_(player.m_269291_().m_269075_(player), 20.0F);
      CurseAdvancementManager.trigger(player, "draconic_favor");
   }

   public static void onDraconicFavor(EntityJoinLevelEvent event) {
      if (!event.getLevel().f_46443_) {
         if (event.getEntity() instanceof AreaEffectCloud cloud) {
            if (cloud.m_19749_() instanceof EnderDragon) {
               if (cloud.m_19745_() == ParticleTypes.f_123799_) {
                  for (Player player : event.getLevel().m_6907_()) {
                     if (false && RingUtil.configAndRing(player, ModConfigManager.getConfig().enableDraconicFavor) && !(player.m_20270_(cloud) > 128.0F)) {
                        AreaEffectCloud playerCloud = new AreaEffectCloud(event.getLevel(), player.m_20185_(), player.m_20186_(), player.m_20189_());
                        playerCloud.m_19718_(player);
                        playerCloud.m_19712_(3.0F);
                        playerCloud.m_19734_(100);
                        playerCloud.m_19724_(ParticleTypes.f_123799_);
                        playerCloud.m_19716_(new MobEffectInstance(MobEffects.f_19602_));
                        if (event.getLevel().m_7967_(playerCloud)) {
                           CurseAdvancementManager.trigger(player, "draconic_favor");
                        }
                     }
                  }
               }
            }
         }
      }
   }
}
