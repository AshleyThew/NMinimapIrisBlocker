package su.nezushin.nminimapirisblocker.checker.impl;

import com.github.retrooper.packetevents.protocol.component.ComponentType;
import com.github.retrooper.packetevents.protocol.component.ComponentTypes;
import com.github.retrooper.packetevents.protocol.item.ItemStack;
import com.github.retrooper.packetevents.util.adventure.AdventureSerializer;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerOpenWindow;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.gson.GsonComponentSerializer;
import su.nezushin.nminimapirisblocker.util.config.Message;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

/**
 * Bridges Adventure {@link Component} into PacketEvents APIs.
 * <p>
 * On Paper, Adventure is shared with PacketEvents so components can be passed directly.
 * On Spigot, this plugin's {@code libraries} Adventure and PacketEvents' copy are different
 * Class objects, so components are converted via JSON + reflection.
 */
final class PacketEventsAdventure {

    private static final Constructor<?> OPEN_WINDOW_CTOR;
    private static final Method FROM_JSON;
    private static final Method BUILDER_COMPONENT;

    static {
        if (Message.isPaper()) {
            OPEN_WINDOW_CTOR = null;
            FROM_JSON = null;
            BUILDER_COMPONENT = null;
        } else {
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
    }

    private PacketEventsAdventure() {
    }

    static WrapperPlayServerOpenWindow openWindow(int windowId, int type, Component title) {
        if (Message.isPaper()) {
            return new WrapperPlayServerOpenWindow(windowId, type, title);
        }
        try {
            return (WrapperPlayServerOpenWindow) OPEN_WINDOW_CTOR.newInstance(windowId, type, toPeComponent(title));
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Failed to create PacketEvents OpenWindow packet", e);
        }
    }

    static ItemStack.Builder customName(ItemStack.Builder builder, Component name) {
        if (Message.isPaper()) {
            return builder.component(ComponentTypes.CUSTOM_NAME, name);
        }
        try {
            BUILDER_COMPONENT.invoke(builder, ComponentTypes.CUSTOM_NAME, toPeComponent(name));
            return builder;
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Failed to set PacketEvents item custom name", e);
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
