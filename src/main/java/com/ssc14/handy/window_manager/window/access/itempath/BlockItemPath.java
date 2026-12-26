package com.ssc14.handy.window_manager.window.access.itempath;

import net.minecraft.core.GlobalPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.capabilities.BlockCapability;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.VanillaContainerWrapper;

import java.util.Objects;

public class BlockItemPath implements ItemPath {
    private static CapabilityIndex<BlockCapability<?,?>> capabilityIndex;

    private GlobalPos globalPos;
    private Identifier identifier;
    private int slot;

    public static final StreamCodec<RegistryFriendlyByteBuf, BlockItemPath> STREAM_CODEC =
            StreamCodec.composite(
                    GlobalPos.STREAM_CODEC, BlockItemPath::globalPos,
                    Identifier.STREAM_CODEC, BlockItemPath::identifier,
                    ByteBufCodecs.VAR_INT, BlockItemPath::slot,
                    BlockItemPath::new
            );

    @Override public StreamCodec<RegistryFriendlyByteBuf, BlockItemPath> codec() { return STREAM_CODEC; }

    private Integer slot() {
        return slot;
    }

    private Identifier identifier() {
        return identifier;
    }

    private GlobalPos globalPos() {
        return globalPos;
    }

    public BlockItemPath(GlobalPos globalPos, Identifier identifier, int slot) {
        this.globalPos = globalPos;
        this.identifier = identifier;
        this.slot = slot;
    }

    @Override public PathType type() { return PathType.BLOCK; }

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
        Level level = Objects.requireNonNull(server.getLevel(globalPos.dimension()));
        if(identifier == CapabilityIndex.VANILLA_CONTAINER){
            if(level.getBlockEntity(globalPos.pos()) instanceof Container container){
                return VanillaContainerWrapper.of(container);
            }
            return null;
        }
        BlockCapability<ResourceHandler<ItemResource>,Void> capability = (BlockCapability<ResourceHandler<ItemResource>,Void>)capabilityIndex.get(identifier);
        if (capability == null) {
            throw new RuntimeException("Capability not found");
        }
        return level.getCapability(capability, globalPos.pos());
    }

    public static void initIndex(){
        capabilityIndex = new CapabilityIndex<>(BlockCapability.getAll());
    }
}
