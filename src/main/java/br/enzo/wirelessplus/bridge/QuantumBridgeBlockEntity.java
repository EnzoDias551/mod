package br.enzo.wirelessplus.bridge;

import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import com.tom.storagemod.block.entity.IInventoryConnector;
import com.tom.storagemod.inventory.IInventoryAccess;
import com.tom.storagemod.inventory.InventoryCableNetwork;

/**
 * Cada ponte tem um canal. Todas as pontes do mesmo canal formam uma rede só.
 * Para o Tom's Storage ela é um "conector" sem inventário próprio: os conectores
 * reais enxergam, através dela, os conectores das outras pontes do canal.
 */
public class QuantumBridgeBlockEntity extends BlockEntity implements IInventoryConnector {
	private int channel;
	private boolean upgraded;
	private boolean forced;
	private volatile Set<IInventoryConnector> connected = Collections.emptySet();

	public QuantumBridgeBlockEntity(BlockPos pos, BlockState state) {
		super(Bridge.BRIDGE_BE, pos, state);
	}

	public int channel() { return channel; }
	public boolean upgraded() { return upgraded; }

	/** Outras pontes carregadas do mesmo canal. */
	public List<QuantumBridgeBlockEntity> mates() {
		Set<QuantumBridgeBlockEntity> set = Bridge.CHANNELS.get(channel);
		if (set == null) return List.of();
		return set.stream().filter(b -> b != this && !b.isRemoved() && b.getLevel() != null).toList();
	}

	/** Mesma dimensão não precisa de upgrade; dimensões diferentes exigem as duas pontas melhoradas. */
	private boolean canReach(QuantumBridgeBlockEntity other) {
		return other.getLevel() == level || (upgraded && other.upgraded);
	}

	public void setChannel(int newChannel) {
		if (level == null || level.isClientSide()) return;
		List<QuantumBridgeBlockEntity> affected = new java.util.ArrayList<>(mates());
		unregister();
		channel = newChannel;
		setChanged();
		register();
		affected.addAll(mates());
		invalidate(level, worldPosition);
		affected.forEach(b -> invalidate(b.getLevel(), b.getBlockPos()));
	}

	public void applyUpgrade() {
		if (upgraded || level == null) return;
		upgraded = true;
		setChanged();
		if (level instanceof ServerLevel sl) setForced(sl, true);
		mates().forEach(b -> invalidate(b.getLevel(), b.getBlockPos()));
	}

	private void register() {
		if (channel != 0) Bridge.CHANNELS.computeIfAbsent(channel, c -> ConcurrentHashMap.newKeySet()).add(this);
	}

	private void unregister() {
		Set<QuantumBridgeBlockEntity> set = Bridge.CHANNELS.get(channel);
		if (set != null) set.remove(this);
	}

	public void serverTick() {
		if (level.getGameTime() % 20 != Math.abs(worldPosition.hashCode()) % 20) return;
		register();
		if (upgraded && !forced && level instanceof ServerLevel sl) setForced(sl, true);

		Set<IInventoryConnector> set = new HashSet<>();
		for (BlockPos p : InventoryCableNetwork.getNetwork(level).getNetworkNodes(worldPosition)) {
			if (!level.isLoaded(p)) continue;
			if (level.getBlockEntity(p) instanceof IInventoryConnector c && !(c instanceof QuantumBridgeBlockEntity)) set.add(c);
		}
		if (channel != 0) {
			for (QuantumBridgeBlockEntity mate : mates()) {
				if (canReach(mate)) set.add(mate);
			}
		}
		connected = set;
	}

	/** Pontes do mesmo canal na mesma dimensão, para unir os cabos (terminais e Crafters). */
	public List<BlockPos> sameLevelMates() {
		return mates().stream().filter(b -> b.getLevel() == level).map(BlockEntity::getBlockPos).toList();
	}

	/** Mantém a área em volta carregada (3x3 chunks), para o upgrade funcionar sem ninguém por perto. */
	private void setForced(ServerLevel sl, boolean on) {
		int cx = worldPosition.getX() >> 4, cz = worldPosition.getZ() >> 4;
		for (int dx = -1; dx <= 1; dx++) {
			for (int dz = -1; dz <= 1; dz++) {
				if (on || !otherUpgradedNear(sl, cx + dx, cz + dz)) sl.setChunkForced(cx + dx, cz + dz, on);
			}
		}
		forced = on;
	}

	/** Outra ponte melhorada perto? Então esse chunk continua carregado. */
	private boolean otherUpgradedNear(ServerLevel sl, int fx, int fz) {
		for (int x = fx - 1; x <= fx + 1; x++) {
			for (int z = fz - 1; z <= fz + 1; z++) {
				var chunk = sl.getChunkSource().getChunkNow(x, z);
				if (chunk == null) continue;
				for (BlockEntity be : chunk.getBlockEntities().values()) {
					if (be != this && be instanceof QuantumBridgeBlockEntity b && b.upgraded && !b.isRemoved()) return true;
				}
			}
		}
		return false;
	}

	/** Avisa o Tom's Storage que a rede dessa posição mudou. */
	public static void invalidate(Level level, BlockPos pos) {
		if (level == null || level.isClientSide()) return;
		InventoryCableNetwork network = InventoryCableNetwork.getNetwork(level);
		network.markNodeInvalid(pos);
		for (Direction d : Direction.values()) network.markNodeInvalid(pos.relative(d));
	}

	// --- IInventoryConnector: sem inventário próprio, só repassa os conectores ---
	@Override
	public IInventoryAccess getMergedHandler() { return null; } // nunca usado: hasConnectedInventories() é falso

	@Override
	public Collection<IInventoryAccess> getConnectedInventories() { return Collections.emptySet(); }

	@Override
	public Collection<IInventoryConnector> getConnectedConnectors() { return connected; }

	@Override
	public boolean hasConnectedInventories() { return false; }

	@Override
	protected void saveAdditional(ValueOutput out) {
		super.saveAdditional(out);
		out.putInt("channel", channel);
		out.putBoolean("upgraded", upgraded);
	}

	@Override
	protected void loadAdditional(ValueInput in) {
		super.loadAdditional(in);
		channel = in.getIntOr("channel", 0);
		upgraded = in.getBooleanOr("upgraded", false);
	}

	@Override
	public void setRemoved() {
		super.setRemoved();
		unregister();
	}

	@Override
	public void preRemoveSideEffects(BlockPos pos, BlockState state) {
		if (level == null || level.isClientSide()) return;
		List<QuantumBridgeBlockEntity> old = mates();
		unregister();
		invalidate(level, pos);
		old.forEach(b -> invalidate(b.getLevel(), b.getBlockPos()));
		if (upgraded) {
			if (level instanceof ServerLevel sl && forced) setForced(sl, false);
			Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, new ItemStack(Bridge.UPGRADE));
		}
	}
}
