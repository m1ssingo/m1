package dev.m1ssing0.packclient.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.BeaconScreen;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(targets = "net.minecraft.client.gui.screens.inventory.BeaconScreen$BeaconScreenButton")
abstract class BeaconButtonMixin {
    @ModifyArg(method = "renderWidget", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/client/gui/GuiGraphics;blitSprite(Lnet/minecraft/resources/ResourceLocation;IIII)V"),
        index = 0)
    private ResourceLocation m1$useVanillaTheme(ResourceLocation sprite) {
        var screen = Minecraft.getInstance().screen;
        if (screen != null && screen.getClass() == BeaconScreen.class && sprite.getNamespace().equals("minecraft")
            && sprite.getPath().startsWith("container/beacon/button")) {
            return ResourceLocation.fromNamespaceAndPath("m1packclient", "vanilla/" + sprite.getPath());
        }
        return sprite;
    }
}
