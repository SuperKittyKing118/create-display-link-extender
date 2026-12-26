package com.mcstudio.displaylinkext.client;

import java.util.List;
import java.util.function.IntConsumer;
import net.createmod.catnip.gui.widget.AbstractSimiWidget;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

public class DyeIconButton extends AbstractSimiWidget {
   private static final int HEADER_RGB = -11300383;
   private static final int VISIBLE_OPTIONS = 6;
   public int colorId;
   public IntConsumer onChanged = var0 -> {
   };

   public DyeIconButton(int var1, int var2, int var3) {
      super(var1, var2, 18, 18);
      this.colorId = DyeColors.clamp(var3);
      this.refreshTooltip();
   }

   public void setColor(int var1) {
      this.colorId = DyeColors.clamp(var1);
      this.refreshTooltip();
   }

   private void refreshTooltip() {
      List var1 = this.getToolTip();
      var1.clear();
      var1.add(Component.translatable("displaylink_extender.color.header").withStyle(var0 -> var0.withColor(-11300383)));
      int var2 = Math.min(6, 16);
      int var3 = this.colorId - (var2 / 2 - 1);
      var3 = Math.max(0, Math.min(16 - var2, var3));
      int var4 = var3 + var2;
      if (var3 > 0) {
         var1.add(Component.literal("> ...").withStyle(new ChatFormatting[]{ChatFormatting.GRAY}));
      }

      for (int var5 = var3; var5 < var4; var5++) {
         if (var5 == this.colorId) {
            var1.add(Component.empty().append("-> ").append(DyeColors.name(var5)).withStyle(new ChatFormatting[]{ChatFormatting.WHITE}));
         } else {
            var1.add(Component.empty().append("> ").append(DyeColors.name(var5)).withStyle(new ChatFormatting[]{ChatFormatting.GRAY}));
         }
      }

      if (var4 < 16) {
         var1.add(Component.literal("> ...").withStyle(new ChatFormatting[]{ChatFormatting.GRAY}));
      }

      var1.add(Component.translatable("displaylink_extender.color.scroll").withStyle(new ChatFormatting[]{ChatFormatting.ITALIC, ChatFormatting.DARK_GRAY}));
   }

   protected void doRender(GuiGraphics var1, int var2, int var3, float var4) {
      DyeColors.drawSlot(var1, this.getX(), this.getY(), this.colorId);
   }

   public boolean mouseScrolled(double var1, double var3, double var5, double var7) {
      if (this.active && this.visible && var7 != 0.0 && this.isMouseOver(var1, var3)) {
         int var9 = var7 > 0.0 ? -1 : 1;
         int var10 = DyeColors.clamp(this.colorId + var9);
         if (var10 == this.colorId) {
            return false;
         } else {
            this.colorId = var10;
            this.refreshTooltip();
            UiSound.dyeScroll(var10);
            this.onChanged.accept(var10);
            return true;
         }
      } else {
         return false;
      }
   }
}
