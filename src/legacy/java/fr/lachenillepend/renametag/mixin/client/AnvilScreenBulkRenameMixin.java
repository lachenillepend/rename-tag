package fr.lachenillepend.renametag.mixin.client;

import fr.lachenillepend.renametag.client.RenameTagClient;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.AnvilScreen;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.ItemCombinerMenu;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractContainerScreen.class)
public abstract class AnvilScreenBulkRenameMixin<T extends AbstractContainerMenu> {
	@Shadow
	protected T menu;

	@Shadow
	protected Slot hoveredSlot;

	@Shadow
	protected abstract void slotClicked(Slot slot, int slotId, int mouseButton, ClickType clickType);

	@Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
	private void renameTag$bulkRenameClick(double mouseX, double mouseY, int button, CallbackInfoReturnable<Boolean> cir) {
		if (!((Object) this instanceof AnvilScreen) || button != 0 || !RenameTagClient.isBulkRenameKeyDown()) {
			return;
		}

		if (!(menu instanceof ItemCombinerMenu itemCombinerMenu)) {
			return;
		}

		if (hoveredSlot == null || hoveredSlot.index != itemCombinerMenu.getResultSlot() || !hoveredSlot.hasItem()) {
			return;
		}

		RenameTagClient.syncKeyState(true);
		slotClicked(hoveredSlot, hoveredSlot.index, button, ClickType.QUICK_MOVE);
		cir.setReturnValue(true);
	}
}
