package br.enzo.tbextras.upgrade;

import com.tiviacz.travelersbackpack.inventory.UpgradeManager;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;

public class DepositUpgrade extends FilteredUpgrade<DepositUpgrade> {
	public DepositUpgrade(UpgradeManager manager, int slot, NonNullList<ItemStack> saved) {
		super(manager, slot, saved, 9, "deposit");
	}
}
