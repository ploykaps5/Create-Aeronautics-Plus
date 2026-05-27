package org.ployka.create.create_aeronautics_plus.screen;

import net.minecraft.resources.ResourceLocation;
import org.ployka.create.create_aeronautics_plus.Create_aeronautics_plus;
import org.ployka.create.create_aeronautics_plus.blockentity.HarpoonBlockEntity;
import software.bernie.geckolib.model.GeoModel;

public class HarpoonModel extends GeoModel<HarpoonBlockEntity> {

    @Override
    public ResourceLocation getModelResource(HarpoonBlockEntity entity) {
        return ResourceLocation.fromNamespaceAndPath(
                Create_aeronautics_plus.MODID, "geo/harpoon.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(HarpoonBlockEntity entity) {
        if (entity.isSticky()) {
            return ResourceLocation.fromNamespaceAndPath(
                    Create_aeronautics_plus.MODID,
                    "textures/block/sticky_harpoon.png");
        }
        return ResourceLocation.fromNamespaceAndPath(
                Create_aeronautics_plus.MODID,
                "textures/block/harpoon.png");
    }

    @Override
    public ResourceLocation getAnimationResource(HarpoonBlockEntity entity) {
        return ResourceLocation.fromNamespaceAndPath(
                Create_aeronautics_plus.MODID,
                "animations/harpoon.animation.json");
    }
}