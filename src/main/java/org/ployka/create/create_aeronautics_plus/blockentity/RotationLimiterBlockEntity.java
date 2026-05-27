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
import org.ployka.create.create_aeronautics_plus.menu.RotationLimiterMenu;
import org.ployka.create.create_aeronautics_plus.registry.ModBlockEntities;

public class RotationLimiterBlockEntity extends BlockEntity implements MenuProvider {

    // Лимит угла в градусах (по умолчанию 1080° = 3 оборота)
    private float angleLimitDeg = 1080f;

    // Текущий накопленный угол выходного вала (в градусах)
    // Положительный = вращение по часовой, отрицательный = против
    private float currentAngle = 0f;

    // Скорость входного вала (оборотов/мин, берём от Create)
    private float inputSpeed = 0f;

    // Заблокирован ли выходной вал
    private boolean outputBlocked = false;

    // Нулевая точка сброшена гаечным ключом?
    private boolean zeroReset = false;

    public RotationLimiterBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ROTATION_LIMITER.get(), pos, state);
    }

    // Тик — обновляем угол и проверяем лимит
    public static void tick(Level level, BlockPos pos,
                            BlockState state, RotationLimiterBlockEntity be) {
        if (level.isClientSide) return;

        if (be.inputSpeed == 0) return;

        // Угол за один тик (20 тиков/сек, inputSpeed в об/мин)
        // 1 об/мин = 360°/60сек = 6°/сек = 0.3°/тик
        float deltaAngle = be.inputSpeed * 0.3f; // градусов за тик

        float newAngle = be.currentAngle + deltaAngle;

        // Проверяем лимит
        if (newAngle > be.angleLimitDeg) {
            be.currentAngle = be.angleLimitDeg;
            be.outputBlocked = true;
        } else if (newAngle < -be.angleLimitDeg) {
            be.currentAngle = -be.angleLimitDeg;
            be.outputBlocked = true;
        } else {
            be.currentAngle = newAngle;
            be.outputBlocked = false;
        }

        be.setChanged();
    }

    // Обновить скорость входного вала (будет вызываться из интеграции с Create)
    public void setInputSpeed(float speed) {
        this.inputSpeed = speed;
        // Если вал сменил направление — разблокируем выход
        // (выходной начнёт двигаться обратно)
        if (outputBlocked) {
            // Разблокируем если скорость противоположна направлению лимита
            if (currentAngle >= angleLimitDeg && speed < 0) outputBlocked = false;
            if (currentAngle <= -angleLimitDeg && speed > 0) outputBlocked = false;
        }
        setChanged();
    }

    // Сбросить нулевую точку (гаечным ключом)
    public void resetZero() {
        currentAngle = 0f;
        outputBlocked = false;
        zeroReset = true;
        setChanged();
        if (level != null) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
    }

    // Получить скорость выходного вала
    // Если заблокирован — 0, иначе = входная скорость
    public float getOutputSpeed() {
        return outputBlocked ? 0f : inputSpeed;
    }

    // Геттеры и сеттеры
    public float getAngleLimitDeg() { return angleLimitDeg; }
    public float getCurrentAngle() { return currentAngle; }
    public boolean isOutputBlocked() { return outputBlocked; }
    public float getInputSpeed() { return inputSpeed; }

    public void setAngleLimitDeg(float limit) {
        this.angleLimitDeg = Math.max(1f, Math.min(3600f, limit));
        setChanged();
    }

    // GUI
    @Override
    public Component getDisplayName() {
        return Component.translatable("block.create_aeronautics_plus.rotation_limiter");
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        return new RotationLimiterMenu(id, inventory, this);
    }

    // NBT
    @Override
    protected void saveAdditional(CompoundTag tag,
                                  net.minecraft.core.HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putFloat("AngleLimit", angleLimitDeg);
        tag.putFloat("CurrentAngle", currentAngle);
        tag.putBoolean("OutputBlocked", outputBlocked);
        tag.putFloat("InputSpeed", inputSpeed);
    }

    @Override
    public void loadAdditional(CompoundTag tag,
                               net.minecraft.core.HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        angleLimitDeg = tag.getFloat("AngleLimit");
        currentAngle = tag.getFloat("CurrentAngle");
        outputBlocked = tag.getBoolean("OutputBlocked");
        inputSpeed = tag.getFloat("InputSpeed");
    }
}