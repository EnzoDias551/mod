package br.enzo.tbextras.mixin;

import java.util.List;

import br.enzo.tbextras.stack.Stacks;
import com.tiviacz.travelersbackpack.client.screens.tooltip.BackpackTooltipComponent;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BackpackTooltipComponent.class)
public class TooltipMixin {
	@Inject(method = "loadStorage", at = @At("RETURN"))
	private void tbextras$decode(ItemStack backpack, CallbackInfoReturnable<List<ItemStack>> cir) {
		cir.getReturnValue().replaceAll(Stacks::decode);
	}
}
