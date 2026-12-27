package com.ssc14.handy.window_manager.window.access.itempath;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;

public interface ItemPath{
    StreamCodec<RegistryFriendlyByteBuf, ? extends ItemPath> codec();
    public static final StreamCodec<RegistryFriendlyByteBuf, ItemPath> STREAM_CODEC = StreamCodec.of(
            (buf, path) -> {
                buf.writeByte(path.type());
                switch (path.type()) {
                    case 0 -> EntityItemPath.STREAM_CODEC.encode(buf, (EntityItemPath) path);
                    case 1 -> BlockItemPath.STREAM_CODEC.encode(buf, (BlockItemPath) path);
                    case 2 -> ItemEntityItemPath.STREAM_CODEC.encode(buf, (ItemEntityItemPath) path);
                    case 3 -> NestedItemPath.STREAM_CODEC.encode(buf, (NestedItemPath) path);
                    default -> throw new IllegalArgumentException("Unknown ItemPath type: " + path.type());
                }
            },
            buf -> {
                byte type = buf.readByte();
                return switch (type) {
                    case 0 -> EntityItemPath.STREAM_CODEC.decode(buf);
                    case 1 -> BlockItemPath.STREAM_CODEC.decode(buf);
                    case 2 -> ItemEntityItemPath.STREAM_CODEC.decode(buf);
                    case 3 -> NestedItemPath.STREAM_CODEC.decode(buf);
                    default -> throw new IllegalArgumentException("Unknown ItemPath type: " + type);
                };
            }
    );

    byte type();
    ItemStack getItemStack();
    ResourceHandler<ItemResource> getInventory();
}