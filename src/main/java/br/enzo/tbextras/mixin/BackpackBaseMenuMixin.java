package br.enzo.tbextras.mixin;

import br.enzo.tbextras.stack.BigStackHandler;
import com.tiviacz.travelersbackpack.inventory.menu.BackpackBaseMenu;
import com.tiviacz.travelersbackpack.inventory.menu.slot.SlotItemHandler;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Impede que uma pilha gigante vá inteira para o cursor ou para o inventário do jogador. */
@Mixin(BackpackBaseMenu.class)
public class BackpackBaseMenuMixin {
	@Inject(method = "doClick", at = @At("HEAD"), cancellable = true)
	private void tbextras$guard(int slotId, int button, ContainerInput input, Player player, CallbackInfo ci) {
		AbstractContainerMenu menu = (AbstractContainerMenu) (Object) this;
		if (slotId < 0 || slotId >= menu.slots.size()) return;
		Slot slot = menu.slots.get(slotId);
		if (!(slot instanceof SlotItemHandler handled)
				|| ((BigStackHandler) (Object) handled.getItemHandler()).tbextras$getOwner() == null) {
			return;
		}
		ItemStack stack = slot.getItem();
		if (stack.getCount() <= stack.getMaxStackSize()) return;

		ItemStack carried = menu.getCarried();
		boolean swapsWithHotbar = input == ContainerInput.SWAP;
		boolean swapsWithCursor = input == ContainerInput.PICKUP && !carried.isEmpty()
				&& !ItemStack.isSameItemSameComponents(stack, carried);
		if (swapsWithHotbar || swapsWithCursor) ci.cancel();
	}
}
