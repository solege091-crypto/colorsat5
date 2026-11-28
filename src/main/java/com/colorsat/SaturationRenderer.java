package com.colorsat;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import com.colorsat.mixin.PostEffectProcessorAccessor;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gl.GlUniform;
import net.minecraft.client.gl.PostEffectPass;
import net.minecraft.client.gl.PostEffectProcessor;
import net.minecraft.util.Identifier;

public class SaturationRenderer {
    private static PostEffectProcessor processor;
    private static int lastW = -1, lastH = -1;
    private static boolean failed = false;

    public static void render(float tickDelta) {
        SatConfig cfg = SatConfig.get();
        if (!cfg.enabled || failed || Math.abs(cfg.saturation - 1.0f) < 0.001f) return;

        MinecraftClient mc = MinecraftClient.getInstance();
        Framebuffer fb = mc.getFramebuffer();
        try {
            if (processor == null) {
                processor = new PostEffectProcessor(mc.getTextureManager(), mc.getResourceManager(), fb,
                        new Identifier("colorsat", "shaders/post/saturation.json"));
                lastW = -1;
            }
            if (lastW != fb.textureWidth || lastH != fb.textureHeight) {
                processor.setupDimensions(fb.textureWidth, fb.textureHeight);
                lastW = fb.textureWidth;
                lastH = fb.textureHeight;
            }
            for (PostEffectPass pass : ((PostEffectProcessorAccessor) processor).colorsat$getPasses()) {
                GlUniform u = pass.getProgram().getUniformByName("Saturation");
                if (u != null) u.set(cfg.saturation);
            }

            RenderSystem.disableBlend();
            RenderSystem.disableDepthTest();
            RenderSystem.resetTextureMatrix();
            processor.render(tickDelta);
            fb.beginWrite(true);
            RenderSystem.enableDepthTest();
            RenderSystem.depthMask(true);
        } catch (Exception e) {
            ColorSatClient.LOGGER.error("Saturation shader yüklenemedi, efekt kapatıldı", e);
            failed = true;
            reset();
        }
    }

    public static void reset() {
        if (processor != null) {
            processor.close();
            processor = null;
        }
        lastW = lastH = -1;
    }

    public static void retry() { failed = false; }
}
