package fr.lachenillepend.renametag.client;

import com.mojang.blaze3d.platform.InputConstants;
import fr.lachenillepend.renametag.RenameTagMod;
import fr.lachenillepend.renametag.network.BulkRenameKeyPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;

public class RenameTagClient implements ClientModInitializer {
	private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(RenameTagMod.id("main"));
	private static KeyMapping bulkRenameKey;
	private static boolean lastSentDown;
	private static boolean bulkRenameEnabled;

	@Override
	public void onInitializeClient() {
		bulkRenameKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
				"key.rename_tag.bulk_rename",
				InputConstants.Type.KEYSYM,
				InputConstants.KEY_LSHIFT,
				CATEGORY
		));

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (bulkRenameKey.consumeClick()) {
				setBulkRenameEnabled(!bulkRenameEnabled);
			}
			syncKeyState(false);
		});
	}

	public static boolean isBulkRenameKeyDown() {
		return bulkRenameEnabled;
	}

	public static boolean isBulkRenameEnabled() {
		return bulkRenameEnabled;
	}

	public static void setBulkRenameEnabled(boolean enabled) {
		bulkRenameEnabled = enabled;
		syncKeyState(true);
	}

	public static void resetBulkRenameToggle() {
		setBulkRenameEnabled(false);
	}

	public static void syncKeyState(boolean force) {
		if (bulkRenameKey == null) {
			return;
		}

		boolean down = bulkRenameEnabled;
		if (!force && down == lastSentDown) {
			return;
		}

		try {
			if (ClientPlayNetworking.canSend(BulkRenameKeyPayload.TYPE)) {
				ClientPlayNetworking.send(new BulkRenameKeyPayload(down));
				lastSentDown = down;
			}
		} catch (IllegalStateException ignored) {
			lastSentDown = false;
		}
	}

	@SuppressWarnings("unused")
	private static boolean isDown() {
		if (bulkRenameKey == null) {
			return false;
		}

		InputConstants.Key key = KeyMappingHelper.getBoundKeyOf(bulkRenameKey);
		if (key.getType() == InputConstants.Type.KEYSYM) {
			return InputConstants.isKeyDown(Minecraft.getInstance().getWindow(), key.getValue());
		}

		return bulkRenameKey.isDown();
	}
}
