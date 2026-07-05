package fr.lachenillepend.renametag.mixin;

import fr.lachenillepend.renametag.BulkRenameHandler;
import java.util.Objects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AnvilBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AnvilMenu.class)
public abstract class AnvilMenuMixin implements BulkRenameHandler {
	@Unique
	private BulkRenamePlan renameTag$plan;

	@Unique
	private boolean renameTag$bulkQuickMove;

	@Shadow
	public abstract int getCost();

	@Override
	public boolean renameTag$prepareBulkQuickMove(Player player) {
		BulkRenamePlan plan = renameTag$createPlan(player);
		renameTag$plan = plan;
		renameTag$bulkQuickMove = plan != null;

		return true;
	}

	@Override
	public void renameTag$clearBulkQuickMove() {
		renameTag$plan = null;
		renameTag$bulkQuickMove = false;
	}

	@Inject(method = "onTake", at = @At("TAIL"))
	private void renameTag$bulkRename(Player player, ItemStack resultStack, CallbackInfo ci) {
		if (!renameTag$bulkQuickMove) {
			renameTag$plan = null;
			return;
		}

		BulkRenamePlan plan = renameTag$plan;
		renameTag$plan = null;
		renameTag$bulkQuickMove = false;
		if (plan == null || plan.extraStacks() == 0) {
			return;
		}

		boolean free = player.getAbilities().instabuild;
		ContainerLevelAccess access = ((ItemCombinerMenuAccessor) this).renameTag$getAccess();
		int renamed = 0;
		boolean anvilBroke = false;
		boolean outOfXp = false;

		for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
			ItemStack stack = player.getInventory().getItem(slot);
			if (!renameTag$shouldRename(stack, plan.item(), plan.targetName())) {
				continue;
			}

			if (!free && player.experienceLevel < renameTag$costPerStack()) {
				outOfXp = true;
				break;
			}

			renameTag$applyName(stack, plan.targetName());
			renamed++;

			if (!free) {
				player.giveExperienceLevels(-renameTag$costPerStack());
				anvilBroke = access.evaluate(AnvilMenuMixin::renameTag$damageAnvil, false);
				if (anvilBroke) {
					break;
				}
			}
		}

		player.getInventory().setChanged();
		if (renamed > 0) {
			player.sendOverlayMessage(Component.translatable(
					anvilBroke ? "message.rename_tag.bulk_anvil_broke" : outOfXp ? "message.rename_tag.bulk_out_of_xp" : "message.rename_tag.bulk_success",
					renamed + 1
			));
		}
	}

	@Unique
	private BulkRenamePlan renameTag$createPlan(Player player) {
		Container inputSlots = ((ItemCombinerMenuAccessor) this).renameTag$getInputSlots();
		ItemStack input = inputSlots.getItem(0);
		ItemStack addition = inputSlots.getItem(1);
		if (input.isEmpty() || !addition.isEmpty()) {
			return null;
		}

		Item item = input.getItem();
		ItemStack result = ((ItemCombinerMenuAccessor) this).renameTag$getResultSlots().getItem(0);
		Component targetName = result.get(DataComponents.CUSTOM_NAME);
		int extraStacks = renameTag$countRenameableStacks(player, item, targetName);
		return extraStacks == 0 ? null : new BulkRenamePlan(item, targetName == null ? null : targetName.copy(), extraStacks + 1, extraStacks);
	}

	@Unique
	private static int renameTag$countRenameableStacks(Player player, Item item, Component targetName) {
		int count = 0;
		for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
			if (renameTag$shouldRename(player.getInventory().getItem(slot), item, targetName)) {
				count++;
			}
		}
		return count;
	}

	@Unique
	private static boolean renameTag$shouldRename(ItemStack stack, Item item, Component targetName) {
		return !stack.isEmpty()
				&& stack.getItem() == item
				&& !Objects.equals(stack.get(DataComponents.CUSTOM_NAME), targetName);
	}

	@Unique
	private static void renameTag$applyName(ItemStack stack, Component targetName) {
		if (targetName == null) {
			stack.remove(DataComponents.CUSTOM_NAME);
		} else {
			stack.set(DataComponents.CUSTOM_NAME, targetName.copy());
		}
	}

	@Unique
	private static boolean renameTag$damageAnvil(Level level, BlockPos pos) {
		BlockState state = level.getBlockState(pos);
		if (!(state.getBlock() instanceof AnvilBlock)) {
			return true;
		}

		if (level.getRandom().nextFloat() >= 0.12F) {
			return false;
		}

		BlockState damaged = AnvilBlock.damage(state);
		if (damaged == null) {
			level.removeBlock(pos, false);
			level.levelEvent(1029, pos, 0);
			return true;
		}

		level.setBlock(pos, damaged.setValue(AnvilBlock.FACING, state.getValue(AnvilBlock.FACING)), 2);
		level.levelEvent(1030, pos, 0);
		return false;
	}

	@Unique
	private int renameTag$costPerStack() {
		return Math.max(1, getCost());
	}

	@Unique
	private record BulkRenamePlan(Item item, Component targetName, int totalStacks, int extraStacks) {
	}
}
