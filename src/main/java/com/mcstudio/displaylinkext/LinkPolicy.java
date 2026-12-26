package com.mcstudio.displaylinkext;

import java.util.List;

public final class LinkPolicy {
   public static final int MAX_EXTRA_SEGMENTS = 2;
   public static final int MIN_INTERVAL_TICKS = 20;
   public static final int MAX_INTERVAL_TICKS = 200;
   public static final int INTERVAL_STEP_TICKS = 10;

   private LinkPolicy() {
   }

   public static int clampInterval(int var0) {
      byte var1 = 10;
      int var2 = Math.round((float)var0 / (float)var1) * var1;
      return Math.max(20, Math.min(200, var2));
   }

   public static int intervalSeconds(int var0) {
      return clampInterval(var0) / 20;
   }

   public static List<ExtConfig.Mode> optionsFor(int var0) {
      if (var0 < 2) {
         return List.of(ExtConfig.Mode.VANILLA, ExtConfig.Mode.BLANK);
      } else {
         return var0 == 2
            ? List.of(ExtConfig.Mode.SIMULTANEOUS, ExtConfig.Mode.ALTERNATE, ExtConfig.Mode.CYCLE)
            : List.of(ExtConfig.Mode.SIMULTANEOUS, ExtConfig.Mode.NEW_CYCLE, ExtConfig.Mode.CYCLE);
      }
   }

   public static boolean supportsNewCycle(int var0) {
      return var0 > 2;
   }

   public static int avoidLineCollision(int var0, int var1, int var2, boolean var3) {
      if (var0 <= 1) {
         return Math.max(0, Math.min(var0 - 1, var2));
      } else {
         int var4 = Math.max(0, Math.min(var0 - 1, var1));
         int var5 = Math.max(0, Math.min(var0 - 1, var2));
         if (var4 != var5) {
            return var5;
         } else if (var0 == 2) {
            return var4 == 0 ? 1 : 0;
         } else {
            return (var5 + 1) % var0;
         }
      }
   }

   public static ExtConfig.Mode effectiveMode(ExtConfig.Mode var0, int var1) {
      List var2 = optionsFor(var1);
      return var2.contains(var0) ? var0 : (ExtConfig.Mode)var2.get(0);
   }

   public static boolean canAddSegment(int var0) {
      return var0 < 2;
   }
}
