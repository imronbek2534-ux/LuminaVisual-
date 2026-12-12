package com.lumina.visuals.gui;

import com.lumina.visuals.LuminaClient;
import com.lumina.visuals.config.Category;
import com.lumina.visuals.config.VisualModule;
import com.lumina.visuals.waypoint.Waypoint;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

import java.util.List;

public class ClickGuiScreen extends Screen {
    private Category selectedCategory = Category.COMBAT;
    private TextFieldWidget wpNameField, wpXField, wpYField, wpZField;
    private ButtonWidget addWpButton;

    public ClickGuiScreen() {
        super(Text.literal("Lumina Visuals Menu"));
    }

    @Override
    protected void init() {
        int panelW = 460;
        int panelH = 290;
        int startX = (this.width - panelW) / 2;
        int startY = (this.height - panelH) / 2;

        wpNameField = new TextFieldWidget(this.textRenderer, startX + 140, startY + 55, 110, 18, Text.literal("Nomi"));
        wpNameField.setPlaceholder(Text.literal("Metka nomi"));
        wpXField = new TextFieldWidget(this.textRenderer, startX + 256, startY + 55, 45, 18, Text.literal("X"));
        wpXField.setPlaceholder(Text.literal("X"));
        wpYField = new TextFieldWidget(this.textRenderer, startX + 306, startY + 55, 45, 18, Text.literal("Y"));
        wpYField.setPlaceholder(Text.literal("Y"));
        wpZField = new TextFieldWidget(this.textRenderer, startX + 356, startY + 55, 45, 18, Text.literal("Z"));
        wpZField.setPlaceholder(Text.literal("Z"));

        addWpButton = ButtonWidget.builder(Text.literal("+"), btn -> {
            try {
                String name = wpNameField.getText().isBlank() ? "Metka" : wpNameField.getText();
                double x = Double.parseDouble(wpXField.getText());
                double y = Double.parseDouble(wpYField.getText());
                double z = Double.parseDouble(wpZField.getText());
                LuminaClient.WAYPOINTS.addWaypoint(name, x, y, z);
                wpNameField.setText("");
                wpXField.setText("");
                wpYField.setText("");
                wpZField.setText("");
            } catch (NumberFormatException ignored) {}
        }).dimensions(startX + 406, startY + 55, 36, 18).build();

        this.addDrawableChild(wpNameField);
        this.addDrawableChild(wpXField);
        this.addDrawableChild(wpYField);
        this.addDrawableChild(wpZField);
        this.addDrawableChild(addWpButton);

        updateMetkaWidgetsVisibility();
    }

    private void updateMetkaWidgetsVisibility() {
        boolean isMetka = selectedCategory == Category.METKA;
        if (wpNameField != null) {
            wpNameField.visible = isMetka;
            wpXField.visible = isMetka;
            wpYField.visible = isMetka;
            wpZField.visible = isMetka;
            addWpButton.visible = isMetka;
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, this.width, this.height, 0x77090B10);

        int panelW = 460;
        int panelH = 290;
        int startX = (this.width - panelW) / 2;
        int startY = (this.height - panelH) / 2;

        context.fill(startX, startY, startX + panelW, startY + panelH, 0xE612151F);
        context.drawBorder(startX, startY, panelW, panelH, selectedCategory.getAccentColor());

        context.fill(startX, startY, startX + 125, startY + panelH, 0xEE0D1017);
        context.drawTextWithShadow(this.textRenderer, "LUMINA 1.21.4", startX + 14, startY + 14, 0xFFFFFFFF);
        context.drawTextWithShadow(this.textRenderer, "Visual Client", startX + 14, startY + 26, selectedCategory.getAccentColor());

        int tabY = startY + 52;
        for (Category cat : Category.values()) {
            boolean active = cat == selectedCategory;
            int bg = active ? 0x33FFFFFF : 0x00000000;
            context.fill(startX + 8, tabY, startX + 117, tabY + 26, bg);
            if (active) {
                context.fill(startX + 8, tabY, startX + 11, tabY + 26, cat.getAccentColor());
            }
            context.drawTextWithShadow(this.textRenderer, cat.getDisplayName(), startX + 18, tabY + 9, active ? 0xFFFFFFFF : 0xFF9AA4B2);
            tabY += 32;
        }

        context.drawTextWithShadow(this.textRenderer, selectedCategory.getDisplayName(), startX + 140, startY + 16, 0xFFFFFFFF);
        context.fill(startX + 140, startY + 30, startX + panelW - 14, startY + 31, 0x33FFFFFF);

        if (selectedCategory == Category.METKA) {
            renderMetkaContent(context, startX, startY, panelW);
        } else {
            renderModuleCards(context, startX, startY, panelW, mouseX, mouseY);
        }

        super.render(context, mouseX, mouseY, delta);
    }

    private void renderModuleCards(DrawContext context, int startX, int startY, int panelW, int mouseX, int mouseY) {
        List<VisualModule> modules = LuminaClient.MODULES.getByCategory(selectedCategory);
        int cardW = 148;
        int cardH = 38;
        int baseX = startX + 140;
        int baseY = startY + 42;

        for (int i = 0; i < modules.size(); i++) {
            VisualModule m = modules.get(i);
            int row = i / 2;
            int col = i % 2;
            int cx = baseX + col * (cardW + 10);
            int cy = baseY + row * (cardH + 8);

            boolean hovered = mouseX >= cx && mouseX <= cx + cardW && mouseY >= cy && mouseY <= cy + cardH;
            int cardBg = m.isEnabled() ? 0x442A324B : (hovered ? 0x33202638 : 0x22181C28);
            context.fill(cx, cy, cx + cardW, cy + cardH, cardBg);
            context.drawBorder(cx, cy, cardW, cardH, m.isEnabled() ? selectedCategory.getAccentColor() : 0x44FFFFFF);

            context.drawTextWithShadow(this.textRenderer, m.getName(), cx + 8, cy + 7, m.isEnabled() ? 0xFFFFFFFF : 0xFFB0B8C5);
            context.drawTextWithShadow(this.textRenderer, m.isEnabled() ? "ON" : "OFF", cx + cardW - 24, cy + 7,
                    m.isEnabled() ? selectedCategory.getAccentColor() : 0xFF6B7280);
            context.drawTextWithShadow(this.textRenderer, trimText(m.getDescription(), 23), cx + 8, cy + 21, 0xFF8892A0);
        }
    }

    private void renderMetkaContent(DrawContext context, int startX, int startY, int panelW) {
        context.drawTextWithShadow(this.textRenderer, "Yangi koordinata (X / Y / Z) kiriting:", startX + 140, startY + 40, 0xFFB0B8C5);
        List<Waypoint> list = LuminaClient.WAYPOINTS.getWaypoints();
        int wy = startY + 86;
        if (list.isEmpty()) {
            context.drawTextWithShadow(this.textRenderer, "Hozircha metkalar yo'q.", startX + 140, wy, 0xFF6B7280);
        } else {
            for (int i = 0; i < Math.min(list.size(), 6); i++) {
                Waypoint wp = list.get(i);
                context.fill(startX + 140, wy, startX + panelW - 18, wy + 24, 0x331B2230);
                String label = String.format("%s  (%.0f, %.0f, %.0f)", wp.getName(), wp.getX(), wp.getY(), wp.getZ());
                context.drawTextWithShadow(this.textRenderer, label, startX + 148, wy + 8, 0xFFFFFFFF);
                context.drawTextWithShadow(this.textRenderer, "[X]", startX + panelW - 38, wy + 8, 0xFFFF6584);
                wy += 28;
            }
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int panelW = 460;
        int panelH = 290;
        int startX = (this.width - panelW) / 2;
        int startY = (this.height - panelH) / 2;

        int tabY = startY + 52;
        for (Category cat : Category.values()) {
            if (mouseX >= startX + 8 && mouseX <= startX + 117 && mouseY >= tabY && mouseY <= tabY + 26) {
                selectedCategory = cat;
                updateMetkaWidgetsVisibility();
                return true;
            }
            tabY += 32;
        }

        if (selectedCategory == Category.METKA) {
            List<Waypoint> list = LuminaClient.WAYPOINTS.getWaypoints();
            int wy = startY + 86;
            for (int i = 0; i < Math.min(list.size(), 6); i++) {
                if (mouseX >= startX + panelW - 44 && mouseX <= startX + panelW - 18 && mouseY >= wy && mouseY <= wy + 24) {
                    LuminaClient.WAYPOINTS.removeWaypoint(i);
                    return true;
                }
                wy += 28;
            }
        } else {
            List<VisualModule> modules = LuminaClient.MODULES.getByCategory(selectedCategory);
            int cardW = 148;
            int cardH = 38;
            int baseX = startX + 140;
            int baseY = startY + 42;
            for (int i = 0; i < modules.size(); i++) {
                int row = i / 2;
                int col = i % 2;
                int cx = baseX + col * (cardW + 10);
                int cy = baseY + row * (cardH + 8);
                if (mouseX >= cx && mouseX <= cx + cardW && mouseY >= cy && mouseY <= cy + cardH) {
                    modules.get(i).toggle();
                    return true;
                }
            }
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    private String trimText(String s, int max) {
        return s.length() <= max ? s : s.substring(0, max - 2) + "..";
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
