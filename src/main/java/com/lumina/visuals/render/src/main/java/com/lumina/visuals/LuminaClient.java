package com.lumina.visuals;

import com.lumina.visuals.config.ModuleManager;
import com.lumina.visuals.gui.ClickGuiScreen;
import com.lumina.visuals.hud.HudRenderer;
import com.lumina.visuals.waypoint.WaypointManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class LuminaClient implements ClientModInitializer {
    public static final String MOD_ID = "lumina-visuals";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static KeyBinding openMenuKey;
    public static final ModuleManager MODULES = new ModuleManager();
    public static final WaypointManager WAYPOINTS = new WaypointManager();

    @Override
    public void onInitializeClient() {
        LOGGER.info("Lumina Visuals 1.21.4 ishga tushmoqda...");

        MODULES.initDefaults();

        openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.lumina.menu",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                "category.lumina.visuals"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (openMenuKey.wasPressed() && client.currentScreen == null) {
                client.setScreen(new ClickGuiScreen());
            }
            MODULES.onTick(client);
        });

        HudRenderCallback.EVENT.register((drawContext, tickCounter) -> {
            HudRenderer.render(drawContext, tickCounter.getTickDelta(true));
        });

        WorldRenderEvents.AFTER_ENTITIES.register(context -> {
            MODULES.onWorldRender(context);
        });
    }
}
