package com.kaleblangley.ring_of_the_hundred_benedictions.mixin;

import com.kaleblangley.ring_of_the_hundred_benedictions.api.event.ChunkThunderEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraftforge.common.MinecraftForge;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = {ServerLevel.class}, priority = 1100)
public abstract class ServerLevelMixin {
   @Inject(
      method = {"tickChunk"},
      at = {@At("TAIL")}
   )
   private void ring_of_the_hundred_benedictions$fireChunkThunderEvent(LevelChunk chunk, int randomTickSpeed, CallbackInfo ci) {
      ServerLevel level = (ServerLevel)(Object)this;
      if (level.m_46470_()) {
         ChunkPos cp = chunk.m_7697_();

         for (ServerPlayer player : level.m_6907_()) {
            if (player.m_146902_().f_45578_ == cp.f_45578_ && player.m_146902_().f_45579_ == cp.f_45579_ && level.m_45527_(player.m_20183_())) {
               MinecraftForge.EVENT_BUS.post(new ChunkThunderEvent(level, chunk, player));
            }
         }
      }
   }
}
