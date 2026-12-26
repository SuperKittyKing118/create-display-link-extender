package com.mcstudio.displaylinkext.client;

import com.simibubi.create.foundation.gui.AllGuiTextures;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class DyeColors {
   public static final int COUNT = 16;
   public static final String[] NAME_KEYS = new String[]{
      "displaylink_extender.color.white",
      "displaylink_extender.color.orange",
      "displaylink_extender.color.magenta",
      "displaylink_extender.color.light_blue",
      "displaylink_extender.color.yellow",
      "displaylink_extender.color.lime",
      "displaylink_extender.color.pink",
      "displaylink_extender.color.gray",
      "displaylink_extender.color.light_gray",
      "displaylink_extender.color.cyan",
      "displaylink_extender.color.purple",
      "displaylink_extender.color.blue",
      "displaylink_extender.color.brown",
      "displaylink_extender.color.green",
      "displaylink_extender.color.red",
      "displaylink_extender.color.black"
   };

   public static Component name(int var0) {
      return Component.translatable(NAME_KEYS[clamp(var0)]);
   }

   private DyeColors() {
   }

   public static int clamp(int var0) {
      return Math.max(0, Math.min(15, var0));
   }

   public static Item item(int var0) {
      switch (Math.max(0, Math.min(15, var0))) {
         case 0:
            return Items.WHITE_DYE;
         case 1:
            return Items.ORANGE_DYE;
         case 2:
            return Items.MAGENTA_DYE;
         case 3:
            return Items.LIGHT_BLUE_DYE;
         case 4:
            return Items.YELLOW_DYE;
         case 5:
            return Items.LIME_DYE;
         case 6:
            return Items.PINK_DYE;
         case 7:
            return Items.GRAY_DYE;
         case 8:
            return Items.LIGHT_GRAY_DYE;
         case 9:
            return Items.CYAN_DYE;
         case 10:
            return Items.PURPLE_DYE;
         case 11:
            return Items.BLUE_DYE;
         case 12:
            return Items.BROWN_DYE;
         case 13:
            return Items.GREEN_DYE;
         case 14:
            return Items.RED_DYE;
         default:
            return Items.BLACK_DYE;
      }
   }

   public static ItemStack stack(int var0) {
      return new ItemStack(item(var0));
   }

   public static void drawSlotBg(GuiGraphics var0, int var1, int var2) {
      ResourceLocation var3 = AllGuiTextures.DATA_GATHERER.location;
      var0.blit(var3, var1, var2, 36.0F, 25.0F, 18, 18, 256, 256);
   }

   public static void drawSlot(GuiGraphics var0, int var1, int var2, int var3) {
      drawSlotBg(var0, var1, var2);
      var0.renderItem(stack(var3), var1 + 1, var2 + 1);
   }
}
