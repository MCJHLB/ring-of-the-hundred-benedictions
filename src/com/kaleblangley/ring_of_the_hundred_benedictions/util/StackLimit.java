package com.kaleblangley.ring_of_the_hundred_benedictions.util;

/**
 * 全局堆叠上限载体。
 * 只保存一个整数，不引用任何配置类，保证 ItemStack.getMaxStackSize 这条
 * 会在区块反序列化等底层路径被调用的方法里不会触发 Cloth Config 类初始化。
 */
public final class StackLimit {
   private static volatile int limit = 0;

   private StackLimit() {
   }

   public static int get() {
      return limit;
   }

   public static void set(int value) {
      limit = Math.max(0, Math.min(1024, value));
   }
}