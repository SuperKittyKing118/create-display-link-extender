package com.mcstudio.displaylinkext;

import com.mojang.logging.LogUtils;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkBlock;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.slf4j.Logger;

public class ExtDisplayLinkBlockEntity extends DisplayLinkBlockEntity implements ExtProvider {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final int BULB_PULSE_TICKS = 100;
   private ExtConfig dlex$config;
   private int dlex$pulseTimer;

   public ExtDisplayLinkBlockEntity(BlockPos var1, BlockState var2) {
      super((BlockEntityType)ExtRegistry.EXT_LINK_BE.get(), var1, var2);
   }

   @Override
   public ExtConfig dlexConfig() {
      if (this.dlex$config == null) {
         this.dlex$config = new ExtConfig();
      }

      return this.dlex$config;
   }

   public void tick() {
      super.tick();
      if (this.level != null) {
         if (!this.level.isClientSide()) {
            LinkExtensionLogic.serverTick(this, this.dlexConfig());
            this.dlex$bulbPulse();
         }
      }
   }

   public void sendPulseNextSync() {
      super.sendPulseNextSync();
      this.dlex$pulseTimer = 0;
   }

   private void dlex$bulbPulse() {
      if (++this.dlex$pulseTimer >= 100) {
         this.dlex$pulseTimer = 0;
         super.sendPulseNextSync();
         this.sendData();
      }
   }

   public void tickSource() {
      if (this.level != null && !this.level.isClientSide) {
         ExtConfig var1 = this.dlexConfig();
         ExtConfig.Mode var2 = var1.effectiveMode();
         boolean var3 = this.getBlockState().getOptionalValue(DisplayLinkBlock.POWERED).orElse(Boolean.FALSE);
         if (var3 && var2 == ExtConfig.Mode.CYCLE && var1.cycleActive) {
            this.refreshTicks = 0;
            LinkExtensionLogic.forceCycleRefresh(this, var1);
            return;
         }

         if (var3 && var2 == ExtConfig.Mode.NEW_CYCLE && var1.newCycleActive) {
            this.refreshTicks = 0;
            LinkExtensionLogic.forceNewCycleRefresh(this, var1);
            return;
         }

         if (var1.alternatePushed && !var1.extras.isEmpty()) {
            ExtConfig.Mode var4 = var1.effectiveMode();
            boolean var5 = this.getBlockState().getOptionalValue(DisplayLinkBlock.POWERED).orElse(Boolean.FALSE);
            if (var5 && var4 == ExtConfig.Mode.ALTERNATE) {
               this.refreshTicks = 0;
               LinkExtensionLogic.forceAlternate(this, var1);
               return;
            }

            if (var5 && var4 == ExtConfig.Mode.SIMULTANEOUS) {
               this.refreshTicks = 0;
               LinkExtensionLogic.forceSimultaneous(this, var1);
               return;
            }
         }
      }

      super.tickSource();
   }

   protected void write(CompoundTag var1, Provider var2, boolean var3) {
      super.write(var1, var2, var3);
      ExtConfig var4 = this.dlexConfig();
      var1.put("DisplayLinkExt", var4.save());
   }

   protected void read(CompoundTag var1, Provider var2, boolean var3) {
      super.read(var1, var2, var3);
      boolean var4 = var1.contains("DisplayLinkExt");
      if (var4) {
         this.dlexConfig().load(var1.getCompound("DisplayLinkExt"));
      }

      this.dlexConfig();
   }
}
