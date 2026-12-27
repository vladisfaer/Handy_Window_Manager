package com.ssc14.handy.window_manager.mixin.itemregistry;

import com.ssc14.handy.window_manager.itemregistry.ServerItemRegistry;
import com.ssc14.handy.window_manager.server.HandyServerThread;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ResourceHandlerSlot;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.world.inventory.StackCopySlot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(StackCopySlot.class)
public abstract class StackCopySlotMixin {
    @Inject(method = "setChanged()V", at = @At("TAIL"))
    private void handy$registerResourceHandlerSlot(CallbackInfo ci) {
        if (!HandyServerThread.isServerThread() || !((Object) this instanceof ResourceHandlerSlot slot)) {
            return;
        }
        ResourceHandler<ItemResource> handler = slot.getResourceHandler();
        int index = slot.getSlotIndex();
        if (index >= 0 && index < handler.size()) {
            ServerItemRegistry.INSTANCE.register(ItemAccess.forHandlerIndexStrict(handler, index));
        }
    }
}
