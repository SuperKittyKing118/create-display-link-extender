package com.mcstudio.displaylinkext;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.foundation.render.RenderTypes;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import dev.engine_room.flywheel.lib.transform.PoseTransformStack;
import dev.engine_room.flywheel.lib.transform.TransformStack;
import net.createmod.catnip.math.AngleHelper;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;

public class ExtBulbRenderer implements BlockEntityRenderer<ExtDisplayLinkBlockEntity> {
   public static final PartialModel TUBE = PartialModel.of(ResourceLocation.fromNamespaceAndPath("displaylink_extender", "block/ext_display_link/tube"));
   public static final PartialModel GLOW = PartialModel.of(ResourceLocation.fromNamespaceAndPath("displaylink_extender", "block/ext_display_link/glow"));

   public static void init() {
   }

   public ExtBulbRenderer(Context var1) {
   }

   public void render(ExtDisplayLinkBlockEntity var1, float var2, PoseStack var3, MultiBufferSource var4, int var5, int var6) {
      float var7 = var1.getGlow(var2);
      if (!(var7 < 0.125F)) {
         var7 = (float)(1.0 - 2.0 * Math.pow((double)(var7 - 0.75F), 2.0));
         var7 = Mth.clamp(var7, -1.0F, 1.0F);
         int var8 = (int)(200.0F * var7);
         BlockState var9 = var1.getBlockState();
         PoseTransformStack var10 = TransformStack.of(var3);
         Direction var11 = var1.getBulbFacing(var9);
         var3.pushPose();
         var10.center();
         var10.rotateYDegrees(AngleHelper.horizontalAngle(var11) + 180.0F);
         var10.rotateXDegrees(-AngleHelper.verticalAngle(var11) - 90.0F);
         var10.uncenter();
         SuperByteBuffer var13 = CachedBuffers.partial(TUBE, var9);
         var13 = (SuperByteBuffer)var13.translate(var1.getBulbOffset(var9));
         var13.light(15728880).renderInto(var3, var4.getBuffer(RenderType.translucent()));
         SuperByteBuffer var14 = CachedBuffers.partial(GLOW, var9);
         var14 = (SuperByteBuffer)var14.translate(var1.getBulbOffset(var9));
         var14.light(15728880).color(var8, var8, var8, 255).disableDiffuse().renderInto(var3, var4.getBuffer(RenderTypes.additive()));
         var3.popPose();
      }
   }
}
