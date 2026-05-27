package org.ployka.create.create_aeronautics_plus.network;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.ployka.create.create_aeronautics_plus.Create_aeronautics_plus;

public record HarpoonModePacket(BlockPos pos, boolean entering)
        implements CustomPacketPayload {

    public static final Type<HarpoonModePacket> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(
                    Create_aeronautics_plus.MODID, "harpoon_mode"));

    public static final StreamCodec<FriendlyByteBuf, HarpoonModePacket> CODEC =
            StreamCodec.of(
                    (buf, pkt) -> {
                        buf.writeBlockPos(pkt.pos);
                        buf.writeBoolean(pkt.entering);
                    },
                    buf -> new HarpoonModePacket(buf.readBlockPos(), buf.readBoolean())
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(HarpoonModePacket pkt, IPayloadContext ctx) {
        // Пока просто логируем — расширим позже
    }
}