package br.enzo.wirelessplus.craft;

import net.minecraft.core.BlockPos;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * Guarda 9 Padrões. De propósito NÃO é um Container, para o Inventory Connector
 * não tratar os padrões como itens do estoque.
 */
public class AutoCrafterBlockEntity extends BlockEntity {
	public static final int SLOTS = 9;
	private final ItemStack[] patterns = new ItemStack[SLOTS];
	private Job job;

	public AutoCrafterBlockEntity(BlockPos pos, BlockState state) {
		super(AutoCraft.CRAFTER_BE, pos, state);
		for (int i = 0; i < SLOTS; i++) patterns[i] = ItemStack.EMPTY;
	}

	public ItemStack pattern(int i) { return patterns[i]; }

	public void setPattern(int i, ItemStack stack) {
		patterns[i] = stack;
		setChanged();
	}

	public Job job() { return job; }
	public void setJob(Job job) { this.job = job; }

	public void serverTick() {
		if (job == null || level.getGameTime() % 5 != 0) return;
		if (job.tick(level, worldPosition)) job = null;
	}

	@Override
	protected void saveAdditional(ValueOutput out) {
		super.saveAdditional(out);
		for (int i = 0; i < SLOTS; i++) {
			if (!patterns[i].isEmpty()) out.store("pattern" + i, ItemStack.CODEC, patterns[i]);
		}
	}

	@Override
	protected void loadAdditional(ValueInput in) {
		super.loadAdditional(in);
		for (int i = 0; i < SLOTS; i++) patterns[i] = in.read("pattern" + i, ItemStack.CODEC).orElse(ItemStack.EMPTY);
	}

	@Override
	public void preRemoveSideEffects(BlockPos pos, BlockState state) {
		for (int i = 0; i < SLOTS; i++) {
			if (!patterns[i].isEmpty()) Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), patterns[i]);
			patterns[i] = ItemStack.EMPTY;
		}
	}
}
