package com.ssc14.handy.window_manager.window.access.itempath;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.item.ItemResource;

public interface ItemPath{
    StreamCodec<RegistryFriendlyByteBuf, ? extends ItemPath> codec();
    StreamCodec<RegistryFriendlyByteBuf, ItemPath> STREAM_CODEC = StreamCodec.of(
            (buf, path) -> {
                buf.writeByte(path.type().ordinal());
                switch (path.type()) {
                    case ENTITY -> EntityItemPath.STREAM_CODEC.encode(buf, (EntityItemPath) path);
                    case BLOCK -> BlockItemPath.STREAM_CODEC.encode(buf, (BlockItemPath) path);
                    case ITEM_ENTITY -> ItemEntityItemPath.STREAM_CODEC.encode(buf, (ItemEntityItemPath) path);
                    case NESTED -> NestedItemPath.STREAM_CODEC.encode(buf, (NestedItemPath) path);
                    default -> throw new IllegalArgumentException("Unknown ItemPath type: " + path.type());
                }
            },
            buf -> {
                PathType type = PathType.from(buf.readByte());
                return switch (type) {
                    case ENTITY -> EntityItemPath.STREAM_CODEC.decode(buf);
                    case BLOCK -> BlockItemPath.STREAM_CODEC.decode(buf);
                    case ITEM_ENTITY -> ItemEntityItemPath.STREAM_CODEC.decode(buf);
                    case NESTED -> NestedItemPath.STREAM_CODEC.decode(buf);
                    case null, default  -> throw new IllegalArgumentException("Unknown ItemPath type: " + type);
                };
            }
    );

    PathType type();
    ItemAccess getItemAccess();
    ResourceHandler<ItemResource> getInventory();

    enum PathType{
        ENTITY, BLOCK, ITEM_ENTITY, NESTED;

        public static PathType from(byte type) {
            return switch (type) {
                case 0 -> ENTITY;
                case 1 -> BLOCK;
                case 2 -> ITEM_ENTITY;
                case 3 -> NESTED;
                default -> null;
            };
        }
    }
}