package com.kaleblangley.ring_of_the_hundred_benedictions.capability;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.util.INBTSerializable;

public class CustomsClearanceImpl implements ICustomsClearance, INBTSerializable<CompoundTag> {
   private static final String PENDING_ITEMS_TAG = "PendingItems";
   private static final String ITEM_TAG = "Item";
   private static final String DELIVERY_TIME_TAG = "DeliveryTime";
   private final List<ICustomsClearance.PendingItem> pendingItems = new ArrayList<>();

   @Override
   public void addPendingItem(ItemStack item, long deliveryTime) {
      if (!item.m_41619_()) {
         this.pendingItems.add(new ICustomsClearance.PendingItem(item.m_41777_(), deliveryTime));
      }
   }

   @Override
   public List<ICustomsClearance.PendingItem> getPendingItems() {
      return this.pendingItems.stream().map(item -> new ICustomsClearance.PendingItem(item.item().m_41777_(), item.deliveryTime())).toList();
   }

   @Override
   public List<ICustomsClearance.PendingItem> takeDueItems(long gameTime) {
      List<ICustomsClearance.PendingItem> dueItems = new ArrayList<>();
      Iterator<ICustomsClearance.PendingItem> iterator = this.pendingItems.iterator();

      while (iterator.hasNext()) {
         ICustomsClearance.PendingItem pendingItem = iterator.next();
         if (gameTime >= pendingItem.deliveryTime()) {
            dueItems.add(new ICustomsClearance.PendingItem(pendingItem.item().m_41777_(), pendingItem.deliveryTime()));
            iterator.remove();
         }
      }

      return dueItems;
   }

   @Override
   public void copyFrom(ICustomsClearance source) {
      this.pendingItems.clear();

      for (ICustomsClearance.PendingItem pendingItem : source.getPendingItems()) {
         this.addPendingItem(pendingItem.item(), pendingItem.deliveryTime());
      }
   }

   public CompoundTag serializeNBT() {
      CompoundTag tag = new CompoundTag();
      ListTag pendingTag = new ListTag();

      for (ICustomsClearance.PendingItem pendingItem : this.pendingItems) {
         CompoundTag entry = new CompoundTag();
         entry.m_128365_("Item", pendingItem.item().m_41739_(new CompoundTag()));
         entry.m_128356_("DeliveryTime", pendingItem.deliveryTime());
         pendingTag.add(entry);
      }

      tag.m_128365_("PendingItems", pendingTag);
      return tag;
   }

   public void deserializeNBT(CompoundTag tag) {
      this.pendingItems.clear();
      if (tag.m_128425_("PendingItems", 9)) {
         ListTag pendingTag = tag.m_128437_("PendingItems", 10);

         for (int i = 0; i < pendingTag.size(); i++) {
            CompoundTag entry = pendingTag.m_128728_(i);
            ItemStack item = ItemStack.m_41712_(entry.m_128469_("Item"));
            if (!item.m_41619_()) {
               this.pendingItems.add(new ICustomsClearance.PendingItem(item, entry.m_128454_("DeliveryTime")));
            }
         }
      }
   }
}
