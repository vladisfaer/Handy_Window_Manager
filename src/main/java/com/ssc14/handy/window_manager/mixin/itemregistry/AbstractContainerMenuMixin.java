package com.ssc14.handy.window_manager.mixin.itemregistry;

import com.ssc14.handy.window_manager.server.HandyServerThread;
import com.ssc14.handy.window_manager.itemregistry.ServerItemRegistry;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.item.CarriedSlotWrapper;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.ResourceHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractContainerMenu.class)
public abstract class AbstractContainerMenuMixin {
    @Inject(method = "setCarried(Lnet/minecraft/world/item/ItemStack;)V", at = @At("TAIL"))
    private void handy$registerCarriedItem(ItemStack stack, CallbackInfo ci) {
        if (!HandyServerThread.isServerThread()) {
            return;
        }
        AbstractContainerMenu menu = (AbstractContainerMenu) (Object) this;
        ResourceHandler<ItemResource> handler = CarriedSlotWrapper.of(menu);
        ServerItemRegistry.INSTANCE.register(ItemAccess.forHandlerIndexStrict(handler, 0));
    }

    @Inject(method = "doClick", at = @At("RETURN"))
    private void handy$registerSwapSource(int slotIndex, int buttonNum, ContainerInput containerInput, Player player, CallbackInfo ci) {
        if (player.level().isClientSide()) return;
        if (containerInput != ContainerInput.SWAP || !(buttonNum >= 0 && buttonNum < 9 || buttonNum == 40)) return;
        ItemAccess access = ItemAccess.forPlayerSlot(player, buttonNum);
        if (access.getAmount() > 0) ServerItemRegistry.INSTANCE.register(access);
    }
}
