package com.mcstudio.displaylinkext;

import com.mojang.logging.LogUtils;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkBlock;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkBlockEntity;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;
import com.simibubi.create.content.trains.display.FlapDisplayBlockEntity;
import com.simibubi.create.content.trains.display.FlapDisplayLayout;
import com.simibubi.create.content.trains.display.FlapDisplaySection;
import java.util.HashSet;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.Level;
import org.slf4j.Logger;

public final class LinkExtensionLogic {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final int ALTERNATE_REFRESH_TICKS = 20;
   private static int dlex$tickCounter = 0;

   private LinkExtensionLogic() {
   }

   public static void serverTick(DisplayLinkBlockEntity var0, ExtConfig var1) {
      Level var2 = var0.getLevel();
      if (var2 != null && !var2.isClientSide()) {
         ExtConfig.Mode var3 = var1.effectiveMode();
         if (var3 != ExtConfig.Mode.CYCLE && var1.cycleActive) {
            clearCycleLines(var0, var1);
            var1.cycleActive = false;
            var1.cycleIndex = 0;
            var1.cycleTicks = 0;
            var1.cycleRefreshTicks = 0;
         }

         if (var3 != ExtConfig.Mode.NEW_CYCLE && var1.newCycleActive) {
            clearNewCycleLine(var0, var1);
            var1.newCycleActive = false;
            var1.newCycleIndex = 0;
            var1.newCycleTicks = 0;
            var1.newCycleRefreshTicks = 0;
            var1.newCycleVanillaTicks = 0;
         }

         if (var3 == ExtConfig.Mode.VANILLA) {
            if (!var1.vanillaApplied) {
               boolean var9 = applyLineColor(var2, var0.getTargetPosition(), Math.max(0, var0.targetLine), var1.vanillaColor);
               boolean var14 = applyLineGlow(var2, var0.getTargetPosition(), Math.max(0, var0.targetLine), var1.vanillaGlow);
               if (var9 && var14) {
                  var1.vanillaApplied = true;
               }
            }
         } else {
            boolean var4 = var0.getBlockState().getOptionalValue(DisplayLinkBlock.POWERED).orElse(Boolean.FALSE);
            if (var3 == ExtConfig.Mode.BLANK) {
               if (var4) {
                  blankLine(var0, var0.targetLine);
               }

               applyLineColor(var2, var0.getTargetPosition(), Math.max(0, var0.targetLine), var1.vanillaColor);
               applyLineGlow(var2, var0.getTargetPosition(), Math.max(0, var0.targetLine), var1.vanillaGlow);
            } else {
               if (var3 == ExtConfig.Mode.ALTERNATE) {
                  tickAlternate(var0, var1, var4);
                  if (var4 && var1.alternatePushed && !var1.extras.isEmpty()) {
                     ExtConfig.Segment var5 = var1.extras.get(0);
                     applyLineColor(var2, var0.getTargetPosition(), Math.max(0, var5.line), var5.color);
                     applyLineGlow(var2, var0.getTargetPosition(), Math.max(0, var5.line), var5.glow);
                  } else {
                     applyLineColor(var2, var0.getTargetPosition(), Math.max(0, var0.targetLine), var1.vanillaColor);
                     applyLineGlow(var2, var0.getTargetPosition(), Math.max(0, var0.targetLine), var1.vanillaGlow);
                  }
               } else if (var3 == ExtConfig.Mode.SIMULTANEOUS) {
                  tickSimultaneous(var0, var1, var4);
                  applyLineColor(var2, var0.getTargetPosition(), Math.max(0, var0.targetLine), var1.vanillaColor);
                  applyLineGlow(var2, var0.getTargetPosition(), Math.max(0, var0.targetLine), var1.vanillaGlow);
                  if (var4 && var1.alternatePushed) {
                     for (ExtConfig.Segment var10 : var1.extras) {
                        applyLineColor(var2, var0.getTargetPosition(), Math.max(0, var10.line), var10.color);
                        applyLineGlow(var2, var0.getTargetPosition(), Math.max(0, var10.line), var10.glow);
                     }
                  }
               } else if (var3 == ExtConfig.Mode.CYCLE) {
                  tickCycle(var0, var1, var4);
                  if (var4) {
                     int var11 = 1 + var1.extras.size();
                     int var15 = Math.max(0, Math.min(var11 - 1, var1.cycleIndex));
                     int var7 = cycleLine(var0, var1, var15);
                     if (var15 == 0) {
                        applyLineColor(var2, var0.getTargetPosition(), var7, var1.vanillaColor);
                        applyLineGlow(var2, var0.getTargetPosition(), var7, var1.vanillaGlow);
                     } else {
                        ExtConfig.Segment var8 = var1.extras.get(var15 - 1);
                        applyLineColor(var2, var0.getTargetPosition(), var7, var8.color);
                        applyLineGlow(var2, var0.getTargetPosition(), var7, var8.glow);
                     }
                  } else {
                     int var12 = Math.max(0, var0.targetLine);
                     applyLineColor(var2, var0.getTargetPosition(), var12, var1.vanillaColor);
                     applyLineGlow(var2, var0.getTargetPosition(), var12, var1.vanillaGlow);
                  }
               } else if (var3 == ExtConfig.Mode.NEW_CYCLE) {
                  tickNewCycle(var0, var1, var4);
                  int var13 = Math.max(0, var0.targetLine);
                  applyLineColor(var2, var0.getTargetPosition(), var13, var1.vanillaColor);
                  applyLineGlow(var2, var0.getTargetPosition(), var13, var1.vanillaGlow);
                  if (var4 && var1.newCycleActive && !var1.extras.isEmpty()) {
                     int var16 = newCycleLine(var0, var1);
                     if (var16 != var13) {
                        int var17 = Math.max(0, Math.min(var1.extras.size() - 1, var1.newCycleIndex));
                        ExtConfig.Segment var18 = var1.extras.get(var17);
                        applyLineColor(var2, var0.getTargetPosition(), var16, var18.color);
                        applyLineGlow(var2, var0.getTargetPosition(), var16, var18.glow);
                     }
                  }
               }
            }
         }
      }
   }

   public static void onRedstoneChanged(DisplayLinkBlockEntity var0) {
      if (var0 instanceof ExtProvider var1) {
         ExtConfig var4 = var1.dlexConfig();
         if (var0.activeTarget == null) {
            ensureLinkReady(var0);
         }

         serverTick(var0, var4);
      }
   }

   public static void refreshNow(DisplayLinkBlockEntity var0) {
      if (var0 instanceof ExtProvider var1) {
         ExtConfig var4 = var1.dlexConfig();
         var4.alternatePushed = false;
         var4.vanillaApplied = false;
         serverTick(var0, var4);
      }
   }

   private static void tickSimultaneous(DisplayLinkBlockEntity var0, ExtConfig var1, boolean var2) {
      if (!var1.extras.isEmpty()) {
         if (var2) {
            if (!var1.alternatePushed) {
               var1.alternatePushed = pushSimultaneous(var0, var1);
               var1.alternateTicks = 0;
               LOGGER.info("[dlex] simultaneous initial push ok={} extras={}", new Object[]{var1.alternatePushed, var1.extras.size()});
            } else {
               var1.alternateTicks++;
               int var7 = 100;

               try {
                  if (var0.activeSource != null) {
                     var7 = Math.max(1, var0.activeSource.getPassiveRefreshTicks());
                  }
               } catch (Throwable var6) {
               }

               if (var1.alternateTicks >= var7) {
                  var1.alternateTicks = 0;
                  boolean var8 = pushSimultaneous(var0, var1);
                  LOGGER.info("[dlex] simultaneous refresh ok={} period={}", new Object[]{var8, var7});
               }
            }
         } else {
            var1.alternateTicks = 0;
            if (var1.alternatePushed) {
               var1.alternatePushed = false;
               Level var3 = var0.getLevel();

               for (ExtConfig.Segment var4 : var1.extras) {
                  if (var4.line != var0.targetLine) {
                     blankLine(var0, var4.line);
                     applyLineColor(var3, var0.getTargetPosition(), Math.max(0, var4.line), 0);
                     applyLineGlow(var3, var0.getTargetPosition(), Math.max(0, var4.line), false);
                  }
               }

               LOGGER.info("[dlex] simultaneous cleared extras={}", new Object[]{var1.extras.size()});
            }
         }
      }
   }

   public static boolean forceSimultaneous(DisplayLinkBlockEntity var0, ExtConfig var1) {
      if (var1.extras.isEmpty()) {
         return false;
      } else {
         var1.alternateTicks = 0;
         return pushSimultaneous(var0, var1);
      }
   }

   private static boolean pushSimultaneous(DisplayLinkBlockEntity var0, ExtConfig var1) {
      Level var2 = var0.getLevel();
      if (var2 == null || var2.isClientSide()) {
         return false;
      } else if (!ensureLinkReady(var0)) {
         return false;
      } else {
         CompoundTag var3 = var0.getSourceConfig();

         try {
            DisplayLinkContext var4 = new DisplayLinkContext(var2, var0);
            var0.activeSource.transferData(var4, var0.activeTarget, Math.max(0, var0.targetLine));
            applyLineColor(var2, var0.getTargetPosition(), Math.max(0, var0.targetLine), var1.vanillaColor);
            applyLineGlow(var2, var0.getTargetPosition(), Math.max(0, var0.targetLine), var1.vanillaGlow);

            for (ExtConfig.Segment var5 : var1.extras) {
               CompoundTag var7 = var3 == null ? new CompoundTag() : var3.copy();
               CompoundTag var8 = var5.config;
               if (var8 != null && !var8.isEmpty()) {
                  var7.merge(var8.copy());
               }

               try {
                  var0.setSourceConfig(var7);
                  var0.activeSource.transferData(var4, var0.activeTarget, Math.max(0, var5.line));
                  applyLineColor(var2, var0.getTargetPosition(), Math.max(0, var5.line), var5.color);
                  applyLineGlow(var2, var0.getTargetPosition(), Math.max(0, var5.line), var5.glow);
               } finally {
                  var0.setSourceConfig(var3);
               }
            }

            var0.sendPulseNextSync();
            var0.sendData();
            return true;
         } catch (Throwable var13) {
            var0.setSourceConfig(var3);
            LOGGER.warn("[dlex] simultaneous transfer failed: {}", new Object[]{var13.toString()});
            return false;
         }
      }
   }

   private static int cycleLine(DisplayLinkBlockEntity var0, ExtConfig var1, int var2) {
      return var2 > 0 && var2 <= var1.extras.size() ? Math.max(0, var1.extras.get(var2 - 1).line) : Math.max(0, var0.targetLine);
   }

   private static void clearCycleLines(DisplayLinkBlockEntity var0, ExtConfig var1) {
      Level var2 = var0.getLevel();
      if (var2 != null && !var2.isClientSide()) {
         int var3 = Math.max(0, var0.targetLine);
         HashSet var4 = new HashSet();

         for (ExtConfig.Segment var5 : var1.extras) {
            int var7 = Math.max(0, var5.line);
            if (var7 != var3 && var4.add(var7)) {
               blankLine(var0, var7);
               applyLineColor(var2, var0.getTargetPosition(), var7, 0);
               applyLineGlow(var2, var0.getTargetPosition(), var7, false);
            }
         }
      }
   }

   private static void tickCycle(DisplayLinkBlockEntity var0, ExtConfig var1, boolean var2) {
      Level var3 = var0.getLevel();
      if (var3 != null && !var3.isClientSide()) {
         int var4 = 1 + var1.extras.size();
         if (!var2) {
            boolean var11 = var1.cycleActive;
            var1.cycleActive = false;
            var1.cycleIndex = 0;
            var1.cycleTicks = 0;
            var1.cycleRefreshTicks = 0;
            if (var11) {
               clearCycleLines(var0, var1);
            }
         } else if (!var1.cycleActive) {
            var1.cycleActive = true;
            var1.cycleIndex = 0;
            var1.cycleTicks = 0;
            var1.cycleRefreshTicks = 0;
            clearCycleLines(var0, var1);
            pushCycleContent(var0, var1, 0);
         } else {
            var1.cycleIndex = Math.max(0, Math.min(var4 - 1, var1.cycleIndex));
            int var5 = var1.clampInterval(var1.intervalTicks);
            var1.cycleTicks++;
            if (var1.cycleTicks >= var5) {
               var1.cycleTicks = 0;
               int var12 = var1.cycleIndex;
               int var7 = (var12 + 1) % var4;
               if (var7 != var12) {
                  int var8 = cycleLine(var0, var1, var12);
                  int var9 = cycleLine(var0, var1, var7);
                  if (var8 != var9) {
                     blankLine(var0, var8);
                     applyLineColor(var3, var0.getTargetPosition(), var8, 0);
                     applyLineGlow(var3, var0.getTargetPosition(), var8, false);
                  }

                  var1.cycleIndex = var7;
                  var1.cycleRefreshTicks = 0;
                  pushCycleContent(var0, var1, var7);
               } else {
                  pushCycleContent(var0, var1, 0);
               }
            } else {
               var1.cycleRefreshTicks++;
               int var6 = 100;

               try {
                  if (var0.activeSource != null) {
                     var6 = Math.max(1, var0.activeSource.getPassiveRefreshTicks());
                  }
               } catch (Throwable var10) {
               }

               if (var1.cycleRefreshTicks >= var6) {
                  var1.cycleRefreshTicks = 0;
                  pushCycleContent(var0, var1, var1.cycleIndex);
               }
            }
         }
      }
   }

   public static boolean forceCycleRefresh(DisplayLinkBlockEntity var0, ExtConfig var1) {
      if (var0 != null && var1 != null && var1.cycleActive) {
         var1.cycleRefreshTicks = 0;
         int var2 = 1 + var1.extras.size();
         int var3 = Math.max(0, Math.min(var2 - 1, var1.cycleIndex));
         return pushCycleContent(var0, var1, var3);
      } else {
         return false;
      }
   }

   private static boolean pushCycleContent(DisplayLinkBlockEntity var0, ExtConfig var1, int var2) {
      Level var3 = var0.getLevel();
      if (var3 == null || var3.isClientSide()) {
         return false;
      } else if (!ensureLinkReady(var0)) {
         return false;
      } else {
         int var4 = 1 + var1.extras.size();
         int var5 = Math.max(0, Math.min(var4 - 1, var2));
         CompoundTag var6 = var0.getSourceConfig();

         try {
            if (var5 == 0) {
               int var7 = Math.max(0, var0.targetLine);
               DisplayLinkContext var8 = new DisplayLinkContext(var3, var0);
               var0.activeSource.transferData(var8, var0.activeTarget, var7);
               applyLineColor(var3, var0.getTargetPosition(), var7, var1.vanillaColor);
               applyLineGlow(var3, var0.getTargetPosition(), var7, var1.vanillaGlow);
            } else {
               ExtConfig.Segment var16 = var1.extras.get(var5 - 1);
               int var17 = Math.max(0, var16.line);
               CompoundTag var9 = var6 == null ? new CompoundTag() : var6.copy();
               if (var16.config != null && !var16.config.isEmpty()) {
                  var9.merge(var16.config.copy());
               }

               try {
                  var0.setSourceConfig(var9);
                  DisplayLinkContext var10 = new DisplayLinkContext(var3, var0);
                  var0.activeSource.transferData(var10, var0.activeTarget, var17);
                  applyLineColor(var3, var0.getTargetPosition(), var17, var16.color);
                  applyLineGlow(var3, var0.getTargetPosition(), var17, var16.glow);
               } finally {
                  var0.setSourceConfig(var6);
               }
            }

            var0.sendPulseNextSync();
            var0.sendData();
            return true;
         } catch (Throwable var15) {
            var0.setSourceConfig(var6);
            LOGGER.warn("[dlex] cycle transfer failed: {}", new Object[]{var15.toString()});
            return false;
         }
      }
   }

   private static int newCycleLine(DisplayLinkBlockEntity var0, ExtConfig var1) {
      int var2 = Math.max(0, var0.targetLine);
      if (var1.extras.isEmpty()) {
         return var2;
      } else {
         int var3 = displayRowCount(var0, var1);
         int var4 = Math.max(0, Math.min(var3 - 1, var1.extras.get(0).line));
         if (var3 > 1 && var4 == var2) {
            var4 = LinkPolicy.avoidLineCollision(var3, var2, var4, true);
         }

         return var4;
      }
   }

   private static int displayRowCount(DisplayLinkBlockEntity var0, ExtConfig var1) {
      try {
         Level var2 = var0.getLevel();
         if (var2 != null && var2.getBlockEntity(var0.getTargetPosition()) instanceof FlapDisplayBlockEntity var3) {
            FlapDisplayBlockEntity var6 = var3.getController();
            if (var6 != null) {
               List var7 = var6.getLines();
               if (var7 != null && !var7.isEmpty()) {
                  return var7.size();
               }
            }
         }
      } catch (Throwable var8) {
      }

      int var9 = Math.max(0, var0.targetLine) + 1;

      for (ExtConfig.Segment var10 : var1.extras) {
         var9 = Math.max(var9, Math.max(0, var10.line) + 1);
      }

      return Math.max(1, var9);
   }

   private static void clearNewCycleLine(DisplayLinkBlockEntity var0, ExtConfig var1) {
      Level var2 = var0.getLevel();
      if (var2 != null && !var2.isClientSide()) {
         int var3 = Math.max(0, var0.targetLine);
         int var4 = newCycleLine(var0, var1);
         if (var4 != var3) {
            blankLine(var0, var4);
            applyLineColor(var2, var0.getTargetPosition(), var4, 0);
            applyLineGlow(var2, var0.getTargetPosition(), var4, false);
         }
      }
   }

   private static void tickNewCycle(DisplayLinkBlockEntity var0, ExtConfig var1, boolean var2) {
      Level var3 = var0.getLevel();
      if (var3 != null && !var3.isClientSide()) {
         if (!var1.extras.isEmpty()) {
            int var4 = Math.max(0, var0.targetLine);
            int var5 = newCycleLine(var0, var1);
            if (var5 != var4) {
               if (!var2) {
                  boolean var12 = var1.newCycleActive;
                  var1.newCycleActive = false;
                  var1.newCycleIndex = 0;
                  var1.newCycleTicks = 0;
                  var1.newCycleRefreshTicks = 0;
                  var1.newCycleVanillaTicks = 0;
                  if (var12) {
                     blankLine(var0, var5);
                     applyLineColor(var3, var0.getTargetPosition(), var5, 0);
                     applyLineGlow(var3, var0.getTargetPosition(), var5, false);
                  }
               } else {
                  int var6 = var1.extras.size();
                  if (!var1.newCycleActive) {
                     var1.newCycleActive = true;
                     var1.newCycleIndex = 0;
                     var1.newCycleTicks = 0;
                     var1.newCycleRefreshTicks = 0;
                     var1.newCycleVanillaTicks = 0;
                     HashSet var13 = new HashSet();

                     for (ExtConfig.Segment var15 : var1.extras) {
                        int var10 = Math.max(0, Math.min(displayRowCount(var0, var1) - 1, var15.line));
                        if (var10 != var5 && var10 != var4 && var13.add(var10)) {
                           blankLine(var0, var10);
                           applyLineColor(var3, var0.getTargetPosition(), var10, 0);
                           applyLineGlow(var3, var0.getTargetPosition(), var10, false);
                        }
                     }

                     pushNewCycleVanilla(var0, var1);
                     pushNewCycleExtra(var0, var1, 0);
                  } else {
                     if (var1.newCycleIndex < 0 || var1.newCycleIndex >= var6) {
                        var1.newCycleIndex = 0;
                     }

                     int var7 = var1.clampInterval(var1.intervalTicks);
                     var1.newCycleTicks++;
                     if (var1.newCycleTicks >= var7) {
                        var1.newCycleTicks = 0;
                        int var8 = (var1.newCycleIndex + 1) % var6;
                        var1.newCycleIndex = var8;
                        var1.newCycleRefreshTicks = 0;
                        pushNewCycleExtra(var0, var1, var8);
                     }

                     int var14 = 100;

                     try {
                        if (var0.activeSource != null) {
                           var14 = Math.max(1, var0.activeSource.getPassiveRefreshTicks());
                        }
                     } catch (Throwable var11) {
                     }

                     var1.newCycleVanillaTicks++;
                     if (var1.newCycleVanillaTicks >= var14) {
                        var1.newCycleVanillaTicks = 0;
                        pushNewCycleVanilla(var0, var1);
                     }

                     var1.newCycleRefreshTicks++;
                     if (var1.newCycleRefreshTicks >= var14) {
                        var1.newCycleRefreshTicks = 0;
                        pushNewCycleExtra(var0, var1, var1.newCycleIndex);
                     }
                  }
               }
            }
         }
      }
   }

   public static boolean forceNewCycleRefresh(DisplayLinkBlockEntity var0, ExtConfig var1) {
      if (var0 != null && var1 != null && var1.newCycleActive && !var1.extras.isEmpty()) {
         var1.newCycleRefreshTicks = 0;
         var1.newCycleVanillaTicks = 0;
         boolean var2 = pushNewCycleVanilla(var0, var1);
         int var3 = Math.max(0, Math.min(var1.extras.size() - 1, var1.newCycleIndex));
         boolean var4 = pushNewCycleExtra(var0, var1, var3);
         return var2 && var4;
      } else {
         return false;
      }
   }

   private static boolean pushNewCycleVanilla(DisplayLinkBlockEntity var0, ExtConfig var1) {
      Level var2 = var0.getLevel();
      if (var2 == null || var2.isClientSide()) {
         return false;
      } else if (!ensureLinkReady(var0)) {
         return false;
      } else {
         try {
            int var3 = Math.max(0, var0.targetLine);
            DisplayLinkContext var4 = new DisplayLinkContext(var2, var0);
            var0.activeSource.transferData(var4, var0.activeTarget, var3);
            applyLineColor(var2, var0.getTargetPosition(), var3, var1.vanillaColor);
            applyLineGlow(var2, var0.getTargetPosition(), var3, var1.vanillaGlow);
            var0.sendPulseNextSync();
            var0.sendData();
            return true;
         } catch (Throwable var5) {
            LOGGER.warn("[dlex] new cycle vanilla transfer failed: {}", new Object[]{var5.toString()});
            return false;
         }
      }
   }

   private static boolean pushNewCycleExtra(DisplayLinkBlockEntity var0, ExtConfig var1, int var2) {
      Level var3 = var0.getLevel();
      if (var3 == null || var3.isClientSide()) {
         return false;
      } else if (!ensureLinkReady(var0)) {
         return false;
      } else if (var1.extras.isEmpty()) {
         return false;
      } else {
         int var4 = Math.max(0, var0.targetLine);
         int var5 = newCycleLine(var0, var1);
         if (var5 == var4) {
            return false;
         } else {
            int var6 = Math.max(0, Math.min(var1.extras.size() - 1, var2));
            ExtConfig.Segment var7 = var1.extras.get(var6);
            CompoundTag var8 = var0.getSourceConfig();

            try {
               CompoundTag var9 = var8 == null ? new CompoundTag() : var8.copy();
               if (var7.config != null && !var7.config.isEmpty()) {
                  var9.merge(var7.config.copy());
               }

               try {
                  var0.setSourceConfig(var9);
                  DisplayLinkContext var10 = new DisplayLinkContext(var3, var0);
                  var0.activeSource.transferData(var10, var0.activeTarget, var5);
                  applyLineColor(var3, var0.getTargetPosition(), var5, var7.color);
                  applyLineGlow(var3, var0.getTargetPosition(), var5, var7.glow);
               } finally {
                  var0.setSourceConfig(var8);
               }

               var0.sendPulseNextSync();
               var0.sendData();
               return true;
            } catch (Throwable var15) {
               var0.setSourceConfig(var8);
               LOGGER.warn("[dlex] new cycle extra transfer failed: {}", new Object[]{var15.toString()});
               return false;
            }
         }
      }
   }

   private static void tickAlternate(DisplayLinkBlockEntity var0, ExtConfig var1, boolean var2) {
      if (!var1.extras.isEmpty()) {
         ExtConfig.Segment var3 = var1.extras.get(0);
         if (var2) {
            if (!var1.alternatePushed) {
               var1.alternatePushed = applyAlternate(var0, var3, true);
               var1.alternateTicks = 0;
               LOGGER.info("[dlex] alternate push line={} ok={}", new Object[]{var3.line, var1.alternatePushed});
            } else {
               var1.alternateTicks++;
               int var4 = 100;

               try {
                  if (var0.activeSource != null) {
                     var4 = Math.max(1, var0.activeSource.getPassiveRefreshTicks());
                  }
               } catch (Throwable var6) {
               }

               if (var1.alternateTicks >= var4) {
                  var1.alternateTicks = 0;
                  boolean var5 = applyAlternate(var0, var3, false);
                  LOGGER.info("[dlex] alternate refresh ok={} period={}", new Object[]{var5, var4});
               }
            }
         } else {
            var1.alternateTicks = 0;
            if (var1.alternatePushed) {
               var1.alternatePushed = false;
               if (var3.line != var0.targetLine) {
                  blankLine(var0, var3.line);
                  applyLineColor(var0.getLevel(), var0.getTargetPosition(), Math.max(0, var3.line), 0);
                  applyLineGlow(var0.getLevel(), var0.getTargetPosition(), Math.max(0, var3.line), false);
               }
            }
         }
      }
   }

   public static boolean forceAlternate(DisplayLinkBlockEntity var0, ExtConfig var1) {
      if (var1.extras.isEmpty()) {
         return false;
      } else {
         var1.alternateTicks = 0;
         return applyAlternate(var0, var1.extras.get(0), false);
      }
   }

   private static boolean applyAlternate(DisplayLinkBlockEntity var0, ExtConfig.Segment var1, boolean var2) {
      Level var3 = var0.getLevel();
      if (var3 == null || var3.isClientSide()) {
         return false;
      } else if (!ensureLinkReady(var0)) {
         return false;
      } else {
         if (var2 || var1.line != var0.targetLine) {
            blankLine(var0, var0.targetLine);
         }

         CompoundTag var4 = var0.getSourceConfig();
         CompoundTag var5 = var4 == null ? new CompoundTag() : var4.copy();
         CompoundTag var6 = var1.config;
         if (var6 != null && !var6.isEmpty()) {
            var5.merge(var6.copy());
         }

         try {
            var0.setSourceConfig(var5);
            DisplayLinkContext var7 = new DisplayLinkContext(var3, var0);
            var0.activeSource.transferData(var7, var0.activeTarget, Math.max(0, var1.line));
            applyLineColor(var3, var0.getTargetPosition(), Math.max(0, var1.line), var1.color);
            applyLineGlow(var3, var0.getTargetPosition(), Math.max(0, var1.line), var1.glow);
            var0.sendPulseNextSync();
            var0.sendData();
            return true;
         } catch (Throwable var11) {
            LOGGER.warn("[dlex] alternate transfer failed: {}", new Object[]{var11.toString()});
         } finally {
            var0.setSourceConfig(var4);
         }

         return false;
      }
   }

   public static boolean applyLineColor(Level var0, BlockPos var1, int var2, int var3) {
      if (var0 != null && !var0.isClientSide() && var1 != null && var0.isLoaded(var1)) {
         if (var0.getBlockEntity(var1) instanceof FlapDisplayBlockEntity var4) {
            FlapDisplayBlockEntity var7 = var4.getController();
            if (var7 == null) {
               return false;
            } else {
               DyeColor[] var8 = DyeColor.values();
               int var9 = Math.max(0, Math.min(var8.length - 1, var3));
               DyeColor var10 = var8[var9];
               return applyControllerColor(var7, var2, var10);
            }
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private static boolean applyControllerColor(FlapDisplayBlockEntity var0, int var1, DyeColor var2) {
      if (var0.colour == null) {
         return false;
      } else {
         int var3 = Math.max(0, var1);
         if (var3 >= var0.colour.length) {
            return false;
         } else {
            List var4 = var0.getLines();
            if (var4 != null && var3 < var4.size()) {
               DyeColor var5 = var2 == DyeColor.WHITE ? null : var2;
               if (var0.colour[var3] != var5) {
                  var0.setColour(var3, var2);
                  var0.sendData();
               }

               return true;
            } else {
               return false;
            }
         }
      }
   }

   public static boolean applyLineGlow(Level var0, BlockPos var1, int var2, boolean var3) {
      if (var0 != null && !var0.isClientSide() && var1 != null && var0.isLoaded(var1)) {
         if (var0.getBlockEntity(var1) instanceof FlapDisplayBlockEntity var4) {
            FlapDisplayBlockEntity var7 = var4.getController();
            return var7 == null ? false : applyControllerGlow(var7, var2, var3);
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private static boolean applyControllerGlow(FlapDisplayBlockEntity var0, int var1, boolean var2) {
      if (var0.glowingLines == null) {
         return false;
      } else {
         int var3 = Math.max(0, var1);
         if (var3 >= var0.glowingLines.length) {
            return false;
         } else {
            List var4 = var0.getLines();
            if (var4 != null && var3 < var4.size()) {
               if (var0.glowingLines[var3] != var2) {
                  var0.glowingLines[var3] = var2;
                  var0.setChanged();
                  var0.sendData();
               }

               return true;
            } else {
               return false;
            }
         }
      }
   }

   private static boolean ensureLinkReady(DisplayLinkBlockEntity var0) {
      if (var0.activeSource == null || var0.activeTarget == null) {
         try {
            var0.updateGatheredData();
         } catch (Throwable var2) {
            LOGGER.warn("[dlex] updateGatheredData failed: {}", new Object[]{var2.toString()});
         }
      }

      return var0.activeSource != null && var0.activeTarget != null;
   }

   private static void blankLine(DisplayLinkBlockEntity var0, int var1) {
      Level var2 = var0.getLevel();
      if (var2 != null && !var2.isClientSide()) {
         BlockPos var3 = var0.getTargetPosition();
         if (var3 != null && var2.isLoaded(var3)) {
            if (var2.getBlockEntity(var3) instanceof FlapDisplayBlockEntity var5) {
               FlapDisplayBlockEntity var8 = var5.getController();
               if (var8 != null) {
                  List var9 = var8.getLines();
                  if (var9 != null && !var9.isEmpty()) {
                     int var10 = Math.max(0, var1);
                     if (var10 < var9.size()) {
                        FlapDisplayLayout var11 = (FlapDisplayLayout)var9.get(var10);
                        if (var11 != null) {
                           List var12 = var11.getSections();
                           if (var12 != null && !var12.isEmpty()) {
                              boolean var13 = true;

                              for (FlapDisplaySection var14 : var12) {
                                 Component var16 = var14.getText();
                                 if (var16 != null && !var16.getString().trim().isEmpty()) {
                                    var13 = false;
                                    break;
                                 }
                              }

                              if (!var13) {
                                 MutableComponent var20 = Component.literal(" ");

                                 for (FlapDisplaySection var21 : var12) {
                                    var21.setText(var20);
                                    if (var21 instanceof FlapDisplaySectionExt var17) {
                                       var17.dlex$clearTransition();
                                    }
                                 }

                                 var8.sendData();
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }
}
