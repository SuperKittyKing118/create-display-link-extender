package com.mcstudio.displaylinkext;

import com.mcstudio.displaylinkext.RedstoneScheduler.1;

public final class RedstoneScheduler {
   private RedstoneScheduler() {
   }

   // $VF: Unable to simplify switch on enum
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   public static RedstoneScheduler.Decision decide(ExtConfig.Mode mode, boolean powered, int total, int cycleIndex) {
      if (!powered) {
         return new RedstoneScheduler.Decision(0, false);
      } else {
         return switch (1.$SwitchMap$com$mcstudio$displaylinkext$ExtConfig$Mode[mode.ordinal()]) {
            case 1 -> new RedstoneScheduler.Decision(0, false);
            case 2 -> new RedstoneScheduler.Decision(0, true);
            case 3 -> new RedstoneScheduler.Decision(total > 1 ? 1 : 0, false);
            case 4 -> new RedstoneScheduler.Decision(total > 0 ? Math.floorMod(cycleIndex, total) : 0, false);
            case 5 -> new RedstoneScheduler.Decision(0, false);
            case 6 -> new RedstoneScheduler.Decision(0, false);
            default -> throw new MatchException(null, null);
         };
      }
   }

   public static RedstoneScheduler.CycleStep stepCycle(int ticks, int index, int intervalTicks, int total, boolean powered) {
      if (!powered) {
         return new RedstoneScheduler.CycleStep(0, 0);
      } else {
         int every = Math.max(1, intervalTicks);
         int segments = Math.max(1, total);
         int nextTicks = ticks + 1;
         int nextIndex = index;
         if (nextTicks >= every) {
            nextTicks = 0;
            nextIndex = Math.floorMod(index + 1, segments);
         }

         return new RedstoneScheduler.CycleStep(nextTicks, nextIndex);
      }
   }

   public static boolean cycleChanged(int ticks, int intervalTicks) {
      return ticks == 0 && Math.max(1, intervalTicks) > 0;
   }

   public static record CycleStep(int ticks, int index) {
   }

   public static record Decision(int segment, boolean blank) {
   }
}
