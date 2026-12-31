package br.enzo.tbextras.upgrade;

import com.tiviacz.travelersbackpack.inventory.UpgradeManager;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;

public class RestockUpgrade extends FilteredUpgrade<RestockUpgrade> {
	public RestockUpgrade(UpgradeManager manager, int slot, NonNullList<ItemStack> saved) {
		super(manager, slot, saved, 9, "restock");
	}
}
