package com.kaleblangley.ring_of_the_hundred_benedictions.client.translate;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;
import com.kaleblangley.ring_of_the_hundred_benedictions.RingOfTheHundredBenedictions;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;
import net.minecraftforge.forgespi.language.IModFileInfo;

/**
 * 联网语言补全：
 * 1. 启动进入世界后检测是否联网（访问本模组专用翻译服务）；
 * 2. 联网则把「当前游戏语言缺失的模组语言条目」提交给专用服务翻译，并把结果注入当前语言；
 * 3. 未联网 / 未配置服务地址时完全退回原效果，不做任何改动。
 * 服务端只接受带 X-AHB-Key 头的请求，普通浏览器访问会被拒绝。
 */
@EventBusSubscriber(modid = "ring_of_the_hundred_benedictions", value = Dist.CLIENT, bus = Bus.FORGE)
public final class TranslationSync {
   private static final Gson GSON = new Gson();
   private static final Path CONFIG_DIR = Path.of("config");
   private static final Path SETTINGS = CONFIG_DIR.resolve("ahb_translate.json");
   private static final Path CACHE_DIR = CONFIG_DIR.resolve("ahb_lang_cache");
   private static final String KEY_HEADER = "X-AHB-Key";
   private static final String CLIENT_HEADER = "X-AHB-Client";
   private static final String CLIENT_ID = "ahb-minecraft/2.1.0";
   private static boolean started = false;
   private static int delay = 0;
   private static boolean offlineLogged = false;

   private TranslationSync() {
   }

   @SubscribeEvent
   public static void onClientTick(TickEvent.ClientTickEvent event) {
      if (event.phase != TickEvent.Phase.END || started) {
         return;
      }
      Minecraft mc = Minecraft.m_91087_();
      if (mc == null || mc.f_91074_ == null) {
         return;
      }
      if (delay++ < 60) {
         return;
      }
      started = true;
      Thread worker = new Thread(TranslationSync::runOnce, "AHB-Translate");
      worker.setDaemon(true);
      worker.start();
   }

   private static void runOnce() {
      try {
         JsonObject settings = loadSettings();
         String server = settings.has("server") ? settings.get("server").getAsString() : "";
         String key = settings.has("key") ? settings.get("key").getAsString() : "";
         if (server.isBlank()) {
            return;
         }
         Minecraft mc = Minecraft.m_91087_();
         String lang = mc.f_91066_.f_92123_;
         if (lang == null || lang.equals("en_us")) {
            return;
         }
         HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
         if (!online(client, server, key)) {
            if (!offlineLogged) {
               offlineLogged = true;
               RingOfTheHundredBenedictions.LOGGER.info("[AHB] 未连接翻译服务，语言保持原效果");
            }
            return;
         }
         Map<String, String> missing = collectMissing(lang);
         if (missing.isEmpty()) {
            return;
         }
         Map<String, String> translated = new HashMap<>();
         List<Map.Entry<String, String>> all = new ArrayList<>(missing.entrySet());
         for (int from = 0; from < all.size(); from += 200) {
            int to = Math.min(from + 200, all.size());
            Map<String, String> chunk = new LinkedHashMap<>();
            for (Map.Entry<String, String> entry : all.subList(from, to)) {
               chunk.put(entry.getKey(), entry.getValue());
            }
            translated.putAll(requestTranslate(client, server, key, lang, chunk));
         }
         if (translated.isEmpty()) {
            return;
         }
         saveCache(lang, translated);
         inject(lang, translated);
         RingOfTheHundredBenedictions.LOGGER.info("[AHB] 已联网补全 {} 条 {} 语言条目", translated.size(), lang);
      } catch (Throwable throwable) {
         RingOfTheHundredBenedictions.LOGGER.warn("[AHB] 语言补全失败：{}", throwable.toString());
      }
   }

   private static JsonObject loadSettings() {
      try {
         if (Files.notExists(SETTINGS)) {
            Files.createDirectories(CONFIG_DIR);
            String tpl = "{\n  \"server\": \"\",\n  \"key\": \"\",\n  \"注释\": \"填入专用翻译服务地址与授权码；留空则不启用联网翻译\"\n}\n";
            Files.writeString(SETTINGS, tpl, StandardCharsets.UTF_8);
            return new JsonObject();
         }
         return GSON.fromJson(Files.readString(SETTINGS, StandardCharsets.UTF_8), JsonObject.class);
      } catch (Exception e) {
         return new JsonObject();
      }
   }

   private static boolean online(HttpClient client, String server, String key) {
      try {
         HttpRequest request = HttpRequest.newBuilder(URI.create(server + "/ping"))
            .timeout(Duration.ofSeconds(5))
            .header(KEY_HEADER, key)
            .header(CLIENT_HEADER, CLIENT_ID)
            .GET()
            .build();
         return client.send(request, HttpResponse.BodyHandlers.ofString()).statusCode() == 200;
      } catch (Exception e) {
         return false;
      }
   }

   /** 收集所有模组中当前语言缺失、但有英文原文的条目 */
   private static Map<String, String> collectMissing(String lang) {
      Map<String, String> result = new LinkedHashMap<>();
      for (IModFileInfo info : ModList.get().getModFiles()) {
         try (ZipFile zip = new ZipFile(info.getFile().getFilePath().toFile())) {
            for (var mod : info.getMods()) {
               String modId = mod.getModId();
               String base = "assets/" + modId + "/lang/";
               ZipEntry localized = zip.getEntry(base + lang + ".json");
               if (localized != null) {
                  continue;
               }
               ZipEntry english = zip.getEntry(base + "en_us.json");
               if (english == null) {
                  continue;
               }
               String text;
               try (InputStream in = zip.getInputStream(english)) {
                  text = new String(in.readAllBytes(), StandardCharsets.UTF_8);
               }
               Map<String, String> entries = GSON.fromJson(text, new TypeToken<Map<String, String>>() {}.getType());
               if (entries == null) {
                  continue;
               }
               for (Map.Entry<String, String> entry : entries.entrySet()) {
                  String value = entry.getValue();
                  if (value == null || value.isBlank() || value.length() > 300 || value.contains("%")) {
                     continue;
                  }
                  result.putIfAbsent(modId + "|" + entry.getKey(), value);
                  if (result.size() >= 4000) {
                     return result;
                  }
               }
            }
         } catch (Throwable ignored) {
         }
      }
      return result;
   }

   private static Map<String, String> requestTranslate(
      HttpClient client, String server, String key, String lang, Map<String, String> chunk
   ) {
      try {
         JsonObject body = new JsonObject();
         body.addProperty("lang", lang);
         body.add("entries", GSON.toJsonTree(chunk));
         HttpRequest request = HttpRequest.newBuilder(URI.create(server + "/translate"))
            .timeout(Duration.ofSeconds(30))
            .header(KEY_HEADER, key)
            .header(CLIENT_HEADER, CLIENT_ID)
            .header("Content-Type", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString(body.toString(), StandardCharsets.UTF_8))
            .build();
         HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
         if (response.statusCode() != 200) {
            return Map.of();
         }
         JsonObject parsed = GSON.fromJson(response.body(), JsonObject.class);
         if (parsed == null || !parsed.has("entries")) {
            return Map.of();
         }
         Map<String, String> out = GSON.fromJson(parsed.get("entries"), new TypeToken<Map<String, String>>() {}.getType());
         return out == null ? Map.of() : out;
      } catch (Exception e) {
         return Map.of();
      }
   }

   private static void saveCache(String lang, Map<String, String> translated) {
      try {
         Files.createDirectories(CACHE_DIR);
         Path file = CACHE_DIR.resolve(lang + ".json");
         Map<String, String> merged = new LinkedHashMap<>();
         if (Files.exists(file)) {
            Map<String, String> old = GSON.fromJson(Files.readString(file, StandardCharsets.UTF_8), new TypeToken<Map<String, String>>() {}.getType());
            if (old != null) {
               merged.putAll(old);
            }
         }
         merged.putAll(translated);
         Files.writeString(file, GSON.toJson(merged), StandardCharsets.UTF_8);
      } catch (Exception ignored) {
      }
   }

   /** 把键 modid|key 拆回各自命名空间并写入当前语言表 */
   @SuppressWarnings("unchecked")
   private static void inject(String lang, Map<String, String> translated) {
      Map<String, String> flat = new HashMap<>();
      for (Map.Entry<String, String> entry : translated.entrySet()) {
         String raw = entry.getKey();
         int split = raw.indexOf('|');
         String key = split > 0 ? raw.substring(split + 1) : raw;
         flat.put(key, entry.getValue());
      }
      Object language = Minecraft.m_91087_().m_91102_().m_264236_();
      Field target = findMapField(language.getClass());
      if (target == null) {
         return;
      }
      try {
         target.setAccessible(true);
         Object value = target.get(language);
         if (value instanceof Map<?, ?> map) {
            ((Map<String, String>) map).putAll(flat);
         }
      } catch (Throwable ignored) {
      }
   }

   private static Field findMapField(Class<?> type) {
      for (Class<?> current = type; current != null && current != Object.class; current = current.getSuperclass()) {
         for (Field field : current.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(field.getType())) {
               return field;
            }
         }
      }
      return null;
   }
}