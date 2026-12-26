package com.mcstudio.displaylinkext;

import com.simibubi.create.content.redstone.displayLink.DisplayLinkBlock;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;

public class ExtDisplayLinkBlock extends DisplayLinkBlock {
   public ExtDisplayLinkBlock(Properties var1) {
      super(var1);
   }

   public Class<DisplayLinkBlockEntity> getBlockEntityClass() {
      return ExtDisplayLinkBlockEntity.class;
   }

   public BlockEntityType<? extends DisplayLinkBlockEntity> getBlockEntityType() {
      return (BlockEntityType<? extends DisplayLinkBlockEntity>)ExtRegistry.EXT_LINK_BE.get();
   }

   public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level var1, BlockState var2, BlockEntityType<T> var3) {
      return (var0, var1x, var2x, var3x) -> {
         if (var3x instanceof ExtDisplayLinkBlockEntity var4) {
            var4.tick();
         }
      };
   }

   public void neighborChanged(BlockState var1, Level var2, BlockPos var3, Block var4, BlockPos var5, boolean var6) {
      super.neighborChanged(var1, var2, var3, var4, var5, var6);
      if (var2 != null && !var2.isClientSide()) {
         if (var2.getBlockEntity(var3) instanceof ExtDisplayLinkBlockEntity var7) {
            LinkExtensionLogic.onRedstoneChanged(var7);
         }
      }
   }
}
