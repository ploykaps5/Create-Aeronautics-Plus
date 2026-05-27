package org.ployka.create.create_aeronautics_plus.network;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.ployka.create.create_aeronautics_plus.Create_aeronautics_plus;
import org.ployka.create.create_aeronautics_plus.blockentity.HarpoonBlockEntity;

public record HarpoonAimPacket(BlockPos pos, float yaw, float pitch)
        implements CustomPacketPayload {

    public static final Type<HarpoonAimPacket> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(
                    Create_aeronautics_plus.MODID, "harpoon_aim"));

    public static final StreamCodec<FriendlyByteBuf, HarpoonAimPacket> CODEC =
            StreamCodec.of(
                    (buf, pkt) -> {
                        buf.writeBlockPos(pkt.pos);
                        buf.writeFloat(pkt.yaw);
                        buf.writeFloat(pkt.pitch);
                    },
                    buf -> new HarpoonAimPacket(
                            buf.readBlockPos(),
                            buf.readFloat(),
                            buf.readFloat())
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(HarpoonAimPacket pkt, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            if (ctx.player().level().getBlockEntity(pkt.pos)
                    instanceof HarpoonBlockEntity be) {
                be.setBodyYaw(pkt.yaw);
                be.setTrunkPitch(pkt.pitch);
            }
        });
    }
}