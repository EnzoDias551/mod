package br.enzo.wirelessplus.craft;

import java.util.function.Consumer;

import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

/** Em branco: clique abre a tela de gravar. Gravado: agachado + clique apaga. */
public class PatternItem extends Item {

	public PatternItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (!level.isClientSide()) {
			if (stack.get(AutoCraft.PATTERN_DATA) == null) {
				EncoderMenu.open(player);
			} else if (player.isSecondaryUseActive()) {
				stack.remove(AutoCraft.PATTERN_DATA);
				player.sendOverlayMessage(Component.literal("Padrão apagado"));
			}
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	public Component getName(ItemStack stack) {
		PatternData d = stack.get(AutoCraft.PATTERN_DATA);
		if (d == null) return super.getName(stack);
		return Component.literal("Padrão: ").append(Job.name(d.output()));
	}

	@Override
	public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
			Consumer<Component> tooltip, TooltipFlag flag) {
		PatternData d = stack.get(AutoCraft.PATTERN_DATA);
		if (d == null) {
			tooltip.accept(Component.literal("Clique para gravar uma receita"));
			return;
		}
		tooltip.accept(Component.literal(d.machine() ? "Máquina" : "Bancada"));
		d.totals().forEach((item, n) -> tooltip.accept(Component.literal("- " + n + "x ").append(Job.name(item))));
		tooltip.accept(Component.literal("Produz " + d.count()));
	}
}
