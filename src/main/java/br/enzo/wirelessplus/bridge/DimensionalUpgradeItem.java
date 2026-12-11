package br.enzo.wirelessplus.bridge;

import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;

/** Clique numa ponte: ela passa a funcionar entre dimensões e a manter a área carregada. */
public class DimensionalUpgradeItem extends Item {

	public DimensionalUpgradeItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult useOn(UseOnContext c) {
		var level = c.getLevel();
		if (!(level.getBlockState(c.getClickedPos()).getBlock() instanceof QuantumBridgeBlock)) return InteractionResult.PASS;
		if (level.isClientSide()) return InteractionResult.SUCCESS;
		Player player = c.getPlayer();
		if (!(level.getBlockEntity(c.getClickedPos()) instanceof QuantumBridgeBlockEntity bridge)) return InteractionResult.PASS;
		if (bridge.upgraded()) {
			if (player != null) player.sendOverlayMessage(Component.literal("Essa ponte já tem o upgrade"));
			return InteractionResult.SUCCESS;
		}
		bridge.applyUpgrade();
		if (player == null || !player.getAbilities().instabuild) c.getItemInHand().shrink(1);
		if (player != null) player.sendOverlayMessage(Component.literal("Ponte dimensional: funciona entre dimensões e mantém a área carregada"));
		return InteractionResult.SUCCESS;
	}
}
