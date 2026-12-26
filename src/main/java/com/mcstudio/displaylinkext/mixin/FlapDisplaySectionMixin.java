package com.mcstudio.displaylinkext.mixin;

import com.mcstudio.displaylinkext.FlapDisplaySectionExt;
import com.simibubi.create.content.trains.display.FlapDisplaySection;
import java.util.Arrays;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({FlapDisplaySection.class})
public abstract class FlapDisplaySectionMixin implements FlapDisplaySectionExt {
   @Shadow
   boolean sendTransition;
   @Shadow
   boolean[] spinning;
   @Shadow
   Component component;
   @Shadow
   int spinningTicks;
   @Unique
   private long dlex$lastRefreshMs;
   @Unique
   private boolean dlex$hasRefreshTime;
   @Unique
   private int dlex$savedSpinTicks;
   @Unique
   private boolean dlex$hadSpinningFlaps;

   @Inject(
      method = {"refresh"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void dlex$snapWhenUpdatedRapidly(boolean var1, CallbackInfo var2) {
      if (var1) {
         long var3 = System.currentTimeMillis();
         boolean var5 = this.dlex$hasRefreshTime && var3 - this.dlex$lastRefreshMs < 3000L;
         this.dlex$hasRefreshTime = true;
         this.dlex$lastRefreshMs = var3;
         if (var5) {
            if (this.spinning != null) {
               Arrays.fill(this.spinning, false);
            }

            this.spinningTicks = 0;
            ((FlapDisplaySection)this).refresh(false);
            var2.cancel();
         }
      }
   }

   @Inject(
      method = {"refresh"},
      at = {@At("HEAD")}
   )
   private void dlex$captureSpinState(boolean var1, CallbackInfo var2) {
      this.dlex$savedSpinTicks = this.spinningTicks;
      boolean var3 = false;
      if (this.spinning != null) {
         for (boolean var4 : this.spinning) {
            if (var4) {
               var3 = true;
               break;
            }
         }
      }

      this.dlex$hadSpinningFlaps = var3;
   }

   @Inject(
      method = {"refresh"},
      at = {@At("RETURN")}
   )
   private void dlex$keepSpinProgress(boolean var1, CallbackInfo var2) {
      if (!var1 && this.dlex$hadSpinningFlaps) {
         this.spinningTicks = this.dlex$savedSpinTicks;
      }
   }

   @Unique
   @Override
   public void dlex$clearTransition() {
      this.sendTransition = false;
   }

   @Inject(
      method = {"update"},
      at = {@At("TAIL")}
   )
   private void dlex$stopSpinOnBlank(CompoundTag var1, Provider var2, CallbackInfo var3) {
      if (this.spinning != null) {
         Component var4 = this.component;
         if (var4 != null && var4.getString().trim().isEmpty()) {
            Arrays.fill(this.spinning, false);
         }
      }
   }
}
