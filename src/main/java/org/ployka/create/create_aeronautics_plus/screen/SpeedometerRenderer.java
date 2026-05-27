package org.ployka.create.create_aeronautics_plus.screen;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import org.ployka.create.create_aeronautics_plus.blockentity.SpeedometerBlockEntity;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.renderer.GeoBlockRenderer;

import javax.annotation.Nullable;

public class SpeedometerRenderer extends GeoBlockRenderer<SpeedometerBlockEntity> {

    private static final float MAX_SPEED = 50f; // м/с при максимальном отклонении
    // Стрелка поворачивается от -135° до +135° (270° диапазон)
    private static final float MIN_ANGLE = -135f;
    private static final float MAX_ANGLE = 135f;

    public SpeedometerRenderer(BlockEntityRendererProvider.Context context) {
        super(new SpeedometerModel());
    }

    @Override
    public net.minecraft.client.renderer.RenderType getRenderType(
            SpeedometerBlockEntity animatable, ResourceLocation texture,
            @Nullable net.minecraft.client.renderer.MultiBufferSource bufferSource,
            float partialTick) {
        return net.minecraft.client.renderer.RenderType.entityCutoutNoCull(texture);
    }

    @Override
    public void applyRenderLayersForBone(PoseStack poseStack,
                                         SpeedometerBlockEntity animatable,
                                         GeoBone bone,
                                         net.minecraft.client.renderer.RenderType renderType,
                                         MultiBufferSource bufferSource,
                                         VertexConsumer buffer,
                                         float partialTick,
                                         int packedLight,
                                         int packedOverlay) {
        // Вращаем стрелку по скорости
        if (bone.getName().equals("needle")) {
            float speed = animatable.getCurrentSpeed();
            float fraction = Math.min(speed / MAX_SPEED, 1f);
            float angle = MIN_ANGLE + fraction * (MAX_ANGLE - MIN_ANGLE);
            // Стрелка вращается по оси Z
            bone.setRotZ((float) Math.toRadians(angle));
        }

        super.applyRenderLayersForBone(poseStack, animatable, bone,
                renderType, bufferSource, buffer,
                partialTick, packedLight, packedOverlay);
    }
}