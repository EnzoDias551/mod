package br.enzo.tbextras.mixin;

import br.enzo.tbextras.stack.Stacks;
import com.tiviacz.travelersbackpack.util.ContainerContentsHelper;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ContainerContentsHelper.class)
public class ContainerContentsHelperMixin {
	@Inject(method = "getItems", at = @At("RETURN"))
	private static void tbextras$decode(CallbackInfoReturnable<NonNullList<ItemStack>> cir) {
		NonNullList<ItemStack> items = cir.getReturnValue();
		for (int i = 0; i < items.size(); i++) items.set(i, Stacks.decode(items.get(i)));
	}

	@ModifyVariable(method = "updateStack", at = @At("HEAD"), argsOnly = true)
	private static ItemStack tbextras$encode(ItemStack stack) {
		return Stacks.encode(stack);
	}
}
