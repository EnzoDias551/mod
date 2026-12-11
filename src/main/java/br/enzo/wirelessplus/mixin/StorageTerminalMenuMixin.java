package br.enzo.wirelessplus.mixin;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.tom.storagemod.block.entity.StorageTerminalBlockEntity;
import com.tom.storagemod.inventory.StoredItemStack;
import com.tom.storagemod.menu.StorageTerminalMenu;
import com.tom.storagemod.util.TerminalSyncManager.SlotAction;

import br.enzo.wirelessplus.craft.AmountMenu;
import br.enzo.wirelessplus.craft.CraftEntries;

@Mixin(StorageTerminalMenu.class)
public class StorageTerminalMenuMixin {
	@Shadow protected StorageTerminalBlockEntity te;
	@Shadow protected Inventory pinv;

	@Inject(method = "onInteract", at = @At("HEAD"), cancellable = true)
	private void wirelessPlus$requestCraft(StoredItemStack clicked, SlotAction action, boolean mod, CallbackInfo ci) {
		if (te == null || clicked == null || action == SlotAction.SPACE_CLICK) return;
		if (!CraftEntries.isCraft(clicked.getStack())) return;
		// com item no cursor, o clique continua guardando o item normalmente
		if (!((AbstractContainerMenu) (Object) this).getCarried().isEmpty()) return;
		AmountMenu.open(pinv.player, te.getLevel(), te.getBlockPos(), clicked.getStack().getItem());
		ci.cancel();
	}
}
