package fr.lachenillepend.renametag;

import fr.lachenillepend.renametag.network.BulkRenameKeyPayload;
import fr.lachenillepend.renametag.network.BulkRenameRequestPayload;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AnvilMenu;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class RenameTagMod implements ModInitializer {
	public static final String MOD_ID = "rename_tag";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		PayloadTypeRegistry.serverboundPlay().register(BulkRenameKeyPayload.TYPE, BulkRenameKeyPayload.STREAM_CODEC);
		PayloadTypeRegistry.serverboundPlay().register(BulkRenameRequestPayload.TYPE, BulkRenameRequestPayload.STREAM_CODEC);
		ServerPlayNetworking.registerGlobalReceiver(BulkRenameKeyPayload.TYPE, (payload, context) ->
				context.server().execute(() -> BulkRenameKeyState.set(context.player(), payload.down()))
		);
		ServerPlayNetworking.registerGlobalReceiver(BulkRenameRequestPayload.TYPE, (payload, context) ->
				context.server().execute(() -> runBulkRenameRequest(context.player()))
		);
		LOGGER.info("Rename Tag loaded.");
	}

	private static void runBulkRenameRequest(Player player) {
		if (!(player.containerMenu instanceof AnvilMenu menu)) {
			return;
		}

		if (menu instanceof BulkRenameHandler handler) {
			handler.renameTag$prepareBulkQuickMove(player);
		}
		menu.quickMoveStack(player, menu.getResultSlot());
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
