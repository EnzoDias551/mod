package br.enzo.tbextras.upgrade;

import com.tiviacz.travelersbackpack.inventory.UpgradeManager;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;

public class ToolSwapperUpgrade extends FilteredUpgrade<ToolSwapperUpgrade> {
	public ToolSwapperUpgrade(UpgradeManager manager, int slot, NonNullList<ItemStack> saved) {
		super(manager, slot, saved, 3, "tool_swapper");
	}
}
