package com.colorsat;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.resource.ResourceManager;
import net.minecraft.resource.ResourceType;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ColorSatClient implements ClientModInitializer {
    public static final Logger LOGGER = LoggerFactory.getLogger("colorsat");

    private static KeyBinding openKey;
    private static KeyBinding toggleKey;

    @Override
    public void onInitializeClient() {
        SatConfig.load();

        openKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "Doygunluk ayar menüsünü aç", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_O, "Color Saturation"));
        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "Doygunluğu aç/kapat", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_J, "Color Saturation"));

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (openKey.wasPressed()) {
                mc.setScreen(new SatScreen());
            }
            while (toggleKey.wasPressed()) {
                SatConfig c = SatConfig.get();
                c.enabled = !c.enabled;
                SaturationRenderer.retry();
                SatConfig.save();
                if (mc.player != null) {
                    mc.player.sendMessage(Text.literal("Doygunluk: " + (c.enabled ? "AÇIK" : "KAPALI")), true);
                }
            }
        });


        ResourceManagerHelper.get(ResourceType.CLIENT_RESOURCES).registerReloadListener(
                new SimpleSynchronousResourceReloadListener() {
                    @Override
                    public Identifier getFabricId() { return new Identifier("colorsat", "reload"); }

                    @Override
                    public void reload(ResourceManager manager) {
                        SaturationRenderer.reset();
                        SaturationRenderer.retry();
                    }
                });
    }
}
