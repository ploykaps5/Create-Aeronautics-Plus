package org.ployka.create.create_aeronautics_plus.network;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.ployka.create.create_aeronautics_plus.Create_aeronautics_plus;
import org.ployka.create.create_aeronautics_plus.blockentity.HarpoonBlockEntity;

public record HarpoonFirePacket(BlockPos pos) implements CustomPacketPayload {

    public static final Type<HarpoonFirePacket> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(
                    Create_aeronautics_plus.MODID, "harpoon_fire"));

    public static final StreamCodec<FriendlyByteBuf, HarpoonFirePacket> CODEC =
            StreamCodec.of(
                    (buf, pkt) -> buf.writeBlockPos(pkt.pos),
                    buf -> new HarpoonFirePacket(buf.readBlockPos())
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(HarpoonFirePacket pkt, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            if (ctx.player().level().getBlockEntity(pkt.pos)
                    instanceof HarpoonBlockEntity be) {
                if (be.isFired()) {
                    be.retract();
                } else {
                    be.fire();
                }
            }
        });
    }
}