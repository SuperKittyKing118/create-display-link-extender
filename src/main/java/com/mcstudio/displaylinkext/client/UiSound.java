package com.mcstudio.displaylinkext.client;

import com.simibubi.create.AllSoundEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;

public final class UiSound {
   private UiSound() {
   }

   private static void play(SoundEvent var0, float var1, float var2) {
      if (var0 != null) {
         Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(var0, var1, var2));
      }
   }

   public static void button() {
      play((SoundEvent)SoundEvents.UI_BUTTON_CLICK.value(), 1.0F, 0.25F);
   }

   public static void buttonLow() {
      play((SoundEvent)SoundEvents.UI_BUTTON_CLICK.value(), 0.8F, 0.25F);
   }

   public static void confirm() {
      play(AllSoundEvents.CONFIRM.getMainEvent(), 0.8F, 0.5F);
   }

   public static void pageTurn(boolean var0) {
      play(SoundEvents.BOOK_PAGE_TURN, var0 ? 1.0F : 0.9F, 0.5F);
   }

   public static void dyeScroll(int var0) {
      float var1 = 1.5F + 0.1F * (float)DyeColors.clamp(var0) / 15.0F;
      play(AllSoundEvents.SCROLL_VALUE.getMainEvent(), var1, 1.0F);
   }

   public static void pageScroll() {
      play(AllSoundEvents.SCROLL_VALUE.getMainEvent(), 1.15F, 1.0F);
   }

   public static void glowInk(boolean var0) {
      play(var0 ? SoundEvents.GLOW_INK_SAC_USE : SoundEvents.INK_SAC_USE, 1.0F, 0.6F);
   }
}
