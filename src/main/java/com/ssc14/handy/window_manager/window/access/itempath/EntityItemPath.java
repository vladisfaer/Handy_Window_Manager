package com.ssc14.handy.window_manager.window.access.itempath;

import net.minecraft.core.UUIDUtil;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.capabilities.EntityCapability;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.PlayerInventoryWrapper;
import net.neoforged.neoforge.transfer.item.VanillaContainerWrapper;

import java.util.Objects;
import java.util.UUID;

public final class EntityItemPath implements ItemPath {
    private static CapabilityIndex<EntityCapability<?,?>> capabilityIndex;

    private ResourceKey<Level> level;
    private UUID uuid;
    private Identifier identifier;
    private int slot;

    public static final StreamCodec<RegistryFriendlyByteBuf, EntityItemPath> STREAM_CODEC =
            StreamCodec.composite(
                    ResourceKey.streamCodec(Registries.DIMENSION), EntityItemPath::getLevel,
                    UUIDUtil.STREAM_CODEC, EntityItemPath::getUuid,
                    Identifier.STREAM_CODEC, EntityItemPath::getIdentifier,
                    ByteBufCodecs.VAR_INT, EntityItemPath::getSlot,
                    EntityItemPath::new
            );

    @Override public StreamCodec<RegistryFriendlyByteBuf, EntityItemPath> codec() { return STREAM_CODEC; }

    private Integer getSlot() {
        return slot;
    }

    private Identifier getIdentifier() {
        return identifier;
    }

    private UUID getUuid() {
        return uuid;
    }

    private ResourceKey<Level> getLevel() {
        return level;
    }

    public EntityItemPath(ResourceKey<Level> level, UUID uuid, Identifier identifier, int slot) {
        this.level = level;
        this.uuid = uuid;
        this.slot = slot;
        this.identifier = identifier;
    }

    @Override public PathType type() { return PathType.ENTITY; }

    @Override
    public ItemAccess getItemAccess() {
        ResourceHandler<ItemResource> inventory = getInventory();
        if (inventory == null) {
            throw new RuntimeException("Inventory is null");
        }
        ItemAccess itemAccess = ItemAccess.forHandlerIndexStrict(inventory, slot);
        return itemAccess;
    }

    @Override
    public ResourceHandler<ItemResource> getInventory() {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) {
            return null;
        }
        Entity entity = Objects.requireNonNull(server.getLevel(level)).getEntity(uuid);
        if (entity == null) {
            throw new RuntimeException("Entity not found");
        }
        if(identifier.equals(CapabilityIndex.VANILLA_CONTAINER)){
            if(entity instanceof Player player){
                return PlayerInventoryWrapper.of(player);
            }
            if(entity instanceof Container container){
                return VanillaContainerWrapper.of(container);
            }
            return null;
        }
        EntityCapability<?,?> capability = capabilityIndex.get(identifier);
        if (capability == null) {
            throw new RuntimeException("Capability not found");
        }
        if (capability.contextClass() != Void.class) {
            throw new RuntimeException("Invalid Capability");
        }
        return entity.getCapability((EntityCapability<ResourceHandler<ItemResource>, Void>) capability);
    }

    public static void initIndex(){
        capabilityIndex = new CapabilityIndex<>(EntityCapability.getAll());
    }
}
