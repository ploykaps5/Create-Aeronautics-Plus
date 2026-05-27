package org.ployka.create.create_aeronautics_plus.blockentity;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.MenuProvider;
import org.ployka.create.create_aeronautics_plus.menu.SpeedometerMenu;
import org.ployka.create.create_aeronautics_plus.registry.ModBlockEntities;
import software.bernie.geckolib.animatable.GeoBlockEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import net.minecraft.core.Direction;
import software.bernie.geckolib.animation.*;
import software.bernie.geckolib.util.GeckoLibUtil;


public class SpeedometerBlockEntity extends BlockEntity
        implements MenuProvider, GeoBlockEntity {

    private float currentSpeed = 0.0f;   // текущая скорость м/с
    private float threshold = 0.0f;       // порог для редстоун сигнала
    private boolean thresholdMode = false; // режим порога вкл/выкл
    private int redstoneSignal = 0;        // текущий сигнал 0-15

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public SpeedometerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SPEEDOMETER.get(), pos, state);
    }

    public static void tick(Level level, BlockPos pos,
                            BlockState state, SpeedometerBlockEntity be) {
        if (level.isClientSide) return;

        // TODO: здесь будет получение скорости от Create Aeronautics
        // Пока симулируем для тестирования
        // be.updateSpeed(contraptionEntity.getDeltaMovement().length() * 20f);

        // Пересчёт редстоун сигнала
        int newSignal = be.calculateRedstone();
        if (newSignal != be.redstoneSignal) {
            be.redstoneSignal = newSignal;
            // Уведомляем соседей об изменении сигнала
            level.updateNeighborsAt(pos, state.getBlock());
            be.setChanged();
        }
    }

    // Обновить скорость (будет вызываться из интеграции с Aeronautics)
    public void updateSpeed(float speedMetersPerSecond) {
        this.currentSpeed = speedMetersPerSecond;
        this.redstoneSignal = calculateRedstone();
        setChanged();
    }

    // Пересчёт редстоун сигнала из скорости
    private int calculateRedstone() {
        if (thresholdMode) {
            // Режим порога: сигнал 15 если скорость > порога, иначе 0
            return currentSpeed > threshold ? 15 : 0;
        } else {
            // Аналоговый режим: 0-15 пропорционально скорости (макс 50 м/с)
            return Math.min(15, (int)(currentSpeed / 50.0f * 15));
        }
    }

    public int getRedstoneSignal() { return redstoneSignal; }
    public float getCurrentSpeed() { return currentSpeed; }
    public float getThreshold() { return threshold; }
    public boolean isThresholdMode() { return thresholdMode; }

    public void setThreshold(float threshold) {
        this.threshold = threshold;
        setChanged();
    }

    public void setThresholdMode(boolean mode) {
        this.thresholdMode = mode;
        setChanged();
    }

    // GUI
    @Override
    public Component getDisplayName() {
        return Component.translatable("block.create_aeronautics_plus.speedometer");
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        return new SpeedometerMenu(id, inventory, this);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        // Стрелка управляется через рендерер напрямую
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putFloat("Speed", currentSpeed);
        tag.putFloat("Threshold", threshold);
        tag.putBoolean("ThresholdMode", thresholdMode);
    }

    @Override
    public void loadAdditional(CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        currentSpeed = tag.getFloat("Speed");
        threshold = tag.getFloat("Threshold");
        thresholdMode = tag.getBoolean("ThresholdMode");
    }
}