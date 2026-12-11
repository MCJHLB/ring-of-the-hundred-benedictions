package com.kaleblangley.ring_of_the_hundred_benedictions.client.book;

import vazkii.patchouli.api.PatchouliAPI;

/**
 * 只在确认安装了 Patchouli 之后才会被加载的桥接类，避免缺依赖时 NoClassDefFoundError。
 * 书内容重载入口属于客户端类（api 包不含），用反射调用，避免编译期硬依赖。
 */
final class PatchouliBridge {
   private PatchouliBridge() {
   }

   static void register(String flagA, String flagB) {
      PatchouliAPI.get().setConfigFlag(flagA, false);
      PatchouliAPI.get().setConfigFlag(flagB, false);
   }

   static void apply(String flagA, boolean valueA, String flagB, boolean valueB) {
      PatchouliAPI.get().setConfigFlag(flagA, valueA);
      PatchouliAPI.get().setConfigFlag(flagB, valueB);
      reloadBooks();
   }

   private static void reloadBooks() {
      try {
         Class<?> registry = Class.forName("vazkii.patchouli.client.book.ClientBookRegistry");
         Object instance = registry.getField("INSTANCE").get(null);
         registry.getMethod("reload").invoke(instance);
      } catch (Throwable ignored) {
      }
   }
}