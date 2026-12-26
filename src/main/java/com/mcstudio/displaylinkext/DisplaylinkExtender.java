package com.mcstudio.displaylinkext;

import com.mcstudio.displaylinkext.network.ExtConfigPayload;
import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import org.slf4j.Logger;

@Mod("displaylink_extender")
public class DisplaylinkExtender {
   public static final String MOD_ID = "displaylink_extender";
   private static final Logger LOGGER = LogUtils.getLogger();

   public DisplaylinkExtender(IEventBus var1, ModContainer var2) {
      var1.addListener(RegisterPayloadHandlersEvent.class, DisplaylinkExtender::registerPayloads);
      ExtRegistry.register(var1);

      try {
         ExtClientRegistrar.register(var1);
      } catch (Throwable var4) {
         LOGGER.warn("[dlex] client renderer registration skipped: {}", new Object[]{var4.toString()});
      }

      LOGGER.info("[{}] loaded", new Object[]{"displaylink_extender"});
   }

   private static void registerPayloads(RegisterPayloadHandlersEvent var0) {
      PayloadRegistrar var1 = var0.registrar("1");
      var1.playToServer(ExtConfigPayload.TYPE, ExtConfigPayload.STREAM_CODEC, ExtConfigPayload::handle);
   }
}
