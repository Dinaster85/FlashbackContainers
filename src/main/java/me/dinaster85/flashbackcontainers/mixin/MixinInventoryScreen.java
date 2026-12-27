package me.dinaster85.flashbackcontainers.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import me.dinaster85.flashbackcontainers.PhantomContainerRenderer;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(InventoryScreen.class)
public class MixinInventoryScreen {

    // init() swaps to the creative screen if the viewer is in creative
    @WrapOperation(method = "containerTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;hasInfiniteMaterials()Z"), require = 1)
    private boolean neverCreative(LocalPlayer player, Operation<Boolean> original) {
        return !PhantomContainerRenderer.isRendering() && original.call(player);
    }

    // show the player who recorded instead of the viewer, looking at the recorded mouse (or straight ahead)
    @WrapOperation(
        method = "extractBackground",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/social/EntityPortraitWidget;extractEntityInInventoryFollowsMouse(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIIIFFLnet/minecraft/world/entity/Entity;)V"),
        require = 1
    )
    private void showRecordedPlayer(GuiGraphicsExtractor graphics, int x0, int y0, int x1, int y1, float size, float offsetY, Entity entity, Operation<Void> original) {
        if (PhantomContainerRenderer.isRendering()) {
            entity = PhantomContainerRenderer.previewEntity();
            if (entity == null) return;

            if (!PhantomContainerRenderer.isMouseShown()) {
                graphics.mouseX = (x0 + x1) / 2;
                graphics.mouseY = (y0 + y1) / 2;
            }
        }
        original.call(graphics, x0, y0, x1, y1, size, offsetY, entity);
    }
}
