package com.ssc14.handy.window_manager.mixin.itemregistry;

import com.ssc14.handy.window_manager.itemregistry.ItemEntityAccessFactory;
import com.ssc14.handy.window_manager.itemregistry.ServerItemRegistry;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemEntity.class)
public abstract class ItemEntityMixin {
    @Inject(method = "setItem(Lnet/minecraft/world/item/ItemStack;)V", at = @At("TAIL"))
    private void handy$registerDroppedItem(ItemStack stack, CallbackInfo ci) {
        ItemEntity entity = (ItemEntity) (Object) this;
        if (entity.level().isClientSide()) {
            return;
        }
        ItemAccess access = ItemEntityAccessFactory.create(entity);
        if (access != null) {
            ServerItemRegistry.INSTANCE.register(access);
        }
    }
}
