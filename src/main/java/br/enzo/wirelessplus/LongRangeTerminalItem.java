package br.enzo.wirelessplus;

import java.util.function.Consumer;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

import com.tom.storagemod.Content;
import com.tom.storagemod.components.WorldPos;
import com.tom.storagemod.item.AdvWirelessTerminalItem;

/** Herda do controle avançado do Tom: agachar + clicar vincula, e a tecla B abre. */
public class LongRangeTerminalItem extends AdvWirelessTerminalItem {
	private final boolean crossDimension;

	public LongRangeTerminalItem(Properties properties, boolean crossDimension) {
		super(properties);
		this.crossDimension = crossDimension;
	}

	public boolean allows(Level playerLevel, Level terminalLevel) {
		return crossDimension || (playerLevel.dimension() == Level.OVERWORLD && terminalLevel.dimension() == Level.OVERWORLD);
	}

	/** Mantém a área do terminal carregada por alguns segundos. */
	public static void keepLoaded(ServerLevel level, WorldPos pos) {
		level.getChunkSource().addTicketWithRadius(TicketType.PORTAL, level.getChunkAt(pos.pos()).getPos(), 3);
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		// agachado: abre a lista de autocrafting da rede vinculada
		WorldPos pos = stack.get(Content.boundPosComponent.get());
		if (player.isSecondaryUseActive() && pos != null) {
			if (!level.isClientSide()) {
				ServerLevel target = level.getServer().getLevel(pos.dim());
				if (target != null && allows(level, target)) {
					keepLoaded(target, pos);
					target.getChunkAt(pos.pos());
					br.enzo.wirelessplus.craft.RequestMenu.open(player, target, pos.pos());
				} else {
					player.sendOverlayMessage(Component.translatable("chat.toms_wireless_plus.overworld_only"));
				}
			}
			return InteractionResult.SUCCESS;
		}
		return openBound(level, player, stack, hand);
	}

	@Override
	public void open(Player player, ItemStack stack) {
		openBound(player.level(), player, stack, InteractionHand.MAIN_HAND);
	}

	private InteractionResult openBound(Level level, Player player, ItemStack stack, InteractionHand hand) {
		WorldPos pos = stack.get(Content.boundPosComponent.get());
		if (pos != null && !level.isClientSide()) {
			ServerLevel target = level.getServer().getLevel(pos.dim());
			if (target == null) return InteractionResult.PASS;
			if (!allows(level, target)) {
				player.sendOverlayMessage(Component.translatable("chat.toms_wireless_plus.overworld_only"));
				return InteractionResult.CONSUME;
			}
			keepLoaded(target, pos);
		}
		return AdvWirelessTerminalItem.activateTerminal(level, stack, player, hand);
	}

	@Override
	public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
			Consumer<Component> tooltip, TooltipFlag flag) {
		tooltip.accept(Component.translatable(crossDimension
				? "tooltip.toms_wireless_plus.dimensional" : "tooltip.toms_wireless_plus.overworld"));
		WorldPos pos = stack.get(Content.boundPosComponent.get());
		if (pos != null) {
			tooltip.accept(Component.translatable("tooltip.toms_storage.adv_wireless_terminal.bound",
					pos.pos().getX(), pos.pos().getY(), pos.pos().getZ(), pos.dim().identifier().toString()));
		}
	}
}
