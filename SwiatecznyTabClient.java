package com.example.swiatecznytab.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public final class SwiatecznyTabClient implements ClientModInitializer {

    private static boolean lightsEnabled = true;
    private static boolean snowEnabled = true;
    private static boolean onlyWhenTabPressed = false;
    private static KeyBinding toggleAllKey;
    private static KeyBinding openSettingsKey;

    @Override
    public void onInitializeClient() {
        toggleAllKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.swiatecznytab.toggle",
            InputUtil.Type.KEYSYM,
            GLFW.GLFW_KEY_H,
            "category.swiatecznytab"
        ));

        openSettingsKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.swiatecznytab.settings",
            InputUtil.Type.KEYSYM,
            GLFW.GLFW_KEY_PERIOD,
            "category.swiatecznytab"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(this::onClientTick);

        HudElementRegistry.addLast(
            Identifier.fromNamespaceAndPath("swiateczny-tab", "decorations"),
            (graphics, deltaTracker) -> {
                MinecraftClient client = MinecraftClient.getInstance();
                if (client == null || client.player == null) {
                    return;
                }
                if (!lightsEnabled && !snowEnabled) {
                    return;
                }
                if (onlyWhenTabPressed && !client.options.keyPlayerList.isDown()) {
                    return;
                }
                XmasTabRenderer.renderOverlay(graphics, lightsEnabled, snowEnabled);
            }
        );
    }

    private void onClientTick(MinecraftClient client) {
        if (client.player == null) {
            return;
        }
        while (toggleAllKey.wasPressed()) {
            boolean anyOn = lightsEnabled || snowEnabled;
            lightsEnabled = !anyOn;
            snowEnabled = !anyOn;
            client.gui.setOverlayMessage(
                Component.literal("Swiateczny HUD: " + (!anyOn ? "WL." : "WYL.")),
                true
            );
        }
        while (openSettingsKey.wasPressed()) {
            if (client.screen == null) {
                client.setScreen(new XmasSettingsScreen(Component.literal("Ustawienia Swiateczny HUD")));
            }
        }
    }

    private static final class XmasSettingsScreen extends Screen {

        private XmasSettingsScreen(Component title) {
            super(title);
        }

        @Override
        protected void init() {
            int centerX = this.width / 2;
            int centerY = this.height / 2;

            this.addRenderableWidget(Button.builder(
                Component.literal("Lampki: " + (lightsEnabled ? "WL." : "WYL.")),
                btn -> {
                    lightsEnabled = !lightsEnabled;
                    btn.setMessage(Component.literal("Lampki: " + (lightsEnabled ? "WL." : "WYL.")));
                }
            ).bounds(centerX - 110, centerY - 36, 220, 20).build());

            this.addRenderableWidget(Button.builder(
                Component.literal("Snieg: " + (snowEnabled ? "WL." : "WYL.")),
                btn -> {
                    snowEnabled = !snowEnabled;
                    btn.setMessage(Component.literal("Snieg: " + (snowEnabled ? "WL." : "WYL.")));
                }
            ).bounds(centerX - 110, centerY - 10, 220, 20).build());

            this.addRenderableWidget(Button.builder(
                Component.literal("Tryb: " + (onlyWhenTabPressed ? "Tylko pod TAB" : "Zawsze na HUD")),
                btn -> {
                    onlyWhenTabPressed = !onlyWhenTabPressed;
                    btn.setMessage(Component.literal("Tryb: " + (onlyWhenTabPressed ? "Tylko pod TAB" : "Zawsze na HUD")));
                }
            ).bounds(centerX - 110, centerY + 16, 220, 20).build());

            this.addRenderableWidget(Button.builder(
                Component.literal("Gotowe"),
                btn -> this.onClose()
            ).bounds(centerX - 60, centerY + 46, 120, 20).build());
        }

        @Override
        public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
            super.extractRenderState(graphics, mouseX, mouseY, partialTick);
            graphics.centeredText(this.font, this.title, this.width / 2, this.height / 2 - 60, 0xFFFFFFFF);
        }
    }
}
