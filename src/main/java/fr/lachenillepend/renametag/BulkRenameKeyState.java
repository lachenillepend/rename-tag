package fr.lachenillepend.renametag;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.world.entity.player.Player;

public final class BulkRenameKeyState {
	private static final Map<UUID, Boolean> DOWN = new ConcurrentHashMap<>();

	private BulkRenameKeyState() {
	}

	public static void set(Player player, boolean down) {
		if (down) {
			DOWN.put(player.getUUID(), true);
		} else {
			DOWN.remove(player.getUUID());
		}
	}

	public static boolean isDown(Player player) {
		return DOWN.getOrDefault(player.getUUID(), false);
	}
}
