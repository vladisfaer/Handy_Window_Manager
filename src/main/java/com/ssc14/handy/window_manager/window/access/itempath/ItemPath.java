package com.ssc14.handy.window_manager.window.access.itempath;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;

public interface ItemPath {
    ItemStack getItemStack();
    ResourceHandler<ItemResource> getInventory();
}
