package org.ployka.create.create_aeronautics_plus;

import com.mojang.logging.LogUtils;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import org.ployka.create.create_aeronautics_plus.network.ModPackets;
import org.ployka.create.create_aeronautics_plus.registry.*;
import org.ployka.create.create_aeronautics_plus.screen.*;
import org.slf4j.Logger;

@Mod(Create_aeronautics_plus.MODID)
public class Create_aeronautics_plus {

    public static final String MODID = "create_aeronautics_plus";
    public static final Logger LOGGER = LogUtils.getLogger();

    public Create_aeronautics_plus(IEventBus modEventBus, ModContainer modContainer) {
        ModBlocks.register(modEventBus);
        ModItems.register(modEventBus);
        ModBlockEntities.register(modEventBus);
        ModMenuTypes.register(modEventBus);
        ModCreativeTabs.register(modEventBus);
        ModPackets.register(modEventBus);

        LOGGER.info("Create Aeronautics Plus: инициализация завершена!");
    }

    @EventBusSubscriber(modid = MODID, value = Dist.CLIENT)
    public static class ClientEvents {

        @SubscribeEvent
        public static void registerScreens(RegisterMenuScreensEvent event) {
            event.register(ModMenuTypes.SPEEDOMETER_MENU.get(),
                    SpeedometerScreen::new);
            event.register(ModMenuTypes.AUTOMATION_SERVER_MENU.get(),
                    AutomationServerScreen::new);
            event.register(ModMenuTypes.ROTATION_LIMITER_MENU.get(),
                    RotationLimiterScreen::new);
        }

        @SubscribeEvent
        public static void registerRenderers(
                net.neoforged.neoforge.client.event.EntityRenderersEvent.RegisterRenderers event) {
            event.registerBlockEntityRenderer(
                    ModBlockEntities.HARPOON.get(), HarpoonRenderer::new);
            event.registerBlockEntityRenderer(
                    ModBlockEntities.STICKY_HARPOON.get(), StickyHarpoonRenderer::new);
            event.registerBlockEntityRenderer(
                    ModBlockEntities.SPEEDOMETER.get(), SpeedometerRenderer::new);
            event.registerBlockEntityRenderer(
                    ModBlockEntities.ANALOG_INVERTER.get(), AnalogInverterRenderer::new);
        }
    }
}