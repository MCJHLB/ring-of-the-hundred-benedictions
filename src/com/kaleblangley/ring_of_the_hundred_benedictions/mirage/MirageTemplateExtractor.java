package com.kaleblangley.ring_of_the_hundred_benedictions.mirage;

import com.kaleblangley.ring_of_the_hundred_benedictions.config.ModConfigManager;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.Map.Entry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

public final class MirageTemplateExtractor {
   private MirageTemplateExtractor() {
   }

   public static Optional<MirageTemplateData> extractForStructure(ServerLevel level, ResourceLocation structureId, RandomSource random) {
      List<MirageTemplateCatalog.TemplateGroup> groups = MirageTemplateCatalog.groupsFor(level, structureId);
      if (groups.isEmpty()) {
         return Optional.empty();
      } else {
         MirageTemplateCatalog.TemplateGroup group = groups.get(random.m_188503_(groups.size()));
         List<ResourceLocation> templateIds = new ArrayList<>(group.templates());
         List<MirageTemplateData> pieces = new ArrayList<>();
         if (group.pieceCount() > 1 && !templateIds.isEmpty()) {
            ResourceLocation anchor = templateIds.remove(0);
            Optional<MirageTemplateData> anchorTemplate = extract(level, anchor, random);
            anchorTemplate.ifPresent(pieces::add);
            if (anchorTemplate.isEmpty()) {
               templateIds.add(anchor);
            }
         }

         shuffle(templateIds, random);

         for (ResourceLocation templateId : templateIds) {
            if (pieces.size() >= group.pieceCount()) {
               break;
            }

            Optional<MirageTemplateData> piece = extract(level, templateId, random);
            piece.ifPresent(pieces::add);
         }

         if (pieces.isEmpty()) {
            return Optional.empty();
         } else {
            return pieces.size() == 1 ? Optional.of(pieces.get(0)) : combine(pieces, group.layout());
         }
      }
   }

   public static Optional<MirageTemplateData> extract(ServerLevel level, ResourceLocation templateId, RandomSource random) {
      Optional<StructureTemplate> templateOptional = level.m_215082_().m_230407_(templateId);
      if (templateOptional.isEmpty()) {
         return Optional.empty();
      } else {
         CompoundTag saved = templateOptional.get().m_74618_(new CompoundTag());
         ListTag palette = choosePalette(saved, random);
         if (palette.isEmpty()) {
            return Optional.empty();
         } else {
            int[] stateIds = new int[palette.size()];
            BlockState[] states = new BlockState[palette.size()];
            Map<Integer, Integer> localPalette = new HashMap<>();
            List<MirageTemplateExtractor.RawBlock> rawBlocks = new ArrayList<>();
            Set<BlockPos> occupied = new HashSet<>();

            for (int index = 0; index < palette.size(); index++) {
               CompoundTag stateTag = palette.m_128728_(index);
               BlockState state = NbtUtils.m_247651_(level.m_9598_().m_255025_(Registries.f_256747_), stateTag);
               states[index] = state;
               stateIds[index] = Block.m_49956_(state);
            }

            if (!saved.m_128425_("blocks", 9)) {
               return Optional.empty();
            } else {
               ListTag blocks = saved.m_128437_("blocks", 10);

               for (int index = 0; index < blocks.size(); index++) {
                  CompoundTag blockTag = blocks.m_128728_(index);
                  int stateIndex = blockTag.m_128451_("state");
                  if (stateIndex >= 0 && stateIndex < states.length) {
                     ListTag positionTag = blockTag.m_128437_("pos", 3);
                     if (positionTag.size() >= 3) {
                        BlockPos position = new BlockPos(positionTag.m_128763_(0), positionTag.m_128763_(1), positionTag.m_128763_(2));
                        BlockState state = states[stateIndex];
                        if (!state.m_60795_() && !state.m_60713_(Blocks.f_50454_) && !(state.m_60734_() instanceof EntityBlock)) {
                           int localIndex = localPalette.computeIfAbsent(stateIds[stateIndex], ignored -> localPalette.size());
                           rawBlocks.add(new MirageTemplateExtractor.RawBlock(position, localIndex));
                           occupied.add(position);
                        }
                     }
                  }
               }

               if (rawBlocks.isEmpty()) {
                  return Optional.empty();
               } else {
                  List<MirageTemplateData.Block> shell = new ArrayList<>();

                  for (MirageTemplateExtractor.RawBlock raw : rawBlocks) {
                     boolean exterior = false;

                     for (Direction direction : Direction.values()) {
                        if (!occupied.contains(raw.position.m_121945_(direction))) {
                           exterior = true;
                           break;
                        }
                     }

                     if (exterior) {
                        shell.add(new MirageTemplateData.Block(raw.position.m_123341_(), raw.position.m_123342_(), raw.position.m_123343_(), raw.paletteIndex));
                     }
                  }

                  if (shell.isEmpty()) {
                     for (MirageTemplateExtractor.RawBlock raw : rawBlocks) {
                        shell.add(new MirageTemplateData.Block(raw.position.m_123341_(), raw.position.m_123342_(), raw.position.m_123343_(), raw.paletteIndex));
                     }
                  }

                  int maxBlocks = Math.max(1, ModConfigManager.getConfig().mirageMaxRenderBlocks);
                  if (shell.size() > maxBlocks) {
                     shell.sort(Comparator.comparingLong(block -> stableBlockOrder(block, saved.hashCode())));
                     shell = new ArrayList<>(shell.subList(0, maxBlocks));
                  }

                  List<Integer> compactPalette = new ArrayList<>(localPalette.size());
                  compactPalette.addAll(Collections.nCopies(localPalette.size(), 0));

                  for (Entry<Integer, Integer> entry : localPalette.entrySet()) {
                     compactPalette.set(entry.getValue(), entry.getKey());
                  }

                  ListTag sizeTag = saved.m_128437_("size", 3);
                  int sizeX = sizeTag.size() > 0 ? sizeTag.m_128763_(0) : 1;
                  int sizeY = sizeTag.size() > 1 ? sizeTag.m_128763_(1) : 1;
                  int sizeZ = sizeTag.size() > 2 ? sizeTag.m_128763_(2) : 1;
                  return Optional.of(new MirageTemplateData(sizeX, sizeY, sizeZ, compactPalette, shell));
               }
            }
         }
      }
   }

   private static Optional<MirageTemplateData> combine(List<MirageTemplateData> pieces, MirageTemplateCatalog.TemplateGroup.Layout layout) {
      int maxWidth = pieces.stream().mapToInt(MirageTemplateData::sizeX).max().orElse(1);
      int maxDepth = pieces.stream().mapToInt(MirageTemplateData::sizeZ).max().orElse(1);
      int spacingX = Math.max(12, maxWidth + 8);
      int spacingZ = Math.max(12, maxDepth + 8);
      int[][] slots = new int[][]{{0, 0}, {-1, 0}, {1, 0}, {0, -1}, {0, 1}, {-1, -1}, {1, -1}, {-1, 1}, {1, 1}};
      List<MirageTemplateExtractor.PlacedPiece> placedPieces = new ArrayList<>();
      if (layout == MirageTemplateCatalog.TemplateGroup.Layout.VERTICAL) {
         int y = 0;

         for (MirageTemplateData piece : pieces) {
            placedPieces.add(new MirageTemplateExtractor.PlacedPiece(piece, 0, y, 0));
            y += piece.sizeY();
         }
      } else {
         for (int index = 0; index < pieces.size(); index++) {
            int[] slot = index < slots.length ? slots[index] : new int[]{index % 3 - 1, index / 3 - 1};
            placedPieces.add(new MirageTemplateExtractor.PlacedPiece(pieces.get(index), slot[0] * spacingX, 0, slot[1] * spacingZ));
         }
      }

      List<MirageTemplateExtractor.PlacedBlock> blocks = new ArrayList<>();

      for (MirageTemplateExtractor.PlacedPiece placed : placedPieces) {
         MirageTemplateData piece = placed.template;

         for (MirageTemplateData.Block block : piece.blocks()) {
            if (block.paletteIndex() >= 0 && block.paletteIndex() < piece.palette().size()) {
               blocks.add(
                  new MirageTemplateExtractor.PlacedBlock(
                     placed.x + block.x(), placed.y + block.y(), placed.z + block.z(), piece.palette().get(block.paletteIndex())
                  )
               );
            }
         }
      }

      if (blocks.isEmpty()) {
         return Optional.empty();
      } else {
         int maxBlocks = Math.max(1, ModConfigManager.getConfig().mirageMaxRenderBlocks);
         if (blocks.size() > maxBlocks) {
            blocks.sort(Comparator.comparingLong(MirageTemplateExtractor::stableBlockOrder));
            blocks = new ArrayList<>(blocks.subList(0, maxBlocks));
         }

         int minX = blocks.stream().mapToInt(MirageTemplateExtractor.PlacedBlock::x).min().orElse(0);
         int minY = blocks.stream().mapToInt(MirageTemplateExtractor.PlacedBlock::y).min().orElse(0);
         int minZ = blocks.stream().mapToInt(MirageTemplateExtractor.PlacedBlock::z).min().orElse(0);
         int maxX = blocks.stream().mapToInt(MirageTemplateExtractor.PlacedBlock::x).max().orElse(0);
         int maxY = blocks.stream().mapToInt(MirageTemplateExtractor.PlacedBlock::y).max().orElse(0);
         int maxZ = blocks.stream().mapToInt(MirageTemplateExtractor.PlacedBlock::z).max().orElse(0);
         Map<Integer, Integer> localPalette = new HashMap<>();
         List<Integer> palette = new ArrayList<>();
         List<MirageTemplateData.Block> output = new ArrayList<>(blocks.size());

         for (MirageTemplateExtractor.PlacedBlock blockx : blocks) {
            int paletteIndex = localPalette.computeIfAbsent(blockx.stateId, stateId -> {
               palette.add(stateId);
               return palette.size() - 1;
            });
            output.add(new MirageTemplateData.Block(blockx.x - minX, blockx.y - minY, blockx.z - minZ, paletteIndex));
         }

         return Optional.of(new MirageTemplateData(maxX - minX + 1, maxY - minY + 1, maxZ - minZ + 1, palette, output));
      }
   }

   private static void shuffle(List<ResourceLocation> values, RandomSource random) {
      for (int index = values.size() - 1; index > 0; index--) {
         Collections.swap(values, index, random.m_188503_(index + 1));
      }
   }

   private static ListTag choosePalette(CompoundTag saved, RandomSource random) {
      if (saved.m_128425_("palettes", 9)) {
         ListTag palettes = saved.m_128437_("palettes", 9);
         if (!palettes.isEmpty()) {
            return palettes.m_128744_(random.m_188503_(palettes.size()));
         }
      }

      return saved.m_128425_("palette", 9) ? saved.m_128437_("palette", 10) : new ListTag();
   }

   private static long stableBlockOrder(MirageTemplateData.Block block, int salt) {
      long value = (long)salt;
      value = value * 31L + (long)block.x();
      value = value * 31L + (long)block.y();
      value = value * 31L + (long)block.z();
      return value * 31L + (long)block.paletteIndex();
   }

   private static long stableBlockOrder(MirageTemplateExtractor.PlacedBlock block) {
      long value = -7046029254386353131L;
      value = value * 31L + (long)block.x;
      value = value * 31L + (long)block.y;
      value = value * 31L + (long)block.z;
      return value * 31L + (long)block.stateId;
   }

   private static record PlacedBlock(int x, int y, int z, int stateId) {
   }

   private static record PlacedPiece(MirageTemplateData template, int x, int y, int z) {
   }

   private static record RawBlock(BlockPos position, int paletteIndex) {
   }
}
