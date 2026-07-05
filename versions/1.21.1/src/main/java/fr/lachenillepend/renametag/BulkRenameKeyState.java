package fr.lachenillepend.renametag;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.entity.player.PlayerEntity;

public final class BulkRenameKeyState {
	private static final Map<UUID, Boolean> DOWN = new ConcurrentHashMap<>();

	private BulkRenameKeyState() {
	}

	public static void set(PlayerEntity player, boolean down) {
		if (down) {
			DOWN.put(player.getUuid(), true);
		} else {
			DOWN.remove(player.getUuid());
		}
	}

	public static boolean isDown(PlayerEntity player) {
		return DOWN.getOrDefault(player.getUuid(), false);
	}
}
