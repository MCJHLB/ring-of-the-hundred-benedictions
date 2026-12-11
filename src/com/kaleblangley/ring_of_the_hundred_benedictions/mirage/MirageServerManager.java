package com.kaleblangley.ring_of_the_hundred_benedictions.mirage;

import com.kaleblangley.ring_of_the_hundred_benedictions.advancement.CurseAdvancementManager;
import com.kaleblangley.ring_of_the_hundred_benedictions.config.ModConfigManager;
import com.kaleblangley.ring_of_the_hundred_benedictions.network.MirageInstancePacket;
import com.kaleblangley.ring_of_the_hundred_benedictions.network.MirageTemplatePacket;
import com.kaleblangley.ring_of_the_hundred_benedictions.network.ModNetwork;
import com.kaleblangley.ring_of_the_hundred_benedictions.util.RingUtil;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraftforge.network.PacketDistributor;

public final class MirageServerManager {
   private static final Map<UUID, MirageServerManager.PlayerState> PLAYERS = new HashMap<>();
   private static long nextInstanceId = 1L;

   private MirageServerManager() {
   }

   public static void tick(ServerPlayer player) {
      if (!player.m_5833_() && RingUtil.configAndRing(player, ModConfigManager.getConfig().enableMirage)) {
         MirageServerManager.PlayerState state = PLAYERS.computeIfAbsent(player.m_20148_(), ignored -> new MirageServerManager.PlayerState());
         Iterator<MirageServerManager.MirageInstance> iterator = state.instances.values().iterator();

         while (iterator.hasNext()) {
            MirageServerManager.MirageInstance instance = iterator.next();
            instance.remainingLifetime--;
            if (instance.dissolving) {
               instance.dissolveRemaining--;
               if (instance.dissolveRemaining <= 0 && !repositionOrRemove(player, state, instance)) {
                  sendRemove(player, instance);
                  iterator.remove();
               }
            } else if (instance.remainingLifetime <= 0 || isPlayerApproaching(player, instance)) {
               beginDissolve(player, instance);
            }
         }

         int maxActiveInstances = Math.max(0, ModConfigManager.getConfig().mirageMaxActiveInstances);
         if (maxActiveInstances > 0 && state.instances.size() < maxActiveInstances) {
            int refreshInterval = state.instances.isEmpty()
               ? Math.max(1, ModConfigManager.getConfig().mirageCheckInterval)
               : Math.max(1, ModConfigManager.getConfig().mirageRefreshInterval);
            if (player.f_19797_ % refreshInterval == 0) {
               double chance = Math.max(0.0, Math.min(1.0, ModConfigManager.getConfig().mirageSpawnChance));
               if (player.m_217043_().m_188500_() < chance) {
                  spawnMirage(player, state);
               }
            }
         }
      } else {
         clear(player);
      }
   }

   public static void clear(ServerPlayer player) {
      MirageServerManager.PlayerState state = PLAYERS.remove(player.m_20148_());
      if (state != null) {
         for (MirageServerManager.MirageInstance instance : state.instances.values()) {
            sendRemove(player, instance);
         }
      }
   }

   public static void forget(ServerPlayer player) {
      PLAYERS.remove(player.m_20148_());
   }

   private static void spawnMirage(ServerPlayer player, MirageServerManager.PlayerState state) {
      Set<String> rejectedSources = new HashSet<>();

      for (int attempt = 0; attempt < 8; attempt++) {
         MirageServerManager.MirageSource source = findSource(player, state, rejectedSources);
         if (source == null && state.instances.isEmpty() && !state.usedSources.isEmpty()) {
            state.usedSources.clear();
            source = findSource(player, state, rejectedSources);
         }

         if (source == null) {
            return;
         }

         MirageServerManager.Vec2 direction = createWrongDirection(player, source.center, player.m_217043_());
         double realDistance = Math.sqrt(source.center.m_123331_(player.m_20183_()));
         double minDistance = Math.max(8.0, ModConfigManager.getConfig().miragePlacementMinDistance);
         double maxDistance = Math.max(minDistance, ModConfigManager.getConfig().miragePlacementMaxDistance);
         double distance = Math.max(minDistance, Math.min(maxDistance, Math.max(realDistance, minDistance)));
         Rotation rotation = Rotation.m_221990_(player.m_217043_());
         BlockPos rawOrigin = calculateOrigin(player, source.center.m_123342_(), source.template, rotation, direction, distance);
         BlockPos origin = snapToGround(player.m_284548_(), rawOrigin);
         if (!tooCloseToExisting(state, origin, source.template, rotation)) {
            MirageServerManager.MirageInstance instance = new MirageServerManager.MirageInstance(
               nextInstanceId++,
               source.template,
               source.sourceKey,
               source.center,
               direction,
               distance,
               origin,
               rotation,
               Math.max(1, ModConfigManager.getConfig().mirageMaxDuration),
               0
            );
            state.instances.put(instance.id, instance);
            state.usedSources.add(source.sourceKey);
            sendTemplateIfNeeded(player, state, source.template);
            sendInstance(player, instance);
            CurseAdvancementManager.trigger(player, "mirage");
            return;
         }

         rejectedSources.add(source.sourceKey);
      }
   }

   private static MirageServerManager.MirageSource findSource(ServerPlayer player, MirageServerManager.PlayerState state) {
      return findSource(player, state, Set.of());
   }

   private static MirageServerManager.MirageSource findSource(ServerPlayer player, MirageServerManager.PlayerState state, Set<String> rejectedSources) {
      ServerLevel level = player.m_284548_();
      int radius = Math.max(16, (int)Math.ceil(ModConfigManager.getConfig().mirageSearchRadius));
      int chunkRadius = radius + 15 >> 4;
      ChunkPos playerChunk = new ChunkPos(player.m_20183_());
      Set<String> seen = new HashSet<>();
      List<MirageServerManager.MirageSourceCandidate> candidates = new ArrayList<>();
      Registry<Structure> structureRegistry = level.m_9598_().m_175515_(Registries.f_256944_);

      for (int chunkX = playerChunk.f_45578_ - chunkRadius; chunkX <= playerChunk.f_45578_ + chunkRadius; chunkX++) {
         for (int chunkZ = playerChunk.f_45579_ - chunkRadius; chunkZ <= playerChunk.f_45579_ + chunkRadius; chunkZ++) {
            LevelChunk chunk = level.m_7726_().m_7131_(chunkX, chunkZ);
            if (chunk != null) {
               for (Entry<Structure, StructureStart> entry : chunk.m_6633_().entrySet()) {
                  StructureStart start = entry.getValue();
                  if (start != null && start.m_73603_()) {
                     Structure structure = entry.getKey();
                     ResourceLocation structureId = structureRegistry.m_7981_(structure);
                     if (structureId != null && !MirageTemplateCatalog.groupsFor(level, structureId).isEmpty()) {
                        String sourceKey = level.m_46472_().m_135782_() + "|" + structureId + "|" + start.m_163625_().m_45588_();
                        if (seen.add(sourceKey) && !state.usedSources.contains(sourceKey) && !rejectedSources.contains(sourceKey)) {
                           BlockPos center = start.m_73601_().m_162394_();
                           double distanceSquared = center.m_123331_(player.m_20183_());
                           if (!(distanceSquared > (double)radius * (double)radius)) {
                              candidates.add(new MirageServerManager.MirageSourceCandidate(sourceKey, structureId, center, distanceSquared));
                           }
                        }
                     }
                  }
               }
            }
         }
      }

      if (candidates.isEmpty()) {
         return null;
      } else {
         candidates.sort((left, right) -> Double.compare(left.distanceSquared, right.distanceSquared));
         int randomOffset = player.m_217043_().m_188503_(candidates.size());

         for (int index = 0; index < candidates.size(); index++) {
            MirageServerManager.MirageSourceCandidate candidate = candidates.get((randomOffset + index) % candidates.size());
            Optional<MirageTemplateData> template = MirageTemplateExtractor.extractForStructure(level, candidate.structureId, player.m_217043_());
            if (template.isPresent()) {
               return new MirageServerManager.MirageSource(candidate.sourceKey, candidate.center, template.get());
            }
         }

         return null;
      }
   }

   private static boolean tooCloseToExisting(MirageServerManager.PlayerState state, BlockPos origin, MirageTemplateData template, Rotation rotation) {
      double minimumSeparation = Math.max(0.0, ModConfigManager.getConfig().mirageMinimumSeparation);
      double centerX = (double)origin.m_123341_() + (double)rotatedWidth(template, rotation) * 0.5;
      double centerZ = (double)origin.m_123343_() + (double)rotatedDepth(template, rotation) * 0.5;
      double halfSize = (double)Math.max(rotatedWidth(template, rotation), rotatedDepth(template, rotation)) * 0.5;

      for (MirageServerManager.MirageInstance existing : state.instances.values()) {
         double existingCenterX = (double)existing.origin.m_123341_() + (double)rotatedWidth(existing.template, existing.rotation) * 0.5;
         double existingCenterZ = (double)existing.origin.m_123343_() + (double)rotatedDepth(existing.template, existing.rotation) * 0.5;
         double existingHalfSize = (double)Math.max(rotatedWidth(existing.template, existing.rotation), rotatedDepth(existing.template, existing.rotation))
            * 0.5;
         double allowedDistance = minimumSeparation + halfSize + existingHalfSize;
         double deltaX = centerX - existingCenterX;
         double deltaZ = centerZ - existingCenterZ;
         if (deltaX * deltaX + deltaZ * deltaZ < allowedDistance * allowedDistance) {
            return true;
         }
      }

      return false;
   }

   private static void beginDissolve(ServerPlayer player, MirageServerManager.MirageInstance instance) {
      if (!instance.dissolving) {
         instance.dissolving = true;
         instance.dissolveRemaining = Math.max(
            1, Math.min(Math.max(1, ModConfigManager.getConfig().mirageDissolveDuration), Math.max(1, instance.remainingLifetime))
         );
         sendInstance(player, instance);
      }
   }

   private static boolean repositionOrRemove(ServerPlayer player, MirageServerManager.PlayerState state, MirageServerManager.MirageInstance instance) {
      int maxRetreats = Math.max(0, ModConfigManager.getConfig().mirageMaxRetreats);
      if (instance.retreatCount < maxRetreats && instance.remainingLifetime > 0) {
         instance.retreatCount++;
         instance.distance = instance.distance + Math.max(8.0, ModConfigManager.getConfig().mirageRetreatDistance);
         instance.origin = calculateOrigin(
            player, instance.realCenter.m_123342_(), instance.template, instance.rotation, instance.wrongDirection, instance.distance
         );
         instance.dissolving = false;
         sendTemplateIfNeeded(player, state, instance.template);
         sendInstance(player, instance);
         return true;
      } else {
         return false;
      }
   }

   private static boolean isPlayerApproaching(ServerPlayer player, MirageServerManager.MirageInstance instance) {
      int width = rotatedWidth(instance.template, instance.rotation);
      int depth = rotatedDepth(instance.template, instance.rotation);
      double radius = Math.max(1.0, ModConfigManager.getConfig().mirageApproachDistance) + (double)Math.max(width, depth) * 0.5;
      return player.m_20275_(
            (double)instance.origin.m_123341_() + (double)width * 0.5,
            (double)instance.origin.m_123342_() + (double)instance.template.sizeY() * 0.5,
            (double)instance.origin.m_123343_() + (double)depth * 0.5
         )
         <= radius * radius;
   }

   private static BlockPos calculateOrigin(
      ServerPlayer player, int y, MirageTemplateData template, Rotation rotation, MirageServerManager.Vec2 direction, double distance
   ) {
      int centerX = (int)Math.floor(player.m_20185_() + direction.x * distance);
      int centerZ = (int)Math.floor(player.m_20189_() + direction.z * distance);
      int width = rotatedWidth(template, rotation);
      int depth = rotatedDepth(template, rotation);
      return new BlockPos(centerX - width / 2, y, centerZ - depth / 2);
   }

   /**
    * 海市蜃楼必须像"地面上真实存在"的假象，而不是浮在半空的玻璃块。
    * 以目标点的地表高度替换原结构所在高度，让幻影贴合当前地形。
    */
   private static BlockPos snapToGround(ServerLevel level, BlockPos origin) {
      int x = origin.m_123341_();
      int z = origin.m_123343_();
      int surface = level.m_5452_(net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE, new BlockPos(x, 0, z)).m_123342_();
      if (surface <= level.m_141937_() + 2) {
         return origin;
      }
      return new BlockPos(x, surface, z);
   }

   private static int rotatedWidth(MirageTemplateData template, Rotation rotation) {
      return rotation != Rotation.CLOCKWISE_90 && rotation != Rotation.COUNTERCLOCKWISE_90 ? template.sizeX() : template.sizeZ();
   }

   private static int rotatedDepth(MirageTemplateData template, Rotation rotation) {
      return rotation != Rotation.CLOCKWISE_90 && rotation != Rotation.COUNTERCLOCKWISE_90 ? template.sizeZ() : template.sizeX();
   }

   private static MirageServerManager.Vec2 createWrongDirection(ServerPlayer player, BlockPos center, RandomSource random) {
      double x = (double)center.m_123341_() + 0.5 - player.m_20185_();
      double z = (double)center.m_123343_() + 0.5 - player.m_20189_();
      double length = Math.sqrt(x * x + z * z);
      if (length < 0.001) {
         x = player.m_20154_().f_82479_;
         z = player.m_20154_().f_82481_;
         length = Math.sqrt(x * x + z * z);
      }

      x /= length;
      z /= length;
      double minAngle = Math.max(0.0, Math.min(89.0, ModConfigManager.getConfig().mirageAngleMinDegrees));
      double maxAngle = Math.max(minAngle, Math.min(89.0, ModConfigManager.getConfig().mirageAngleMaxDegrees));
      double angle = Math.toRadians(minAngle + random.m_188500_() * (maxAngle - minAngle));
      if (random.m_188499_()) {
         angle = -angle;
      }

      double cos = Math.cos(angle);
      double sin = Math.sin(angle);
      return new MirageServerManager.Vec2(x * cos - z * sin, x * sin + z * cos);
   }

   private static void sendTemplateIfNeeded(ServerPlayer player, MirageServerManager.PlayerState state, MirageTemplateData template) {
      if (state.sentTemplates.add(template.hash())) {
         ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new MirageTemplatePacket(template));
      }
   }

   private static void sendInstance(ServerPlayer player, MirageServerManager.MirageInstance instance) {
      ModNetwork.CHANNEL
         .send(
            PacketDistributor.PLAYER.with(() -> player),
            new MirageInstancePacket(
               instance.id,
               instance.template.hash(),
               instance.origin,
               instance.rotation.ordinal(),
               Math.max(1, instance.dissolving ? instance.dissolveRemaining : instance.remainingLifetime),
               instance.retreatCount,
               instance.dissolving,
               false
            )
         );
   }

   private static void sendRemove(ServerPlayer player, MirageServerManager.MirageInstance instance) {
      ModNetwork.CHANNEL
         .send(
            PacketDistributor.PLAYER.with(() -> player),
            new MirageInstancePacket(instance.id, instance.template.hash(), instance.origin, instance.rotation.ordinal(), 0, instance.retreatCount, false, true)
         );
   }

   private static final class MirageInstance {
      private final long id;
      private final MirageTemplateData template;
      private final String sourceKey;
      private final BlockPos realCenter;
      private final MirageServerManager.Vec2 wrongDirection;
      private double distance;
      private BlockPos origin;
      private Rotation rotation;
      private int remainingLifetime;
      private int dissolveRemaining;
      private int retreatCount;
      private boolean dissolving;

      private MirageInstance(
         long id,
         MirageTemplateData template,
         String sourceKey,
         BlockPos realCenter,
         MirageServerManager.Vec2 wrongDirection,
         double distance,
         BlockPos origin,
         Rotation rotation,
         int remainingLifetime,
         int retreatCount
      ) {
         this.id = id;
         this.template = template;
         this.sourceKey = sourceKey;
         this.realCenter = realCenter;
         this.wrongDirection = wrongDirection;
         this.distance = distance;
         this.origin = origin;
         this.rotation = rotation;
         this.remainingLifetime = remainingLifetime;
         this.retreatCount = retreatCount;
      }
   }

   private static record MirageSource(String sourceKey, BlockPos center, MirageTemplateData template) {
   }

   private static record MirageSourceCandidate(String sourceKey, ResourceLocation structureId, BlockPos center, double distanceSquared) {
   }

   private static final class PlayerState {
      private final Map<Long, MirageServerManager.MirageInstance> instances = new HashMap<>();
      private final Set<String> usedSources = new HashSet<>();
      private final Set<Long> sentTemplates = new HashSet<>();
   }

   private static record Vec2(double x, double z) {
   }
}
