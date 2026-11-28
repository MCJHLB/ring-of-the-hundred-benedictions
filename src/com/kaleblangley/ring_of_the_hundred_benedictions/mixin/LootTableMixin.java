package com.kaleblangley.ring_of_the_hundred_benedictions.mixin;

import com.kaleblangley.ring_of_the_hundred_benedictions.advancement.CurseAdvancementManager;
import com.kaleblangley.ring_of_the_hundred_benedictions.config.ModConfigManager;
import com.kaleblangley.ring_of_the_hundred_benedictions.util.RingUtil;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectListIterator;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = {LootTable.class}, priority = 1100)
public class LootTableMixin {
   @Inject(
      method = {"getRandomItems(Lnet/minecraft/world/level/storage/loot/LootContext;)Lit/unimi/dsi/fastutil/objects/ObjectArrayList;"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private void ring_of_the_hundred_benedictions$modifyLootForGreedyLock(LootContext context, CallbackInfoReturnable<ObjectArrayList<ItemStack>> cir) {
      if (!context.m_78936_(LootContextParams.f_81461_)) {
         Player player = this.ring_of_the_hundred_benedictions$getPlayerFromContext(context);
         if (player != null && RingUtil.configAndRing(player, ModConfigManager.getConfig().enableGreedyLock)) {
            ObjectArrayList<ItemStack> originalLoot = (ObjectArrayList<ItemStack>)cir.getReturnValue();
            ObjectArrayList<ItemStack> modifiedLoot = new ObjectArrayList();
            boolean changed = false;
            List<String> highValueItems = Arrays.asList(ModConfigManager.getConfig().greedyLockHighValueItems);
            ObjectListIterator var8 = originalLoot.iterator();

            while (var8.hasNext()) {
               ItemStack stack = (ItemStack)var8.next();
               if (this.ring_of_the_hundred_benedictions$isHighValueItem(stack, highValueItems)) {
                  ItemStack doubled = stack.m_41777_();
                  doubled.m_41764_(Math.min(doubled.m_41741_(), Math.max(1, stack.m_41613_() * 2)));
                  modifiedLoot.add(doubled);
               } else {
               }
            }

            if (changed) {
               cir.setReturnValue(modifiedLoot);
               CurseAdvancementManager.trigger(player, "greedy_lock");
            }
         }
      }
   }

   private Player ring_of_the_hundred_benedictions$getPlayerFromContext(LootContext context) {
      if (context.m_78936_(LootContextParams.f_81456_)) {
         return (Player)context.m_165124_(LootContextParams.f_81456_);
      } else if (context.m_78936_(LootContextParams.f_81460_)) {
         Vec3 origin = (Vec3)context.m_165124_(LootContextParams.f_81460_);
         return context.m_78952_().m_5788_(origin.f_82479_, origin.f_82480_, origin.f_82481_, 16.0, player -> RingUtil.isEquipRing((LivingEntity)player));
      } else {
         return null;
      }
   }

   private boolean ring_of_the_hundred_benedictions$isHighValueItem(ItemStack stack, List<String> highValueItems) {
      if (stack.m_41619_()) {
         return false;
      } else {
         ResourceLocation itemId = ForgeRegistries.ITEMS.getKey(stack.m_41720_());
         return itemId == null ? false : highValueItems.contains(itemId.toString());
      }
   }

   private ItemStack ring_of_the_hundred_benedictions$getRandomJunkItem(LootContext context) {
      String[] junkItemStrings = ModConfigManager.getConfig().greedyLockJunkItems;
      if (junkItemStrings.length == 0) {
         return null;
      } else {
         List<Item> junkItems = new ArrayList<>();

         for (String itemString : junkItemStrings) {
            try {
               ResourceLocation itemLocation = new ResourceLocation(itemString);
               Item item = (Item)ForgeRegistries.ITEMS.getValue(itemLocation);
               if (item != null && item != Items.f_41852_) {
                  junkItems.add(item);
               }
            } catch (Exception var10) {
            }
         }

         if (junkItems.isEmpty()) {
            return null;
         } else {
            Item randomItem = junkItems.get(context.m_230907_().m_188503_(junkItems.size()));
            int count = 1 + context.m_230907_().m_188503_(3);
            return new ItemStack(randomItem, count);
         }
      }
   }
}
