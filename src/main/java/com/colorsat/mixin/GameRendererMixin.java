package com.colorsat.mixin;

import com.colorsat.SaturationRenderer;
import net.minecraft.client.render.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
    // Dünya + el çizildikten sonra, HUD/menüler çizilmeden önce uygulanır.
    @Inject(method = "render",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/render/WorldRenderer;drawEntityOutlinesFramebuffer()V",
                    shift = At.Shift.AFTER))
    private void colorsat$afterWorld(float tickDelta, long startTime, boolean tick, CallbackInfo ci) {
        SaturationRenderer.render(tickDelta);
    }
}
