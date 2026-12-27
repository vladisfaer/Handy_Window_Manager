package com.ssc14.handy.window_manager.window.access.itempath;

import net.minecraft.core.GlobalPos;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.BlockCapability;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;

import java.util.Objects;

public class BlockItemPath implements ItemPath {
    private static CapabilityIndex<BlockCapability<?,?>> capabilityIndex;

    private GlobalPos globalPos;
    private Identifier identifier;
    private int slot;

    public BlockItemPath(GlobalPos globalPos, Identifier identifier, int slot) {
        this.globalPos = globalPos;
        this.identifier = identifier;
        this.slot = slot;
    }

    @Override
    public ItemStack getItemStack() {
        ResourceHandler<ItemResource> inventory = getInventory();
        if (inventory == null) {
            throw new RuntimeException("Inventory is null");
        }
        ItemResource resource = inventory.getResource(slot);
        return resource.toStack();
    }

    @Override
    public ResourceHandler<ItemResource> getInventory() {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) {
            return null;
        }
        BlockCapability<ResourceHandler<ItemResource>,Void> capability = (BlockCapability<ResourceHandler<ItemResource>,Void>)capabilityIndex.get(identifier);
        if (capability == null) {
            throw new RuntimeException("Capability not found");
        }
        return Objects.requireNonNull(server.getLevel(globalPos.dimension())).getCapability(capability, globalPos.pos());
    }

    public static void initIndex(){
        capabilityIndex = new CapabilityIndex<>(BlockCapability.getAll());
    }
}
