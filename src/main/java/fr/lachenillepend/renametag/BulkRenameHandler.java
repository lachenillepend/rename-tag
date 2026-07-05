package fr.lachenillepend.renametag;

import net.minecraft.world.entity.player.Player;

public interface BulkRenameHandler {
	boolean renameTag$prepareBulkQuickMove(Player player);

	void renameTag$clearBulkQuickMove();
}
