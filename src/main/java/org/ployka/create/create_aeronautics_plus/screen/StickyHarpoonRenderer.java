package org.ployka.create.create_aeronautics_plus.screen;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import org.ployka.create.create_aeronautics_plus.Create_aeronautics_plus;
import org.ployka.create.create_aeronautics_plus.block.HarpoonBlock;
import org.ployka.create.create_aeronautics_plus.blockentity.HarpoonBlockEntity;
import software.bernie.geckolib.renderer.GeoBlockRenderer;
import com.mojang.blaze3d.vertex.VertexConsumer;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.cache.object.GeoBone;
import javax.annotation.Nullable;

public class StickyHarpoonRenderer extends GeoBlockRenderer<HarpoonBlockEntity> {

    public StickyHarpoonRenderer(BlockEntityRendererProvider.Context context) {
        super(new StickyHarpoonModel());
    }

    @Override
    public void render(HarpoonBlockEntity entity, float partialTick,
                       PoseStack poseStack, MultiBufferSource bufferSource,
                       int packedLight, int packedOverlay) {
        poseStack.pushPose();

        Direction facing = entity.getBlockState().getValue(HarpoonBlock.FACING);
        float yRot = switch (facing) {
            case NORTH -> 0f;
            case SOUTH -> 180f;
            case EAST  -> 90f;
            case WEST  -> -90f;
            default    -> 0f;
        };

        poseStack.translate(0.5, 0.0, 0.5);
        poseStack.mulPose(Axis.YP.rotationDegrees(yRot));
        poseStack.translate(-0.5, 0.0, -0.5);

        super.render(entity, partialTick, poseStack, bufferSource,
                packedLight, packedOverlay);

        poseStack.popPose();
    }

    @Override
    public void preRender(PoseStack poseStack, HarpoonBlockEntity animatable,
                          software.bernie.geckolib.cache.object.BakedGeoModel model,
                          MultiBufferSource bufferSource,
                          com.mojang.blaze3d.vertex.VertexConsumer buffer,
                          boolean isReRender, float partialTick,
                          int packedLight, int packedOverlay, int colour) {
        super.preRender(poseStack, animatable, model, bufferSource, buffer,
                isReRender, partialTick, packedLight, packedOverlay, colour);

        software.bernie.geckolib.cache.object.GeoBone body = model.getBone("body").orElse(null);
        if (body != null) body.setRotY((float) Math.toRadians(animatable.getBodyYaw()));

        software.bernie.geckolib.cache.object.GeoBone trunk = model.getBone("trunk").orElse(null);
        if (trunk != null) trunk.setRotX((float) Math.toRadians(animatable.getTrunkPitch()));

        GeoBone spear = model.getBone("spear").orElse(null);
        if (spear != null) {
            float progress = animatable.getSpearProgress();
            spear.setPosZ(progress * 40f * 16f);
        } else {
            Create_aeronautics_plus.LOGGER.warn("Spear bone NOT FOUND!");
        }
    }

    @Override
    public RenderType getRenderType(HarpoonBlockEntity animatable,
                                    ResourceLocation texture,
                                    @Nullable MultiBufferSource bufferSource,
                                    float partialTick) {
        return RenderType.entityCutoutNoCull(texture);
    }
}