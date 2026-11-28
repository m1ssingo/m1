package dev.m1ssing0.packclient.mixin;

import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(CreativeModeInventoryScreen.class)
abstract class CreativeScrollbarMixin {
    @ModifyArg(method = "renderBg", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/client/gui/GuiGraphics;blitSprite(Lnet/minecraft/resources/ResourceLocation;IIII)V"),
        index = 0)
    private ResourceLocation m1$useVanillaTheme(ResourceLocation sprite) {
        if (CreativeModeInventoryScreen.class.equals(getClass()) && sprite.getNamespace().equals("minecraft")
            && (sprite.getPath().equals("container/creative_inventory/scroller")
                || sprite.getPath().equals("container/creative_inventory/scroller_disabled"))) {
            return ResourceLocation.fromNamespaceAndPath("m1packclient", "vanilla/" + sprite.getPath());
        }
        return sprite;
    }
}
