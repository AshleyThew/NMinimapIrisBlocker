package su.nezushin.nminimapirisblocker.checker.interfaces;

import org.bukkit.entity.Player;
import su.nezushin.nminimapirisblocker.checker.records.PacketData;

public interface PacketHandler {

    int WINDOW_ID = 50;

    void openAnvil(Player player, String translationKey);

    void closeAnvil(Player player);

    void register(Callback<PacketData> callback);

    void unregister();
}
