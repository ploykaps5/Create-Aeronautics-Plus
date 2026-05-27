package org.ployka.create.create_aeronautics_plus.network;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.ployka.create.create_aeronautics_plus.Create_aeronautics_plus;
import org.ployka.create.create_aeronautics_plus.blockentity.RotationLimiterBlockEntity;

public record RotationLimiterUpdatePacket(BlockPos pos, float angleLimit)
        implements CustomPacketPayload {

    public static final Type<RotationLimiterUpdatePacket> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(
                    Create_aeronautics_plus.MODID, "rotation_limiter_update"));

    public static final StreamCodec<FriendlyByteBuf, RotationLimiterUpdatePacket> CODEC =
            StreamCodec.of(
                    (buf, pkt) -> {
                        buf.writeBlockPos(pkt.pos);
                        buf.writeFloat(pkt.angleLimit);
                    },
                    buf -> new RotationLimiterUpdatePacket(
                            buf.readBlockPos(), buf.readFloat())
            );

    @Override
    public Type<? extends CustomPacketPayload> type() { return TYPE; }

    public static void handle(RotationLimiterUpdatePacket pkt, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            if (ctx.player().level().getBlockEntity(pkt.pos)
                    instanceof RotationLimiterBlockEntity be) {
                be.setAngleLimitDeg(pkt.angleLimit);
            }
        });
    }
}