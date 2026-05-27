package org.ployka.create.create_aeronautics_plus.registry;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.ployka.create.create_aeronautics_plus.Create_aeronautics_plus;
import org.ployka.create.create_aeronautics_plus.block.*;
import org.ployka.create.create_aeronautics_plus.block.AnalogInverterBlock;
import org.ployka.create.create_aeronautics_plus.blockentity.RotationLimiterBlockEntity;
import org.ployka.create.create_aeronautics_plus.block.RotationLimiterBlock;

public class ModBlocks {

    public static final DeferredRegister.Blocks BLOCKS =
            DeferredRegister.createBlocks(Create_aeronautics_plus.MODID);

    // Гарпун
    public static final DeferredBlock<HarpoonBlock> HARPOON =
            BLOCKS.register("harpoon",
                    () -> new HarpoonBlock(BlockBehaviour.Properties.of()
                            .mapColor(MapColor.METAL)
                            .strength(3.0f)
                            .requiresCorrectToolForDrops()
                            .noOcclusion()));

    // Липкий гарпун
    public static final DeferredBlock<StickyHarpoonBlock> STICKY_HARPOON =
            BLOCKS.register("sticky_harpoon",
                    () -> new StickyHarpoonBlock(BlockBehaviour.Properties.of()
                            .mapColor(MapColor.COLOR_GREEN)
                            .strength(3.0f)
                            .requiresCorrectToolForDrops()
                            .noOcclusion()));

    // Спидометр
    public static final DeferredBlock<SpeedometerBlock> SPEEDOMETER =
            BLOCKS.register("speedometer",
                    () -> new SpeedometerBlock(BlockBehaviour.Properties.of()
                            .mapColor(MapColor.METAL)
                            .strength(2.0f)
                            .requiresCorrectToolForDrops()
                            .noOcclusion()));

    // Сервер автоматизации
    public static final DeferredBlock<AutomationServerBlock> AUTOMATION_SERVER =
            BLOCKS.register("automation_server",
                    () -> new AutomationServerBlock(BlockBehaviour.Properties.of()
                            .mapColor(MapColor.METAL)
                            .strength(3.5f)
                            .requiresCorrectToolForDrops().noOcclusion()));


    // Аналоговый инвертор
    public static final DeferredBlock<AnalogInverterBlock> ANALOG_INVERTER =
            BLOCKS.register("analog_inverter",
                    () -> new AnalogInverterBlock(BlockBehaviour.Properties.of()
                            .mapColor(MapColor.METAL)
                            .strength(2.0f)
                            .requiresCorrectToolForDrops()
                            .noOcclusion()));

    // Ограничитель поворота
    public static final DeferredBlock<RotationLimiterBlock> ROTATION_LIMITER =
            BLOCKS.register("rotation_limiter",
                    () -> new RotationLimiterBlock(BlockBehaviour.Properties.of()
                            .mapColor(MapColor.METAL)
                            .strength(3.0f)
                            .requiresCorrectToolForDrops()
                            .noOcclusion()));

    public static void register(IEventBus eventBus) {
        BLOCKS.register(eventBus);
    }

    // Регистрация BlockItem для каждого блока
    public static final net.neoforged.neoforge.registries.DeferredItem<net.minecraft.world.item.BlockItem> HARPOON_ITEM =
            ModItems.ITEMS.registerSimpleBlockItem("harpoon", HARPOON);

    public static final net.neoforged.neoforge.registries.DeferredItem<net.minecraft.world.item.BlockItem> STICKY_HARPOON_ITEM =
            ModItems.ITEMS.registerSimpleBlockItem("sticky_harpoon", STICKY_HARPOON);

    public static final net.neoforged.neoforge.registries.DeferredItem<net.minecraft.world.item.BlockItem> SPEEDOMETER_ITEM =
            ModItems.ITEMS.registerSimpleBlockItem("speedometer", SPEEDOMETER);

    public static final net.neoforged.neoforge.registries.DeferredItem<net.minecraft.world.item.BlockItem> AUTOMATION_SERVER_ITEM =
            ModItems.ITEMS.registerSimpleBlockItem("automation_server", AUTOMATION_SERVER);

    public static final DeferredItem<BlockItem> ANALOG_INVERTER_ITEM =
            ModItems.ITEMS.registerSimpleBlockItem("analog_inverter", ANALOG_INVERTER);

    public static final DeferredItem<BlockItem> ROTATION_LIMITER_ITEM =
            ModItems.ITEMS.registerSimpleBlockItem("rotation_limiter", ROTATION_LIMITER);
}