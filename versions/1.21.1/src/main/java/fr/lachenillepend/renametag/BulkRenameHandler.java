package fr.lachenillepend.renametag;

import net.minecraft.entity.player.PlayerEntity;

public interface BulkRenameHandler {
	boolean renameTag$prepareBulkQuickMove(PlayerEntity player);

	void renameTag$clearBulkQuickMove();
}
