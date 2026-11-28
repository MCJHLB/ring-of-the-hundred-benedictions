package com.kaleblangley.ring_of_the_hundred_benedictions.mirage;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.levelgen.structure.Structure;

public final class MirageTemplateCatalog {
   private static final Map<ServerLevel, Map<ResourceLocation, List<MirageTemplateCatalog.TemplateGroup>>> CATALOGS = new WeakHashMap<>();

   private MirageTemplateCatalog() {
   }

   public static List<MirageTemplateCatalog.TemplateGroup> groupsFor(ServerLevel level, ResourceLocation structureId) {
      Map<ResourceLocation, List<MirageTemplateCatalog.TemplateGroup>> catalog = CATALOGS.computeIfAbsent(level, MirageTemplateCatalog::scan);
      return catalog.getOrDefault(structureId, List.of());
   }

   public static List<ResourceLocation> templatesFor(ServerLevel level, ResourceLocation structureId) {
      List<ResourceLocation> templates = new ArrayList<>();

      for (MirageTemplateCatalog.TemplateGroup group : groupsFor(level, structureId)) {
         templates.addAll(group.templates());
      }

      return List.copyOf(templates);
   }

   private static Map<ResourceLocation, List<MirageTemplateCatalog.TemplateGroup>> scan(ServerLevel level) {
      List<ResourceLocation> templates = scanTemplateResources(level);
      Map<ResourceLocation, List<MirageTemplateCatalog.TemplateGroup>> catalog = new HashMap<>();
      Registry<Structure> structureRegistry = level.m_9598_().m_175515_(Registries.f_256944_);

      for (ResourceLocation structureId : structureRegistry.m_6566_()) {
         List<MirageTemplateCatalog.ScoredTemplate> candidates = new ArrayList<>();

         for (ResourceLocation templateId : templates) {
            int score = matchScore(structureId, templateId);
            if (score > 0) {
               candidates.add(new MirageTemplateCatalog.ScoredTemplate(templateId, score));
            }
         }

         if (!candidates.isEmpty()) {
            candidates.sort(
               Comparator.comparingInt(MirageTemplateCatalog.ScoredTemplate::score).reversed().thenComparing(candidate -> candidate.templateId().toString())
            );
            List<ResourceLocation> selected = selectTemplates(candidates);
            if (!selected.isEmpty()) {
               catalog.put(structureId, List.of(createGroup(selected)));
            }
         }
      }

      return catalog;
   }

   private static List<ResourceLocation> scanTemplateResources(ServerLevel level) {
      Map<ResourceLocation, ?> resources = level.m_7654_().m_177941_().m_214159_("structures", resourceIdx -> resourceIdx.m_135815_().endsWith(".nbt"));
      List<ResourceLocation> templates = new ArrayList<>();

      for (ResourceLocation resourceId : resources.keySet()) {
         String path = resourceId.m_135815_();
         if (path.startsWith("structures/")) {
            path = path.substring("structures/".length());
         }

         if (path.endsWith(".nbt")) {
            path = path.substring(0, path.length() - ".nbt".length());
            ResourceLocation templateId = ResourceLocation.m_135820_(resourceId.m_135827_() + ":" + path);
            if (templateId != null && !isAuxiliary(templateId)) {
               templates.add(templateId);
            }
         }
      }

      templates.sort(Comparator.comparing(ResourceLocation::toString));
      return templates;
   }

   private static boolean isAuxiliary(ResourceLocation templateId) {
      String path = templateId.m_135815_();
      return path.contains("/zombie/") || path.contains("/mobs/") || path.contains("/animals/") || path.contains("/villagers/") || path.contains("/blocks/");
   }

   private static int matchScore(ResourceLocation structureId, ResourceLocation templateId) {
      if (!structureId.m_135827_().equals(templateId.m_135827_())) {
         return -1;
      } else {
         List<String> structureTokens = tokens(structureId.m_135815_());
         List<String> templateTokens = tokens(templateId.m_135815_());
         int matched = 0;

         for (String structureToken : structureTokens) {
            if (templateTokens.stream().anyMatch(templateToken -> tokenMatches(structureToken, templateToken))) {
               matched++;
            }
         }

         if (matched == 0) {
            return -1;
         } else {
            int score = matched * 100;
            if (!structureTokens.isEmpty() && !templateTokens.isEmpty() && tokenMatches(structureTokens.get(0), templateTokens.get(0))) {
               score += 50;
            }

            return score;
         }
      }
   }

   private static List<ResourceLocation> selectTemplates(List<MirageTemplateCatalog.ScoredTemplate> candidates) {
      List<ResourceLocation> complete = candidates.stream()
         .map(MirageTemplateCatalog.ScoredTemplate::templateId)
         .filter(MirageTemplateCatalog::looksComplete)
         .toList();
      if (!complete.isEmpty()) {
         return complete;
      } else {
         List<ResourceLocation> vertical = candidates.stream()
            .map(MirageTemplateCatalog.ScoredTemplate::templateId)
            .filter(template -> hasFileName(template, "bottom") || hasFileName(template, "middle") || hasFileName(template, "top"))
            .toList();
         return vertical.size() >= 3
               && vertical.stream().anyMatch(template -> hasFileName(template, "bottom"))
               && vertical.stream().anyMatch(template -> hasFileName(template, "middle"))
               && vertical.stream().anyMatch(template -> hasFileName(template, "top"))
            ? orderVertical(vertical)
            : candidates.stream().map(MirageTemplateCatalog.ScoredTemplate::templateId).limit(64L).toList();
      }
   }

   private static MirageTemplateCatalog.TemplateGroup createGroup(List<ResourceLocation> templates) {
      boolean vertical = templates.size() >= 3
         && hasFileName(templates.get(0), "bottom")
         && hasFileName(templates.get(1), "middle")
         && hasFileName(templates.get(2), "top");
      int pieceCount = templates.size() == 1 ? 1 : Math.min(6, templates.size());
      return new MirageTemplateCatalog.TemplateGroup(
         templates, pieceCount, vertical ? MirageTemplateCatalog.TemplateGroup.Layout.VERTICAL : MirageTemplateCatalog.TemplateGroup.Layout.CLUSTER
      );
   }

   private static List<ResourceLocation> orderVertical(List<ResourceLocation> templates) {
      return templates.stream().sorted(Comparator.comparingInt(template -> {
         if (hasFileName(template, "bottom")) {
            return 0;
         } else if (hasFileName(template, "middle")) {
            return 1;
         } else {
            return hasFileName(template, "top") ? 2 : 3;
         }
      })).toList();
   }

   private static boolean looksComplete(ResourceLocation templateId) {
      String fileName = fileName(templateId);
      return fileName.contains("full") || fileName.contains("with_mast") || fileName.matches("portal_[0-9]+") || fileName.matches("fossil_[0-9]+");
   }

   private static boolean hasFileName(ResourceLocation templateId, String expected) {
      return fileName(templateId).equals(expected);
   }

   private static String fileName(ResourceLocation templateId) {
      String path = templateId.m_135815_();
      int slash = path.lastIndexOf(47);
      return slash >= 0 ? path.substring(slash + 1) : path;
   }

   private static List<String> tokens(String path) {
      return Arrays.stream(path.toLowerCase().split("[_/.-]+")).filter(token -> !token.isBlank()).toList();
   }

   private static boolean tokenMatches(String left, String right) {
      return left.equals(right) || left.startsWith(right) || right.startsWith(left);
   }

   private static record ScoredTemplate(ResourceLocation templateId, int score) {
   }

   public static record TemplateGroup(List<ResourceLocation> templates, int pieceCount, MirageTemplateCatalog.TemplateGroup.Layout layout) {
      public TemplateGroup(List<ResourceLocation> templates, int pieceCount, MirageTemplateCatalog.TemplateGroup.Layout layout) {
         templates = List.copyOf(templates);
         pieceCount = Math.max(1, pieceCount);
         this.templates = templates;
         this.pieceCount = pieceCount;
         this.layout = layout;
      }

      public static enum Layout {
         CLUSTER,
         VERTICAL;
      }
   }
}
