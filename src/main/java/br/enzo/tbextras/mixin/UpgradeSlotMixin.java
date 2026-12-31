package br.enzo.tbextras.mixin;

import br.enzo.tbextras.stack.Stacks;
import com.tiviacz.travelersbackpack.inventory.menu.slot.SlotItemHandler;
import com.tiviacz.travelersbackpack.inventory.menu.slot.UpgradeLockableSlotItemHandler;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(UpgradeLockableSlotItemHandler.class)
public class UpgradeSlotMixin {
	@Inject(method = "mayPickup", at = @At("HEAD"), cancellable = true)
	private void tbextras$keep(Player player, CallbackInfoReturnable<Boolean> cir) {
		UpgradeLockableSlotItemHandler slot = (UpgradeLockableSlotItemHandler) (Object) this;
		int index = ((SlotItemHandler) (Object) this).getContainerSlot();
		if (!Stacks.canRemove(slot.menu.getWrapper(), index)) cir.setReturnValue(false);
	}
}
