package br.enzo.wirelessplus.craft;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import net.fabricmc.fabric.api.transfer.v1.item.ItemStorage;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import com.tom.storagemod.block.IInventoryCable;
import com.tom.storagemod.block.entity.InventoryConnectorBlockEntity;
import com.tom.storagemod.inventory.InventoryCableNetwork;

/** Blocos com inventário encostados num Crafter e que não fazem parte do estoque. */
public final class Machines {

	public static List<BlockPos> around(Level level, BlockPos crafter) {
		List<BlockPos> list = new ArrayList<>();
		if (!level.isLoaded(crafter)) return list;
		Set<BlockPos> storageBlocks = new HashSet<>();
		for (BlockPos p : InventoryCableNetwork.getNetwork(level).getNetworkNodes(crafter)) {
			if (level.isLoaded(p) && level.getBlockEntity(p) instanceof InventoryConnectorBlockEntity c) {
				storageBlocks.addAll(c.getConnectedBlocks());
			}
		}
		for (Direction d : Direction.values()) {
			BlockPos p = crafter.relative(d);
			if (!level.isLoaded(p) || storageBlocks.contains(p)) continue;
			if (level.getBlockState(p).getBlock() instanceof IInventoryCable) continue;
			if (ItemStorage.SIDED.find(level, p, d.getOpposite()) != null) list.add(p);
		}
		return list;
	}

	/** Coloca um lote inteiro (ou nada), tentando todas as faces. */
	public static boolean insert(Level level, BlockPos pos, Map<Item, Integer> batch) {
		try (Transaction tx = Transaction.openOuter()) {
			for (var e : batch.entrySet()) {
				long left = e.getValue();
				for (Direction d : Direction.values()) {
					if (left == 0) break;
					var storage = ItemStorage.SIDED.find(level, pos, d);
					if (storage != null) left -= storage.insert(ItemVariant.of(e.getKey()), left, tx);
				}
				if (left > 0) return false; // sem commit: nada é movido
			}
			tx.commit();
			return true;
		}
	}

	public static ItemStack extract(Level level, BlockPos pos, Item item, long max) {
		int want = (int) Math.min(max, new ItemStack(item).getMaxStackSize());
		for (Direction d : Direction.values()) {
			var storage = ItemStorage.SIDED.find(level, pos, d);
			if (storage == null) continue;
			try (Transaction tx = Transaction.openOuter()) {
				long got = storage.extract(ItemVariant.of(item), want, tx);
				if (got > 0) {
					tx.commit();
					return new ItemStack(item, (int) got);
				}
			}
		}
		return ItemStack.EMPTY;
	}
}
