package org.ployka.create.create_aeronautics_plus.blockentity;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.MenuProvider;
import org.ployka.create.create_aeronautics_plus.menu.AutomationServerMenu;
import org.ployka.create.create_aeronautics_plus.registry.ModBlockEntities;

import java.util.ArrayList;
import java.util.List;

public class AutomationServerBlockEntity extends BlockEntity implements MenuProvider {

    public static final int MAX_RULES = 8;
    public static final int INPUT_CHANNELS = 4;
    public static final int OUTPUT_CHANNELS = 4;

    // Входные и выходные редстоун каналы
    private final int[] inputs = new int[INPUT_CHANNELS];
    private final int[] outputs = new int[OUTPUT_CHANNELS];

    // Список правил автоматизации
    private final List<AutomationRule> rules = new ArrayList<>();

    public AutomationServerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.AUTOMATION_SERVER.get(), pos, state);
    }

    public static void tick(Level level, BlockPos pos,
                            BlockState state, AutomationServerBlockEntity be) {
        if (level.isClientSide) return;

        // Читаем входные редстоун сигналы
        be.readInputs(level, pos);

        // Применяем правила
        boolean changed = be.processRules();

        if (changed) {
            level.updateNeighborsAt(pos, state.getBlock());
            be.setChanged();
        }
    }

    // Считываем сигналы с 4 сторон как входные каналы
    private void readInputs(Level level, BlockPos pos) {
        inputs[0] = level.getSignal(pos.north(), net.minecraft.core.Direction.SOUTH);
        inputs[1] = level.getSignal(pos.south(), net.minecraft.core.Direction.NORTH);
        inputs[2] = level.getSignal(pos.east(),  net.minecraft.core.Direction.WEST);
        inputs[3] = level.getSignal(pos.west(),  net.minecraft.core.Direction.EAST);
    }

    // Применяем правила и обновляем выходы
    private boolean processRules() {
        int[] newOutputs = new int[OUTPUT_CHANNELS];

        for (AutomationRule rule : rules) {
            if (rule.evaluate(inputs)) {
                int channel = rule.getOutputChannel();
                if (channel >= 0 && channel < OUTPUT_CHANNELS) {
                    newOutputs[channel] = rule.getOutputValue();
                }
            }
        }

        // Проверяем изменились ли выходы
        boolean changed = false;
        for (int i = 0; i < OUTPUT_CHANNELS; i++) {
            if (outputs[i] != newOutputs[i]) {
                outputs[i] = newOutputs[i];
                changed = true;
            }
        }
        return changed;
    }

    // Управление правилами
    public List<AutomationRule> getRules() { return rules; }

    public void addRule(AutomationRule rule) {
        if (rules.size() < MAX_RULES) {
            rules.add(rule);
            setChanged();
        }
    }

    public void removeRule(int index) {
        if (index >= 0 && index < rules.size()) {
            rules.remove(index);
            setChanged();
        }
    }

    public int[] getInputs() { return inputs; }
    public int[] getOutputs() { return outputs; }

    // GUI
    @Override
    public Component getDisplayName() {
        return Component.translatable("block.create_aeronautics_plus.automation_server");
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        return new AutomationServerMenu(id, inventory, this);
    }

    // NBT сохранение
    @Override
    protected void saveAdditional(CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);

        // Сохраняем выходы
        tag.putIntArray("Outputs", outputs);

        // Сохраняем правила
        ListTag rulesTag = new ListTag();
        for (AutomationRule rule : rules) {
            rulesTag.add(rule.toNBT());
        }
        tag.put("Rules", rulesTag);
    }

    @Override
    public void loadAdditional(CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);

        // Загружаем выходы
        if (tag.contains("Outputs")) {
            int[] saved = tag.getIntArray("Outputs");
            System.arraycopy(saved, 0, outputs, 0, Math.min(saved.length, OUTPUT_CHANNELS));
        }

        // Загружаем правила
        rules.clear();
        ListTag rulesTag = tag.getList("Rules", Tag.TAG_COMPOUND);
        for (int i = 0; i < rulesTag.size(); i++) {
            rules.add(AutomationRule.fromNBT(rulesTag.getCompound(i)));
        }
    }

    // =============================================
    // Вложенный класс — одно правило автоматизации
    // =============================================
    public static class AutomationRule {

        // Условие: ЕСЛИ [inputChannel] [operator] [compareValue]
        private int inputChannel;   // 0-3
        private int operator;       // 0=больше, 1=меньше, 2=равно, 3=не равно
        private int compareValue;   // 0-15

        // Действие: ТО [outputChannel] = [outputValue]
        private int outputChannel;  // 0-3
        private int outputValue;    // 0-15

        private String label = ""; // название правила для GUI

        public AutomationRule(int inputChannel, int operator, int compareValue,
                              int outputChannel, int outputValue) {
            this.inputChannel = inputChannel;
            this.operator = operator;
            this.compareValue = compareValue;
            this.outputChannel = outputChannel;
            this.outputValue = outputValue;
        }

        // Проверка условия
        public boolean evaluate(int[] inputs) {
            if (inputChannel < 0 || inputChannel >= inputs.length) return false;
            int value = inputs[inputChannel];
            return switch (operator) {
                case 0 -> value > compareValue;
                case 1 -> value < compareValue;
                case 2 -> value == compareValue;
                case 3 -> value != compareValue;
                default -> false;
            };
        }

        public int getOutputChannel() { return outputChannel; }
        public int getOutputValue() { return outputValue; }
        public String getLabel() { return label; }
        public void setLabel(String label) { this.label = label; }

        // NBT
        public CompoundTag toNBT() {
            CompoundTag tag = new CompoundTag();
            tag.putInt("InputChannel", inputChannel);
            tag.putInt("Operator", operator);
            tag.putInt("CompareValue", compareValue);
            tag.putInt("OutputChannel", outputChannel);
            tag.putInt("OutputValue", outputValue);
            tag.putString("Label", label);
            return tag;
        }

        public static AutomationRule fromNBT(CompoundTag tag) {
            AutomationRule rule = new AutomationRule(
                    tag.getInt("InputChannel"),
                    tag.getInt("Operator"),
                    tag.getInt("CompareValue"),
                    tag.getInt("OutputChannel"),
                    tag.getInt("OutputValue")
            );
            rule.setLabel(tag.getString("Label"));
            return rule;
        }
    }
}