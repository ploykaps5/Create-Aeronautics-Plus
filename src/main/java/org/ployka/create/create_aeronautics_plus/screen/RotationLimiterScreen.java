package org.ployka.create.create_aeronautics_plus.screen;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.neoforge.network.PacketDistributor;
import org.ployka.create.create_aeronautics_plus.Create_aeronautics_plus;
import org.ployka.create.create_aeronautics_plus.menu.RotationLimiterMenu;
import org.ployka.create.create_aeronautics_plus.network.RotationLimiterUpdatePacket;

public class RotationLimiterScreen extends AbstractContainerScreen<RotationLimiterMenu> {

    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
            Create_aeronautics_plus.MODID,
            "textures/gui/rotation_limiter_gui.png");

    private EditBox limitInput;
    private static final int GUI_WIDTH = 176;
    private static final int GUI_HEIGHT = 100 + 76; // контент + инвентарь

    public RotationLimiterScreen(RotationLimiterMenu menu, Inventory inventory,
                                 Component title) {
        super(menu, inventory, title);
        this.imageWidth = GUI_WIDTH;
        this.imageHeight = GUI_HEIGHT;
    }

    @Override
    protected void init() {
        super.init();

        // Поле ввода лимита
        limitInput = new EditBox(this.font,
                this.leftPos + 60, this.topPos + 30,
                56, 16,
                Component.literal("Лимит °"));
        limitInput.setMaxLength(6);
        limitInput.setValue(String.valueOf(
                (int) menu.getBlockEntity().getAngleLimitDeg()));
        limitInput.setFilter(s -> s.matches("\\d*")); // только цифры
        addRenderableWidget(limitInput);

        // Кнопка применить
        addRenderableWidget(
                net.minecraft.client.gui.components.Button.builder(
                                Component.literal("✓"),
                                btn -> applyLimit())
                        .bounds(this.leftPos + 120, this.topPos + 28, 20, 20)
                        .build());
    }

    private void applyLimit() {
        try {
            float limit = Float.parseFloat(limitInput.getValue());
            limit = Math.max(1f, Math.min(3600f, limit));
            PacketDistributor.sendToServer(new RotationLimiterUpdatePacket(
                    menu.getBlockEntity().getBlockPos(), limit));
        } catch (NumberFormatException ignored) {}
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick,
                            int mouseX, int mouseY) {
        graphics.blit(TEXTURE, this.leftPos, this.topPos, 0, 0,
                this.imageWidth, this.imageHeight);

        // Показываем текущий угол
        float current = menu.getBlockEntity().getCurrentAngle();
        float limit = menu.getBlockEntity().getAngleLimitDeg();
        boolean blocked = menu.getBlockEntity().isOutputBlocked();

        String angleText = String.format("%.1f° / ±%.0f°", current, limit);
        graphics.drawString(this.font, angleText,
                this.leftPos + 8, this.topPos + 12, 0x404040, false);

        String statusText = blocked ? "§cЗАБЛОКИРОВАН" : "§aВРАЩАЕТСЯ";
        graphics.drawString(this.font, statusText,
                this.leftPos + 8, this.topPos + 52, 0xFFFFFF, false);

        // Визуальный индикатор угла (полоска)
        int barWidth = 160;
        int barX = this.leftPos + 8;
        int barY = this.topPos + 65;
        int barH = 6;

        // Фон полоски
        graphics.fill(barX, barY, barX + barWidth, barY + barH, 0xFF555555);

        // Центр = 0, левый край = -limit, правый = +limit
        float fraction = (current + limit) / (2 * limit);
        fraction = Math.max(0, Math.min(1, fraction));
        int fillWidth = (int)(fraction * barWidth);

        int barColor = blocked ? 0xFFFF4444 : 0xFF44FF44;
        graphics.fill(barX, barY, barX + fillWidth, barY + barH, barColor);

        // Центральная метка
        graphics.fill(barX + barWidth / 2, barY - 1,
                barX + barWidth / 2 + 1, barY + barH + 1, 0xFFFFFFFF);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        this.renderBackground(graphics, mouseX, mouseY, delta);
        super.render(graphics, mouseX, mouseY, delta);
        this.renderTooltip(graphics, mouseX, mouseY);
    }
}