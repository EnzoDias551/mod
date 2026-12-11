package br.enzo.wirelessplus.bridge;

import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

/**
 * Define o canal das pontes. Clique numa ponte: se o Vinculador não tem canal, ele copia o da ponte
 * (ou cria um novo); se já tem, grava na ponte. Agachado + clique numa ponte remove o canal dela.
 * Agachado + clique no ar esquece o canal guardado.
 */
public class QuantumLinkerItem extends Item {

	public QuantumLinkerItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		if (player.isSecondaryUseActive()) {
			ItemStack stack = player.getItemInHand(hand);
			if (stack.get(Bridge.CHANNEL) != null) {
				stack.remove(Bridge.CHANNEL);
				if (!level.isClientSide()) player.sendOverlayMessage(Component.literal("Canal esquecido"));
				return InteractionResult.SUCCESS;
			}
		}
		return InteractionResult.PASS;
	}

	@Override
	public InteractionResult useOn(UseOnContext c) {
		Level level = c.getLevel();
		if (!(level.getBlockState(c.getClickedPos()).getBlock() instanceof QuantumBridgeBlock)) return InteractionResult.PASS;
		if (level.isClientSide()) return InteractionResult.SUCCESS;
		Player player = c.getPlayer();
		if (player == null || !(level.getBlockEntity(c.getClickedPos()) instanceof QuantumBridgeBlockEntity bridge)) return InteractionResult.PASS;
		ItemStack stack = c.getItemInHand();

		if (player.isSecondaryUseActive()) {
			bridge.setChannel(0);
			player.sendOverlayMessage(Component.literal("Ponte sem canal"));
			return InteractionResult.SUCCESS;
		}
		Integer saved = stack.get(Bridge.CHANNEL);
		if (saved == null) {
			int channel = bridge.channel() != 0 ? bridge.channel() : 1 + level.getRandom().nextInt(Integer.MAX_VALUE - 1);
			bridge.setChannel(channel);
			stack.set(Bridge.CHANNEL, channel);
			player.sendOverlayMessage(Component.literal("Canal " + Integer.toHexString(channel).toUpperCase()
					+ " guardado. Clique nas outras pontes"));
		} else {
			bridge.setChannel(saved);
			player.sendOverlayMessage(Component.literal("Ponte no canal " + Integer.toHexString(saved).toUpperCase()));
		}
		return InteractionResult.SUCCESS;
	}
}
