package com.mcstudio.displaylinkext.client;

import com.mojang.logging.LogUtils;
import java.util.List;
import net.createmod.catnip.gui.widget.AbstractSimiWidget;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.slf4j.Logger;

public class InkSacIconButton extends AbstractSimiWidget {
   private static final int HEADER_RGB = -11300383;
   private static final Logger LOGGER = LogUtils.getLogger();
   public boolean lit;
   public Runnable onChanged = () -> {
   };

   public InkSacIconButton(int var1, int var2, boolean var3) {
      super(var1, var2, 18, 18);
      this.lit = var3;
      this.refreshTooltip();
   }

   public void setLit(boolean var1) {
      this.lit = var1;
      this.refreshTooltip();
   }

   private void refreshTooltip() {
      List var1 = this.getToolTip();
      var1.clear();
      var1.add(Component.translatable("displaylink_extender.glow.header").withStyle(var0 -> var0.withColor(-11300383)));
      if (this.lit) {
         var1.add(
            Component.empty()
               .append("-> ")
               .append(Component.translatable("displaylink_extender.glow.on"))
               .withStyle(new ChatFormatting[]{ChatFormatting.WHITE})
         );
         var1.add(
            Component.empty().append("> ").append(Component.translatable("displaylink_extender.glow.off")).withStyle(new ChatFormatting[]{ChatFormatting.GRAY})
         );
      } else {
         var1.add(
            Component.empty().append("> ").append(Component.translatable("displaylink_extender.glow.on")).withStyle(new ChatFormatting[]{ChatFormatting.GRAY})
         );
         var1.add(
            Component.empty()
               .append("-> ")
               .append(Component.translatable("displaylink_extender.glow.off"))
               .withStyle(new ChatFormatting[]{ChatFormatting.WHITE})
         );
      }

      var1.add(Component.translatable("displaylink_extender.glow.toggle").withStyle(new ChatFormatting[]{ChatFormatting.ITALIC, ChatFormatting.DARK_GRAY}));
   }

   protected void doRender(GuiGraphics var1, int var2, int var3, float var4) {
      int var5 = this.getX();
      int var6 = this.getY();
      DyeColors.drawSlotBg(var1, var5, var6);
      var1.renderItem(new ItemStack(this.lit ? Items.GLOW_INK_SAC : Items.INK_SAC), var5 + 1, var6 + 1);
   }

   public boolean mouseClicked(double var1, double var3, int var5) {
      if (var5 == 0 && this.active && this.visible && this.isMouseOver(var1, var3)) {
         this.lit = !this.lit;
         this.refreshTooltip();
         UiSound.glowInk(this.lit);
         LOGGER.info("[dlex] ink sac click lit={}", new Object[]{this.lit});
         this.onChanged.run();
         return true;
      } else {
         return false;
      }
   }
}
