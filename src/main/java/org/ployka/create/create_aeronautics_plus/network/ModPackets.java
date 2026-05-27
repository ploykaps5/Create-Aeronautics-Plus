package org.ployka.create.create_aeronautics_plus.network;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public class ModPackets {

    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(ModPackets::registerPackets);
    }

    private static void registerPackets(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");

        registrar.playToServer(
                HarpoonAimPacket.TYPE,
                HarpoonAimPacket.CODEC,
                HarpoonAimPacket::handle);

        registrar.playToServer(
                HarpoonFirePacket.TYPE,
                HarpoonFirePacket.CODEC,
                HarpoonFirePacket::handle);

        registrar.playToServer(
                HarpoonModePacket.TYPE,
                HarpoonModePacket.CODEC,
                HarpoonModePacket::handle);

        registrar.playToServer(
                RotationLimiterUpdatePacket.TYPE,
                RotationLimiterUpdatePacket.CODEC,
                RotationLimiterUpdatePacket::handle);




    }
}