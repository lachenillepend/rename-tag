package fr.lachenillepend.renametag.mixin.client;

import fr.lachenillepend.renametag.client.RenameTagClient;
import fr.lachenillepend.renametag.network.BulkRenameRequestPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.AnvilScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.ItemCombinerMenu;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractContainerScreen.class)
public abstract class AnvilScreenBulkRenameMixin<T extends AbstractContainerMenu> extends Screen {
	@Shadow
	protected T menu;

	@Shadow
	protected Slot hoveredSlot;

	@Shadow
	protected int leftPos;

	@Shadow
	protected int topPos;

	@Shadow
	protected abstract void slotClicked(Slot slot, int slotId, int mouseButton, ContainerInput clickType);

	protected AnvilScreenBulkRenameMixin(Component title) {
		super(title);
	}

	@Inject(method = "init", at = @At("TAIL"))
	private void renameTag$addBulkToggle(CallbackInfo ci) {
		if (!((Object) this instanceof AnvilScreen)) {
			return;
		}

		RenameTagClient.resetBulkRenameToggle();
		Button button = Button.builder(renameTag$buttonText(), clicked -> {
			RenameTagClient.setBulkRenameEnabled(!RenameTagClient.isBulkRenameEnabled());
			clicked.setMessage(renameTag$buttonText());
		}).bounds(leftPos + 178, topPos + 5, 78, 20).build();
		addRenderableWidget(button);
	}

	@Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
	private void renameTag$bulkRenameClick(MouseButtonEvent event, boolean doubleClick, CallbackInfoReturnable<Boolean> cir) {
		if (!((Object) this instanceof AnvilScreen) || event.button() != 0 || !RenameTagClient.isBulkRenameKeyDown()) {
			return;
		}

		if (!(menu instanceof ItemCombinerMenu itemCombinerMenu)) {
			return;
		}

		if (hoveredSlot == null || hoveredSlot.index != itemCombinerMenu.getResultSlot() || !hoveredSlot.hasItem()) {
			return;
		}

		if (!ClientPlayNetworking.canSend(BulkRenameRequestPayload.TYPE)) {
			return;
		}

		ClientPlayNetworking.send(new BulkRenameRequestPayload());
		cir.setReturnValue(true);
	}

	private static Component renameTag$buttonText() {
		return Component.translatable(RenameTagClient.isBulkRenameEnabled() ? "button.rename_tag.bulk_on" : "button.rename_tag.bulk_off");
	}
}
