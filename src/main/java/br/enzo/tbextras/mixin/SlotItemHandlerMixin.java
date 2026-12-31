package br.enzo.tbextras.mixin;

import br.enzo.tbextras.stack.BigStackHandler;
import br.enzo.tbextras.stack.Stacks;
import com.tiviacz.travelersbackpack.inventory.BackpackWrapper;
import com.tiviacz.travelersbackpack.inventory.menu.slot.SlotItemHandler;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SlotItemHandler.class)
public class SlotItemHandlerMixin {
	@Inject(method = "getMaxStackSize(Lnet/minecraft/world/item/ItemStack;)I", at = @At("HEAD"), cancellable = true)
	private void tbextras$max(ItemStack stack, CallbackInfoReturnable<Integer> cir) {
		Object handler = ((SlotItemHandler) (Object) this).getItemHandler();
		BackpackWrapper owner = ((BigStackHandler) handler).tbextras$getOwner();
		if (owner != null) {
			cir.setReturnValue(Stacks.limit(Stacks.multiplier(owner), stack));
		}
	}
}
