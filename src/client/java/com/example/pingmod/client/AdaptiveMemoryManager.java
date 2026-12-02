package com.example.pingmod.client;
import net.minecraft.client.Minecraft;
/** Adapts render distance to sustained heap pressure; JVM heap size is launcher-controlled. */
public final class AdaptiveMemoryManager {
 private static final int MIN_RENDER_DISTANCE=6, REDUCE_BY=2, ADJUSTMENT_COOLDOWN_TICKS=200;
 private static boolean initialized;
 private static int preferredRenderDistance,lastAppliedRenderDistance,ticksUntilSample,cooldownTicks;
 private AdaptiveMemoryManager() {}
 public static void tick(Minecraft client) {
  if(client.player==null||client.level==null||!AdaptiveMemoryConfig.isEnabled()){restoreAndReset(client);return;}
  int distance=client.options.renderDistance().get();
  if(!initialized){preferredRenderDistance=distance;lastAppliedRenderDistance=distance;initialized=true;}
  else if(distance!=lastAppliedRenderDistance){preferredRenderDistance=distance;lastAppliedRenderDistance=distance;}
  if(cooldownTicks>0)cooldownTicks--;
  if(++ticksUntilSample<AdaptiveMemoryConfig.sampleIntervalTicks()||cooldownTicks>0)return;
  ticksUntilSample=0;
  Runtime runtime=Runtime.getRuntime(); long max=runtime.maxMemory(); if(max<=0L)return;
  long used=runtime.totalMemory()-runtime.freeMemory(), percent=used*100L/max;
  if(percent>=AdaptiveMemoryConfig.highPressurePercent()&&distance>MIN_RENDER_DISTANCE){
   int next=Math.max(MIN_RENDER_DISTANCE,distance-REDUCE_BY);client.options.renderDistance().set(next);lastAppliedRenderDistance=next;cooldownTicks=ADJUSTMENT_COOLDOWN_TICKS;
  }else if(percent<=AdaptiveMemoryConfig.lowPressurePercent()&&distance<preferredRenderDistance){
   int next=Math.min(preferredRenderDistance,distance+1);client.options.renderDistance().set(next);lastAppliedRenderDistance=next;cooldownTicks=ADJUSTMENT_COOLDOWN_TICKS;
  }
 }
 private static void restoreAndReset(Minecraft client){
  if(initialized&&client.options.renderDistance().get()==lastAppliedRenderDistance)client.options.renderDistance().set(preferredRenderDistance);
  initialized=false;ticksUntilSample=0;cooldownTicks=0;
 }
}