package fr.lachenillepend.renametag.mixin;

import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.CraftingResultInventory;
import net.minecraft.screen.ForgingScreenHandler;
import net.minecraft.screen.ScreenHandlerContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ForgingScreenHandler.class)
public interface ForgingScreenHandlerAccessor {
	@Accessor("context")
	ScreenHandlerContext renameTag$getContext();

	@Accessor("input")
	Inventory renameTag$getInput();

	@Accessor("output")
	CraftingResultInventory renameTag$getOutput();
}
