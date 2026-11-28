package com.kaleblangley.ring_of_the_hundred_benedictions.capability;

import java.util.List;
import net.minecraft.world.item.ItemStack;

public interface ICustomsClearance {
   void addPendingItem(ItemStack var1, long var2);

   List<ICustomsClearance.PendingItem> getPendingItems();

   List<ICustomsClearance.PendingItem> takeDueItems(long var1);

   void copyFrom(ICustomsClearance var1);

   public static record PendingItem(ItemStack item, long deliveryTime) {
   }
}
