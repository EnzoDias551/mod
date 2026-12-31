package br.enzo.tbextras.mixin;

import br.enzo.tbextras.stack.Stacks;
import com.tiviacz.travelersbackpack.common.ServerActions;
import com.tiviacz.travelersbackpack.inventory.menu.BackpackBaseMenu;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerActions.class)
public class ServerActionsMixin {
	@Inject(method = "removeBackpackUpgrade", at = @At("HEAD"), cancellable = true)
	private static void tbextras$keep(ServerPlayer player, int slot, CallbackInfo ci) {
		if (player.containerMenu instanceof BackpackBaseMenu menu && !Stacks.canRemove(menu.getWrapper(), slot)) {
			player.sendOverlayMessage(Component.translatable("message.tbextras.stack_in_use"));
			ci.cancel();
		}
	}
}
