package br.enzo.tbextras;

import br.enzo.tbextras.upgrade.ToolSwapperUpgrade;
import com.tiviacz.travelersbackpack.attachment.AttachmentUtils;
import com.tiviacz.travelersbackpack.inventory.BackpackWrapper;
import com.tiviacz.travelersbackpack.inventory.handler.ItemStackHandler;
import com.tiviacz.travelersbackpack.inventory.menu.slot.ToolSlotItemHandler;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.core.component.DataComponents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

/** Troca o item da mão pela ferramenta certa, guardada nos espaços de ferramenta da mochila. */
public final class ToolSwap {
	private interface Score {
		float of(ItemStack stack);
	}

	public static void init() {
		AttackBlockCallback.EVENT.register((player, level, hand, pos, direction) -> {
			if (!level.isClientSide() && hand == InteractionHand.MAIN_HAND) {
				BlockState state = level.getBlockState(pos);
				swap(player, stack -> {
					if (state.requiresCorrectToolForDrops() && !stack.isCorrectToolForDrops(state)) return 0;
					float speed = stack.getDestroySpeed(state);
					return speed > 1 ? speed : 0;
				});
			}
			return InteractionResult.PASS;
		});

		AttackEntityCallback.EVENT.register((player, level, hand, entity, hit) -> {
			if (!level.isClientSide() && hand == InteractionHand.MAIN_HAND && entity instanceof LivingEntity) {
				swap(player, stack -> stack.is(ItemTags.SWORDS) ? 2 : stack.is(ItemTags.AXES) ? 1 : 0);
			}
			return InteractionResult.PASS;
		});
	}

	private static void swap(Player player, Score score) {
		if (player.isCreative() || player.isSpectator() || !AttachmentUtils.isWearingBackpack(player)) return;

		// nunca tira um bloco ou comida da mão: só mão vazia, ferramenta ou arma
		ItemStack held = player.getMainHandItem();
		if (!held.isEmpty() && !held.has(DataComponents.TOOL) && !held.has(DataComponents.WEAPON)) return;
		if (!held.isEmpty() && !ToolSlotItemHandler.isValid(held)) return;

		BackpackWrapper wrapper = AttachmentUtils.getBackpackWrapper(player);
		if (wrapper == null) return;
		ToolSwapperUpgrade upgrade = wrapper.getUpgradeManager().getUpgrade(ToolSwapperUpgrade.class)
				.filter(u -> u.isEnabled(u)).orElse(null);
		if (upgrade == null || (!held.isEmpty() && upgrade.isListed(held))) return;

		ItemStackHandler tools = wrapper.getTools();
		int best = -1;
		float bestScore = held.isEmpty() ? 0 : score.of(held);
		for (int i = 0; i < tools.getSlots(); i++) {
			ItemStack tool = tools.getStackInSlot(i);
			if (tool.isEmpty() || upgrade.isListed(tool)) continue;
			float value = score.of(tool);
			if (value > bestScore) {
				best = i;
				bestScore = value;
			}
		}
		if (best < 0) return;

		ItemStack tool = tools.getStackInSlot(best).copy();
		tools.setStackInSlot(best, held.copy());
		player.setItemInHand(InteractionHand.MAIN_HAND, tool);
	}
}
