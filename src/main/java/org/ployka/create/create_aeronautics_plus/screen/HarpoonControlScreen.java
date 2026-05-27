package org.ployka.create.create_aeronautics_plus.screen;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;
import org.ployka.create.create_aeronautics_plus.blockentity.HarpoonBlockEntity;
import org.ployka.create.create_aeronautics_plus.network.HarpoonAimPacket;
import org.ployka.create.create_aeronautics_plus.network.HarpoonFirePacket;
import org.ployka.create.create_aeronautics_plus.network.HarpoonModePacket;

public class HarpoonControlScreen extends Screen {

    private final BlockPos harpoonPos;
    private float currentYaw;
    private float currentPitch;

    private static final float MOUSE_SENSITIVITY = 0.3f;
    private static final float MAX_PITCH = 45f;
    private int syncTimer = 0;
    private static final int SYNC_INTERVAL = 2;

    // Для вычисления дельты мыши
    private double lastMouseX = Double.MIN_VALUE;
    private double lastMouseY = Double.MIN_VALUE;
    private boolean firstMove = true;

    public HarpoonControlScreen(BlockPos pos, float initialYaw, float initialPitch) {
        super(Component.empty());
        this.harpoonPos = pos;
        this.currentYaw = initialYaw;
        this.currentPitch = initialPitch;
    }

    @Override
    protected void init() {
        // Центрируем мышь чтобы firstMove не дал прыжок
        firstMove = true;
        PacketDistributor.sendToServer(new HarpoonModePacket(harpoonPos, true));
    }

    @Override
    public void onClose() {
        super.onClose();
        PacketDistributor.sendToServer(new HarpoonModePacket(harpoonPos, false));
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void mouseMoved(double mouseX, double mouseY) {
        if (firstMove) {
            firstMove = false;
            lastMouseX = mouseX;
            lastMouseY = mouseY;
            return;
        }

        double dx = mouseX - lastMouseX;
        double dy = mouseY - lastMouseY;
        lastMouseX = mouseX;
        lastMouseY = mouseY;

        // Игнорируем большие прыжки (телепортация курсора)
        if (Math.abs(dx) > 100 || Math.abs(dy) > 100) return;

        currentYaw += (float)(dx * MOUSE_SENSITIVITY);
        currentYaw = currentYaw % 360f;
        if (currentYaw < 0) currentYaw += 360f;

        currentPitch -= (float)(dy * MOUSE_SENSITIVITY);
        currentPitch = Math.max(-MAX_PITCH, Math.min(MAX_PITCH, currentPitch));
    }

    @Override
    public void tick() {
        syncTimer++;
        if (syncTimer >= SYNC_INTERVAL) {
            syncTimer = 0;
            PacketDistributor.sendToServer(
                    new HarpoonAimPacket(harpoonPos, currentYaw, currentPitch));
        }

        Minecraft mc = Minecraft.getInstance();
        if (mc.level != null && mc.level.getBlockEntity(harpoonPos)
                instanceof HarpoonBlockEntity be) {
            be.setBodyYaw(currentYaw);
            be.setTrunkPitch(currentPitch);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 1) {
            Minecraft.getInstance().setScreen(null);
            return true;
        }
        if (button == 0) {
            PacketDistributor.sendToServer(new HarpoonFirePacket(harpoonPos));
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY,
                       float partialTick) {
        renderCrosshair(graphics);
        renderHints(graphics);
    }

    private void renderCrosshair(GuiGraphics graphics) {
        int cx = this.width / 2;
        int cy = this.height / 2;
        int size = 10;
        int gap = 4;
        int thickness = 2;
        int color = 0xFFFFFFFF;

        graphics.fill(cx - size - gap, cy - thickness / 2,
                cx - gap, cy + thickness / 2, color);
        graphics.fill(cx + gap, cy - thickness / 2,
                cx + size + gap, cy + thickness / 2, color);
        graphics.fill(cx - thickness / 2, cy - size - gap,
                cx + thickness / 2, cy - gap, color);
        graphics.fill(cx - thickness / 2, cy + gap,
                cx + thickness / 2, cy + size + gap, color);
        graphics.fill(cx - 1, cy - 1, cx + 1, cy + 1, 0xFFFF0000);
    }

    private void renderHints(GuiGraphics graphics) {
        graphics.drawString(this.font,
                "ЛКМ — Выстрел   ПКМ — Выйти",
                this.width / 2 - 80, this.height - 30,
                0xFFFFFFAA, true);
        graphics.drawString(this.font,
                String.format("Yaw: %.1f°  Pitch: %.1f°", currentYaw, currentPitch),
                10, 10, 0xFFFFFFFF, true);
    }
}