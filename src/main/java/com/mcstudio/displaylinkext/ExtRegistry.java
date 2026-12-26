package com.mcstudio.displaylinkext;

import com.mojang.logging.LogUtils;
import java.lang.reflect.Constructor;
import java.lang.reflect.Proxy;
import java.util.Collection;
import java.util.Collections;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredRegister.Blocks;
import net.neoforged.neoforge.registries.DeferredRegister.Items;
import org.slf4j.Logger;

public final class ExtRegistry {
   public static final String MOD_ID = "displaylink_extender";
   public static final String NAME = "ext_display_link";
   private static final Logger LOGGER = LogUtils.getLogger();
   public static final Blocks BLOCKS = DeferredRegister.createBlocks("displaylink_extender");
   public static final Items ITEMS = DeferredRegister.createItems("displaylink_extender");
   public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, "displaylink_extender");
   public static final DeferredBlock<ExtDisplayLinkBlock> EXT_LINK = BLOCKS.register(
      "ext_display_link", () -> new ExtDisplayLinkBlock(Properties.of().strength(2.0F).noOcclusion())
   );
   public static final DeferredItem<ExtDisplayLinkBlockItem> EXT_LINK_ITEM = ITEMS.register(
      "ext_display_link", () -> new ExtDisplayLinkBlockItem((Block)EXT_LINK.get(), new net.minecraft.world.item.Item.Properties())
   );
   public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> EXT_LINK_BE = BLOCK_ENTITIES.register(
      "ext_display_link", ExtRegistry::createBlockEntityType
   );
   public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, "displaylink_extender");
   public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB = TABS.register(
      "main",
      () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.displaylink_extender.main"))
            .icon(() -> new ItemStack((ItemLike)EXT_LINK_ITEM.get()))
            .displayItems((var0, var1) -> var1.accept(new ItemStack((ItemLike)EXT_LINK_ITEM.get())))
            .build()
   );

   private ExtRegistry() {
   }

   public static void register(IEventBus var0) {
      BLOCKS.register(var0);
      ITEMS.register(var0);
      BLOCK_ENTITIES.register(var0);
      TABS.register(var0);
   }

   private static BlockEntityType<?> createBlockEntityType() {
      try {
         Constructor[] var3;
         for (Constructor var0 : var3 = BlockEntityType.class.getDeclaredConstructors()) {
            Class[] var4 = var0.getParameterTypes();
            if (var4.length >= 2 && var4.length <= 3) {
               Object[] var5 = new Object[var4.length];
               boolean var6 = true;
               boolean var7 = false;
               boolean var8 = false;

               for (int var9 = 0; var9 < var4.length; var9++) {
                  if (Collection.class.isAssignableFrom(var4[var9])) {
                     var5[var9] = Collections.singleton((ExtDisplayLinkBlock)EXT_LINK.get());
                     var8 = true;
                  } else if (var4[var9].isInterface()) {
                     var5[var9] = makeFactory(var4[var9]);
                     var7 = true;
                  } else {
                     var5[var9] = null;
                  }
               }

               if (var6 && var7 && var8) {
                  var0.setAccessible(true);
                  Object var11 = var0.newInstance(var5);
                  LOGGER.info("[dlex] BlockEntityType created via {}", new Object[]{var0});
                  return (BlockEntityType<?>)var11;
               }
            }
         }

         LOGGER.error("[dlex] no usable BlockEntityType constructor found", new Object[0]);
      } catch (Throwable var10) {
         LOGGER.error("[dlex] failed to create BlockEntityType", new Object[]{var10});
      }

      return null;
   }

   private static Object makeFactory(Class<?> var0) {
      ClassLoader var1 = var0.getClassLoader();
      if (var1 == null) {
         var1 = ExtRegistry.class.getClassLoader();
      }

      return Proxy.newProxyInstance(var1, new Class[]{var0}, (var0x, var1x, var2) -> {
         if (var2 != null && var2.length == 2 && var2[0] instanceof BlockPos && var2[1] instanceof BlockState) {
            return ExtDisplayLinkBlockEntity.class.getConstructor(BlockPos.class, BlockState.class).newInstance(var2[0], var2[1]);
         } else {
            String var3 = var1x.getName();
            if (var3.equals("toString")) {
               return "ExtDisplayLinkBlockEntityFactory";
            } else if (var3.equals("hashCode")) {
               return System.identityHashCode(var0x);
            } else if (var3.equals("equals")) {
               return var0x == var2[0] ? true : false;
            } else {
               return null;
            }
         }
      });
   }
}
