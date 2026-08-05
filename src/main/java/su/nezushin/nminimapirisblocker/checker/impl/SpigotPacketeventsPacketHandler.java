package su.nezushin.nminimapirisblocker.checker.impl;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.manager.player.PlayerManager;
import com.github.retrooper.packetevents.protocol.component.ComponentType;
import com.github.retrooper.packetevents.protocol.component.ComponentTypes;
import com.github.retrooper.packetevents.protocol.item.ItemStack;
import com.github.retrooper.packetevents.protocol.item.type.ItemTypes;
import com.github.retrooper.packetevents.util.adventure.AdventureSerializer;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerOpenWindow;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerSetSlot;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.gson.GsonComponentSerializer;
import org.bukkit.entity.Player;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

/**
 * Spigot ships Adventure via plugin {@code libraries}, while PacketEvents has its own copy.
 * Components must be converted via JSON so the PacketEvents ClassLoader sees its own types.
 */
final class SpigotPacketeventsPacketHandler extends PacketeventsPacketHandler {

    private static final Constructor<?> OPEN_WINDOW_CTOR;
    private static final Method FROM_JSON;
    private static final Method BUILDER_COMPONENT;

    static {
        try {
            Class<?> peComponent = Class.forName(
                    "net.kyori.adventure.text.Component",
                    true,
                    WrapperPlayServerOpenWindow.class.getClassLoader());
            OPEN_WINDOW_CTOR = WrapperPlayServerOpenWindow.class.getConstructor(
                    int.class, int.class, peComponent);
            FROM_JSON = AdventureSerializer.class.getMethod("fromJson", String.class);
            BUILDER_COMPONENT = ItemStack.Builder.class.getMethod(
                    "component", ComponentType.class, Object.class);
        } catch (ReflectiveOperationException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    @Override
    public void openAnvil(Player player, String translationKey) {
        ItemStack item = createProbeItem(translationKey);
        PlayerManager playerManager = PacketEvents.getAPI().getPlayerManager();

        playerManager.writePacket(player, openWindow(WINDOW_ID, ANVIL_MENU_TYPE, Component.translatable("container.repair")));
        playerManager.sendPacket(player, new WrapperPlayServerSetSlot(WINDOW_ID, 1, 0, item));
    }

    private static ItemStack createProbeItem(String translationKey) {
        ItemStack.Builder builder = ItemStack.builder().type(ItemTypes.STONE_SWORD);
        try {
            BUILDER_COMPONENT.invoke(builder, ComponentTypes.CUSTOM_NAME, toPeComponent(Component.translatable(translationKey)));
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Failed to set PacketEvents item custom name", e);
        }
        return builder.build();
    }

    private static WrapperPlayServerOpenWindow openWindow(int windowId, int type, Component title) {
        try {
            return (WrapperPlayServerOpenWindow) OPEN_WINDOW_CTOR.newInstance(windowId, type, toPeComponent(title));
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Failed to create PacketEvents OpenWindow packet", e);
        }
    }

    private static Object toPeComponent(Component component) {
        try {
            String json = GsonComponentSerializer.gson().serialize(component);
            return FROM_JSON.invoke(AdventureSerializer.serializer(), json);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Failed to convert Adventure component for PacketEvents", e);
        }
    }
}
