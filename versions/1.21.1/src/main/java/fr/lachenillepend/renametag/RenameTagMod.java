package fr.lachenillepend.renametag;

import fr.lachenillepend.renametag.network.BulkRenameKeyPayload;
import fr.lachenillepend.renametag.network.BulkRenameRequestPayload;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.screen.AnvilScreenHandler;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class RenameTagMod implements ModInitializer {
	public static final String MOD_ID = "rename_tag";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		PayloadTypeRegistry.playC2S().register(BulkRenameKeyPayload.TYPE, BulkRenameKeyPayload.CODEC);
		PayloadTypeRegistry.playC2S().register(BulkRenameRequestPayload.TYPE, BulkRenameRequestPayload.CODEC);
		ServerPlayNetworking.registerGlobalReceiver(BulkRenameKeyPayload.TYPE, (payload, context) ->
				context.server().execute(() -> BulkRenameKeyState.set(context.player(), payload.down()))
		);
		ServerPlayNetworking.registerGlobalReceiver(BulkRenameRequestPayload.TYPE, (payload, context) ->
				context.server().execute(() -> runBulkRenameRequest(context.player()))
		);
		LOGGER.info("Rename Tag loaded for 1.21.1.");
	}

	private static void runBulkRenameRequest(PlayerEntity player) {
		if (!(player.currentScreenHandler instanceof AnvilScreenHandler handler)) {
			return;
		}

		if (handler instanceof BulkRenameHandler bulkHandler) {
			bulkHandler.renameTag$prepareBulkQuickMove(player);
		}
		handler.quickMove(player, handler.getResultSlotIndex());
	}

	public static Identifier id(String path) {
		return Identifier.of(MOD_ID, path);
	}
}
