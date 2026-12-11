package br.enzo.wirelessplus.reader;

import java.util.Collection;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import com.tom.storagemod.block.IInventoryCable;
import com.tom.storagemod.block.entity.IInventoryConnector;
import com.tom.storagemod.inventory.IInventoryAccess;
import com.tom.storagemod.inventory.PlatformInventoryAccess.BlockInventoryAccess;
import com.tom.storagemod.util.IValidInfo;

/** Entrega à rede os inventários vizinhos, só para leitura/retirada. Precisa de um Inventory Connector na mesma rede. */
public class ReaderBlockEntity extends BlockEntity implements IInventoryConnector, IValidInfo {
	private final Map<Direction, BlockInventoryAccess> raw = new EnumMap<>(Direction.class);
	private final Map<Direction, ReadOnlyAccess> wrapped = new EnumMap<>(Direction.class);
	private volatile Set<IInventoryAccess> exposed = Collections.emptySet();

	public ReaderBlockEntity(BlockPos pos, BlockState state) {
		super(Reader.READER_BE, pos, state);
	}

	public void serverTick() {
		if (level.getGameTime() % 20 != Math.abs(worldPosition.hashCode()) % 20) return;
		Set<IInventoryAccess> set = new HashSet<>();
		for (Direction d : Direction.values()) {
			BlockPos p = worldPosition.relative(d);
			BlockState st = level.getBlockState(p);
			boolean ok = level.isLoaded(p) && !(st.getBlock() instanceof IInventoryCable)
					&& !(level.getBlockEntity(p) instanceof IInventoryConnector)
					&& BlockInventoryAccess.hasInventoryAt(level, p, st, d.getOpposite());
			if (!ok) {
				BlockInventoryAccess old = raw.remove(d);
				if (old != null) old.markInvalid();
				wrapped.remove(d);
				continue;
			}
			BlockInventoryAccess acc = raw.get(d);
			if (acc == null) {
				acc = new BlockInventoryAccess();
				acc.onLoad(level, p, d.getOpposite(), this);
				raw.put(d, acc);
				wrapped.put(d, new ReadOnlyAccess(acc));
			}
			set.add(wrapped.get(d));
		}
		exposed = set;
	}

	public int count() { return exposed.size(); }

	@Override public boolean isObjectValid() { return !isRemoved(); }

	// sem inventário próprio: só oferece os vizinhos; o Connector da rede os junta
	@Override public IInventoryAccess getMergedHandler() { return null; }
	@Override public Collection<IInventoryAccess> getConnectedInventories() { return exposed; }
	@Override public Collection<IInventoryConnector> getConnectedConnectors() { return Collections.emptySet(); }
	@Override public boolean hasConnectedInventories() { return false; }

	@Override
	public void setRemoved() {
		super.setRemoved();
		raw.values().forEach(BlockInventoryAccess::markInvalid);
		raw.clear();
		wrapped.clear();
		exposed = Collections.emptySet();
	}
}
