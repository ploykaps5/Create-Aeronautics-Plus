package org.ployka.create.create_aeronautics_plus.screen;

import net.minecraft.resources.ResourceLocation;
import org.ployka.create.create_aeronautics_plus.Create_aeronautics_plus;
import org.ployka.create.create_aeronautics_plus.blockentity.AnalogInverterBlockEntity;
import software.bernie.geckolib.model.GeoModel;

public class AnalogInverterModel extends GeoModel<AnalogInverterBlockEntity> {

    @Override
    public ResourceLocation getModelResource(AnalogInverterBlockEntity entity) {
        return ResourceLocation.fromNamespaceAndPath(
                Create_aeronautics_plus.MODID, "geo/analog_inverter.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(AnalogInverterBlockEntity entity) {
        return ResourceLocation.fromNamespaceAndPath(
                Create_aeronautics_plus.MODID,
                "textures/block/analog_inverter.png");
    }

    @Override
    public ResourceLocation getAnimationResource(AnalogInverterBlockEntity entity) {
        return ResourceLocation.fromNamespaceAndPath(
                Create_aeronautics_plus.MODID,
                "animations/analog_inverter.animation.json");
    }
}