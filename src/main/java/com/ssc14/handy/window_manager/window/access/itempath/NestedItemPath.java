package com.ssc14.handy.window_manager.window.access.itempath;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.ItemCapability;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.item.ItemResource;

//Aka ItemInItemPath or something similar
public class NestedItemPath implements ItemPath {
    private static CapabilityIndex<ItemCapability<?,?>> capabilityIndex;

    private ItemPath itemPath;
    private Identifier identifier;
    private int slot;

    public static final StreamCodec<RegistryFriendlyByteBuf, NestedItemPath> STREAM_CODEC =
            StreamCodec.recursive(selfCodec ->
                    StreamCodec.composite(
                            ItemPath.STREAM_CODEC, NestedItemPath::itemPath,
                            Identifier.STREAM_CODEC, NestedItemPath::identifier,
                            ByteBufCodecs.VAR_INT, NestedItemPath::slot,
                            NestedItemPath::new
                    )
            );

    @Override public StreamCodec<RegistryFriendlyByteBuf, NestedItemPath> codec() { return STREAM_CODEC; }

    private Integer slot() {
        return slot;
    }

    private Identifier identifier() {
        return identifier;
    }

    private ItemPath itemPath() {
        return itemPath;
    }

    public NestedItemPath(ItemPath itemPath, Identifier identifier, int slot) {
        this.itemPath = itemPath;
        this.identifier = identifier;
        this.slot = slot;
    }

    @Override public PathType type() { return PathType.NESTED; }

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
        ItemAccess itemAccess = itemPath.getItemAccess();
        ItemCapability<?,?> capability = capabilityIndex.get(identifier);
        if (itemAccess == null) {
            throw new RuntimeException("ItemAccess not found");
        }
        if (capability == null) {
            throw new RuntimeException("Capability not found");
        }
        if (capability.contextClass() != ItemAccess.class) {
            throw new RuntimeException("Invalid Capability");
        }
        return itemAccess.getCapability((ItemCapability<ResourceHandler<ItemResource>, ItemAccess>) capability);
    }

    public static void initIndex(){
        capabilityIndex = new CapabilityIndex<>(ItemCapability.getAll());
    }
}
