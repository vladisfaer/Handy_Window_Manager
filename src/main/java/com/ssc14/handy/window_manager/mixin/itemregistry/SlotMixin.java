package com.ssc14.handy.window_manager.mixin.itemregistry;

import com.ssc14.handy.window_manager.itemregistry.ServerItemRegistry;
import com.ssc14.handy.window_manager.server.HandyServerThread;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.VanillaContainerWrapper;
import net.neoforged.neoforge.transfer.ResourceHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Slot.class)
public abstract class SlotMixin {
    @Inject(method = "setChanged()V", at = @At("TAIL"))
    private void handy$registerItemAccess(CallbackInfo ci) {
        if (!HandyServerThread.isServerThread()) {
            return;
        }
        Slot slot = (Slot) (Object) this;
        Container container = slot.container;
        int index = slot.getContainerSlot();
        if (container instanceof Inventory inventory) {
            if (index >= 0 && index < inventory.getContainerSize()) {
                ServerItemRegistry.INSTANCE.register(ItemAccess.forPlayerSlot(inventory.player, index));
            }
            return;
        }
        ResourceHandler<ItemResource> handler = VanillaContainerWrapper.of(container);
        if (index >= 0 && index < handler.size()) {
            ServerItemRegistry.INSTANCE.register(ItemAccess.forHandlerIndexStrict(handler, index));
        }
    }
}
