package com.kaleblangley.ring_of_the_hundred_benedictions.client.book;

import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import vazkii.patchouli.client.base.PersistentData;
import vazkii.patchouli.client.book.BookContents;
import vazkii.patchouli.client.book.BookEntry;
import vazkii.patchouli.common.book.Book;
import vazkii.patchouli.common.book.BookRegistry;

/**
 * 让「解锁进度」跟着条目解锁走。
 * Patchouli 的进度条统计的是「已读条目 / 全部条目」，
 * 而条目本身是靠 advancement 隐藏的，解锁后只是露出来，并不算已读，
 * 于是会出现条目解锁了、进度条还是空的。这里把"已解锁且未读"的条目直接登记为已读，
 * 进度条就等于已解锁条目比例了。全部走 Patchouli 的公开字段，失败也只是不生效。
 */
public final class BookProgressSync {
   private static final ResourceLocation BOOK_ID = new ResourceLocation("ring_of_the_hundred_benedictions", "benedictions");

   private BookProgressSync() {
   }

   public static void sync() {
      try {
         Book book = BookRegistry.INSTANCE.books.get(BOOK_ID);
         if (book == null) {
            return;
         }

         BookContents contents = book.getContents();
         if (contents == null || contents.isErrored()) {
            return;
         }

         if (PersistentData.data == null) {
            return;
         }

         PersistentData.BookData data = PersistentData.data.getBookData(book);
         if (data == null) {
            return;
         }

         boolean changed = false;
         for (Map.Entry<ResourceLocation, BookEntry> view : contents.entries.entrySet()) {
            BookEntry entry = view.getValue();
            if (entry == null || entry.isLocked()) {
               continue;
            }

            if (!data.viewedEntries.contains(view.getKey())) {
               data.viewedEntries.add(view.getKey());
               changed = true;
            }
         }

         if (changed) {
            PersistentData.save();
            contents.markReadStateDirty();
         }
      } catch (Throwable ignored) {
      }
   }
}