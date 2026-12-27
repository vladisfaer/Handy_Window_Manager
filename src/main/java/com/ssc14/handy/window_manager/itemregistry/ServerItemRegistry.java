package com.ssc14.handy.window_manager.itemregistry;

import com.ssc14.handy.window_manager.api.ItemUIProvider;
import com.ssc14.handy.window_manager.registry.HandyComponents;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.item.ItemResource;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Реестр всех ItemAccess, имеющих окна
 *
 * @author vladisfaer
 */
public final class ServerItemRegistry {
    public static final ServerItemRegistry INSTANCE = new ServerItemRegistry();

    private final Map<UUID, ItemAccess> items = new HashMap<>();

    private ServerItemRegistry() {
    }

    @ApiStatus.Internal
    public void register(ItemAccess access) {
        UUID id = getId(access);
        if (id == null) return;
        items.entrySet().removeIf(entry -> entry.getValue() == access);
        items.put(id, access);
    }

    @ApiStatus.Internal
    public void unregister(ItemAccess access) {
        //items.entrySet().removeIf(entry -> entry.getValue() == access);
    }

    @ApiStatus.Internal
    public void unregister(UUID id, ItemAccess access) {
        //if (items.get(id) == access) items.remove(id);
    }

    @ApiStatus.Internal
    public void unregister(ItemStack stack) {
        UUID id = stack.get(HandyComponents.INSTANCE_ID);
        if (id == null) return;
        //items.remove(id);
    }

    /**
     * Проверяет, зарегистрирован ли предмет с данным {@link UUID}
     * @param id искомый UUID
     * @return {@code true} если в реестре есть предмет с данным UUID, иначе {@code false}
     */
    public boolean contains(UUID id) {
        return items.containsKey(id);
    }

    /**
     * Проверяет, зарегистрирован ли {@link ItemAccess} с данным {@link UUID}
     * @param id UUID искомого ItemAccess
     * @param access искомый ItemAccess
     * @return {@code true} если в реестре есть искомый ItemAccess, иначе {@code false}
     */
    public boolean contains(UUID id, ItemAccess access) {
        return items.get(id) == access;
    }

    /**
     * Получение предмета из реестра
     * @param id {@link UUID} искомого предмета
     * @return {@link ItemAccess} искомого предмета
     */
    @Nullable
    public ItemAccess get(UUID id) {
        cleanup(id);
        return items.get(id);
    }

    /**
     * Возвращает количество записей в реестре (включая неактуальные)
     */
    public int size() {
        return items.size();
    }

    private UUID getId(ItemAccess access) {
        if (access.getAmount() <= 0) return null;
        ItemResource resource = access.getResource();
        return resource.get(HandyComponents.INSTANCE_ID);
    }

    /**
     * Выполняет функцию, применяя предмет из реестра
     * <p>
     * В данном случае функция может изменять {@link ItemResource}
     * @param uuid UUID предмета
     * @param action функция
     */
    public void execute(UUID uuid, java.util.function.Function<ItemResource, ItemResource> action) {
        ItemAccess access = items.get(uuid);
        if (access == null) return;
        ItemResource resource = access.getResource();
        int amount = access.getAmount();
        if (resource.isEmpty() || amount == 0) return;
        int exchanged = access.exchange(
                action.apply(resource),
                amount,
                null
        );
        ServerItemRegistry.INSTANCE.register(access);
        if (exchanged != amount) {
            throw new IllegalStateException("Failed to update clicks");
        }
    }

    /**
     * Делает полную очистку реестра от неактуальных записей
     */
    public void fullcleanup() {
        for (UUID id : items.keySet()) {
            cleanup(id);
        }
    }

    /**
     * Проверяет одну запись реестра на актуальность и очищает, если она неактуальна
     * @param id UUID записи
     */
    public void cleanup(UUID id) {
        ItemAccess access = items.get(id);
        if (access == null) items.remove(id);
        else if (!(access.getResource().getItem() instanceof ItemUIProvider)) items.remove(id);
        else if (!id.equals(access.getResource().get(HandyComponents.INSTANCE_ID))) items.remove(id);
    }

    //==========================
    //         DEBUG ZONE
    //==========================

    public int getEntryCount() {
        return items.size();
    }

    public String debugDump() {
        StringBuilder result = new StringBuilder();
        result.append("ServerItemRegistry:\n");
        for (Map.Entry<UUID, ItemAccess> entry : items.entrySet()) {
            ItemAccess access = entry.getValue();
            result
                    .append(entry.getKey()).append(":\n")
                    .append("  ItemAccess@")
                    .append(Integer.toHexString(System.identityHashCode(access)))
                    .append(" amount=")
                    .append(access.getAmount())
                    .append(" resource=")
                    .append(access.getResource())
                    .append('\n');
        }
        return result.toString();
    }

    public Map<UUID, ItemAccess> getDebugEntries() {
        return Map.copyOf(items);
    }
}