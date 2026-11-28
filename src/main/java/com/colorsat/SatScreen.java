package com.colorsat;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;

public class SatScreen extends Screen {
    public SatScreen() {
        super(Text.literal("Renk Doygunluğu"));
    }

    private Text toggleLabel() {
        return Text.literal("Efekt: " + (SatConfig.get().enabled ? "AÇIK" : "KAPALI"));
    }

    @Override
    protected void init() {
        int cx = width / 2;
        int y = height / 2 - 40;

        addDrawableChild(ButtonWidget.builder(toggleLabel(), b -> {
            SatConfig.get().enabled = !SatConfig.get().enabled;
            SaturationRenderer.retry();
            b.setMessage(toggleLabel());
        }).dimensions(cx - 100, y, 200, 20).build());

        addDrawableChild(new SatSlider(cx - 100, y + 26, 200, 20));

        addDrawableChild(ButtonWidget.builder(Text.literal("Sıfırla (%100)"), b -> {
            SatConfig.get().saturation = 1.0f;
            clearAndInit();
        }).dimensions(cx - 100, y + 52, 200, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Bitti"), b -> close())
                .dimensions(cx - 100, y + 78, 200, 20).build());
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        // Arka planı karartmıyoruz ki değişikliği canlı görebilesin.
        int cx = width / 2;
        int top = height / 2 - 70;
        ctx.fill(cx - 110, top, cx + 110, top + 180, 0x99000000);
        ctx.drawCenteredTextWithShadow(textRenderer, title, cx, top + 8, 0xFFFFFF);
        super.render(ctx, mouseX, mouseY, delta);
    }

    @Override
    public void removed() {
        SatConfig.save();
    }

    private static class SatSlider extends SliderWidget {
        SatSlider(int x, int y, int w, int h) {
            super(x, y, w, h, Text.empty(), SatConfig.get().saturation / 2.0);
            updateMessage();
        }

        @Override
        protected void updateMessage() {
            setMessage(Text.literal("Doygunluk: %" + Math.round(value * 200)));
        }

        @Override
        protected void applyValue() {
            SatConfig.get().saturation = (float) (value * 2.0);
        }
    }
}
