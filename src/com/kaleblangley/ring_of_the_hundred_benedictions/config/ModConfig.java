package com.kaleblangley.ring_of_the_hundred_benedictions.config;

import me.shedaniel.autoconfig.ConfigData;
import me.shedaniel.autoconfig.annotation.Config;
import me.shedaniel.autoconfig.annotation.ConfigEntry.Gui.Tooltip;

@Config(
   name = "ring_of_the_hundred_benedictions"
)
public class ModConfig implements ConfigData {
   @Tooltip
   public boolean enableFragileLife = true;
   @Tooltip
   public int reducesHealth = 10;
   @Tooltip
   public boolean enableWorldAgainst = true;
   @Tooltip
   public double entityAttackSpeed = 1.2;
   @Tooltip
   public int entityAttackChange = 50;
   @Tooltip
   public String[] entityFollowRange = new String[0];
   @Tooltip
   public boolean enableGreedyEating = true;
   @Tooltip
   public float hungerReductionPercent = 0.5F;
   @Tooltip
   public boolean enableBackpackLimit = true;
   @Tooltip
   public int maxStackSize = 512;
   @Tooltip
   public boolean enableFullPower = true;
   @Tooltip
   public boolean enableShieldOnTheRight = true;
   @Tooltip
   public boolean enableLackOfOxygen = true;
   @Tooltip
   public double minimumBreathY = 30.0;
   @Tooltip
   public double maximumBreathY = 130.0;
   @Tooltip
   public boolean endCanBreath = true;
   @Tooltip
   public boolean netherCanBreath = true;
   @Tooltip
   public boolean enableSleeplessNights = true;
   @Tooltip
   public boolean enableWeakStomach = true;
   @Tooltip
   public String rawMeatDebuffId = "minecraft:hunger";
   @Tooltip
   public int rawMeatDebuffDuration = 1200;
   @Tooltip
   public int rawMeatDebuffAmplifier = 1;
   @Tooltip
   public boolean enableWeaponless = true;
   @Tooltip
   public boolean enableStarryPath = true;
   @Tooltip
   public int starryPathMinimumLightLevel = 8;
   @Tooltip
   public boolean enableEndWaterBan = true;
   @Tooltip
   public boolean enableGreedyLock = true;
   @Tooltip
   public String[] greedyLockJunkItems = new String[]{
      "minecraft:cobblestone",
      "minecraft:dirt",
      "minecraft:gravel",
      "minecraft:sand",
      "minecraft:stick",
      "minecraft:rotten_flesh",
      "minecraft:bone",
      "minecraft:string",
      "minecraft:leather",
      "minecraft:feather"
   };
   @Tooltip
   public String[] greedyLockHighValueItems = new String[]{
      "minecraft:diamond",
      "minecraft:emerald",
      "minecraft:gold_ingot",
      "minecraft:iron_ingot",
      "minecraft:enchanted_book",
      "minecraft:diamond_sword",
      "minecraft:diamond_pickaxe",
      "minecraft:diamond_axe",
      "minecraft:diamond_shovel",
      "minecraft:diamond_hoe",
      "minecraft:diamond_helmet",
      "minecraft:diamond_chestplate",
      "minecraft:diamond_leggings",
      "minecraft:diamond_boots",
      "minecraft:golden_apple",
      "minecraft:enchanted_golden_apple",
      "minecraft:netherite_scrap",
      "minecraft:netherite_ingot",
      "minecraft:ancient_debris",
      "minecraft:totem_of_undying",
      "minecraft:elytra",
      "minecraft:shulker_shell",
      "minecraft:nether_star",
      "minecraft:dragon_egg",
      "minecraft:heart_of_the_sea",
      "minecraft:nautilus_shell"
   };
   @Tooltip
   public boolean enableHeavyShackles = true;
   @Tooltip
   public double heavyShacklesMovementReduction = 0.25;
   @Tooltip
   public boolean enableWeakenedStrikes = true;
   @Tooltip
   public float weakenedStrikesDamageMultiplier = 0.8F;
   @Tooltip
   public boolean enableSoulSuppression = true;
   @Tooltip
   public float xpReductionPercent = 0.5F;
   @Tooltip
   public boolean enableFragileBody = true;
   @Tooltip
   public boolean enableFragileArmor = true;
   @Tooltip
   public float fragileArmorMultiplier = 0.5F;
   @Tooltip
   public boolean enableSluggishHands = true;
   @Tooltip
   public float multiplyRawSpeed = 0.5F;
   @Tooltip
   public boolean enableLonelyMaster = true;
   @Tooltip
   public boolean enableLostDirection = true;
   @Tooltip
   public boolean enableWeakMagicConstitution = true;
   @Tooltip
   public int weakMagicConstitutionMaxLevel = 2;
   @Tooltip
   public boolean enableWeakSwimmer = true;
   @Tooltip
   public float weakSwimmerSwimSpeedMultiplier = 0.5F;
   @Tooltip
   public float weakSwimmerDrowningDamagePerBlock = 0.05F;
   @Tooltip
   public float weakSwimmerMaxDrowningMultiplier = 3.0F;
   @Tooltip
   public boolean enableCafeteriaLady = true;
   @Tooltip
   public int cafeteriaLadyMinCost = 1;
   @Tooltip
   public int cafeteriaLadyMaxCost = 4;
   @Tooltip
   public boolean enableEndlessQuiz = true;
   @Tooltip
   public int endlessQuizDailyLimit = 3;
   @Tooltip
   public int endlessQuizLevelReduction = 1;
   @Tooltip
   public boolean enableFriendOrFoe = true;
   @Tooltip
   public double friendOrFoeChance = 0.3;
   @Tooltip
   public float friendOrFoeDamage = 8.0F;
   @Tooltip
   public boolean enableIncompetentThief = true;
   @Tooltip
   public int incompetentThiefMinSpawn = 1;
   @Tooltip
   public int incompetentThiefMaxSpawn = 3;
   @Tooltip
   public boolean enableBloodAndFlesh = true;
   @Tooltip
   public float bloodAndFleshExtraDamagePercent = 0.1F;
   @Tooltip
   public boolean enableHordeMind = true;
   @Tooltip
   public double hordeMindSpawnChance = 0.3;
   @Tooltip
   public boolean enableFocusDisturbance = true;
   @Tooltip
   public double focusDisturbanceChance = 0.15;
   @Tooltip
   public boolean enableNeurologicalDegeneration = true;
   @Tooltip
   public int neurologicalDegenerationMinAmplifier = 0;
   @Tooltip
   public int neurologicalDegenerationMaxAmplifier = 1;
   @Tooltip
   public int neurologicalDegenerationMinDuration = 400;
   @Tooltip
   public int neurologicalDegenerationMaxDuration = 800;
   @Tooltip
   public boolean enablePhantomGift = true;
   @Tooltip
   public int phantomGiftAirdropHeight = 12;
   @Tooltip
   public int phantomGiftAirdropCount = 1;
   @Tooltip
   public int phantomGiftAirdropInterval = 200;
   @Tooltip
   public String[] phantomGiftAirdropMobs = new String[]{"minecraft:zombie", "minecraft:skeleton", "minecraft:spider", "minecraft:creeper"};
   @Tooltip
   public boolean enableSocialParadox = true;
   @Tooltip
   public float socialParadoxPriceIncreaseRatio = 0.5F;
   @Tooltip
   public boolean enablePressureDisorder = true;
   @Tooltip
   public double pressureDisorderLowY = 0.0;
   @Tooltip
   public double pressureDisorderHighY = 200.0;
   @Tooltip
   public double pressureDisorderMaxSpeedReduction = 0.5;
   @Tooltip
   public double pressureDisorderMaxGravityIncrease = 1.0;
   @Tooltip
   public double pressureDisorderRange = 64.0;
   @Tooltip
   public boolean enableLossOfSynchronicity = true;
   @Tooltip
   public boolean enableFleshCollapse = true;
   @Tooltip
   public float fleshCollapseHealthPercent = 0.5F;
   @Tooltip
   public float fleshCollapseHungerPercent = 0.5F;
   @Tooltip
   public boolean enableSlowRecovery = true;
   @Tooltip
   public boolean enableWeakWall = true;
   @Tooltip
   public int shieldDurabilityDrainInterval = 20;
   @Tooltip
   public int shieldDurabilityDrainAmount = 1;
   @Tooltip
   public boolean enableRegenerationBan = true;
   @Tooltip
   public int regenerationBanDelay = 40;
   @Tooltip
   public float regenerationBanMinimumAmount = 2.0F;
   @Tooltip
   public boolean enablePotionConflicts = true;
   @Tooltip
   public float potionConflictsBeneficialDurationMultiplier = 0.5F;
   @Tooltip
   public float potionConflictsHarmfulDurationMultiplier = 1.5F;
   @Tooltip
   public boolean enableNoShelter = true;
   @Tooltip
   public double noShelterExtraReach = 2.0;
   @Tooltip
   public boolean enableBadLuck = true;
   @Tooltip
   public double badLuckChance = 0.5;
   @Tooltip
   public boolean enableTimeRift = true;
   @Tooltip
   public boolean enableTimeDistortion = true;
   @Tooltip
   public double timeDistortionChance = 0.5;
   @Tooltip
   public int timeDistortionMaxOffset = 64;
   @Tooltip
   public boolean enableAbandonedByPoseidon = true;
   @Tooltip
   public float abandonedByPoseidonLuckPenalty = 40.0F;

   @Tooltip
   public double abandonedByPoseidonOreChance = 0.75;
   @Tooltip
   public boolean enableDepthCharge = true;
   @Tooltip
   public double depthChargeTntChance = 0.05;
   @Tooltip
   public double depthChargeMobChance = 0.08;
   @Tooltip
   public String[] depthChargeHostileMobs = new String[]{
      "minecraft:zombie", "minecraft:skeleton", "minecraft:spider", "minecraft:creeper", "minecraft:enderman", "minecraft:witch", "minecraft:drowned"
   };
   @Tooltip
   public boolean enableOutlineMaster = true;
   @Tooltip
   public float outlineMasterInaccuracyIncrease = 0.8F;
   @Tooltip
   public boolean enableRebornWrath = true;
   @Tooltip
   public int rebornWrathMaxStacks = 8;
   @Tooltip
   public float rebornWrathHealthBonusPerDeath = 0.2F;
   @Tooltip
   public float rebornWrathAttackBonusPerDeath = 0.15F;
   @Tooltip
   public String[] rebornWrathBossTargets = new String[]{"#forge:bosses", "minecraft:ender_dragon", "minecraft:wither"};
   @Tooltip
   public boolean enableOxygenDeprivation = true;
   @Tooltip
   public int sprintingAirConsumption = 2;
   @Tooltip
   public boolean enableWormHoard = true;
   @Tooltip
   public double wormHoardSpawnChance = 0.05;
   @Tooltip
   public int wormHoardMaxSilverfish = 1;
   @Tooltip
   public String[] wormHoardTargetBlocks = new String[]{"minecraft:stone", "#forge:stone"};
   @Tooltip
   public boolean enableHypocrisyBody = true;
   @Tooltip
   public int fragileBodyMaxInvulnerableTime = 5;
   @Tooltip
   public boolean enableGreedyTome = true;
   @Tooltip
   public double greedyTomeCostMultiplier = 2.0;
   @Tooltip
   public boolean enableGrindingWear = true;
   @Tooltip
   public double grindingWearDurabilityLossPercent = 0.1;
   @Tooltip
   public boolean enableWaterShackles = true;
   @Tooltip
   public double waterShacklesSlowdown = 0.5;
   @Tooltip
   public boolean enableMisstepPeril = true;
   @Tooltip
   public boolean enableLavishTaste = true;
   @Tooltip
   public boolean enableShatteredEye = true;
   @Tooltip
   public boolean enableDraconicFavor = true;
   @Tooltip
   public boolean enableUnfairTrader = true;
   @Tooltip
   public double unfairTraderChance = 0.6;
   @Tooltip
   public boolean enableExposedWeakness = true;
   @Tooltip
   public float exposedWeaknessDamageMultiplier = 2.0F;
   @Tooltip
   public boolean enableJustifiedCombat = true;
   @Tooltip
   public boolean enableFoodComa = true;
   @Tooltip
   public int foodComaDuration = 40;
   @Tooltip
   public boolean enableBarrenHarvest = true;
   @Tooltip
   public double barrenHarvestChance = 0.2;
   @Tooltip
   public boolean enableSlipperyAdventure = true;
   @Tooltip
   public float slipperyAdventureFriction = 0.98F;
   @Tooltip
   public boolean enableHostileFlora = true;
   @Tooltip
   public float hostileFloraDamage = 1.0F;
   @Tooltip
   public boolean enableDeepSeaEntanglement = true;
   @Tooltip
   public double deepSeaEntanglementSinkingSpeed = 0.12;
   @Tooltip
   public int deepSeaEntanglementSwimTime = 10;
   @Tooltip
   public int deepSeaEntanglementRecoverTime = 10;
   @Tooltip
   public boolean enableBalancedDiet = true;
   @Tooltip
   public int balancedDietThreshold = 5;
   @Tooltip
   public float balancedDietReductionPerExtra = 0.15F;
   @Tooltip
   public float balancedDietMaxReduction = 0.8F;
   @Tooltip
   public boolean enableUnitedAdversaries = true;
   @Tooltip
   public double unitedAdversariesRange = 16.0;
   @Tooltip
   public float unitedAdversariesPerMobBonus = 0.05F;
   @Tooltip
   public float unitedAdversariesMaxBonus = 1.0F;
   @Tooltip
   public boolean enableBleedingWound = true;
   @Tooltip
   public double bleedingWoundChance = 0.2;
   @Tooltip
   public int bleedingWoundDuration = 100;
   @Tooltip
   public int bleedingWoundInterval = 20;
   @Tooltip
   public float bleedingWoundDamage = 1.0F;
   @Tooltip
   public boolean enableFeastOrFamine = true;
   @Tooltip
   public int feastOrFamineLowFoodLevel = 6;
   @Tooltip
   public int feastOrFamineHighFoodLevel = 18;
   @Tooltip
   public float feastOrFamineLowSaturation = 1.0F;
   @Tooltip
   public float feastOrFamineHighSaturation = 10.0F;
   @Tooltip
   public int feastOrFamineDebuffDuration = 40;
   @Tooltip
   public int feastOrFamineDebuffAmplifier = 0;
   @Tooltip
   public boolean enablePulmonaryFibrosis = true;
   @Tooltip
   public int pulmonaryFibrosisAirReduction = 150;
   @Tooltip
   public boolean enableBargainingPower = true;
   @Tooltip
   public float bargainingPowerPriceMultiplier = 1.0F;
   @Tooltip
   public int bargainingPowerMaxExtraCost = 64;
   @Tooltip
   public boolean enableHollowStomach = true;
   @Tooltip
   public int hollowStomachMaxHunger = 15;
   @Tooltip
   public boolean enableDistantDeflection = true;
   @Tooltip
   public float distantDeflectionMaxDamage = 10.0F;
   @Tooltip
   public float distantDeflectionRangedDamageMultiplier = 0.5F;
   @Tooltip
   public boolean enablePTSD = true;
   @Tooltip
   public int ptsdDebuffDuration = 200;
   @Tooltip
   public int ptsdDebuffAmplifier = 0;
   @Tooltip
   public int ptsdMaxTraumaCount = 10;
   @Tooltip
   public boolean enableCurseOfMisfortune = true;
   @Tooltip
   public int curseOfMisfortuneRolls = 3;
   @Tooltip
   public boolean enableLactoseIntolerance = true;
   @Tooltip
   public boolean enableThunderboundOath = true;
   @Tooltip
   public int thunderboundOathRarity = 2000;
   @Tooltip
   public boolean enableLavaSacrifice = true;
   @Tooltip
   public int lavaSacrificeFireDuration = 100;
   @Tooltip
   public boolean enableDilapidatedWarrior = true;
   @Tooltip
   public boolean enableDodgyMerchant = true;
   @Tooltip
   public double dodgyMerchantSwapChance = 0.15;
   @Tooltip
   public String[] dodgyMerchantJunkItems = new String[]{
      "minecraft:rotten_flesh",
      "minecraft:bone",
      "minecraft:string",
      "minecraft:spider_eye",
      "minecraft:gunpowder",
      "minecraft:slime_ball",
      "minecraft:leather",
      "minecraft:feather",
      "minecraft:rabbit_hide",
      "minecraft:phantom_membrane",
      "minecraft:cobblestone",
      "minecraft:dirt",
      "minecraft:gravel",
      "minecraft:sand",
      "minecraft:wheat_seeds",
      "minecraft:beetroot_seeds",
      "minecraft:melon_seeds",
      "minecraft:pumpkin_seeds",
      "minecraft:poisonous_potato",
      "minecraft:dead_bush",
      "minecraft:stick",
      "minecraft:paper",
      "minecraft:clay_ball",
      "minecraft:brick"
   };
   @Tooltip
   public boolean enableFreshWeapon = true;
   @Tooltip
   public boolean enableBefuddledArtisan = true;
   @Tooltip
   public double befuddledArtisanChance = 0.3;
   @Tooltip
   public double befuddledArtisanDurabilityLossPercent = 0.5;
   @Tooltip
   public double befuddledArtisanCountLossPercent = 0.5;
   @Tooltip
   public boolean enableOverburdened = true;
   @Tooltip
   public int overburdenedItemThreshold = 72;
   @Tooltip
   public double overburdenedMovementReduction = 0.25;
   @Tooltip
   public float overburdenedFallDamageMultiplier = 1.5F;
   @Tooltip
   public boolean enableShatteredPortal = true;
   @Tooltip
   public boolean enableUnbalancedWeapon = true;
   @Tooltip
   public double unbalancedWeaponChance = 0.15;
   @Tooltip
   public float unbalancedWeaponDamageMultiplier = 0.5F;
   @Tooltip
   public boolean enableCustomsClearance = true;
   @Tooltip
   public int customsClearanceMinLevel = 3;
   @Tooltip
   public int customsClearanceWaitDays = 3;
   @Tooltip
   public boolean enableOverzealousGrowth = true;
   @Tooltip
   public double overzealousGrowthBaseChance = 0.1;
   @Tooltip
   public double overzealousGrowthChanceIncrement = 0.15;
   @Tooltip
   public double overzealousGrowthMaxChance = 0.9;
   @Tooltip
   public boolean enableClumsyFarmer = true;
   @Tooltip
   public double clumsyFarmerChance = 0.01;
   @Tooltip
   public boolean enableMirage = true;
   @Tooltip
   public int mirageRefreshInterval = 600;
   @Tooltip
   public int mirageMaxActiveInstances = 3;
   @Tooltip
   public double mirageMinimumSeparation = 32.0;
   @Tooltip
   public double mirageSpawnChance = 0.2;
   @Tooltip
   public int mirageCheckInterval = 100;
   @Tooltip
   public double mirageSearchRadius = 192.0;
   @Tooltip
   public double miragePlacementMinDistance = 48.0;
   @Tooltip
   public double miragePlacementMaxDistance = 128.0;
   @Tooltip
   public double mirageAngleMinDegrees = 25.0;
   @Tooltip
   public double mirageAngleMaxDegrees = 50.0;
   @Tooltip
   public double mirageRetreatDistance = 32.0;
   @Tooltip
   public double mirageApproachDistance = 18.0;
   @Tooltip
   public int mirageMaxDuration = 1200;
   @Tooltip
   public int mirageDissolveDuration = 30;
   @Tooltip
   public int mirageMaxRetreats = 3;
   @Tooltip
   public int mirageMaxRenderBlocks = 4096;
   @Tooltip
   public double mirageRenderDistance = 256.0;
   @Tooltip
   public boolean enableSinglePurposeTools = true;
   @Tooltip
   public boolean enableMuscleWeakness = true;
   @Tooltip
   public int muscleWeaknessChance = 30;
   @Tooltip
   public boolean enableRottingHunger = true;
   @Tooltip
   public int rottingHungerExpireTime = 24000;
   @Tooltip
   public boolean enableOverhealing = true;
   @Tooltip
   public double overhealingChance = 0.3;
   @Tooltip
   public int overhealingCooldown = 100;
   @Tooltip
   public float overhealingMinimumAmount = 2.0F;
   @Tooltip
   public boolean enablePatternedAssault = true;
   @Tooltip
   public String[] patternedAssaultTargets = new String[]{"#forge:bosses", "minecraft:warden"};
   @Tooltip
   public int patternedAssaultResetAfterTicks = 600;
   @Tooltip
   public boolean enableUnlitObjects = true;
   @Tooltip
   public boolean enableIceRink = true;
   @Tooltip
   public float iceRinkFriction = 0.98F;
   @Tooltip
   public boolean enableTerribleCook = true;
   @Tooltip
   public double terribleCookChance = 0.2;
   @Tooltip
   public String[] terribleCookDebuffIds = new String[0];
   @Tooltip
   public int terribleCookDebuffDuration = 200;
   @Tooltip
   public double terribleCookPlayerRange = 16.0;
   @Tooltip
   public boolean enableDeafening = true;
   @Tooltip
   public boolean deafeningOnlyInDeepDark = true;
   @Tooltip
   public double deafeningSpawnChance = 0.01;
   @Tooltip
   public int deafeningCheckInterval = 200;
   @Tooltip
   public double deafeningSearchRange = 32.0;
   @Tooltip
   public boolean enableEndingMoment = true;
   @Tooltip
   public float endingMomentVolume = 1.0F;
   @Tooltip
   public float endingMomentBasePitch = 1.0F;
   @Tooltip
   public float endingMomentPitchIncrease = 0.1F;
   @Tooltip
   public float endingMomentMaxPitch = 2.0F;
   @Tooltip
   public double endingMomentRange = 128.0;
   @Tooltip
   public int endingMomentLoopInterval = 1200;
   @Tooltip
   public int endingMomentDarknessDuration = 80;
   @Tooltip
   public boolean enableTaotieMight = true;
   @Tooltip
   public int taotieUniqueFoodsPerBonus = 1;
   @Tooltip
   public double taotieHealthBonus = 2.0;
   @Tooltip
   public double taotieArmorBonus = 1.0;
   @Tooltip
   public double taotieAttackBonus = 1.0;
   @Tooltip
   public int taotieMaxStacks = 10;
}
