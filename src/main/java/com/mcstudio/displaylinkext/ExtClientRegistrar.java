package com.mcstudio.displaylinkext;

import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent.RegisterRenderers;

public final class ExtClientRegistrar {
   private ExtClientRegistrar() {
   }

   public static void register(IEventBus var0) {
      ExtBulbRenderer.init();
      var0.addListener(RegisterRenderers.class, ExtClientRegistrar::onRegisterRenderers);
   }

   private static void onRegisterRenderers(RegisterRenderers var0) {
      BlockEntityType var1 = (BlockEntityType)ExtRegistry.EXT_LINK_BE.get();
      var0.registerBlockEntityRenderer(var1, ExtBulbRenderer::new);
   }
}
