package br.enzo.wirelessplus.reader;

import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.minecraft.world.item.ItemStack;

import com.tom.storagemod.inventory.IInventoryAccess;
import com.tom.storagemod.inventory.PlatformFilteredInventoryAccess;
import com.tom.storagemod.inventory.StoredItemStack;
import com.tom.storagemod.inventory.filter.IFilter;
import com.tom.storagemod.inventory.filter.ItemPredicate;
import com.tom.storagemod.util.Priority;

/** Mostra e deixa retirar tudo do inventário, mas recusa qualquer inserção. */
public class ReadOnlyAccess extends PlatformFilteredInventoryAccess {
	private static final IFilter ALL = new IFilter() {
		private final ItemPredicate pred = (StoredItemStack s) -> true;
		@Override public ItemPredicate getItemPred() { return pred; }
		@Override public boolean isKeepLast() { return false; }
		@Override public Priority getPriority() { return Priority.NORMAL; }
	};

	public ReadOnlyAccess(IInventoryAccess acc) {
		super(acc, ALL);
	}

	@Override
	public ItemStack pushStack(ItemStack stack) {
		return stack; // nada entra
	}

	@Override
	protected boolean canInsert(ItemVariant resource) {
		return false;
	}
}
