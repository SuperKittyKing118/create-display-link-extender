package com.mcstudio.displaylinkext;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;

public class ExtConfig {
   public static final int MAX_EXTRA_SEGMENTS = 2;
   public static final int MIN_INTERVAL_TICKS = 20;
   public static final int MAX_INTERVAL_TICKS = 200;
   public static final int INTERVAL_STEP_TICKS = 10;
   public static final String NBT_ROOT = "DisplayLinkExt";
   public ExtConfig.Mode mode = ExtConfig.Mode.VANILLA;
   public int intervalTicks = 60;
   public int vanillaColor = 0;
   public boolean vanillaGlow = false;
   public final List<ExtConfig.Segment> extras = new ArrayList<>();
   public transient int cycleIndex = 0;
   public transient int cycleTicks = 0;
   public transient boolean cycleActive = false;
   public transient int cycleRefreshTicks = 0;
   public transient boolean newCycleActive = false;
   public transient int newCycleIndex = 0;
   public transient int newCycleTicks = 0;
   public transient int newCycleRefreshTicks = 0;
   public transient int newCycleVanillaTicks = 0;
   public transient int refreshTicks = 0;
   public transient int lastSignature = Integer.MIN_VALUE;
   public transient int lastPushedLine = -1;
   public transient boolean alternatePushed = false;
   public transient int alternateTicks = 0;
   public transient boolean vanillaApplied = false;

   public int totalSegments() {
      return 1 + this.extras.size();
   }

   public ExtConfig.Segment extra(int var1) {
      return this.extras.get(var1);
   }

   public ExtConfig.Segment addExtra(int var1) {
      if (this.extras.size() >= 2) {
         return null;
      } else {
         ExtConfig.Segment var2 = new ExtConfig.Segment();
         var2.line = var1;
         this.extras.add(var2);
         return var2;
      }
   }

   public void removeExtra(int var1) {
      if (var1 >= 0 && var1 < this.extras.size()) {
         this.extras.remove(var1);
      }
   }

   public ExtConfig.Mode effectiveMode() {
      return LinkPolicy.effectiveMode(this.mode, this.totalSegments());
   }

   public void resetRuntime() {
      this.alternatePushed = false;
      this.alternateTicks = 0;
      this.vanillaApplied = false;
      this.cycleIndex = 0;
      this.cycleTicks = 0;
      this.cycleActive = false;
      this.cycleRefreshTicks = 0;
      this.newCycleActive = false;
      this.newCycleIndex = 0;
      this.newCycleTicks = 0;
      this.newCycleRefreshTicks = 0;
      this.newCycleVanillaTicks = 0;
      this.refreshTicks = 0;
      this.lastPushedLine = -1;
      this.lastSignature = Integer.MIN_VALUE;
   }

   public int clampInterval(int var1) {
      return LinkPolicy.clampInterval(var1);
   }

   public CompoundTag save() {
      CompoundTag var1 = new CompoundTag();
      var1.putString("Mode", this.mode.id());
      var1.putInt("Interval", this.intervalTicks);
      var1.putInt("VanillaColor", clampColor(this.vanillaColor));
      var1.putBoolean("VanillaGlow", this.vanillaGlow);
      ListTag var2 = new ListTag();

      for (ExtConfig.Segment var3 : this.extras) {
         CompoundTag var5 = new CompoundTag();
         var5.put("Config", var3.config.copy());
         var5.putInt("Line", var3.line);
         var5.putInt("Color", clampColor(var3.color));
         var5.putBoolean("Glow", var3.glow);
         var2.add(var5);
      }

      var1.put("Segments", var2);
      return var1;
   }

   public void load(CompoundTag var1) {
      if (var1 != null) {
         this.mode = ExtConfig.Mode.byId(var1.getString("Mode"));
         this.intervalTicks = this.clampInterval(var1.contains("Interval") ? var1.getInt("Interval") : 60);
         this.vanillaColor = clampColor(var1.getInt("VanillaColor"));
         this.vanillaGlow = var1.getBoolean("VanillaGlow");
         this.extras.clear();
         ListTag var2 = var1.getList("Segments", 10);

         for (int var3 = 0; var3 < var2.size() && this.extras.size() < 2; var3++) {
            CompoundTag var4 = var2.getCompound(var3);
            ExtConfig.Segment var5 = new ExtConfig.Segment();
            CompoundTag var6 = var4.getCompound("Config");
            var5.config.merge(var6.copy());
            var5.line = Math.max(0, var4.getInt("Line"));
            var5.color = clampColor(var4.getInt("Color"));
            var5.glow = var4.getBoolean("Glow");
            this.extras.add(var5);
         }
      }
   }

   public static int clampColor(int var0) {
      return Math.max(0, Math.min(15, var0));
   }

   public static enum Mode {
      VANILLA("vanilla"),
      BLANK("blank"),
      SIMULTANEOUS("simultaneous"),
      ALTERNATE("alternate"),
      CYCLE("cycle"),
      NEW_CYCLE("new_cycle");

      private final String id;

      private Mode(String var3) {
         this.id = var3;
      }

      public String id() {
         return this.id;
      }

      public static ExtConfig.Mode byId(String var0) {
         ExtConfig.Mode[] var4;
         for (ExtConfig.Mode var1 : var4 = values()) {
            if (var1.id.equals(var0)) {
               return var1;
            }
         }

         return VANILLA;
      }
   }

   public static class Segment {
      public final CompoundTag config = new CompoundTag();
      public int line = 0;
      public int color = 0;
      public boolean glow = false;
   }
}
