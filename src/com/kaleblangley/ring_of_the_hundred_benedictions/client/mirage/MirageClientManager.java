package com.kaleblangley.ring_of_the_hundred_benedictions.client.mirage;

import com.kaleblangley.ring_of_the_hundred_benedictions.config.ModConfigManager;
import com.kaleblangley.ring_of_the_hundred_benedictions.mirage.MirageTemplateData;
import com.kaleblangley.ring_of_the_hundred_benedictions.network.MirageInstancePacket;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent.Stage;

public final class MirageClientManager {
   private static final Map<Long, MirageTemplateData> TEMPLATES = new HashMap<>();
   private static final Map<Long, MirageClientManager.ClientInstance> INSTANCES = new HashMap<>();
   private static ClientLevel activeLevel;

   private MirageClientManager() {
   }

   public static void receiveTemplate(MirageTemplateData template) {
      if (template != null && !template.palette().isEmpty() && !template.blocks().isEmpty()) {
         TEMPLATES.put(template.hash(), template);
      }
   }

   public static void receiveInstance(MirageInstancePacket packet) {
      if (packet.remove()) {
         INSTANCES.remove(packet.instanceId());
      } else {
         Minecraft minecraft = Minecraft.m_91087_();
         if (minecraft.f_91073_ != null) {
            long now = minecraft.f_91073_.m_46467_();
            INSTANCES.put(
               packet.instanceId(),
               new MirageClientManager.ClientInstance(
                  packet.instanceId(),
                  packet.templateHash(),
                  packet.origin(),
                  Math.floorMod(packet.rotation(), 4),
                  packet.retreatCount(),
                  packet.dissolving(),
                  Math.max(1, packet.duration()),
                  now + (long)Math.max(1, packet.duration())
               )
            );
         }
      }
   }

   public static void tick() {
      Minecraft minecraft = Minecraft.m_91087_();
      if (minecraft.f_91073_ == null) {
         clear();
      } else {
         if (activeLevel != null && activeLevel != minecraft.f_91073_) {
            clear();
         }

         activeLevel = minecraft.f_91073_;
         long now = minecraft.f_91073_.m_46467_();
         Iterator<MirageClientManager.ClientInstance> iterator = INSTANCES.values().iterator();

         while (iterator.hasNext()) {
            if (iterator.next().endTick <= now) {
               iterator.remove();
            }
         }
      }
   }

   public static void clear() {
      INSTANCES.clear();
      TEMPLATES.clear();
      activeLevel = null;
   }

   public static void render(RenderLevelStageEvent event) {
      if (event.getStage() == Stage.AFTER_SOLID_BLOCKS) {
         Minecraft minecraft = Minecraft.m_91087_();
         if (minecraft.f_91073_ != null && minecraft.f_91074_ != null && !INSTANCES.isEmpty()) {
            Camera camera = event.getCamera();
            double renderDistance = Math.max(32.0, ModConfigManager.getConfig().mirageRenderDistance);
            double renderDistanceSquared = renderDistance * renderDistance;
            long now = minecraft.f_91073_.m_46467_();
            PoseStack poseStack = event.getPoseStack();
            BufferSource bufferSource = minecraft.m_91269_().m_110104_();
            BlockRenderDispatcher blockRenderer = minecraft.m_91289_();
            boolean rendered = false;

            for (MirageClientManager.ClientInstance instance : INSTANCES.values()) {
               MirageTemplateData template = TEMPLATES.get(instance.templateHash);
               if (template != null) {
                  double centerX = (double)instance.origin.m_123341_() + (double)rotatedWidth(template, instance.rotation) * 0.5;
                  double centerY = (double)instance.origin.m_123342_() + (double)template.sizeY() * 0.5;
                  double centerZ = (double)instance.origin.m_123343_() + (double)rotatedDepth(template, instance.rotation) * 0.5;
                  double distanceSquared = minecraft.f_91074_.m_20275_(centerX, centerY, centerZ);
                  if (!(distanceSquared > renderDistanceSquared)) {
                     double visibility = 1.0;
                     if (instance.dissolving) {
                        visibility = Math.max(0.0, Math.min(1.0, (double)(instance.endTick - now) / (double)instance.phaseDuration));
                     }

                     poseStack.m_85836_();
                     Vec3 cameraPosition = camera.m_90583_();
                     poseStack.m_85837_(
                        (double)instance.origin.m_123341_() - cameraPosition.f_82479_,
                        (double)instance.origin.m_123342_() - cameraPosition.f_82480_,
                        (double)instance.origin.m_123343_() - cameraPosition.f_82481_
                     );

                     for (int index = 0; index < template.blocks().size(); index++) {
                        MirageTemplateData.Block block = template.blocks().get(index);
                        if ((!instance.dissolving || !(blockVisibility(instance.id, index) > visibility))
                           && block.paletteIndex() >= 0
                           && block.paletteIndex() < template.palette().size()) {
                           BlockState state = Block.m_49803_(template.palette().get(block.paletteIndex()));
                           if (!state.m_60795_()) {
                              BlockPos rotated = rotate(block, template, instance.rotation);
                              poseStack.m_85836_();
                              poseStack.m_252880_((float)rotated.m_123341_(), (float)rotated.m_123342_(), (float)rotated.m_123343_());
                              blockRenderer.m_110912_(state, poseStack, bufferSource, 15728880, OverlayTexture.f_118083_);
                              poseStack.m_85849_();
                              rendered = true;
                           }
                        }
                     }

                     poseStack.m_85849_();
                  }
               }
            }

            if (rendered) {
               bufferSource.m_109911_();
            }
         }
      }
   }

   private static BlockPos rotate(MirageTemplateData.Block block, MirageTemplateData template, int rotation) {
      return switch (rotation) {
         case 1 -> new BlockPos(template.sizeZ() - 1 - block.z(), block.y(), block.x());
         case 2 -> new BlockPos(template.sizeX() - 1 - block.x(), block.y(), template.sizeZ() - 1 - block.z());
         case 3 -> new BlockPos(block.z(), block.y(), template.sizeX() - 1 - block.x());
         default -> new BlockPos(block.x(), block.y(), block.z());
      };
   }

   private static int rotatedWidth(MirageTemplateData template, int rotation) {
      return rotation != 1 && rotation != 3 ? template.sizeX() : template.sizeZ();
   }

   private static int rotatedDepth(MirageTemplateData template, int rotation) {
      return rotation != 1 && rotation != 3 ? template.sizeZ() : template.sizeX();
   }

   private static double blockVisibility(long instanceId, int index) {
      long value = instanceId * -7046029254386353131L + (long)index * -4658895280553007687L;
      value ^= value >>> 30;
      value *= -4658895280553007687L;
      value ^= value >>> 27;
      return (double)(value & Long.MAX_VALUE) / 9.223372E18F;
   }

   private static final class ClientInstance {
      private final long id;
      private final long templateHash;
      private final BlockPos origin;
      private final int rotation;
      private final int retreatCount;
      private final boolean dissolving;
      private final int phaseDuration;
      private final long endTick;

      private ClientInstance(long id, long templateHash, BlockPos origin, int rotation, int retreatCount, boolean dissolving, int phaseDuration, long endTick) {
         this.id = id;
         this.templateHash = templateHash;
         this.origin = origin;
         this.rotation = rotation;
         this.retreatCount = retreatCount;
         this.dissolving = dissolving;
         this.phaseDuration = phaseDuration;
         this.endTick = endTick;
      }
   }
}
