package br.enzo.wirelessplus.bridge;

import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

import com.tom.storagemod.block.IInventoryCable;
import com.tom.storagemod.util.BlockFace;

/** Age como um cabo comum e, além disso, liga a rede às outras pontes do mesmo canal. */
public class QuantumBridgeBlock extends Block implements EntityBlock, IInventoryCable {

	public QuantumBridgeBlock(Properties properties) {
		super(properties);
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new QuantumBridgeBlockEntity(pos, state);
	}

	@Override
	public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
		if (level.isClientSide()) return null;
		return (l, p, s, be) -> {
			if (be instanceof QuantumBridgeBlockEntity bridge) bridge.serverTick();
		};
	}

	@Override
	public List<BlockFace> nextScan(Level level, BlockState state, BlockPos pos) {
		List<BlockFace> next = IInventoryCable.super.nextScan(level, state, pos);
		if (level.getBlockEntity(pos) instanceof QuantumBridgeBlockEntity be) {
			for (BlockPos mate : be.sameLevelMates()) {
				if (level.isLoaded(mate)) next.add(new BlockFace(mate, null));
			}
		}
		return next;
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
		// com o Vinculador ou o Upgrade na mão, deixa o item agir (senão esta mensagem "consome" o clique)
		var held = player.getMainHandItem().getItem();
		if (held instanceof QuantumLinkerItem || held instanceof DimensionalUpgradeItem) return InteractionResult.PASS;
		if (!level.isClientSide() && level.getBlockEntity(pos) instanceof QuantumBridgeBlockEntity be) {
			String up = be.upgraded() ? "Dimensional (mantém a área carregada)" : "Básica (mesma dimensão)";
			if (be.channel() == 0) {
				player.sendOverlayMessage(Component.literal("Sem canal. Use o Vinculador Quântico. Ponte: " + up));
			} else {
				player.sendOverlayMessage(Component.literal("Canal " + Integer.toHexString(be.channel()).toUpperCase()
						+ " | " + be.mates().size() + " outra(s) ponte(s) carregada(s) | " + up));
			}
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
		super.onPlace(state, level, pos, oldState, movedByPiston);
		QuantumBridgeBlockEntity.invalidate(level, pos);
	}

	@Override
	public void destroy(LevelAccessor level, BlockPos pos, BlockState state) {
		if (level instanceof Level l) QuantumBridgeBlockEntity.invalidate(l, pos);
	}
}
