package br.enzo.wirelessplus.craft;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

import com.tom.storagemod.block.entity.IInventoryConnector;
import com.tom.storagemod.inventory.IInventoryAccess;
import com.tom.storagemod.inventory.InventoryCableNetwork;

/** Ponte com a rede de itens do Tom's Storage. */
public final class Storage {
	private final Level level;
	private final IInventoryAccess access;

	private Storage(Level level, IInventoryAccess access) {
		this.level = level;
		this.access = access;
	}

	public static Storage find(Level level, BlockPos from) {
		for (BlockPos p : InventoryCableNetwork.getNetwork(level).getNetworkNodes(from)) {
			if (level.isLoaded(p) && level.getBlockEntity(p) instanceof IInventoryConnector c && c.hasConnectedInventories()) {
				return new Storage(level, c.getMergedHandler());
			}
		}
		return null;
	}

	public static List<AutoCrafterBlockEntity> crafters(Level level, BlockPos from) {
		List<AutoCrafterBlockEntity> list = new ArrayList<>();
		for (BlockPos p : InventoryCableNetwork.getNetwork(level).getNetworkNodes(from)) {
			if (!level.isLoaded(p)) continue;
			BlockEntity be = level.getBlockEntity(p);
			if (be instanceof AutoCrafterBlockEntity c) list.add(c);
		}
		return list;
	}

	/** Só conta itens "puros" (sem encantamento, nome etc.). */
	public Map<Item, Long> contents() {
		var tracker = access.tracker();
		tracker.getChangeTracker(level);
		Map<Item, Long> map = new HashMap<>();
		tracker.streamWrappedStacks(false).forEach(s -> {
			ItemStack st = s.getStack();
			if (!st.isEmpty() && ItemStack.isSameItemSameComponents(st, new ItemStack(st.getItem()))) {
				map.merge(st.getItem(), s.getQuantity(), Long::sum);
			}
		});
		return map;
	}

	public ItemStack pull(Item item, int max) {
		access.tracker().getChangeTracker(level);
		return access.pullMatchingStack(new ItemStack(item), max);
	}

	/** Devolve o que não coube. */
	public ItemStack push(ItemStack stack) {
		if (stack.isEmpty()) return ItemStack.EMPTY;
		access.tracker().getChangeTracker(level);
		return access.pushStack(stack);
	}
}
