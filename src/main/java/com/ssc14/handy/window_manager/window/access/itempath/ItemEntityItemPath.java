package com.ssc14.handy.window_manager.window.access.itempath;

import net.minecraft.core.UUIDUtil;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.item.ItemResource;

import java.util.Objects;
import java.util.UUID;

public class ItemEntityItemPath implements ItemPath {
    private ResourceKey<Level> level;
    private UUID uuid;

    public static final StreamCodec<RegistryFriendlyByteBuf, ItemEntityItemPath> STREAM_CODEC =
            StreamCodec.composite(
                    ResourceKey.streamCodec(Registries.DIMENSION), ItemEntityItemPath::level,
                    UUIDUtil.STREAM_CODEC, ItemEntityItemPath::uuid,
                    ItemEntityItemPath::new
            );

    @Override public StreamCodec<RegistryFriendlyByteBuf, ItemEntityItemPath> codec() { return STREAM_CODEC; }

    private UUID uuid() {
        return uuid;
    }

    private ResourceKey<Level> level() {
        return level;
    }

    public ItemEntityItemPath(ResourceKey<Level> level, UUID uuid) {
        this.level = level;
        this.uuid = uuid;
    }

    @Override public PathType type() { return PathType.ITEM_ENTITY; }

    @Override
    public ItemAccess getItemAccess() {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) {
            return null;
        }
        Entity entity = Objects.requireNonNull(server.getLevel(level)).getEntity(uuid);
        if (entity == null) {
            throw new RuntimeException("Entity not found");
        }
        if(entity instanceof ItemEntity itemEntity) {
            return ItemAccess.forStack(itemEntity.getItem());
        }
        return null;
    }

    @Override
    public ResourceHandler<ItemResource> getInventory() {
        return null;
    }
}
