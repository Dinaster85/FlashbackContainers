package me.dinaster85.flashbackcontainers.mixin;

import me.dinaster85.flashbackcontainers.PhantomContainerRenderer;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractContainerScreen.class)
public class MixinAbstractContainerScreen {

    @Inject(method = "updateSlotWidgets", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/inventory/AbstractContainerScreen;setSlotWidgets(Ljava/util/List;)V", shift = At.Shift.BEFORE), cancellable = true, require = 1)
    private void hideTooltip(CallbackInfo ci) {
        if (PhantomContainerRenderer.isRendering() && !PhantomContainerRenderer.isTooltipShown()) ci.cancel();
    }
}
