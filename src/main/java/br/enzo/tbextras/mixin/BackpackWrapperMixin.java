package br.enzo.tbextras.mixin;

import java.util.List;

import br.enzo.tbextras.stack.BigStackHandler;
import br.enzo.tbextras.stack.Stacks;
import com.tiviacz.travelersbackpack.inventory.BackpackWrapper;
import com.tiviacz.travelersbackpack.inventory.handler.ItemStackHandler;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BackpackWrapper.class)
public class BackpackWrapperMixin {
	@Shadow
	private ItemStackHandler inventory;

	@Inject(method = "loadStorage", at = @At("RETURN"))
	private void tbextras$mark(CallbackInfo ci) {
		((BigStackHandler) (Object) inventory).tbextras$setOwner((BackpackWrapper) (Object) this);
	}

	@ModifyArg(method = "saveStorage", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/item/component/ItemContainerContents;fromItems(Ljava/util/List;)Lnet/minecraft/world/item/component/ItemContainerContents;"))
	private List<ItemStack> tbextras$encode(List<ItemStack> items) {
		return items.stream().map(Stacks::encode).toList();
	}
}
