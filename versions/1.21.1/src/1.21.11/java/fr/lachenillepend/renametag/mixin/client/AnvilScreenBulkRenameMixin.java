package fr.lachenillepend.renametag.mixin.client;

import fr.lachenillepend.renametag.client.RenameTagClient;
import fr.lachenillepend.renametag.network.BulkRenameRequestPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.AnvilScreen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.screen.AnvilScreenHandler;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(HandledScreen.class)
public abstract class AnvilScreenBulkRenameMixin<T extends ScreenHandler> extends Screen {
	@Shadow
	protected T handler;

	@Shadow
	protected Slot focusedSlot;

	@Shadow
	protected int x;

	@Shadow
	protected int y;

	@Shadow
	protected abstract void onMouseClick(Slot slot, int slotId, int button, SlotActionType actionType);

	protected AnvilScreenBulkRenameMixin(Text title) {
		super(title);
	}

	@Inject(method = "init", at = @At("TAIL"))
	private void renameTag$addBulkToggle(CallbackInfo ci) {
		if (!((Object) this instanceof AnvilScreen)) {
			return;
		}

		RenameTagClient.resetBulkRenameToggle();
		ButtonWidget button = ButtonWidget.builder(renameTag$buttonText(), clicked -> {
			RenameTagClient.setBulkRenameEnabled(!RenameTagClient.isBulkRenameEnabled());
			clicked.setMessage(renameTag$buttonText());
		}).dimensions(x + 178, y + 5, 78, 20).build();
		addDrawableChild(button);
	}

	@Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
	private void renameTag$bulkRenameClick(Click click, boolean doubleClick, CallbackInfoReturnable<Boolean> cir) {
		if (!((Object) this instanceof AnvilScreen) || click.button() != 0 || !RenameTagClient.isBulkRenameKeyDown()) {
			return;
		}

		if (!(handler instanceof AnvilScreenHandler anvilScreenHandler)) {
			return;
		}

		if (focusedSlot == null || focusedSlot.id != anvilScreenHandler.getResultSlotIndex() || !focusedSlot.hasStack()) {
			return;
		}

		if (!ClientPlayNetworking.canSend(BulkRenameRequestPayload.TYPE)) {
			return;
		}

		ClientPlayNetworking.send(new BulkRenameRequestPayload());
		cir.setReturnValue(true);
	}

	private static Text renameTag$buttonText() {
		return Text.translatable(RenameTagClient.isBulkRenameEnabled() ? "button.rename_tag.bulk_on" : "button.rename_tag.bulk_off");
	}
}
