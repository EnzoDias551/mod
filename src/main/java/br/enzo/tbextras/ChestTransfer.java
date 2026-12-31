package br.enzo.tbextras;

import java.util.HashSet;
import java.util.Set;

import br.enzo.tbextras.upgrade.DepositUpgrade;
import br.enzo.tbextras.upgrade.RestockUpgrade;
import com.tiviacz.travelersbackpack.attachment.AttachmentUtils;
import com.tiviacz.travelersbackpack.blockentity.BackpackBlockEntity;
import com.tiviacz.travelersbackpack.inventory.BackpackWrapper;
import com.tiviacz.travelersbackpack.inventory.handler.ItemStackHandler;
import com.tiviacz.travelersbackpack.util.InventoryHelper;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.transfer.v1.item.ItemStorage;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageView;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Prediction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;

/** Agachado, mão principal vazia, clique direito num baú: deposita e/ou reabastece. */
public final class ChestTransfer {
	public static void init() {
		UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
			if (hand != InteractionHand.MAIN_HAND || player.isSpectator() || !player.isShiftKeyDown()
					|| !player.getMainHandItem().isEmpty() || !AttachmentUtils.isWearingBackpack(player)) {
				return InteractionResult.PASS;
			}
			BlockEntity be = level.getBlockEntity(hit.getBlockPos());
			if (be == null || be instanceof BackpackBlockEntity) return InteractionResult.PASS;
			if (be instanceof BaseContainerBlockEntity container && !container.canOpen(player)) return InteractionResult.PASS;

			BackpackWrapper wrapper = AttachmentUtils.getBackpackWrapper(player);
			if (wrapper == null) return InteractionResult.PASS;
			DepositUpgrade deposit = wrapper.getUpgradeManager().getUpgrade(DepositUpgrade.class)
					.filter(u -> u.isEnabled(u)).orElse(null);
			RestockUpgrade restock = wrapper.getUpgradeManager().getUpgrade(RestockUpgrade.class)
					.filter(u -> u.isEnabled(u)).orElse(null);
			if (deposit == null && restock == null) return InteractionResult.PASS;

			// no cliente só cancelamos a abertura do baú; o servidor faz a transferência
			if (level.isClientSide()) return InteractionResult.SUCCESS;

			Storage<ItemVariant> chest = ItemStorage.SIDED.find(level, hit.getBlockPos(), null);
			if (chest == null) return InteractionResult.PASS;

			wrapper.loadAdditionally(BackpackWrapper.STORAGE_ID);
			ItemStackHandler storage = wrapper.getStorageForInputOutput();

			// calculado antes de mover, para não devolver ao baú/mochila o que acabou de sair
			Set<Item> inChest = new HashSet<>();
			for (StorageView<ItemVariant> view : chest) {
				if (!view.isResourceBlank() && view.getAmount() > 0) inChest.add(view.getResource().getItem());
			}
			Set<Item> inBackpack = new HashSet<>();
			for (int i = 0; i < storage.getSlots(); i++) {
				ItemStack stack = storage.getStackInSlot(i);
				if (!stack.isEmpty()) inBackpack.add(stack.getItem());
			}

			long deposited = deposit == null ? 0 : deposit(player, deposit, storage, chest, inChest);
			long restocked = restock == null ? 0 : restock(player, restock, storage, chest, inBackpack);
			player.sendOverlayMessage(Component.translatable("message.tbextras.transfer", deposited, restocked));
			return InteractionResult.SUCCESS;
		});
	}

	/** Se sobrar algo, vai para o jogador (ou cai no chão): nada some nem duplica. */
	private static void giveBack(Player player, ItemStack rest) {
		if (!rest.isEmpty() && !player.addItem(rest)) player.drop(rest, false, Prediction.SERVER_ONLY);
	}

	/** Filtro vazio = só os itens que o baú já tem. */
	private static long deposit(Player player, DepositUpgrade upgrade, ItemStackHandler storage, Storage<ItemVariant> chest, Set<Item> inChest) {
		long total = 0;
		for (int i = 0; i < storage.getSlots(); i++) {
			// cada extração traz no máximo uma pilha normal; repete enquanto o baú aceitar
			while (true) {
				ItemStack stack = storage.getStackInSlot(i);
				if (stack.isEmpty()) break;
				if (upgrade.isFilterEmpty() ? !inChest.contains(stack.getItem()) : !upgrade.isListed(stack)) break;

				// extrai da mochila primeiro (espaços travados devolvem vazio)
				ItemStack taken = storage.extractItem(i, stack.getMaxStackSize(), false);
				if (taken.isEmpty()) break;
				long moved;
				try (Transaction tx = Transaction.openOuter()) {
					moved = chest.insert(ItemVariant.of(taken), taken.getCount(), tx);
					tx.commit();
				}
				total += moved;
				if (moved < taken.getCount()) {
					ItemStack rest = taken.copyWithCount(taken.getCount() - (int) moved);
					rest = storage.insertItem(i, rest, false);
					giveBack(player, InventoryHelper.insertItemStacked(storage, rest, false));
					break;
				}
			}
		}
		return total;
	}

	/** Filtro vazio = só os itens que a mochila já tem. */
	private static long restock(Player player, RestockUpgrade upgrade, ItemStackHandler storage, Storage<ItemVariant> chest, Set<Item> inBackpack) {
		long total = 0;
		for (StorageView<ItemVariant> view : chest) {
			if (view.isResourceBlank() || view.getAmount() <= 0) continue;
			ItemVariant variant = view.getResource();
			ItemStack sample = variant.toStack(1);
			if (upgrade.isFilterEmpty() ? !inBackpack.contains(sample.getItem()) : !upgrade.isListed(sample)) continue;

			long left = view.getAmount();
			while (left > 0) {
				int batch = (int) Math.min(left, sample.getMaxStackSize());
				int fits = batch - InventoryHelper.insertItemStacked(storage, variant.toStack(batch), true).getCount();
				if (fits <= 0) break;
				try (Transaction tx = Transaction.openOuter()) {
					int got = (int) view.extract(variant, fits, tx);
					if (got <= 0) break;
					ItemStack rest = InventoryHelper.insertItemStacked(storage, variant.toStack(got), false);
					tx.commit();
					giveBack(player, rest);
					left -= got;
					total += got;
				}
			}
		}
		return total;
	}
}
