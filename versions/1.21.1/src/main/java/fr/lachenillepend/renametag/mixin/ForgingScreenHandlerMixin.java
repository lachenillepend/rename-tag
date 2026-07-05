package fr.lachenillepend.renametag.mixin;

import fr.lachenillepend.renametag.BulkRenameHandler;
import fr.lachenillepend.renametag.BulkRenameKeyState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.AnvilScreenHandler;
import net.minecraft.screen.ForgingScreenHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ForgingScreenHandler.class)
public abstract class ForgingScreenHandlerMixin {
	@Inject(method = "quickMove", at = @At("HEAD"), cancellable = true)
	private void renameTag$prepareBulkRename(PlayerEntity player, int slot, CallbackInfoReturnable<ItemStack> cir) {
		ForgingScreenHandler handler = (ForgingScreenHandler) (Object) this;
		if (!(handler instanceof AnvilScreenHandler) || slot != handler.getResultSlotIndex()) {
			return;
		}

		if (!BulkRenameKeyState.isDown(player)) {
			return;
		}

		BulkRenameHandler bulkHandler = renameTag$handler();
		if (bulkHandler != null && !bulkHandler.renameTag$prepareBulkQuickMove(player)) {
			cir.setReturnValue(ItemStack.EMPTY);
		}
	}

	@Inject(method = "quickMove", at = @At("RETURN"))
	private void renameTag$clearBulkRename(PlayerEntity player, int slot, CallbackInfoReturnable<ItemStack> cir) {
		ForgingScreenHandler handler = (ForgingScreenHandler) (Object) this;
		if (!(handler instanceof AnvilScreenHandler) || slot != handler.getResultSlotIndex()) {
			return;
		}

		if (cir.getReturnValue().isEmpty()) {
			BulkRenameHandler bulkHandler = renameTag$handler();
			if (bulkHandler != null) {
				bulkHandler.renameTag$clearBulkQuickMove();
			}
		}
	}

	@Unique
	private BulkRenameHandler renameTag$handler() {
		return this instanceof BulkRenameHandler handler ? handler : null;
	}
}
