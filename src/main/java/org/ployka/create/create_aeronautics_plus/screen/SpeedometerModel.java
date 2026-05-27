package org.ployka.create.create_aeronautics_plus.screen;

import net.minecraft.resources.ResourceLocation;
import org.ployka.create.create_aeronautics_plus.Create_aeronautics_plus;
import org.ployka.create.create_aeronautics_plus.blockentity.SpeedometerBlockEntity;
import software.bernie.geckolib.model.GeoModel;

public class SpeedometerModel extends GeoModel<SpeedometerBlockEntity> {

    @Override
    public ResourceLocation getModelResource(SpeedometerBlockEntity entity) {
        return ResourceLocation.fromNamespaceAndPath(
                Create_aeronautics_plus.MODID, "geo/speedometer.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(SpeedometerBlockEntity entity) {
        return ResourceLocation.fromNamespaceAndPath(
                Create_aeronautics_plus.MODID,
                "textures/block/speedometer.png");
    }

    @Override
    public ResourceLocation getAnimationResource(SpeedometerBlockEntity entity) {
        return ResourceLocation.fromNamespaceAndPath(
                Create_aeronautics_plus.MODID,
                "animations/speedometer.animation.json");
    }
}