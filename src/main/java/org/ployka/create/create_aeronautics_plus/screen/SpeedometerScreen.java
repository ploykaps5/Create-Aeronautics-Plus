package org.ployka.create.create_aeronautics_plus.screen;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import org.ployka.create.create_aeronautics_plus.Create_aeronautics_plus;
import org.ployka.create.create_aeronautics_plus.menu.SpeedometerMenu;

public class SpeedometerScreen extends AbstractContainerScreen<SpeedometerMenu> {

    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
            Create_aeronautics_plus.MODID, "textures/gui/speedometer_gui.png");

    // Размер GUI
    private static final int GUI_WIDTH = 176;
    private static final int GUI_HEIGHT = 166;

    public SpeedometerScreen(SpeedometerMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = GUI_WIDTH;
        this.imageHeight = GUI_HEIGHT;
    }

    @Override
    protected void init() {
        super.init();
        // Центрируем заголовок
        this.titleLabelX = (this.imageWidth - this.font.width(this.title)) / 2;
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick,
                            int mouseX, int mouseY) {
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);

        int x = this.leftPos;
        int y = this.topPos;

        // Рисуем фон GUI
        graphics.blit(TEXTURE, x, y, 0, 0, this.imageWidth, this.imageHeight);

        // Отображаем текущую скорость
        float speed = menu.getBlockEntity().getCurrentSpeed();
        String speedText = String.format("%.1f м/с", speed);
        graphics.drawString(this.font, speedText,
                x + this.imageWidth / 2 - this.font.width(speedText) / 2,
                y + 40, 0x404040, false);

        // Рисуем стрелку спидометра
        drawSpeedometerNeedle(graphics, x, y, speed);

        // Отображаем редстоун сигнал
        int signal = menu.getBlockEntity().getRedstoneSignal();
        String signalText = "RS: " + signal;
        graphics.drawString(this.font, signalText, x + 10, y + 55, 0xCC0000, false);

        // Отображаем порог если включён режим порога
        if (menu.getBlockEntity().isThresholdMode()) {
            String threshText = String.format("Порог: %.1f", menu.getBlockEntity().getThreshold());
            graphics.drawString(this.font, threshText, x + 10, y + 67, 0x0000CC, false);
        }
    }

    // Рисуем стрелку спидометра
    private void drawSpeedometerNeedle(GuiGraphics graphics, int x, int y, float speed) {
        // Центр циферблата
        int cx = x + this.imageWidth / 2;
        int cy = y + 30;
        int radius = 20;

        // Угол стрелки: от -135° до +135° (270° диапазон) при скорости 0-50
        float maxSpeed = 50.0f;
        float fraction = Math.min(speed / maxSpeed, 1.0f);
        double angle = Math.toRadians(-135 + fraction * 270);

        int endX = cx + (int)(Math.cos(angle) * radius);
        int endY = cy + (int)(Math.sin(angle) * radius);

        // Рисуем линию стрелки
        graphics.fill(cx - 1, cy - 1, cx + 1, cy + 1, 0xFF000000);
        // Простая линия через промежуточные точки
        for (int i = 0; i <= 10; i++) {
            float t = i / 10.0f;
            int px = cx + (int)(Math.cos(angle) * radius * t);
            int py = cy + (int)(Math.sin(angle) * radius * t);
            graphics.fill(px - 1, py - 1, px + 1, py + 1, 0xFFCC0000);
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        this.renderBackground(graphics, mouseX, mouseY, delta);
        super.render(graphics, mouseX, mouseY, delta);
        this.renderTooltip(graphics, mouseX, mouseY);
    }
}