package com.ssc14.handy.window_manager.window.access.itempath;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

import java.util.UUID;

public class EntityIndex {
    /**
     * Ищет сущность во всех измерениях по её {@link UUID}
     * @param uuid {@link UUID} сущности
     * @return найденная сущность или {@code null} если ничего не найдено
     */
    public static Entity findServerEntityByUuid(UUID uuid) {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) {
            return null;
        }
        for (ServerLevel level : server.getAllLevels()) {
            Entity entity = level.getEntity(uuid);
            if (entity != null){
                if (entity.getUUID() == uuid)
                    return entity;
            }
        }
        return null;
    }
}
