package com.lumina.visuals.config;

import com.lumina.visuals.render.WorldEffectsRenderer;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ModuleManager {
    private final Map<String, VisualModule> modules = new LinkedHashMap<>();

    public void initDefaults() {
        // 1. Combat Visuals (Safe client-side visuals)
        register(new VisualModule("hit_color", "Hit Color", "Zarba rangini moslash", Category.COMBAT, true));
        register(new VisualModule("hit_sounds", "Hit Sounds", "Maxsus zarba ovozi", Category.COMBAT, false));
        register(new VisualModule("aspect_ratio", "Aspect Ratio", "Ekran nisbatini o'zgartirish", Category.COMBAT, false, 1.33f));
        register(new VisualModule("custom_hand", "Custom Hand", "Qo'l pozitsiyasi va animatsiyasi", Category.COMBAT, true));
        register(new VisualModule("crosshair", "Custom Crosshair", "Dinamik markaziy nishon", Category.COMBAT, true));
        register(new VisualModule("item_physics", "Item Physics", "Yerdagi buyumlar 3D fizikasi", Category.COMBAT, true));
        register(new VisualModule("china_hat", "China Hat", "Bosh ustida neon shlyapa", Category.COMBAT, false));
        register(new VisualModule("hitboxes", "Hitboxes", "Rangli hitbox chiziqlari", Category.COMBAT, false));
        register(new VisualModule("fake_player", "Fake Player", "Test uchun lokal dummy o'yinchi", Category.COMBAT, false));

        // 2. HUD
        register(new VisualModule("watermark_hud", "Top Watermark HUD", "Nik, FPS va Server IP paneli", Category.HUD, true));
        register(new VisualModule("inventory_hud", "Inventory HUD", "Shaffof inventar oynasi", Category.HUD, true));
        register(new VisualModule("potion_hud", "Potion HUD", "Aktiv iksirlar va taymer", Category.HUD, true));
        register(new VisualModule("armor_hud", "Armor HUD", "Zirh va chidamlilik paneli", Category.HUD, true));
        register(new VisualModule("combat_hud", "Combat HUD", "Nishon HP va ma'lumot kartasi", Category.HUD, true));
        register(new VisualModule("player_name", "Player NameTag", "Chiroyli formatlangan ism", Category.HUD, true));

        // 3. Visual Effects
        register(new VisualModule("jump_circles", "Jump Circles", "Sakraganda oyoq ostida halqa", Category.VISUAL, true));
        register(new VisualModule("hit_particles", "Hit Particles", "Zarba berganda uchqun effektlari", Category.VISUAL, true));
        register(new VisualModule("trails", "Trails", "Harakatlanganda yorqin iz", Category.VISUAL, false));
        register(new VisualModule("fullbright", "FullBright", "Qorong'ida yorqin ko'rish", Category.VISUAL, true));
        register(new VisualModule("no_hurt_cam", "NoHurtCam", "Zarba silkinishini kamaytirish", Category.VISUAL, true));

        // 4. Metka (Waypoints)
        register(new VisualModule("waypoints_enabled", "Waypoints Active", "Koordinata metkalarini ko'rsatish", Category.METKA, true));

        // 5. Cosmetics
        register(new VisualModule("cosmetic_wings", "Wings", "Animatsiyali 3D qanotlar", Category.COSMETICS, true));
        register(new VisualModule("cosmetic_pet", "Companion Pet", "Yonda uchuvchi hayvoncha", Category.COSMETICS, false));
        register(new VisualModule("cosmetic_halo", "Halo Ring", "Bosh ustida yorug'lik halqasi", Category.COSMETICS, false));
    }

    private void register(VisualModule module) {
        modules.put(module.getId(), module);
    }

    public boolean isEnabled(String id) {
        VisualModule m = modules.get(id);
        return m != null && m.isEnabled();
    }

    public VisualModule get(String id) {
        return modules.get(id);
    }

    public List<VisualModule> getByCategory(Category category) {
        List<VisualModule> list = new ArrayList<>();
        for (VisualModule m : modules.values()) {
            if (m.getCategory() == category) {
                list.add(m);
            }
        }
        return list;
    }

    public void onTick(MinecraftClient client) {
        if (client.player == null) return;
        if (isEnabled("fullbright") && client.options.getGamma().getValue() < 10.0) {
            // Client-side gamma boost
        }
    }

    public void onWorldRender(WorldRenderContext context) {
        WorldEffectsRenderer.render(context, this);
    }
}
