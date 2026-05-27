package org.ployka.create.create_aeronautics_plus.blockentity;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.ployka.create.create_aeronautics_plus.Create_aeronautics_plus;
import org.ployka.create.create_aeronautics_plus.block.AnalogInverterBlock;
import org.ployka.create.create_aeronautics_plus.registry.ModBlockEntities;
import software.bernie.geckolib.animatable.GeoBlockEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;

public class AnalogInverterBlockEntity extends BlockEntity implements GeoBlockEntity {

    private int inputSignal = 0;
    private int outputSignal = 15;

    private final AnimatableInstanceCache cache =
            GeckoLibUtil.createInstanceCache(this);

    public AnalogInverterBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ANALOG_INVERTER.get(), pos, state);
    }

    // Обновление сигнала
    public void updateSignal(Level level, BlockPos pos, BlockState state) {
        int newInput = AnalogInverterBlock.getInputSignal(level, pos, state);
        Create_aeronautics_plus.LOGGER
                .info("AnalogInverter at {}: input={}, output={}", pos, newInput, 15 - newInput);
        if (newInput != this.inputSignal) {
            this.inputSignal = newInput;
            this.outputSignal = 15 - this.inputSignal;
            setChanged();
            level.updateNeighborsAt(pos, state.getBlock());
            level.sendBlockUpdated(pos, state, state, 3);
        }
    }

    public static void tick(Level level, BlockPos pos,
                            BlockState state, AnalogInverterBlockEntity be) {
        if (level.isClientSide) return;
        if (level.getGameTime() % 10 == 0) {
            be.updateSignal(level, pos, state);
        }
    }

    public int getInputSignal() { return inputSignal; }
    public int getOutputSignal() { return outputSignal; }

    // GeckoLib
    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        // Статичная модель — анимаций нет
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }

    // NBT
    @Override
    protected void saveAdditional(CompoundTag tag,
                                  net.minecraft.core.HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("InputSignal", inputSignal);
        tag.putInt("OutputSignal", outputSignal);
    }

    @Override
    public void loadAdditional(CompoundTag tag,
                               net.minecraft.core.HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        inputSignal = tag.getInt("InputSignal");
        outputSignal = tag.getInt("OutputSignal");
    }
}