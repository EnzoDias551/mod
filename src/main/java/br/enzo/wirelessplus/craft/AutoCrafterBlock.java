package br.enzo.wirelessplus.craft;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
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
import com.tom.storagemod.inventory.InventoryCableNetwork;

public class AutoCrafterBlock extends Block implements EntityBlock, IInventoryCable {

	public AutoCrafterBlock(Properties properties) {
		super(properties);
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new AutoCrafterBlockEntity(pos, state);
	}

	@Override
	public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
		if (level.isClientSide()) return null;
		return (l, p, s, be) -> {
			if (be instanceof AutoCrafterBlockEntity crafter) crafter.serverTick();
		};
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
		if (!level.isClientSide() && level.getBlockEntity(pos) instanceof AutoCrafterBlockEntity crafter) {
			CrafterMenu.open(player, crafter);
		}
		return InteractionResult.SUCCESS;
	}

	// avisa a rede de cabos que algo mudou
	private static void refresh(Level level, BlockPos pos) {
		InventoryCableNetwork network = InventoryCableNetwork.getNetwork(level);
		network.markNodeInvalid(pos);
		for (Direction d : Direction.values()) network.markNodeInvalid(pos.relative(d));
	}

	@Override
	protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
		super.onPlace(state, level, pos, oldState, movedByPiston);
		if (!level.isClientSide()) refresh(level, pos);
	}

	@Override
	public void destroy(LevelAccessor level, BlockPos pos, BlockState state) {
		if (level instanceof Level l && !l.isClientSide()) refresh(l, pos);
	}
}
