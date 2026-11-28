package com.kaleblangley.ring_of_the_hundred_benedictions.mixin.block;

import com.kaleblangley.ring_of_the_hundred_benedictions.advancement.CurseAdvancementManager;
import com.kaleblangley.ring_of_the_hundred_benedictions.config.ModConfigManager;
import com.kaleblangley.ring_of_the_hundred_benedictions.util.RingUtil;
import java.util.List;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams.Builder;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = {Block.class}, priority = 1100)
public class BadLuckMixin {
   @Inject(
      method = {"getDrops(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/entity/BlockEntity;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/item/ItemStack;)Ljava/util/List;"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void ring_of_the_hundred_benedictions$badLuck(
      BlockState state,
      ServerLevel level,
      BlockPos pos,
      @Nullable BlockEntity blockEntity,
      @Nullable Entity entity,
      ItemStack tool,
      CallbackInfoReturnable<List<ItemStack>> cir
   ) {
      if (entity instanceof Player player) {
         if (RingUtil.configAndRing(player, ModConfigManager.getConfig().enableBadLuck)) {
            int fortuneLevel = tool.getEnchantmentLevel(Enchantments.f_44987_);
            if (fortuneLevel > 0) {
               if (!(player.m_217043_().m_188500_() >= ModConfigManager.getConfig().badLuckChance)) {
                  ItemStack toolCopy = tool.m_41777_();
                  Map<Enchantment, Integer> enchants = EnchantmentHelper.m_44831_(toolCopy);
                  enchants.put(Enchantments.f_44987_, Math.min(255, fortuneLevel * 2));
                  EnchantmentHelper.m_44865_(enchants, toolCopy);
                  Builder builder = new Builder(level)
                     .m_287286_(LootContextParams.f_81460_, Vec3.m_82512_(pos))
                     .m_287286_(LootContextParams.f_81463_, toolCopy)
                     .m_287289_(LootContextParams.f_81455_, entity)
                     .m_287289_(LootContextParams.f_81462_, blockEntity);
                  cir.setReturnValue(state.m_287290_(builder));
                  CurseAdvancementManager.trigger(player, "bad_luck");
               }
            }
         }
      }
   }
}
