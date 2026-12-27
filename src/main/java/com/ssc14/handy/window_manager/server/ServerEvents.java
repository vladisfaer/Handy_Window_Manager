package com.ssc14.handy.window_manager.server;

import com.ssc14.handy.window_manager.Handy;
import com.ssc14.handy.window_manager.itemregistry.ServerItemRegistry;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

@EventBusSubscriber(modid = Handy.MOD_ID)
public class ServerEvents {
    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event){
        ServerItemRegistry.INSTANCE.randomcleanup();
    }
}
