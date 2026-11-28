package dev.m1ssing0.packclient.mixin;

import com.glodblock.github.ae2netanalyser.client.render.NetworkRender;
import com.glodblock.github.glodium.client.render.ColorData;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.m1ssing0.packclient.NetworkAnalyzerLabels;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = NetworkRender.class, remap = false)
abstract class NetworkAnalyzerRenderMixin {
    @Inject(method = "hook", at = @At("HEAD"))
    private static void m1$beginChannelLabels(RenderLevelStageEvent event, CallbackInfo ci) {
        if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_PARTICLES) {
            NetworkAnalyzerLabels.begin(event);
        }
    }

    @Inject(method = "drawInWorldText", at = @At("HEAD"), cancellable = true)
    private void m1$deferChannelLabel(String text, ColorData color, Vec3 position, Vec3 cameraOffset,
                                      Camera camera, PoseStack pose, MultiBufferSource buffers, CallbackInfo ci) {
        // Iris has already composited the world by the time RenderGuiEvent.Post runs.
        if (NetworkAnalyzerLabels.captureLabel(text, color.toARGB(), position.add(cameraOffset))) {
            ci.cancel();
        }
    }
}
