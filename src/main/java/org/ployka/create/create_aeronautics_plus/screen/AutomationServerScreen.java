package org.ployka.create.create_aeronautics_plus.screen;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import org.ployka.create.create_aeronautics_plus.Create_aeronautics_plus;
import org.ployka.create.create_aeronautics_plus.blockentity.AutomationServerBlockEntity.AutomationRule;
import org.ployka.create.create_aeronautics_plus.menu.AutomationServerMenu;

import java.util.List;

public class AutomationServerScreen extends AbstractContainerScreen<AutomationServerMenu> {

    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
            Create_aeronautics_plus.MODID, "textures/gui/automation_server_gui.png");

    private static final int GUI_WIDTH = 176;
    private static final int GUI_HEIGHT = 222;

    // Названия операторов для отображения
    private static final String[] OPERATOR_NAMES = {">", "<", "=", "≠"};
    // Названия каналов
    private static final String[] CHANNEL_NAMES = {"A", "B", "C", "D"};

    public AutomationServerScreen(AutomationServerMenu menu,
                                  Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = GUI_WIDTH;
        this.imageHeight = GUI_HEIGHT;
    }

    @Override
    protected void init() {
        super.init();
        this.titleLabelX = (this.imageWidth - this.font.width(this.title)) / 2;
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick,
                            int mouseX, int mouseY) {
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);

        int x = this.leftPos;
        int y = this.topPos;

        // Фон GUI
        graphics.blit(TEXTURE, x, y, 0, 0, this.imageWidth, this.imageHeight);

        // Отображаем входные сигналы
        int[] inputs = menu.getBlockEntity().getInputs();
        for (int i = 0; i < inputs.length; i++) {
            String label = "Вх." + CHANNEL_NAMES[i] + ": " + inputs[i];
            graphics.drawString(this.font, label, x + 5, y + 20 + i * 10, 0x404040, false);
        }

        // Отображаем выходные сигналы
        int[] outputs = menu.getBlockEntity().getOutputs();
        for (int i = 0; i < outputs.length; i++) {
            String label = "Вых." + CHANNEL_NAMES[i] + ": " + outputs[i];
            graphics.drawString(this.font, label,
                    x + this.imageWidth / 2 + 5, y + 20 + i * 10, 0x800000, false);
        }

        // Отображаем список правил
        drawRules(graphics, x, y);
    }

    // Рисуем правила автоматизации
    private void drawRules(GuiGraphics graphics, int x, int y) {
        List<AutomationRule> rules = menu.getBlockEntity().getRules();

        graphics.drawString(this.font, "Правила:", x + 5, y + 62, 0x000000, false);

        if (rules.isEmpty()) {
            graphics.drawString(this.font,
                    "Нет правил. Добавьте через кнопку +",
                    x + 5, y + 74, 0x808080, false);
            return;
        }

        for (int i = 0; i < rules.size(); i++) {
            AutomationRule rule = rules.get(i);
            int ruleY = y + 74 + i * 12;

            // Формат: "A > 8 → Вых.B=15"
            String ruleText = String.format("Вх.%s %s %d → Вых.%s=%d",
                    CHANNEL_NAMES[rule.getOutputChannel()],
                    OPERATOR_NAMES[0], // TODO: добавить геттер оператора
                    0,                 // TODO: добавить геттер значения сравнения
                    CHANNEL_NAMES[rule.getOutputChannel()],
                    rule.getOutputValue());

            // Подсвечиваем активные правила зелёным
            int color = 0x404040;
            graphics.drawString(this.font, (i + 1) + ". " + ruleText,
                    x + 5, ruleY, color, false);
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        this.renderBackground(graphics, mouseX, mouseY, delta);
        super.render(graphics, mouseX, mouseY, delta);
        this.renderTooltip(graphics, mouseX, mouseY);
    }
}