package su.nezushin.nminimapirisblocker.checker.impl;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.manager.player.PlayerManager;
import com.github.retrooper.packetevents.protocol.component.ComponentTypes;
import com.github.retrooper.packetevents.protocol.item.ItemStack;
import com.github.retrooper.packetevents.protocol.item.type.ItemTypes;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerOpenWindow;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerSetSlot;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;

final class PaperPacketeventsPacketHandler extends PacketeventsPacketHandler {

    @Override
    public void openAnvil(Player player, String translationKey) {
        ItemStack item = ItemStack.builder()
                .type(ItemTypes.STONE_SWORD)
                .component(ComponentTypes.CUSTOM_NAME, Component.translatable(translationKey))
                .build();

        PlayerManager playerManager = PacketEvents.getAPI().getPlayerManager();
        playerManager.writePacket(player,
                new WrapperPlayServerOpenWindow(WINDOW_ID, ANVIL_MENU_TYPE, Component.translatable("container.repair")));
        playerManager.sendPacket(player,
                new WrapperPlayServerSetSlot(WINDOW_ID, 1, 0, item));
    }
}
