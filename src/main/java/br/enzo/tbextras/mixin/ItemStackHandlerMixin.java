package br.enzo.tbextras.mixin;

import br.enzo.tbextras.stack.BigStackHandler;
import br.enzo.tbextras.stack.Stacks;
import com.tiviacz.travelersbackpack.inventory.BackpackWrapper;
import com.tiviacz.travelersbackpack.inventory.handler.ItemStackHandler;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemStackHandler.class)
public class ItemStackHandlerMixin implements BigStackHandler {
	@Unique
	private BackpackWrapper tbextras$owner;

	@Override
	public void tbextras$setOwner(BackpackWrapper owner) {
		this.tbextras$owner = owner;
	}

	@Override
	public BackpackWrapper tbextras$getOwner() {
		return this.tbextras$owner;
	}

	@Inject(method = "getStackLimit", at = @At("HEAD"), cancellable = true)
	private void tbextras$limit(int slot, ItemStack stack, CallbackInfoReturnable<Integer> cir) {
		if (tbextras$owner != null) {
			cir.setReturnValue(Stacks.limit(Stacks.multiplier(tbextras$owner), stack));
		}
	}
}
