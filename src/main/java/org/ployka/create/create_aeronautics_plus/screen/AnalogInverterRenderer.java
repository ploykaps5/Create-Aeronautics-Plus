package org.ployka.create.create_aeronautics_plus.screen;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import org.ployka.create.create_aeronautics_plus.block.AnalogInverterBlock;
import org.ployka.create.create_aeronautics_plus.blockentity.AnalogInverterBlockEntity;
import software.bernie.geckolib.renderer.GeoBlockRenderer;

import javax.annotation.Nullable;

public class AnalogInverterRenderer extends GeoBlockRenderer<AnalogInverterBlockEntity> {

    public AnalogInverterRenderer(BlockEntityRendererProvider.Context context) {
        super(new AnalogInverterModel());
    }

    @Override
    public net.minecraft.client.renderer.RenderType getRenderType(
            AnalogInverterBlockEntity animatable, ResourceLocation texture,
            @Nullable net.minecraft.client.renderer.MultiBufferSource bufferSource,
            float partialTick) {
        return net.minecraft.client.renderer.RenderType.entityCutoutNoCull(texture);
    }

    @Override
    public void render(AnalogInverterBlockEntity entity, float partialTick,
                       PoseStack poseStack, MultiBufferSource bufferSource,
                       int packedLight, int packedOverlay) {

        poseStack.pushPose();
        poseStack.translate(0.5, 0, 0.5);

        Direction facing = entity.getBlockState().getValue(AnalogInverterBlock.FACING);
        float rotation = switch (facing) {
            case NORTH -> 0f;
            case SOUTH -> 180f;
            case EAST  -> 90f;
            case WEST  -> -90f;
            default    -> 0f;
        };
        poseStack.mulPose(Axis.YP.rotationDegrees(rotation));
        poseStack.translate(-0.5, 0, -0.5);

        super.render(entity, partialTick, poseStack, bufferSource,
                packedLight, packedOverlay);

        poseStack.popPose();
    }
}