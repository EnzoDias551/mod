package br.enzo.tbextras.upgrade;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.tiviacz.travelersbackpack.inventory.BackpackWrapper;
import com.tiviacz.travelersbackpack.inventory.UpgradeManager;
import com.tiviacz.travelersbackpack.inventory.handler.ItemStackHandler;
import com.tiviacz.travelersbackpack.inventory.upgrades.ITickableUpgrade;
import com.tiviacz.travelersbackpack.util.InventoryHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

/**
 * Compacta 2x2 e 3x3, somente quando a receita tem volta (bloco -> mesmos itens).
 * Filtro vazio = compacta tudo o que der.
 */
public class CompactingUpgrade extends FilteredUpgrade<CompactingUpgrade> implements ITickableUpgrade {
	private static final int TICK_RATE = 20;
	private static final int MAX_CRAFTS_PER_TICK = 16;

	public CompactingUpgrade(UpgradeManager manager, int slot, NonNullList<ItemStack> saved) {
		super(manager, slot, saved, 9, "compacting");
	}

	@Override
	public int getTickRate() {
		return TICK_RATE;
	}

	@Override
	public void tick(Player player, Level level, BlockPos pos, int currentTick) {
		if (level.isClientSide() || getCooldown() == 0 || currentTick % getCooldown() != 0) return;

		BackpackWrapper wrapper = getWrapper();
		wrapper.loadAdditionally(BackpackWrapper.STORAGE_ID);
		compact(level, wrapper);

		if (!hasCooldown() || getCooldown() != TICK_RATE) setCooldown(TICK_RATE);
	}

	private void compact(Level level, BackpackWrapper wrapper) {
		ItemStackHandler storage = wrapper.getStorageForInputOutput();
		int crafts = 0;
		for (int i = 0; i < storage.getSlots() && crafts < MAX_CRAFTS_PER_TICK; i++) {
			ItemStack stack = storage.getStackInSlot(i);
			if (stack.isEmpty() || wrapper.getUnsortableSlots().contains(i)) continue;
			// só itens "puros", para não apagar encantamentos, nomes etc.
			if (!ItemStack.isSameItemSameComponents(stack, new ItemStack(stack.getItem()))) continue;
			if (!isFilterEmpty() && !isListed(stack)) continue;

			ItemStack unit = stack.copyWithCount(1);
			for (int size = 3; size >= 2; size--) {
				ItemStack result = reversibleResult(level, unit, size);
				if (result.isEmpty()) continue;
				while (crafts < MAX_CRAFTS_PER_TICK && craftOnce(wrapper, storage, unit, size * size, result)) crafts++;
				break;
			}
		}
	}

	private static ItemStack craft(Level level, int width, int height, List<ItemStack> grid) {
		CraftingInput input = CraftingInput.of(width, height, grid);
		var recipe = level.getServer().getRecipeManager().getRecipeFor(RecipeType.CRAFTING, input, level);
		if (recipe.isEmpty()) return ItemStack.EMPTY;
		for (ItemStack remainder : recipe.get().value().getRemainingItems(input)) {
			if (!remainder.isEmpty()) return ItemStack.EMPTY;
		}
		return recipe.get().value().assemble(input);
	}

	private static ItemStack reversibleResult(Level level, ItemStack unit, int size) {
		ItemStack result = craft(level, size, size, new ArrayList<>(Collections.nCopies(size * size, unit)));
		if (result.getCount() != 1 || result.getItem() == unit.getItem()) return ItemStack.EMPTY;
		ItemStack back = craft(level, 1, 1, new ArrayList<>(List.of(result.copy())));
		if (back.getItem() != unit.getItem() || back.getCount() != size * size) return ItemStack.EMPTY;
		return result;
	}

	/** Um craft. Se o resultado não couber, desfaz e não perde nada. */
	private boolean craftOnce(BackpackWrapper wrapper, ItemStackHandler storage, ItemStack unit, int needed, ItemStack result) {
		List<Integer> slots = new ArrayList<>();
		int available = 0;
		for (int i = 0; i < storage.getSlots() && available < needed; i++) {
			ItemStack stack = storage.getStackInSlot(i);
			if (wrapper.getUnsortableSlots().contains(i) || !ItemStack.isSameItemSameComponents(stack, unit)) continue;
			slots.add(i);
			available += stack.getCount();
		}
		if (available < needed) return false;

		ItemStackHandler raw = wrapper.getStorage();
		List<ItemStack> before = new ArrayList<>();
		int remaining = needed;
		for (int slot : slots) {
			before.add(raw.getStackInSlot(slot).copy());
			remaining -= raw.extractItem(slot, remaining, false).getCount();
		}
		if (remaining == 0 && InventoryHelper.insertItemStacked(storage, result.copy(), true).isEmpty()) {
			InventoryHelper.insertItemStacked(storage, result.copy(), false);
			return true;
		}
		for (int i = 0; i < slots.size(); i++) raw.setStackInSlot(slots.get(i), before.get(i));
		return false;
	}
}
