package fr.lachenillepend.renametag.mixin;

import fr.lachenillepend.renametag.BulkRenameHandler;
import java.util.Objects;
import net.minecraft.block.AnvilBlock;
import net.minecraft.block.BlockState;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.AnvilScreenHandler;
import net.minecraft.screen.ScreenHandlerContext;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AnvilScreenHandler.class)
public abstract class AnvilScreenHandlerMixin implements BulkRenameHandler {
	@Unique
	private BulkRenamePlan renameTag$plan;

	@Unique
	private boolean renameTag$bulkQuickMove;

	@Override
	public boolean renameTag$prepareBulkQuickMove(PlayerEntity player) {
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

	@Inject(method = "onTakeOutput", at = @At("TAIL"))
	private void renameTag$bulkRename(PlayerEntity player, ItemStack resultStack, CallbackInfo ci) {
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

		boolean free = player.getAbilities().creativeMode;
		ScreenHandlerContext context = ((ForgingScreenHandlerAccessor) this).renameTag$getContext();
		int renamed = 0;
		boolean anvilBroke = false;
		boolean outOfXp = false;

		for (int slot = 0; slot < player.getInventory().size(); slot++) {
			ItemStack stack = player.getInventory().getStack(slot);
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
				player.addExperienceLevels(-renameTag$costPerStack());
				anvilBroke = context.get((world, pos) -> renameTag$damageAnvil(world, pos), false);
				if (anvilBroke) {
					break;
				}
			}
		}

		player.getInventory().markDirty();
		if (renamed > 0) {
			player.sendMessage(Text.translatable(
					anvilBroke ? "message.rename_tag.bulk_anvil_broke" : outOfXp ? "message.rename_tag.bulk_out_of_xp" : "message.rename_tag.bulk_success",
					renamed + 1
			), true);
		}
	}

	@Unique
	private BulkRenamePlan renameTag$createPlan(PlayerEntity player) {
		Inventory input = ((ForgingScreenHandlerAccessor) this).renameTag$getInput();
		ItemStack base = input.getStack(0);
		ItemStack addition = input.getStack(1);
		if (base.isEmpty() || !addition.isEmpty()) {
			return null;
		}

		Item item = base.getItem();
		ItemStack result = ((ForgingScreenHandlerAccessor) this).renameTag$getOutput().getStack(0);
		Text targetName = result.get(DataComponentTypes.CUSTOM_NAME);
		int extraStacks = renameTag$countRenameableStacks(player, item, targetName);
		return extraStacks == 0 ? null : new BulkRenamePlan(item, targetName == null ? null : targetName.copy(), extraStacks + 1, extraStacks);
	}

	@Unique
	private static int renameTag$countRenameableStacks(PlayerEntity player, Item item, Text targetName) {
		int count = 0;
		for (int slot = 0; slot < player.getInventory().size(); slot++) {
			if (renameTag$shouldRename(player.getInventory().getStack(slot), item, targetName)) {
				count++;
			}
		}
		return count;
	}

	@Unique
	private static boolean renameTag$shouldRename(ItemStack stack, Item item, Text targetName) {
		return !stack.isEmpty()
				&& stack.getItem() == item
				&& !Objects.equals(stack.get(DataComponentTypes.CUSTOM_NAME), targetName);
	}

	@Unique
	private static void renameTag$applyName(ItemStack stack, Text targetName) {
		if (targetName == null) {
			stack.remove(DataComponentTypes.CUSTOM_NAME);
		} else {
			stack.set(DataComponentTypes.CUSTOM_NAME, targetName.copy());
		}
	}

	@Unique
	private static boolean renameTag$damageAnvil(World world, BlockPos pos) {
		BlockState state = world.getBlockState(pos);
		if (!(state.getBlock() instanceof AnvilBlock)) {
			return true;
		}

		if (world.getRandom().nextFloat() >= 0.12F) {
			return false;
		}

		BlockState damaged = AnvilBlock.getLandingState(state);
		if (damaged == null) {
			world.removeBlock(pos, false);
			world.syncWorldEvent(1029, pos, 0);
			return true;
		}

		world.setBlockState(pos, damaged.with(AnvilBlock.FACING, state.get(AnvilBlock.FACING)), 2);
		world.syncWorldEvent(1030, pos, 0);
		return false;
	}

	@Unique
	private int renameTag$costPerStack() {
		return Math.max(1, ((AnvilScreenHandler) (Object) this).getLevelCost());
	}

	@Unique
	private record BulkRenamePlan(Item item, Text targetName, int totalStacks, int extraStacks) {
	}
}
