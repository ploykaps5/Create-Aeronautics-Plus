package org.ployka.create.create_aeronautics_plus.registry;

import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.Registries;
import org.ployka.create.create_aeronautics_plus.Create_aeronautics_plus;
import org.ployka.create.create_aeronautics_plus.blockentity.HarpoonBlockEntity;
import org.ployka.create.create_aeronautics_plus.blockentity.SpeedometerBlockEntity;
import org.ployka.create.create_aeronautics_plus.blockentity.AutomationServerBlockEntity;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.Registries;
import org.ployka.create.create_aeronautics_plus.Create_aeronautics_plus;
import org.ployka.create.create_aeronautics_plus.blockentity.AnalogInverterBlockEntity;
import org.ployka.create.create_aeronautics_plus.blockentity.RotationLimiterBlockEntity;
import org.ployka.create.create_aeronautics_plus.block.RotationLimiterBlock;

public class ModBlockEntities {

    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, Create_aeronautics_plus.MODID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<HarpoonBlockEntity>> STICKY_HARPOON =
            BLOCK_ENTITIES.register("sticky_harpoon", () ->
                    BlockEntityType.Builder.of(HarpoonBlockEntity::new,
                                    ModBlocks.STICKY_HARPOON.get())
                            .build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<HarpoonBlockEntity>> HARPOON =
            BLOCK_ENTITIES.register("harpoon", () ->
                    BlockEntityType.Builder.of(HarpoonBlockEntity::new,
                                    ModBlocks.HARPOON.get())
                            .build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SpeedometerBlockEntity>> SPEEDOMETER =
            BLOCK_ENTITIES.register("speedometer", () ->
                    BlockEntityType.Builder.of(SpeedometerBlockEntity::new,
                                    ModBlocks.SPEEDOMETER.get())
                            .build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AutomationServerBlockEntity>> AUTOMATION_SERVER =
            BLOCK_ENTITIES.register("automation_server", () ->
                    BlockEntityType.Builder.of(AutomationServerBlockEntity::new,
                                    ModBlocks.AUTOMATION_SERVER.get())
                            .build(null));

    public static final DeferredHolder<BlockEntityType<?>,
            BlockEntityType<AnalogInverterBlockEntity>> ANALOG_INVERTER =
            BLOCK_ENTITIES.register("analog_inverter", () ->
                    BlockEntityType.Builder.of(AnalogInverterBlockEntity::new,
                                    ModBlocks.ANALOG_INVERTER.get())
                            .build(null));

    public static final DeferredHolder<BlockEntityType<?>,
            BlockEntityType<RotationLimiterBlockEntity>> ROTATION_LIMITER =
            BLOCK_ENTITIES.register("rotation_limiter", () ->
                    BlockEntityType.Builder.of(RotationLimiterBlockEntity::new,
                                    ModBlocks.ROTATION_LIMITER.get())
                            .build(null));

    public static void register(IEventBus eventBus) {
        BLOCK_ENTITIES.register(eventBus);
    }
}