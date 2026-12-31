package br.enzo.tbextras.stack;

import br.enzo.tbextras.TbExtras;
import com.mojang.serialization.Codec;
import com.tiviacz.travelersbackpack.init.ModDataComponents;
import com.tiviacz.travelersbackpack.inventory.BackpackWrapper;
import com.tiviacz.travelersbackpack.inventory.handler.ItemStackHandler;
import com.tiviacz.travelersbackpack.util.ContainerContentsHelper;
import net.minecraft.core.NonNullList;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;

/** Regras das pilhas grandes. */
public final class Stacks {
	/** Teto do upgrade infinito: 1 bilhão por espaço (sem estourar o int). */
	public static final int CAP = 1_000_000_000;

	/**
	 * O Minecraft não salva pilhas maiores que o normal. Guardamos 1 item + a quantidade real
	 * neste componente, e desfazemos ao carregar.
	 */
	public static final DataComponentType<Integer> REAL_COUNT = Registry.register(
			BuiltInRegistries.DATA_COMPONENT_TYPE, Identifier.fromNamespaceAndPath(TbExtras.ID, "count"),
			DataComponentType.<Integer>builder().persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT).build());

	public static void init() {
	}

	public static ItemStack encode(ItemStack stack) {
		if (stack.isEmpty() || stack.getCount() <= stack.getMaxStackSize()) return stack;
		ItemStack saved = stack.copyWithCount(1);
		saved.set(REAL_COUNT, stack.getCount());
		return saved;
	}

	public static ItemStack decode(ItemStack stack) {
		Integer count = stack.isEmpty() ? null : stack.get(REAL_COUNT);
		if (count == null) return stack;
		ItemStack real = stack.copyWithCount(count);
		real.remove(REAL_COUNT);
		return real;
	}

	public static int limit(int multiplier, ItemStack stack) {
		int max = stack.getMaxStackSize();
		if (max <= 1 || multiplier <= 1) return max; // itens não empilháveis continuam 1
		return (int) Math.min((long) max * multiplier, CAP);
	}

	public static int multiplier(BackpackWrapper wrapper) {
		return multiplier(wrapper, -1);
	}

	/** Maior multiplicador entre os upgrades da mochila, ignorando um espaço. */
	public static int multiplier(BackpackWrapper wrapper, int skipSlot) {
		int best = 1;
		ItemStackHandler handler = wrapper.getUpgrades();
		if (handler != null) {
			for (int i = 0; i < handler.getSlots(); i++) {
				if (i != skipSlot) best = Math.max(best, of(handler.getStackInSlot(i)));
			}
			return best;
		}
		ItemContainerContents contents = wrapper.getBackpackStack()
				.getOrDefault(ModDataComponents.UPGRADES, ItemContainerContents.EMPTY);
		NonNullList<ItemStack> items = ContainerContentsHelper.getItems(contents, 0);
		for (ItemStack item : items) best = Math.max(best, of(item));
		return best;
	}

	private static int of(ItemStack stack) {
		return stack.getItem() instanceof StackUpgradeItem upgrade ? upgrade.multiplier() : 1;
	}

	/** Pode tirar o upgrade do espaço sem sobrar pilha acima do novo limite? */
	public static boolean canRemove(BackpackWrapper wrapper, int slot) {
		ItemStackHandler upgrades = wrapper.getUpgrades();
		if (upgrades == null || slot < 0 || slot >= upgrades.getSlots()
				|| !(upgrades.getStackInSlot(slot).getItem() instanceof StackUpgradeItem)) {
			return true;
		}
		int remaining = multiplier(wrapper, slot);
		wrapper.loadAdditionally(BackpackWrapper.STORAGE_ID);
		ItemStackHandler storage = wrapper.getStorage();
		for (int i = 0; i < storage.getSlots(); i++) {
			ItemStack stack = storage.getStackInSlot(i);
			if (stack.getCount() > limit(remaining, stack)) return false;
		}
		return true;
	}
}
