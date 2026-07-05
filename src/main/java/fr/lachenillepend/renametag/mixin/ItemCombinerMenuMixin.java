package fr.lachenillepend.renametag.mixin;

import fr.lachenillepend.renametag.BulkRenameHandler;
import fr.lachenillepend.renametag.BulkRenameKeyState;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.ItemCombinerMenu;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemCombinerMenu.class)
public abstract class ItemCombinerMenuMixin {
	@Inject(method = "quickMoveStack", at = @At("HEAD"), cancellable = true)
	private void renameTag$prepareBulkRename(Player player, int index, CallbackInfoReturnable<ItemStack> cir) {
		ItemCombinerMenu menu = (ItemCombinerMenu) (Object) this;
		if (!(menu instanceof AnvilMenu) || index != menu.getResultSlot()) {
			return;
		}

		if (!BulkRenameKeyState.isDown(player)) {
			return;
		}

		BulkRenameHandler handler = renameTag$handler();
		if (handler != null && !handler.renameTag$prepareBulkQuickMove(player)) {
			cir.setReturnValue(ItemStack.EMPTY);
		}
	}

	@Inject(method = "quickMoveStack", at = @At("RETURN"))
	private void renameTag$clearBulkRename(Player player, int index, CallbackInfoReturnable<ItemStack> cir) {
		ItemCombinerMenu menu = (ItemCombinerMenu) (Object) this;
		if (!(menu instanceof AnvilMenu) || index != menu.getResultSlot()) {
			return;
		}

		if (cir.getReturnValue().isEmpty()) {
			BulkRenameHandler handler = renameTag$handler();
			if (handler != null) {
				handler.renameTag$clearBulkQuickMove();
			}
		}
	}

	@Unique
	private BulkRenameHandler renameTag$handler() {
		return this instanceof BulkRenameHandler handler ? handler : null;
	}
}
