package com.mcstudio.displaylinkext.network;

import com.mcstudio.displaylinkext.ExtConfig;
import com.mcstudio.displaylinkext.ExtProvider;
import com.mcstudio.displaylinkext.LinkExtensionLogic;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record ExtConfigPayload(BlockPos pos, CompoundTag config) implements CustomPacketPayload {
   public static final Type<ExtConfigPayload> TYPE = new Type(ResourceLocation.fromNamespaceAndPath("displaylink_extender", "ext_config"));
   public static final StreamCodec<RegistryFriendlyByteBuf, ExtConfigPayload> STREAM_CODEC = StreamCodec.composite(
      BlockPos.STREAM_CODEC, ExtConfigPayload::pos, ByteBufCodecs.COMPOUND_TAG, ExtConfigPayload::config, ExtConfigPayload::new
   );

   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }

   public static void handle(ExtConfigPayload payload, IPayloadContext context) {
      context.enqueueWork(() -> {
         if (context.player() instanceof ServerPlayer player) {
            ServerLevel level = player.serverLevel();
            if (level.isLoaded(payload.pos())) {
               if (!(player.distanceToSqr(Vec3.atCenterOf(payload.pos())) > 4096.0)) {
                  if (level.getBlockEntity(payload.pos()) instanceof DisplayLinkBlockEntity be) {
                     ExtConfig cfg = ((ExtProvider)be).dlexConfig();
                     cfg.load(payload.config());
                     be.notifyUpdate();
                     be.sendData();
                     LinkExtensionLogic.refreshNow(be);
                  }
               }
            }
         }
      });
   }
}
