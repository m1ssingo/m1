package dev.m1ssing0.packclient;

import java.util.ArrayList;
import java.util.List;

import net.irisshaders.iris.api.v0.IrisApi;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;
import org.joml.Vector4f;

@EventBusSubscriber(modid = "m1packclient", value = Dist.CLIENT)
public final class NetworkAnalyzerLabels {
    private static final float WORLD_TEXT_SCALE = 0.027f;
    private static final List<Label> LABELS = new ArrayList<>();
    private static final Matrix4f VIEW_PROJECTION = new Matrix4f();
    private static boolean capture;
    private static float verticalScale;

    private NetworkAnalyzerLabels() {}

    @SubscribeEvent
    public static void newFrame(RenderFrameEvent.Pre event) {
        capture = false;
        LABELS.clear();
    }

    public static void begin(RenderLevelStageEvent event) {
        capture = false;
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.screen != null || minecraft.options.hideGui || !ModList.get().isLoaded("iris")) return;

        IrisApi iris = IrisApi.getInstance();
        if (!iris.isShaderPackInUse() || iris.isRenderingShadowPass()) return;

        VIEW_PROJECTION.set(event.getProjectionMatrix()).mul(event.getModelViewMatrix());
        verticalScale = event.getProjectionMatrix().m11() * WORLD_TEXT_SCALE * 0.5f;
        capture = true;
    }

    public static boolean captureLabel(String text, int color, Vec3 position) {
        if (!capture) return false;

        Vector4f clip = VIEW_PROJECTION.transform(new Vector4f((float) position.x, (float) position.y,
            (float) position.z, 1.0f));
        float w = clip.w;
        if (w > 0.0f && Math.abs(clip.x) <= w && Math.abs(clip.y) <= w && Math.abs(clip.z) <= w) {
            LABELS.add(new Label(text, color, clip.x / w, clip.y / w, verticalScale / w));
        }
        return true;
    }

    @SubscribeEvent
    public static void draw(RenderGuiEvent.Post event) {
        if (LABELS.isEmpty() || Minecraft.getInstance().screen != null) return;

        GuiGraphics graphics = event.getGuiGraphics();
        Font font = Minecraft.getInstance().font;
        int width = graphics.guiWidth();
        int height = graphics.guiHeight();
        var pose = graphics.pose();
        for (Label label : LABELS) {
            float scale = Math.clamp(label.scale() * height, 0.65f, 1.5f);
            pose.pushPose();
            pose.translate((label.x() + 1.0f) * width / 2, (1.0f - label.y()) * height / 2, 0);
            pose.scale(scale, scale, 1);
            graphics.drawString(font, label.text(), -font.width(label.text()) / 2.0f, -font.lineHeight / 2.0f,
                label.color(), true);
            pose.popPose();
        }
    }

    private record Label(String text, int color, float x, float y, float scale) {}
}
