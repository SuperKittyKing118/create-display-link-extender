package com.mcstudio.displaylinkext.mixin;

import com.mcstudio.displaylinkext.ExtRegistry;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkBlock;
import com.tterrag.registrate.util.entry.BlockEntry;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin({DisplayLinkBlock.class})
public abstract class DisplayLinkBlockMixin {
   @Redirect(
      method = {"forEachAttachedGatherer"},
      at = @At(
         value = "INVOKE",
         target = "Lcom/tterrag/registrate/util/entry/BlockEntry;has(Lnet/minecraft/world/level/block/state/BlockState;)Z"
      )
   )
   private static boolean dlex$isGathererBlock(BlockEntry var0, BlockState var1) {
      return var1.is((Block)ExtRegistry.EXT_LINK.get()) ? true : AllBlocks.DISPLAY_LINK.has(var1);
   }
}
