package fr.lachenillepend.renametag.client;

import fr.lachenillepend.renametag.RenameTagMod;
import fr.lachenillepend.renametag.mixin.client.KeyBindingAccessor;
import fr.lachenillepend.renametag.network.BulkRenameKeyPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.AnvilScreen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class RenameTagClient implements ClientModInitializer {
	private static final KeyBinding.Category CATEGORY = KeyBinding.Category.create(RenameTagMod.id("main"));
	private static KeyBinding bulkRenameKey;
	private static boolean lastSentDown;
	private static boolean bulkRenameEnabled;

	@Override
	public void onInitializeClient() {
		bulkRenameKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
				"key.rename_tag.bulk_rename",
				InputUtil.Type.KEYSYM,
				GLFW.GLFW_KEY_LEFT_SHIFT,
				CATEGORY
		));

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (client.currentScreen instanceof AnvilScreen && bulkRenameKey.wasPressed()) {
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

		InputUtil.Key key = ((KeyBindingAccessor) bulkRenameKey).renameTag$getBoundKey();
		if (key.getCategory() == InputUtil.Type.KEYSYM) {
			return InputUtil.isKeyPressed(MinecraftClient.getInstance().getWindow(), key.getCode());
		}

		return bulkRenameKey.isPressed();
	}
}
