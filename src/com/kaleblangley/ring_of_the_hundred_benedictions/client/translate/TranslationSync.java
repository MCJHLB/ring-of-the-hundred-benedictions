package com.kaleblangley.ring_of_the_hundred_benedictions.client.translate;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;
import com.kaleblangley.ring_of_the_hundred_benedictions.RingOfTheHundredBenedictions;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.net.URI;
import java.net.URLEncoder;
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
 * 1. 优先连本模组专属服务器（Cloudflare Worker），其它地区玩家走这条；
 * 2. 专属服务器连不上（中国大陆常见）时自动回退公共翻译平台，中国大陆玩家走这条；
 * 3. 两条都不通就完全按原效果运行，不报错、不改动任何语言。
 */
@EventBusSubscriber(modid = "ring_of_the_hundred_benedictions", value = Dist.CLIENT, bus = Bus.FORGE)
public final class TranslationSync {
   private static final Gson GSON = new Gson();
   private static final Path CONFIG_DIR = Path.of("config");
   private static final Path SETTINGS = CONFIG_DIR.resolve("ahb_translate.json");
   private static final Path CACHE_DIR = CONFIG_DIR.resolve("ahb_lang_cache");
   private static final String KEY_HEADER = "X-AHB-Key";
   private static final String CLIENT_HEADER = "X-AHB-Client";
   private static final String CLIENT_ID = "ahb-minecraft/2.1.2";
   private static final String DEFAULT_SERVER = "https://ahb-lang.mcjhlb-ahb.workers.dev";
   private static final String DEFAULT_KEY = "8bc54c44a080b952f2500b6b07c45139";
   private static final String PUBLIC_API = "https://api.mymemory.translated.net/get";
   private static final Path QUOTA_MARK = CONFIG_DIR.resolve("ahb_lang_cache").resolve("quota.json");
   private static final int PUBLIC_MAX_PER_LAUNCH = 240;
   private static final int PUBLIC_DELAY_MS = 120;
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
         String server = settings.has("server") ? settings.get("server").getAsString() : DEFAULT_SERVER;
         String key = settings.has("key") ? settings.get("key").getAsString() : DEFAULT_KEY;
         boolean publicFallback = !settings.has("publicFallback") || settings.get("publicFallback").getAsBoolean();
         Minecraft mc = Minecraft.m_91087_();
         String lang = mc.f_91066_.f_92123_;
         if (lang == null || lang.equals("en_us")) {
            return;
         }
         HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
         Map<String, String> missing = collectMissing(lang);
         if (missing.isEmpty()) {
            return;
         }
         // 先注入上次缓存的译文：命中缓存就不再联网，省流量也省内存
         Map<String, String> cached = loadCache(lang);
         if (!cached.isEmpty()) {
            Map<String, String> hit = new LinkedHashMap<>();
            for (Map.Entry<String, String> entry : missing.entrySet()) {
               String value = cached.get(entry.getKey());
               if (value != null && !value.isBlank()) {
                  hit.put(entry.getKey(), value);
               }
            }
            if (!hit.isEmpty()) {
               inject(lang, hit);
               RingOfTheHundredBenedictions.LOGGER.info("[AHB] 命中本地缓存 {} 条语言条目，未重复联网", hit.size());
               missing.keySet().removeAll(hit.keySet());
            }
         }
         if (missing.isEmpty()) {
            return;
         }
         Map<String, String> translated = new LinkedHashMap<>();
         if (server != null && !server.isBlank() && online(client, server, key)) {
            List<Map.Entry<String, String>> all = new ArrayList<>(missing.entrySet());
            for (int from = 0; from < all.size(); from += 200) {
               int to = Math.min(from + 200, all.size());
               Map<String, String> chunk = new LinkedHashMap<>();
               for (Map.Entry<String, String> entry : all.subList(from, to)) {
                  chunk.put(entry.getKey(), entry.getValue());
               }
               translated.putAll(requestDedicated(client, server, key, lang, chunk));
            }
            RingOfTheHundredBenedictions.LOGGER.info("[AHB] 经由模组专属服务器补全 {} 条语言条目", translated.size());
         } else if (publicFallback) {
            int budget = settings.has("publicMaxPerLaunch")
               ? Math.max(0, Math.min(1000, settings.get("publicMaxPerLaunch").getAsInt()))
               : PUBLIC_MAX_PER_LAUNCH;
            translated.putAll(requestPublic(client, lang, missing, budget));
            RingOfTheHundredBenedictions.LOGGER.info(
               "[AHB] 专属服务器不可达，改用公共翻译平台补全 {} 条（剩余条目下次启动继续）", translated.size());
         } else if (!offlineLogged) {
            offlineLogged = true;
            RingOfTheHundredBenedictions.LOGGER.info("[AHB] 翻译服务不可达且未开启公共回退，语言保持原效果");
         }
         if (translated.isEmpty()) {
            return;
         }
         saveCache(lang, translated);
         inject(lang, translated);
      } catch (Throwable throwable) {
         RingOfTheHundredBenedictions.LOGGER.warn("[AHB] 语言补全失败：{}", throwable.toString());
      }
   }

   private static JsonObject loadSettings() {
      try {
         if (Files.notExists(SETTINGS)) {
            Files.createDirectories(CONFIG_DIR);
            JsonObject tpl = new JsonObject();
            tpl.addProperty("server", DEFAULT_SERVER);
            tpl.addProperty("key", DEFAULT_KEY);
            tpl.addProperty("publicFallback", true);
            tpl.addProperty("publicMaxPerLaunch", PUBLIC_MAX_PER_LAUNCH);
            tpl.addProperty("注释", "server/key 为模组专属翻译服务；publicFallback=true 时专属服务不可达会自动改用公共翻译平台");
            Files.writeString(SETTINGS, GSON.toJson(tpl), StandardCharsets.UTF_8);
            return tpl;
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

   private static Map<String, String> requestDedicated(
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

   /**
    * 公共翻译平台（MyMemory）：国内可直连，逐条请求。
    * 稳定性措施：当天配额用尽即打标不再请求；连续 3 次失败立即止损；单次启动有条数上限；
    * 请求间隔 120ms 避免被限流；429/5xx 退避一次重试；返回的告警文案不写入译文。
    */
   private static Map<String, String> requestPublic(
      HttpClient client, String lang, Map<String, String> missing, int budget
   ) {
      Map<String, String> out = new LinkedHashMap<>();
      if (budget <= 0 || quotaExhaustedToday()) {
         return out;
      }
      String pair = "en|" + ("zh_cn".equals(lang) ? "zh-CN" : lang.replace('_', '-'));
      int count = 0;
      int failedStreak = 0;
      for (Map.Entry<String, String> entry : missing.entrySet()) {
         if (count >= budget || failedStreak >= 3) {
            break;
         }
         count++;
         String text = translateOne(client, pair, entry.getValue());
         if (text == null) {
            failedStreak++;
            continue;
         }
         failedStreak = 0;
         if (text.startsWith("MYMEMORY WARNING") || text.startsWith("PLEASE") || text.startsWith("QUERY LENGTH")) {
            markQuotaExhausted();
            RingOfTheHundredBenedictions.LOGGER.warn("[AHB] 公共翻译平台今日免费配额已用尽，本条及后续跳过");
            break;
         }
         out.put(entry.getKey(), text);
         try {
            Thread.sleep(PUBLIC_DELAY_MS);
         } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            break;
         }
      }
      if (failedStreak >= 3) {
         RingOfTheHundredBenedictions.LOGGER.warn("[AHB] 公共翻译平台连续 {} 次失败，本次停止请求", failedStreak);
      }
      return out;
   }

   /** 单条翻译，失败退避重试一次；仍失败返回 null。 */
   private static String translateOne(HttpClient client, String pair, String source) {
      for (int attempt = 0; attempt < 2; attempt++) {
         try {
            String url = PUBLIC_API + "?q=" + URLEncoder.encode(source, StandardCharsets.UTF_8)
               + "&langpair=" + URLEncoder.encode(pair, StandardCharsets.UTF_8);
            HttpRequest request = HttpRequest.newBuilder(URI.create(url))
               .timeout(Duration.ofSeconds(12))
               .header("User-Agent", CLIENT_ID)
               .header("Accept", "application/json")
               .GET()
               .build();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            int code = response.statusCode();
            if (code == 429 || code >= 500) {
               try {
                  Thread.sleep(800L * (attempt + 1));
               } catch (InterruptedException interrupted) {
                  Thread.currentThread().interrupt();
                  return null;
               }
               continue;
            }
            if (code != 200) {
               return null;
            }
            JsonObject parsed = GSON.fromJson(response.body(), JsonObject.class);
            if (parsed == null || !parsed.has("responseData")) {
               return null;
            }
            JsonObject data = parsed.getAsJsonObject("responseData");
            String text = data.has("translatedText") ? data.get("translatedText").getAsString() : null;
            if (text == null || text.isBlank()) {
               return null;
            }
            return text.trim();
         } catch (Exception ignored) {
            try {
               Thread.sleep(400L * (attempt + 1));
            } catch (InterruptedException interrupted) {
               Thread.currentThread().interrupt();
               return null;
            }
         }
      }
      return null;
   }

   private static boolean quotaExhaustedToday() {
      try {
         if (Files.notExists(QUOTA_MARK)) {
            return false;
         }
         JsonObject mark = GSON.fromJson(Files.readString(QUOTA_MARK, StandardCharsets.UTF_8), JsonObject.class);
         return mark != null && mark.has("date")
            && java.time.LocalDate.now().toString().equals(mark.get("date").getAsString());
      } catch (Exception e) {
         return false;
      }
   }

   private static void markQuotaExhausted() {
      try {
         Files.createDirectories(QUOTA_MARK.getParent());
         JsonObject mark = new JsonObject();
         mark.addProperty("date", java.time.LocalDate.now().toString());
         Files.writeString(QUOTA_MARK, GSON.toJson(mark), StandardCharsets.UTF_8);
      } catch (Exception ignored) {
      }
   }

   private static Map<String, String> loadCache(String lang) {
      try {
         Path file = CACHE_DIR.resolve(lang + ".json");
         if (Files.notExists(file)) {
            return Map.of();
         }
         Map<String, String> old = GSON.fromJson(
            Files.readString(file, StandardCharsets.UTF_8), new TypeToken<Map<String, String>>() {}.getType());
         return old == null ? Map.of() : old;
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