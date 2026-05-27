package org.ployka.create.create_aeronautics_plus.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import org.ployka.create.create_aeronautics_plus.blockentity.HarpoonBlockEntity;
import org.ployka.create.create_aeronautics_plus.registry.ModBlockEntities;

import javax.annotation.Nullable;

public class StickyHarpoonBlock extends HarpoonBlock {

    // Липкий гарпун наследует всю логику обычного
    // но отличается поведением в HarpoonBlockEntity (isSticky = true)
    public StickyHarpoonBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    public net.minecraft.world.phys.shapes.VoxelShape getShape(BlockState state,
                                                               net.minecraft.world.level.BlockGetter level, BlockPos pos,
                                                               net.minecraft.world.phys.shapes.CollisionContext context) {
        return net.minecraft.world.phys.shapes.Shapes.block();
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
                                                                  BlockEntityType<T> type) {
        return createTickerHelper(type, ModBlockEntities.STICKY_HARPOON.get(),
                HarpoonBlockEntity::tick);
    }

    public boolean isSticky() {
        return true;
    }
}