package com.ssc14.handy.window_manager.itemregistry;

import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStackResourceHandler;
import net.neoforged.neoforge.transfer.ResourceHandler;
import org.jetbrains.annotations.Nullable;

public final class ItemEntityAccessFactory {
    private ItemEntityAccessFactory() {
    }

    @Nullable
    public static ItemAccess create(ItemEntity entity) {
        SlotAccess slot = entity.getSlot(0);
        if (slot == null || slot.get().isEmpty()) {
            return null;
        }
        ResourceHandler<ItemResource> handler = new ItemStackResourceHandler() {
            @Override
            protected ItemStack getStack() {
                return slot.get();
            }

            @Override
            protected void setStack(ItemStack stack) {
                if (!slot.set(stack)) {
                    throw new IllegalStateException("ItemEntity rejected its own item slot update");
                }
            }
        };
        return ItemAccess.forHandlerIndexStrict(handler, 0);
    }
}
