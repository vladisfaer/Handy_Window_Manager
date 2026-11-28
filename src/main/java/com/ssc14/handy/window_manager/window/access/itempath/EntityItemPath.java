package com.ssc14.handy.window_manager.window.access.itempath;

import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.capabilities.EntityCapability;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;

import java.util.Objects;
import java.util.UUID;

public class EntityItemPath implements ItemPath {
    private static CapabilityIndex<EntityCapability<?,?>> capabilityIndex;

    private ResourceKey<Level> level;
    private UUID uuid;
    private Identifier identifier;
    private int slot;

    public EntityItemPath(ResourceKey<Level> level, UUID uuid, Identifier identifier, int slot) {
        this.level = level;
        this.uuid = uuid;
        this.slot = slot;
        this.identifier = identifier;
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
        Entity entity = Objects.requireNonNull(server.getLevel(level)).getEntity(uuid);
        EntityCapability<?,?> capability = capabilityIndex.get(identifier);
        if (entity == null) {
            throw new RuntimeException("Entity not found");
        }
        if (capability == null) {
            throw new RuntimeException("Capability not found");
        }
        return entity.getCapability((EntityCapability<ResourceHandler<ItemResource>, Void>) capability);
    }

    public static void initIndex(){
        capabilityIndex = new CapabilityIndex<>(EntityCapability.getAll());
    }
}
