package com.mcstudio.displaylinkext.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.mcstudio.displaylinkext.ExtConfig;
import com.mcstudio.displaylinkext.ExtDisplayLinkBlockEntity;
import com.mcstudio.displaylinkext.ExtProvider;
import com.mcstudio.displaylinkext.LinkPolicy;
import com.mcstudio.displaylinkext.client.DyeIconButton;
import com.mcstudio.displaylinkext.client.InkSacIconButton;
import com.mcstudio.displaylinkext.client.SegmentView;
import com.mcstudio.displaylinkext.client.UiSound;
import com.mcstudio.displaylinkext.network.ExtConfigPayload;
import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.api.behaviour.display.DisplayTarget;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkBlockEntity;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkScreen;
import com.simibubi.create.foundation.gui.AllGuiTextures;
import com.simibubi.create.foundation.gui.AllIcons;
import com.simibubi.create.foundation.gui.ModularGuiLine;
import com.simibubi.create.foundation.gui.ModularGuiLineBuilder;
import com.simibubi.create.foundation.gui.widget.IconButton;
import com.simibubi.create.foundation.gui.widget.Label;
import com.simibubi.create.foundation.gui.widget.ScrollInput;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.createmod.catnip.gui.AbstractSimiScreen;
import net.createmod.catnip.gui.widget.AbstractSimiWidget;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.network.PacketDistributor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({DisplayLinkScreen.class})
public abstract class DisplayLinkScreenMixin extends AbstractSimiScreen {
   @Unique
   private static final int DLEX_BASE_W = 235;
   @Unique
   private static final int DLEX_BASE_H = 162;
   @Unique
   private static final int DLEX_PANEL_R = 226;
   @Unique
   private static final int DLEX_EXT_TOP = 132;
   @Unique
   private static final int DLEX_HEAD_H = 52;
   @Unique
   private static final int DLEX_LINE_GAP = 4;
   @Unique
   private static final int DLEX_BAR_H = 30;
   @Unique
   private static final int DLEX_FIELD_X = 60;
   @Unique
   private static final int DLEX_CFG_X = 60;
   @Unique
   private static final int DLEX_FIELD_W = 135;
   @Unique
   private static final int DLEX_BTN_X = 194;
   @Unique
   private static final int DLEX_SEG_HEAD = 18;
   @Unique
   private static final int DLEX_SEG_TAIL = 5;
   @Unique
   private static final int DLEX_ROW = 21;
   @Unique
   private static final int DLEX_FIXED_EXTRA = 60;
   @Unique
   private static final int DLEX_TIGHT_FIXED = 16;
   @Unique
   private static final int DLEX_TIGHT_HEAD = 8;
   @Unique
   private static final int DLEX_HEAD_STREAM = 46;
   @Unique
   private static final int DLEX_C_BG = -11053225;
   @Unique
   private static final int DLEX_C_BLACK = -16777216;
   @Unique
   private static final int DLEX_C_LIGHT = -4671304;
   @Unique
   private static final int DLEX_C_120 = -8882056;
   @Unique
   private static final int DLEX_C_111 = -9474193;
   @Unique
   private static final int DLEX_C_57 = -13027015;
   @Unique
   private static final int DLEX_C_198 = -3750202;
   @Unique
   private static final int DLEX_C_164 = -5987164;
   @Unique
   private static final int DLEX_C_85 = -11184811;
   @Unique
   private static final int DLEX_C_WOOD_A = -11981033;
   @Unique
   private static final int DLEX_C_WOOD_B = -12966895;
   @Shadow
   private DisplayLinkBlockEntity blockEntity;
   @Shadow
   List<DisplaySource> sources;
   @Shadow
   DisplayTarget target;
   @Shadow
   ScrollInput sourceTypeSelector;
   @Shadow
   ScrollInput targetLineSelector;
   @Shadow
   Label targetLineLabel;
   @Shadow
   BlockState targetState;
   @Shadow
   private IconButton confirmButton;
   @Shadow
   private AbstractSimiWidget sourceWidget;
   @Shadow
   private AbstractSimiWidget targetWidget;
   @Unique
   private ExtConfig dlex$cfg;
   @Unique
   private int dlex$extraHeight;
   @Unique
   private int dlex$segHeight;
   @Unique
   private int dlex$visible;
   @Unique
   private int dlex$scroll;
   @Unique
   private int dlex$pageScroll;
   @Unique
   private int dlex$overflow;
   @Unique
   private int dlex$maxScroll;
   @Unique
   private final Map<ModularGuiLine, Integer> dlex$rowY = new IdentityHashMap<>();
   @Unique
   private boolean dlex$rebuildPending;
   @Unique
   private boolean dlex$tight;
   @Unique
   private boolean dlex$compactRows;
   @Unique
   private final List<GuiEventListener> dlex$tracked = new ArrayList<>();
   @Unique
   private final List<SegmentView> dlex$views = new ArrayList<>();
   @Unique
   private ModularGuiLine dlex$modeLine;
   @Unique
   private ModularGuiLine dlex$intervalLine;
   @Unique
   private Label dlex$intervalLabel;
   @Unique
   private boolean dlex$active;
   @Unique
   private DyeIconButton dlex$vanillaDyeBtn;
   @Unique
   private DyeIconButton dlex$extraDyeBtn;
   @Unique
   private InkSacIconButton dlex$vanillaTorchBtn;
   @Unique
   private InkSacIconButton dlex$extraTorchBtn;

   @Unique
   private ExtConfig dlex$config() {
      if (this.dlex$cfg == null) {
         this.dlex$cfg = new ExtConfig();
         if (this.blockEntity != null) {
            this.dlex$cfg.load(((ExtProvider)this.blockEntity).dlexConfig().save());
         }
      }

      return this.dlex$cfg;
   }

   @Inject(
      method = {"init"},
      at = {@At("HEAD")}
   )
   private void dlex$beforeInit(CallbackInfo var1) {
      this.dlex$active = this.blockEntity instanceof ExtDisplayLinkBlockEntity;
      if (!this.dlex$active) {
         this.dlex$extraHeight = 0;
      } else {
         if (this.dlex$cfg == null) {
            this.dlex$cfg = new ExtConfig();
            if (this.blockEntity != null) {
               this.dlex$cfg.load(((ExtProvider)this.blockEntity).dlexConfig().save());
            }
         }

         this.dlex$measure();
      }
   }

   @ModifyExpressionValue(
      method = {"init"},
      at = {@At(
         value = "INVOKE",
         target = "Lcom/simibubi/create/foundation/gui/AllGuiTextures;getHeight()I"
      )}
   )
   private int dlex$extendWindowHeight(int var1) {
      return var1 + this.dlex$extraHeight;
   }

   @Inject(
      method = {"init"},
      at = {@At("TAIL")}
   )
   private void dlex$afterInit(CallbackInfo var1) {
      if (this.dlex$active) {
         this.dlex$buildWidgets();
      }
   }

   @Inject(
      method = {"initGathererSourceSubOptions"},
      at = {@At("TAIL")}
   )
   private void dlex$afterSourceSubOptions(int var1, CallbackInfo var2) {
      if (this.dlex$active) {
         this.dlex$buildWidgets();
      }
   }

   @Inject(
      method = {"tick"},
      at = {@At("TAIL")}
   )
   private void dlex$afterTick(CallbackInfo var1) {
      if (this.dlex$active) {
         if (this.dlex$rebuildPending) {
            this.dlex$rebuildPending = false;
            this.dlex$collect();
            this.dlex$reinit();
         }

         this.dlex$enforceNewCycleLines();
         this.dlex$enforceSimultaneousLines();
      }
   }

   @Inject(
      method = {"onClose"},
      at = {@At("TAIL")}
   )
   private void dlex$onClose(CallbackInfo var1) {
      if (this.dlex$active && this.blockEntity != null && this.minecraft != null && this.minecraft.level != null) {
         this.dlex$collect();
         PacketDistributor.sendToServer(new ExtConfigPayload(this.blockEntity.getBlockPos(), this.dlex$config().save()), new CustomPacketPayload[0]);
      }
   }

   @Unique
   private void dlex$reinit() {
      int var1 = -1;
      if (this.targetLineSelector != null) {
         var1 = this.targetLineSelector.getState();
      } else if (this.blockEntity != null) {
         var1 = this.blockEntity.targetLine;
      }

      this.clearWidgets();
      this.init();
      if (var1 >= 0 && this.targetLineSelector != null) {
         int var2 = Math.max(1, this.dlex$rows());
         int var3 = Math.max(0, Math.min(var1, var2 - 1));
         if (this.targetLineSelector.getState() != var3) {
            this.targetLineSelector.setState(var3);
         }

         if (this.targetLineLabel != null && this.target != null) {
            this.targetLineLabel.text = this.target.getLineOptionText(var3);
         }
      }
   }

   @Unique
   private void dlex$refreshRows() {
      this.dlex$collect();
      this.dlex$buildWidgets();
   }

   @Unique
   private void dlex$updateIntervalState() {
      if (this.dlex$intervalLine != null) {
         ExtConfig.Mode var1 = this.dlex$config().effectiveMode();
         boolean var2 = var1 == ExtConfig.Mode.CYCLE || var1 == ExtConfig.Mode.NEW_CYCLE;
         this.dlex$setActive(this.dlex$intervalLine, var2);
         if (this.dlex$intervalLabel != null) {
            this.dlex$intervalLabel.text = (Component)(var2
               ? this.dlex$intervalText(this.dlex$config().intervalTicks)
               : Component.translatable("displaylink_extender.ui.cycle_only"));
         }
      }
   }

   @Unique
   private DisplaySource dlex$resolvedSource() {
      if (this.blockEntity != null && this.minecraft != null && this.minecraft.level != null) {
         List var1 = DisplaySource.getAll(this.minecraft.level, this.blockEntity.getSourcePosition());
         if (var1.isEmpty()) {
            return null;
         } else {
            DisplaySource var2 = this.blockEntity.activeSource;
            return var2 != null && var1.contains(var2) ? var2 : (DisplaySource)var1.get(0);
         }
      } else {
         return null;
      }
   }

   @Unique
   private DisplaySource dlex$buildSource() {
      if (this.sources != null && !this.sources.isEmpty()) {
         int var1 = this.sourceTypeSelector == null
            ? Math.max(0, this.sources.indexOf(this.blockEntity == null ? null : this.blockEntity.activeSource))
            : this.sourceTypeSelector.getState();
         return this.sources.get(Mth.clamp(var1, 0, this.sources.size() - 1));
      } else {
         return this.dlex$resolvedSource();
      }
   }

   @Unique
   private DisplayTarget dlex$resolvedTarget() {
      if (this.target != null) {
         return this.target;
      } else {
         return this.blockEntity != null && this.minecraft != null && this.minecraft.level != null
            ? DisplayTarget.get(this.minecraft.level, this.blockEntity.getTargetPosition())
            : null;
      }
   }

   @Unique
   private int dlex$rows() {
      DisplayTarget var1 = this.dlex$resolvedTarget();
      if (var1 != null && this.blockEntity != null && this.minecraft != null && this.minecraft.level != null) {
         try {
            return Math.max(1, var1.provideStats(new DisplayLinkContext(this.minecraft.level, this.blockEntity)).maxRows());
         } catch (Throwable var3) {
            return 1;
         }
      } else {
         return 1;
      }
   }

   @Unique
   private int dlex$configLineCount(DisplaySource var1) {
      if (var1 != null && this.blockEntity != null && this.minecraft != null && this.minecraft.level != null) {
         DisplayLinkContext var2 = new DisplayLinkContext(this.minecraft.level, this.blockEntity);
         int var3 = 0;

         for (boolean var7 : new boolean[]{true, false}) {
            ModularGuiLine var8 = new ModularGuiLine();

            try {
               var1.initConfigurationWidgets(var2, new ModularGuiLineBuilder(this.font, var8, this.guiLeft + 60, this.guiTop), var7);
            } catch (Throwable var10) {
               continue;
            }

            if (this.dlex$hasWidgets(var8)) {
               var3++;
            }
         }

         return var3;
      } else {
         return 0;
      }
   }

   @Unique
   private boolean dlex$hasWidgets(ModularGuiLine var1) {
      boolean[] var2 = new boolean[]{false};
      var1.forEach(var1x -> var2[0] = true);
      return var2[0];
   }

   @Unique
   private int dlex$screenHeight() {
      return this.minecraft != null ? this.minecraft.getWindow().getGuiScaledHeight() : this.height;
   }

   @Unique
   private void dlex$measure() {
      ExtConfig var1 = this.dlex$config();
      DisplaySource var2 = this.dlex$resolvedSource();
      int var3 = this.dlex$rows();
      int var4 = this.dlex$configLineCount(var2);
      int var5 = var1.extras.size();
      int var6 = this.dlex$screenHeight();
      int var7 = var4 * 21 + (var3 > 1 ? 22 : 0);
      int var8 = Math.max(40, var6 - 8 - 162);
      this.dlex$tight = var5 > 0 && var8 - 60 < 21;
      int var9 = this.dlex$tight ? 16 : 60;
      int var10 = this.dlex$tight ? 46 : 0;
      int var11 = var5 > 0 ? var7 + var10 : 0;
      int var12 = var11 + 2;
      this.dlex$compactRows = false;
      this.dlex$segHeight = var12;
      this.dlex$extraHeight = Math.min(var9 + var12, var8);
      int var13 = this.dlex$extraHeight - var9;
      this.dlex$overflow = Math.max(0, var11 - var13);
      this.dlex$maxScroll = this.dlex$overflow <= 0 ? 0 : (this.dlex$overflow + 21 - 1) / 21;
      this.dlex$visible = var5 > 0 ? 1 : 0;
      if (var5 > 0) {
         this.dlex$scroll = Mth.clamp(this.dlex$scroll, 0, var5 - 1);
      } else {
         this.dlex$scroll = 0;
      }

      this.dlex$pageScroll = Mth.clamp(this.dlex$pageScroll, 0, this.dlex$maxScroll);
   }

   @Unique
   private int dlex$contentHeight(int var1, int var2) {
      return 60 + var1;
   }

   @Unique
   private int dlex$extraTop() {
      return this.guiTop + 132;
   }

   @Unique
   private int dlex$extraX() {
      return this.guiLeft;
   }

   @Unique
   private int dlex$extraBottom() {
      return this.guiTop + 162 + this.dlex$extraHeight;
   }

   @Unique
   private int dlex$contentTop() {
      return this.dlex$extraTop() + 6;
   }

   @Unique
   private int dlex$barTop() {
      return this.dlex$extraBottom() - 30;
   }

   @Unique
   private int dlex$segTop() {
      return this.dlex$contentTop() + this.dlex$headH();
   }

   @Unique
   private int dlex$headH() {
      return this.dlex$tight ? 8 : 52;
   }

   @Unique
   private int dlex$pageLead() {
      return this.dlex$tight ? 46 : 0;
   }

   @Unique
   private int dlex$viewBottom() {
      return this.dlex$barTop();
   }

   @Unique
   private void dlex$relocateConfirm() {
      int var1 = this.dlex$extraBottom();

      for (GuiEventListener var3 : this.children()) {
         if (var3 instanceof AbstractWidget) {
            AbstractWidget var4 = (AbstractWidget)var3;
            if (!this.dlex$tracked.contains(var4) && var4.getX() >= this.guiLeft + 190 && var4.getY() >= this.guiTop + 162 - 40) {
               var4.setX(this.dlex$extraX() + 202);
               var4.setY(var1 - 24);
            }
         }
      }
   }

   @Unique
   private int dlex$vanillaLine() {
      int var1 = Math.max(1, this.dlex$rows());
      int var2 = this.blockEntity != null ? this.blockEntity.targetLine : 0;
      if (this.targetLineSelector != null) {
         var2 = this.targetLineSelector.getState();
      }

      return Mth.clamp(var2, 0, var1 - 1);
   }

   @Unique
   private void dlex$syncRowWidgets() {
      ExtConfig var1 = this.dlex$config();
      int var2 = Math.max(1, this.dlex$rows());
      boolean var3 = var1.effectiveMode() == ExtConfig.Mode.SIMULTANEOUS;
      int var4 = var1.extras.isEmpty() ? 0 : Mth.clamp(var1.extras.get(0).line, 0, var2 - 1);

      for (SegmentView var6 : this.dlex$views) {
         int var7 = var4;
         if (var3) {
            int var8 = var6.index - 1;
            var7 = var8 >= 0 && var8 < var1.extras.size() ? Mth.clamp(var1.extras.get(var8).line, 0, var2 - 1) : 0;
         }

         if (var6.lineSelector != null) {
            var6.lineSelector.setState(var7);
         }

         if (var6.lineLabel != null) {
            var6.lineLabel.setMessage(Component.translatable("displaylink_extender.ui.row", new Object[]{var7 + 1}));
         }
      }
   }

   @Unique
   private void dlex$enforceNewCycleLines() {
      ExtConfig var1 = this.dlex$config();
      if (var1.effectiveMode() == ExtConfig.Mode.NEW_CYCLE && !var1.extras.isEmpty() && this.blockEntity != null) {
         int var2 = Math.max(1, this.dlex$rows());
         if (var2 > 1) {
            int var3 = Mth.clamp(var1.extras.get(0).line, 0, var2 - 1);
            int var4 = this.dlex$vanillaLine();
            boolean var5 = false;

            for (ExtConfig.Segment var7 : var1.extras) {
               if (var7.line != var3) {
                  var7.line = var3;
                  var5 = true;
               }
            }

            if (var3 == var4) {
               int var9 = LinkPolicy.avoidLineCollision(var2, var4, var3, true);
               if (var9 != var3) {
                  for (ExtConfig.Segment var8 : var1.extras) {
                     var8.line = var9;
                  }

                  var5 = true;
               }
            }

            if (var5) {
               this.dlex$syncRowWidgets();
            }
         }
      }
   }

   @Unique
   private void dlex$enforceSimultaneousLines() {
      ExtConfig var1 = this.dlex$config();
      if (var1.effectiveMode() == ExtConfig.Mode.SIMULTANEOUS && !var1.extras.isEmpty() && this.blockEntity != null) {
         int var2 = Math.max(1, this.dlex$rows());
         if (var2 <= 1) {
            return;
         }

         int var3 = Math.max(0, Math.min(var2 - 1, this.dlex$vanillaLine()));
         boolean[] var4 = new boolean[var2];
         var4[var3] = true;
         boolean var5 = false;

         for (ExtConfig.Segment var7 : var1.extras) {
            int var8 = Math.max(0, Math.min(var2 - 1, var7.line));
            if (var4[var8]) {
               int var9 = -1;

               for (int var10 = 1; var10 < var2; var10++) {
                  int var11 = (var8 + var10) % var2;
                  if (!var4[var11]) {
                     var9 = var11;
                     break;
                  }
               }

               if (var9 >= 0) {
                  var8 = var9;
               }
            }

            if (var7.line != var8) {
               var7.line = var8;
               var5 = true;
            }

            var4[var8] = true;
            if (var8 < var4.length) {
               var4[var8] = true;
            }
         }

         if (var5) {
            this.dlex$syncRowWidgets();
         }
      }
   }

   @Unique
   private <W extends GuiEventListener & Renderable & NarratableEntry> W dlex$add(W var1) {
      this.dlex$tracked.add(var1);
      return (W)this.addRenderableWidget(var1);
   }

   @Unique
   private void dlex$clearTracked() {
      for (GuiEventListener var2 : this.dlex$tracked) {
         this.removeWidget(var2);
      }

      this.dlex$tracked.clear();
      this.dlex$views.clear();
      this.dlex$modeLine = null;
      this.dlex$intervalLine = null;
      this.dlex$vanillaDyeBtn = null;
      this.dlex$extraDyeBtn = null;
      this.dlex$vanillaTorchBtn = null;
      this.dlex$extraTorchBtn = null;
   }

   @Unique
   private void dlex$loadRow(ModularGuiLine var1, CompoundTag var2) {
      var1.loadValues(var2, var1x -> {
         this.dlex$tracked.add(var1x);
         this.addRenderableWidget(var1x);
      }, var1x -> {
         this.dlex$tracked.add(var1x);
         this.addRenderableOnly(var1x);
      });
   }

   @Unique
   private void dlex$normalizeWidth(ModularGuiLine var1) {
      var1.forEach(var0 -> {
         if (var0 instanceof EditBox var1x) {
            var1x.setWidth(126);
         } else if (var0 instanceof ScrollInput var2) {
            var2.setWidth(135);
         }
      });
   }

   @Unique
   private void dlex$applyViewport(int var1) {
      int var2 = var1 - 5;
      int var3 = this.dlex$barTop() - 2;

      for (Entry var5 : this.dlex$rowY.entrySet()) {
         int var6 = (Integer)var5.getValue() - 5;
         if (var6 < var2 - 1 || var6 + 18 > var3) {
            this.dlex$hideRow((ModularGuiLine)var5.getKey());
         }
      }

      if (this.dlex$extraDyeBtn != null) {
         int var7 = this.dlex$extraDyeBtn.getY() - 1;
         if (var7 < var2 - 1 || var7 + 18 > var3) {
            this.dlex$extraDyeBtn.visible = false;
            this.dlex$extraDyeBtn.setY(this.dlex$extraDyeBtn.getY() - 4000);
         }
      }

      if (this.dlex$extraTorchBtn != null) {
         int var8 = this.dlex$extraTorchBtn.getY() - 1;
         if (var8 < var2 - 1 || var8 + 18 > var3) {
            this.dlex$extraTorchBtn.visible = false;
            this.dlex$extraTorchBtn.setY(this.dlex$extraTorchBtn.getY() - 4000);
         }
      }
   }

   @Unique
   private void dlex$hideRow(ModularGuiLine var1) {
      var1.forEach(var0 -> {
         if (var0 instanceof AbstractWidget var1x) {
            var1x.visible = false;
            var1x.setY(var1x.getY() - 4000);
         }
      });
   }

   @Unique
   private boolean dlex$rowInView(ModularGuiLine var1, int var2) {
      Integer var3 = this.dlex$rowY.get(var1);
      if (var3 == null) {
         return false;
      } else {
         int var4 = var3 - 5;
         return var4 >= var2 - 6 && var4 + 18 <= this.dlex$barTop() - 2;
      }
   }

   @Unique
   private void dlex$restoreState(ModularGuiLine var1, int var2, Component var3) {
      var1.forEach(var2x -> {
         if (var2x instanceof ScrollInput var3x) {
            var3x.setState(var2);
         } else if (var2x instanceof Label var4 && var3 != null) {
            var4.text = var3;
         }
      });
   }

   @Unique
   private void dlex$buildWidgets() {
      this.dlex$clearTracked();
      if (this.blockEntity != null && this.minecraft != null && this.minecraft.level != null) {
         ExtConfig var1 = this.dlex$config();
         if (var1.mode != ExtConfig.Mode.VANILLA && var1.effectiveMode() == ExtConfig.Mode.VANILLA) {
            var1.mode = ExtConfig.Mode.VANILLA;
         }

         DisplaySource var2 = this.dlex$buildSource();
         DisplayTarget var3 = this.dlex$resolvedTarget();
         int var4 = this.dlex$extraX();
         int var5 = this.dlex$contentTop();
         int var6 = this.dlex$segTop();
         int var7 = Math.min(this.dlex$pageScroll * 21, this.dlex$overflow);
         int var8 = this.dlex$tight ? var5 + 8 - var7 : var5;
         int var9 = var8 + 21;
         int var10 = var4 + 194;
         int var11 = this.dlex$barTop();
         int var12 = var1.extras.size();
         int var13 = this.dlex$visible;
         if (var12 > 0 && var13 < 1) {
            var13 = 1;
         }

         this.dlex$scroll = Mth.clamp(this.dlex$scroll, 0, Math.max(0, var12 - var13));
         this.dlex$pageScroll = Mth.clamp(this.dlex$pageScroll, 0, this.dlex$maxScroll);
         this.dlex$rowY.clear();
         IconButton var14 = new IconButton(var4 + 160, var11 + 7, 16, 16, AllIcons.I_ADD);
         var14.withCallback(() -> {
            UiSound.button();
            this.dlex$collect();
            var1.addExtra(Mth.clamp(this.blockEntity.targetLine, 0, 63));
            this.dlex$scroll = Math.max(0, var1.extras.size() - 1);
            this.dlex$pageScroll = 0;
            this.dlex$rebuildPending = true;
         });
         var14.getToolTip().add(Component.translatable("displaylink_extender.tip.add"));
         this.dlex$add(var14);
         IconButton var15 = new IconButton(var4 + 8, var11 + 7, 16, 16, AllIcons.I_MTD_LEFT);
         var15.withCallback(() -> {
            if (this.dlex$scroll > 0) {
               UiSound.pageTurn(false);
               this.dlex$collect();
               this.dlex$scroll--;
               this.dlex$pageScroll = 0;
               this.dlex$rebuildPending = true;
            }
         });
         var15.active = this.dlex$scroll > 0;
         var15.getToolTip().add(Component.translatable("displaylink_extender.tip.prev"));
         this.dlex$add(var15);
         IconButton var16 = new IconButton(var4 + 26, var11 + 7, 16, 16, AllIcons.I_MTD_RIGHT);
         var16.withCallback(() -> {
            if (this.dlex$scroll < var1.extras.size() - 1) {
               UiSound.pageTurn(true);
               this.dlex$collect();
               this.dlex$scroll++;
               this.dlex$pageScroll = 0;
               this.dlex$rebuildPending = true;
            }
         });
         var16.active = this.dlex$scroll < var12 - 1;
         var16.getToolTip().add(Component.translatable("displaylink_extender.tip.next"));
         this.dlex$add(var16);
         Label var17 = new Label(var4 + 48, var11 + 11, Component.empty()).withShadow();
         var17.text = var12 > 0
            ? (
               var12 > 1
                  ? Component.translatable("displaylink_extender.ui.segment_of", new Object[]{this.dlex$scroll + 2, var12 + 1})
                  : Component.translatable("displaylink_extender.ui.segment", new Object[]{this.dlex$scroll + 2})
            )
            : Component.translatable("displaylink_extender.ui.no_segment");
         this.dlex$add(var17);
         if (var12 > 0) {
            IconButton var18 = new IconButton(var4 + 180, var11 + 7, 16, 16, AllIcons.I_TRASH);
            var18.withCallback(() -> {
               UiSound.buttonLow();
               int var2x = this.dlex$scroll;
               this.dlex$collect();
               var1.removeExtra(var2x);
               this.dlex$scroll = Math.max(0, Math.min(var2x, var1.extras.size() - 1));
               this.dlex$pageScroll = 0;
               this.dlex$rebuildPending = true;
            });
            var18.getToolTip().add(Component.translatable("displaylink_extender.tip.delete"));
            this.dlex$add(var18);
         }

         DisplayLinkContext var43 = new DisplayLinkContext(this.minecraft.level, this.blockEntity);
         int var19 = this.dlex$configLineCount(var2);
         int var20 = this.dlex$rows();

         for (int var21 = 0; var21 < var13; var21++) {
            int var22 = this.dlex$scroll + var21;
            if (var22 >= var12) {
               break;
            }

            ExtConfig.Segment var23 = var1.extras.get(var22);
            int var24 = var6 + this.dlex$pageLead() + var21 * this.dlex$segHeight - var7;
            SegmentView var25 = new SegmentView(var22 + 1);
            var25.rows.clear();
            this.dlex$views.add(var25);
            if (var2 != null) {
               try {
                  var2.populateData(var43);
               } catch (Throwable var42) {
               }

               int var26 = var24;

               for (boolean var30 : new boolean[]{true, false}) {
                  ModularGuiLine var31 = var30 ? (ModularGuiLine)var25.lines.getFirst() : (ModularGuiLine)var25.lines.getSecond();

                  try {
                     var2.initConfigurationWidgets(var43, new ModularGuiLineBuilder(this.font, var31, var4 + 60, var26), var30);
                  } catch (Throwable var41) {
                  }

                  this.dlex$loadRow(var31, var23.config);
                  this.dlex$normalizeWidth(var31);
                  if (this.dlex$hasWidgets(var31)) {
                     var25.rows.add(var31);
                     this.dlex$rowY.put(var31, var26);
                     var26 += 21;
                  }
               }
            }

            if (var20 > 1 && var3 != null) {
               int var51 = var24 + (this.dlex$compactRows ? 4 : var19 * 21 + 4);
               ArrayList var53 = new ArrayList();

               for (int var55 = 0; var55 < var20; var55++) {
                  var53.add(var3.getLineOptionText(var55));
               }

               int var56 = Mth.clamp(var23.line, 0, var20 - 1);
               new ModularGuiLineBuilder(this.font, var25.lineRow, var4 + 60, var51)
                  .addSelectionScrollInput(
                     0,
                     135,
                     (var4x, var5x) -> {
                        var4x.forOptions(var53).titled(Component.translatable("displaylink_extender.ui.row_field")).setState(var56);
                        var5x.text = (Component)var53.get(var56);
                        var4x.calling(
                           var5xx -> {
                              int var6x = Mth.clamp(var5xx, 0, var53.size() - 1);
                              ExtConfig.Mode var7x = this.dlex$config().effectiveMode();
                              if (var7x == ExtConfig.Mode.SIMULTANEOUS) {
                                 int var8x = Math.max(1, var53.size());
                                 int var9x = var25.index - 1;
                                 int var10x = Mth.clamp(
                                    var9x >= 0 && var9x < this.dlex$config().extras.size() ? this.dlex$config().extras.get(var9x).line : var6x, 0, var8x - 1
                                 );
                                 int var11x = Math.max(0, Math.min(var8x - 1, this.dlex$vanillaLine()));
                                 boolean var12x = var6x >= var10x;
                                 int var13x = var6x;
                                 boolean var14x = false;

                                 for (int var15x = 0; var15x < var8x; var15x++) {
                                    int var16x = var12x ? (var6x + var15x) % var8x : (var6x - var15x + var8x) % var8x;
                                    if (var16x != var11x) {
                                       boolean var17x = false;

                                       for (int var18x = 0; var18x < this.dlex$config().extras.size(); var18x++) {
                                          if (var18x != var9x) {
                                             int var19x = Mth.clamp(this.dlex$config().extras.get(var18x).line, 0, var8x - 1);
                                             if (var19x == var16x) {
                                                var17x = true;
                                                break;
                                             }
                                          }
                                       }

                                       if (!var17x) {
                                          var13x = var16x;
                                          var14x = true;
                                          break;
                                       }
                                    }
                                 }

                                 if (!var14x) {
                                    var13x = var6x;
                                 }

                                 if (var13x != var6x) {
                                    var4x.setState(var13x);
                                 }

                                 if (var9x >= 0 && var9x < this.dlex$config().extras.size()) {
                                    this.dlex$config().extras.get(var9x).line = var13x;
                                 }

                                 var5x.text = (Component)var53.get(var13x);
                              } else if (var7x != ExtConfig.Mode.NEW_CYCLE) {
                                 var5x.text = (Component)var53.get(var6x);
                              } else {
                                 int var20x = Math.max(1, var53.size());
                                 int var21x = Mth.clamp(this.dlex$config().extras.isEmpty() ? var6x : this.dlex$config().extras.get(0).line, 0, var20x - 1);
                                 int var22x = this.dlex$vanillaLine();
                                 int var23x = var6x;
                                 if (var6x == var22x && var20x > 1) {
                                    boolean var24x = var6x >= var21x;
                                    var23x = var24x ? (var6x + 1) % var20x : (var6x - 1 + var20x) % var20x;
                                    if (var23x == var22x) {
                                       var23x = var24x ? (var23x + 1) % var20x : (var23x - 1 + var20x) % var20x;
                                    }
                                 }

                                 if (var23x != var6x) {
                                    var6x = var23x;
                                    var4x.setState(var23x);
                                 }

                                 for (ExtConfig.Segment var27 : this.dlex$config().extras) {
                                    var27.line = var6x;
                                 }

                                 var5x.text = (Component)var53.get(var6x);
                                 int var26x = var6x;

                                 for (SegmentView var29 : this.dlex$views) {
                                    if (var29 != var25) {
                                       if (var29.lineSelector != null) {
                                          var29.lineSelector.setState(var26x);
                                       }

                                       if (var29.lineLabel != null) {
                                          var29.lineLabel.setMessage((Component)var53.get(var26x));
                                       }
                                    }
                                 }
                              }
                           }
                        );
                     },
                     "显示在第几行"
                  );
               this.dlex$loadRow(var25.lineRow, new CompoundTag());
               this.dlex$restoreState(var25.lineRow, var56, (Component)var53.get(var56));
               var25.lineRow.forEach(var1x -> {
                  if (var1x instanceof ScrollInput var2x) {
                     var25.lineSelector = var2x;
                  } else if (var1x instanceof Label var3x) {
                     var25.lineLabel = var3x;
                  }
               });
               if (this.dlex$hasWidgets(var25.lineRow)) {
                  var25.rows.add(var25.lineRow);
                  this.dlex$rowY.put(var25.lineRow, var51);
               }
            }
         }

         this.dlex$applyViewport(var6);
         List var44 = LinkPolicy.optionsFor(var1.totalSegments());
         ArrayList var45 = new ArrayList();

         for (ExtConfig.Mode var48 : var44) {
            var45.add(this.dlex$modeName(var48));
         }

         int var47 = Math.max(0, var44.indexOf(var1.effectiveMode()));
         ModularGuiLine var49 = new ModularGuiLine();
         this.dlex$modeLine = var49;
         new ModularGuiLineBuilder(this.font, var49, var4 + 60, var8 + 4).addSelectionScrollInput(0, 135, (var5x, var6x) -> {
            var5x.forOptions(var45).titled(Component.translatable("displaylink_extender.ui.mode_field")).setState(var47);
            var6x.text = (Component)var45.get(var47);
            var5x.calling(var5xx -> {
               int var6xx = Mth.clamp(var5xx, 0, var44.size() - 1);
               var6x.text = (Component)var45.get(var6xx);
               var1.mode = (ExtConfig.Mode)var44.get(var6xx);
               this.dlex$updateIntervalState();
            });
         }, "收到红石信号后");
         this.dlex$loadRow(var49, new CompoundTag());
         this.dlex$restoreState(var49, var47, (Component)var45.get(var47));
         int var50 = Mth.clamp(var1.intervalTicks / 20, 1, 10) - 1;
         ModularGuiLine var52 = new ModularGuiLine();
         this.dlex$intervalLine = var52;
         boolean var54 = var1.effectiveMode() == ExtConfig.Mode.CYCLE || var1.effectiveMode() == ExtConfig.Mode.NEW_CYCLE;
         ArrayList var57 = new ArrayList();

         for (int var58 = 1; var58 <= 10; var58++) {
            var57.add(Component.translatable("displaylink_extender.ui.seconds", new Object[]{var58}));
         }

         new ModularGuiLineBuilder(this.font, var52, var4 + 60, var9 + 4)
            .addSelectionScrollInput(
               0,
               135,
               (var5x, var6x) -> {
                  this.dlex$intervalLabel = var6x;
                  var5x.forOptions(var57)
                     .titled(var54 ? Component.translatable("displaylink_extender.ui.interval") : Component.translatable("displaylink_extender.ui.cycle_only"))
                     .setState(var50);
                  var6x.text = (Component)(var54 ? (Component)var57.get(var50) : Component.translatable("displaylink_extender.ui.cycle_only"));
                  var5x.calling(var3xx -> {
                     int var4xx = Mth.clamp(var3xx, 0, var57.size() - 1);
                     var6x.text = (Component)var57.get(var4xx);
                     var1.intervalTicks = var1.clampInterval((var4xx + 1) * 20);
                  });
               },
               "循环间隔"
            );
         this.dlex$loadRow(var52, new CompoundTag());
         this.dlex$restoreState(var52, var50, (Component)(var54 ? (Component)var57.get(var50) : Component.translatable("displaylink_extender.ui.cycle_only")));
         if (!var54) {
            this.dlex$setActive(var52, false);
         }

         if (this.dlex$tight) {
            this.dlex$rowY.put(var49, var8 + 4);
            this.dlex$rowY.put(var52, var9 + 4);
            this.dlex$applyViewport(var6);
         }

         DyeIconButton var59 = new DyeIconButton(var4 + 36, this.guiTop + 47, var1.vanillaColor);
         var59.onChanged = var1x -> var1.vanillaColor = var1x;
         this.dlex$vanillaDyeBtn = var59;
         this.dlex$add(var59);
         InkSacIconButton var60 = new InkSacIconButton(var4 + 36, this.guiTop + 47 + 21, var1.vanillaGlow);
         var60.onChanged = () -> var1.vanillaGlow = var60.lit;
         this.dlex$vanillaTorchBtn = var60;
         this.dlex$add(var60);
         if (var12 > 0 && !var1.extras.isEmpty()) {
            int var61 = Mth.clamp(this.dlex$scroll, 0, var1.extras.size() - 1);
            ExtConfig.Segment var32 = var1.extras.get(var61);
            int var33 = var6 + this.dlex$pageLead() - var7;
            DyeIconButton var34 = new DyeIconButton(var4 + 36, var33 - 4, var32.color);
            var34.onChanged = var1x -> var32.color = var1x;
            this.dlex$extraDyeBtn = var34;
            this.dlex$add(var34);
            InkSacIconButton var35 = new InkSacIconButton(var4 + 36, var33 - 4 + 21, var32.glow);
            var35.onChanged = () -> var32.glow = var35.lit;
            this.dlex$extraTorchBtn = var35;
            this.dlex$add(var35);
            int var36 = var34.getY() - 1;
            int var37 = var6 - 5;
            int var38 = this.dlex$barTop() - 2;
            boolean var39 = var36 < var37 - 1 || var36 + 18 > var38;
            if (var39) {
               var34.visible = false;
               var34.setY(var34.getY() - 4000);
            }

            int var40 = var35.getY() - 1;
            if (var40 < var37 - 1 || var40 + 18 > var38) {
               var35.visible = false;
               var35.setY(var35.getY() - 4000);
            }
         }
      }
   }

   @Unique
   private void dlex$setActive(ModularGuiLine var1, boolean var2) {
      var1.forEach(var1x -> {
         if (var1x instanceof AbstractWidget var2x) {
            var2x.active = var2;
         }
      });
   }

   @Unique
   private Component dlex$intervalText(int var1) {
      return Component.translatable("displaylink_extender.ui.seconds_dec", new Object[]{String.format("%.1f", (float)var1 / 20.0F)});
   }

   @Unique
   private boolean dlex$overSegments(double var1, double var3) {
      int var5 = this.dlex$extraX();
      return var1 >= (double)(var5 + 60 - 4)
         && var1 <= (double)(var5 + 226 - 4)
         && var3 >= (double)this.dlex$segTop()
         && var3 <= (double)this.dlex$viewBottom();
   }

   @Unique
   private boolean dlex$overWidget(double var1, double var3) {
      for (GuiEventListener var6 : this.dlex$tracked) {
         if (var6 instanceof AbstractWidget var7
            && var7.visible
            && var7.active
            && var1 >= (double)var7.getX()
            && var1 <= (double)(var7.getX() + var7.getWidth())
            && var3 >= (double)var7.getY()
            && var3 <= (double)(var7.getY() + var7.getHeight())) {
            return true;
         }
      }

      return false;
   }

   public boolean mouseScrolled(double var1, double var3, double var5, double var7) {
      if (this.dlex$active && var7 != 0.0) {
         if (this.dlex$vanillaDyeBtn != null
            && this.dlex$vanillaDyeBtn.visible
            && this.dlex$vanillaDyeBtn.isMouseOver(var1, var3)
            && this.dlex$vanillaDyeBtn.mouseScrolled(var1, var3, var5, var7)) {
            return true;
         }

         if (this.dlex$extraDyeBtn != null
            && this.dlex$extraDyeBtn.visible
            && this.dlex$extraDyeBtn.isMouseOver(var1, var3)
            && this.dlex$extraDyeBtn.mouseScrolled(var1, var3, var5, var7)) {
            return true;
         }
      }

      if (!this.dlex$overWidget(var1, var3) && this.dlex$maxScroll > 0 && var7 != 0.0 && this.dlex$overSegments(var1, var3)) {
         int var9 = Mth.clamp(this.dlex$pageScroll - (int)Math.signum(var7), 0, this.dlex$maxScroll);
         if (var9 != this.dlex$pageScroll) {
            this.dlex$pageScroll = var9;
            UiSound.pageScroll();
            this.dlex$refreshRows();
         }

         return true;
      } else {
         return super.mouseScrolled(var1, var3, var5, var7);
      }
   }

   public boolean mouseClicked(double var1, double var3, int var5) {
      if (this.dlex$active && var5 == 0) {
         if (this.dlex$isHovered(this.confirmButton, var1, var3)) {
            UiSound.confirm();
         } else if (this.dlex$isHovered(this.sourceWidget, var1, var3) || this.dlex$isHovered(this.targetWidget, var1, var3)) {
            UiSound.button();
         }
      }

      return super.mouseClicked(var1, var3, var5);
   }

   @Unique
   private boolean dlex$isHovered(AbstractSimiWidget var1, double var2, double var4) {
      return var1 != null && var1.visible && var1.active && var1.isMouseOver(var2, var4);
   }

   @Unique
   private List<Component> dlex$modeOptions(ExtConfig var1) {
      ArrayList var2 = new ArrayList();
      var2.add(Component.translatable("displaylink_extender.mode.vanilla"));
      var2.add(Component.translatable("displaylink_extender.mode.blank"));
      if (var1.extras.size() > 0) {
         var2.add(Component.translatable("displaylink_extender.mode.alternate"));
         var2.add(Component.translatable("displaylink_extender.mode.simultaneous"));
      }

      return var2;
   }

   @Unique
   private Component dlex$modeName(ExtConfig.Mode var1) {
      return switch (var1) {
         case BLANK -> Component.translatable("displaylink_extender.mode.blank");
         case SIMULTANEOUS -> Component.translatable("displaylink_extender.mode.simultaneous");
         case ALTERNATE -> Component.translatable("displaylink_extender.mode.alternate");
         case CYCLE -> Component.translatable("displaylink_extender.mode.cycle");
         case NEW_CYCLE -> Component.translatable("displaylink_extender.mode.new_cycle");
         default -> Component.translatable("displaylink_extender.mode.vanilla");
      };
   }

   @Unique
   private void dlex$collect() {
      ExtConfig var1 = this.dlex$config();

      for (SegmentView var3 : this.dlex$views) {
         int var4 = var3.index - 1;
         if (var4 >= 0 && var4 < var1.extras.size()) {
            ExtConfig.Segment var5 = var1.extras.get(var4);
            var3.lines.forEach(var1x -> var1x.saveValues(var5.config));
            if (var3.lineSelector != null) {
               var5.line = var3.lineSelector.getState();
            }
         }
      }

      if (this.dlex$config().effectiveMode() == ExtConfig.Mode.NEW_CYCLE && !var1.extras.isEmpty()) {
         int var10 = Math.max(1, this.dlex$rows());
         int var12 = Math.max(0, Math.min(var10 - 1, var1.extras.get(0).line));
         int var14 = this.blockEntity != null ? Math.max(0, this.blockEntity.targetLine) : 0;
         if (var12 == var14) {
            var12 = LinkPolicy.avoidLineCollision(var10, var14, var12, true);
         }

         for (ExtConfig.Segment var6 : var1.extras) {
            var6.line = var12;
         }
      }

      if (this.dlex$config().effectiveMode() == ExtConfig.Mode.SIMULTANEOUS && !var1.extras.isEmpty() && this.blockEntity != null) {
         int var11 = Math.max(1, this.dlex$rows());
         int var13 = Math.max(0, Math.min(var11 - 1, this.dlex$vanillaLine()));
         boolean[] var15 = new boolean[var11];
         var15[var13] = true;

         for (ExtConfig.Segment var18 : var1.extras) {
            int var7 = Math.max(0, Math.min(var11 - 1, var18.line));
            if (var11 > 1 && var15[var7]) {
               for (int var8 = 1; var8 < var11; var8++) {
                  int var9 = (var7 + var8) % var11;
                  if (!var15[var9]) {
                     var7 = var9;
                     break;
                  }
               }
            }

            var18.line = var7;
            var15[var7] = true;
         }
      }

      this.dlex$relocateConfirm();
   }

   @Unique
   private ItemStack dlex$targetIcon() {
      try {
         if (this.targetState != null) {
            ItemStack var1 = new ItemStack(this.targetState.getBlock().asItem());
            if (!var1.isEmpty()) {
               return var1;
            }
         }
      } catch (Throwable var2) {
      }

      return new ItemStack(Items.REDSTONE_TORCH);
   }

   @Unique
   private void dlex$drawIconSlot(GuiGraphics var1, int var2, int var3, ItemStack var4) {
      var1.blit(AllGuiTextures.DATA_GATHERER.location, var2 - 1, var3 - 1, 36.0F, 25.0F, 18, 18, 256, 256);
      var1.renderItem(var4, var2, var3);
   }

   @Inject(
      method = {"renderWindow"},
      at = {@At("TAIL")}
   )
   private void dlex$renderExtension(GuiGraphics var1, int var2, int var3, float var4, CallbackInfo var5) {
      if (this.dlex$active && this.blockEntity != null) {
         int var6 = this.dlex$extraX();
         int var7 = this.dlex$extraTop();
         int var8 = this.dlex$extraBottom();
         int var9 = var6 + 226;
         int var10 = this.dlex$barTop();
         var1.blit(AllGuiTextures.DATA_GATHERER.location, var6, this.guiTop, 0.0F, 0.0F, 227, 15, 256, 256);
         MutableComponent var11 = Component.translatable("displaylink_extender.ui.title");
         var1.drawString(this.font, var11, var6 + 113 - this.font.width(var11.getString()) / 2, this.guiTop + 4, 5841956, false);
         ResourceLocation var12 = AllGuiTextures.DATA_GATHERER.location;

         for (int var13 = var7; var13 < var10; var13 += 14) {
            int var14 = Math.min(14, var10 - var13);
            var1.blit(var12, var6, var13, 0.0F, 116.0F, 27, var14, 256, 256);
            var1.fill(var6 + 27, var13, var6 + 209, var13 + var14, -11053225);
            var1.blit(var12, var6 + 209, var13, 209.0F, 116.0F, 17, var14, 256, 256);
         }

         int var28 = var9 + 1;
         var1.fill(var6, var10, var28, var10 + 1, -16777216);
         var1.fill(var6, var10 + 1, var6 + 1, var10 + 2, -16777216);
         var1.fill(var6 + 1, var10 + 1, var6 + 226, var10 + 2, -1);
         var1.fill(var6 + 226, var10 + 1, var28, var10 + 2, -16777216);

         for (int var29 = 0; var29 < 24; var29++) {
            int var15 = var10 + 2 + var29;
            var1.fill(var6, var15, var6 + 1, var15 + 1, -16777216);
            var1.fill(var6 + 1, var15, var6 + 3, var15 + 1, -1);
            var1.fill(var6 + 3, var15, var6 + 224, var15 + 1, -3750202);
            var1.fill(var6 + 224, var15, var6 + 226, var15 + 1, var29 < 22 ? -10066330 : -11184811);
            var1.fill(var6 + 226, var15, var28, var15 + 1, -16777216);
         }

         var1.fill(var6, var10 + 26, var6 + 1, var10 + 28, -16777216);
         var1.fill(var6 + 1, var10 + 26, var6 + 3, var10 + 28, -1);
         var1.fill(var6 + 3, var10 + 26, var6 + 224, var10 + 28, -3750202);
         var1.fill(var6 + 224, var10 + 26, var6 + 226, var10 + 28, -11184811);
         var1.fill(var6 + 226, var10 + 26, var28, var10 + 28, -16777216);
         var1.fill(var6, var10 + 28, var6 + 1, var10 + 29, -16777216);
         var1.fill(var6 + 1, var10 + 28, var6 + 3, var10 + 29, -5987164);
         var1.fill(var6 + 3, var10 + 28, var6 + 226, var10 + 29, -11184811);
         var1.fill(var6 + 226, var10 + 28, var28, var10 + 29, -16777216);
         var1.fill(var6, var10 + 29, var28, var10 + 30, -16777216);
         int var30 = this.dlex$contentTop();
         int var31 = this.dlex$segTop();
         int var16 = this.dlex$tight ? var30 + 8 - Math.min(this.dlex$pageScroll * 21, this.dlex$overflow) : var30;
         int var17 = var16 + 21;
         boolean var18 = !this.dlex$tight || this.dlex$modeLine == null || this.dlex$rowInView(this.dlex$modeLine, var31);
         boolean var19 = !this.dlex$tight || this.dlex$intervalLine == null || this.dlex$rowInView(this.dlex$intervalLine, var31);
         if (var18) {
            this.dlex$drawIconSlot(var1, var6 + 37, var16 + 1, new ItemStack(Items.REDSTONE_TORCH));
         }

         if (var19) {
            this.dlex$drawIconSlot(var1, var6 + 37, var17 + 1, new ItemStack(Items.CLOCK));
         }

         PoseStack var20 = var1.pose();

         for (int var21 = 0; var21 < this.dlex$views.size(); var21++) {
            SegmentView var22 = this.dlex$views.get(var21);

            for (ModularGuiLine var24 : var22.rows) {
               if (this.dlex$rowInView(var24, var31)) {
                  var20.pushPose();
                  var20.translate(0.0F, (float)(this.dlex$rowY.get(var24) - 5), 0.0F);
                  var24.renderWidgetBG(this.guiLeft, var1);
                  var20.popPose();
               }
            }
         }

         if (this.dlex$modeLine != null && var18) {
            var20.pushPose();
            var20.translate(0.0F, (float)(var16 + 4 - 5), 0.0F);
            this.dlex$modeLine.renderWidgetBG(this.guiLeft, var1);
            var20.popPose();
         }

         if (this.dlex$intervalLine != null && var19) {
            var20.pushPose();
            var20.translate(0.0F, (float)(var17 + 4 - 5), 0.0F);
            this.dlex$intervalLine.renderWidgetBG(this.guiLeft, var1);
            var20.popPose();
         }

         if (!this.dlex$views.isEmpty() && this.dlex$rows() > 1) {
            int var32 = var31
               + this.dlex$pageLead()
               - Math.min(this.dlex$pageScroll * 21, this.dlex$overflow)
               + this.dlex$configLineCount(this.dlex$resolvedSource()) * 21
               + 4;
            int var34 = var32 - 5;
            if (var34 >= var31 - 6 && var34 + 18 <= var10 - 2) {
               this.dlex$drawIconSlot(var1, var6 + 37, var32 - 4, this.dlex$targetIcon());
            }
         }

         if (this.dlex$maxScroll > 0) {
            int var33 = var6 + 203;
            int var35 = this.dlex$segTop();
            int var36 = var10 - 2;
            int var37 = var36 - var35;
            if (var37 > 6) {
               int var25 = this.dlex$maxScroll + 1;
               int var26 = Math.max(10, var37 / var25);
               int var27 = var35 + (var37 - var26) * this.dlex$pageScroll / Math.max(1, this.dlex$maxScroll);
               var1.fill(var33, var35, var33 + 2, var36, -12966895);
               var1.fill(var33, var27, var33 + 2, var27 + var26, -4671304);
            }
         }

         this.dlex$relocateConfirm();
      }
   }
}
