package org.ployka.create.create_aeronautics_plus.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;
import org.ployka.create.create_aeronautics_plus.Create_aeronautics_plus;
import org.ployka.create.create_aeronautics_plus.blockentity.AnalogInverterBlockEntity;
import org.ployka.create.create_aeronautics_plus.registry.ModBlockEntities;

public class AnalogInverterBlock extends BaseEntityBlock {

    public static final MapCodec<AnalogInverterBlock> CODEC =
            simpleCodec(AnalogInverterBlock::new);

    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    public AnalogInverterBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(
            StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    private static final VoxelShape SHAPE_NORTH = Block.box(0, 0, 0, 16, 2, 16);
    private static final VoxelShape SHAPE_SOUTH = Block.box(0, 0, 0, 16, 2, 16);
    private static final VoxelShape SHAPE_EAST  = Block.box(0, 0, 0, 16, 2, 16);
    private static final VoxelShape SHAPE_WEST  = Block.box(0, 0, 0, 16, 2, 16);

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level,
                               BlockPos pos, CollisionContext context) {
        return Block.box(0, 0, 0, 16, 2, 16);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState()
                .setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    public boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    public int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        BlockEntity be = level.getBlockEntity(pos);
        if (be instanceof AnalogInverterBlockEntity inverter) {
            return inverter.getOutputSignal();
        }
        return 0;
    }
    
    @Override
    public void neighborChanged(BlockState state, Level level, BlockPos pos,
                                Block block, BlockPos fromPos, boolean isMoving) {
        if (!level.isClientSide) {
            BlockEntity be = level.getBlockEntity(pos);
            if (be instanceof AnalogInverterBlockEntity inverter) {
                inverter.updateSignal(level, pos, state);
            }
        }
    }

    // Читаем входной сигнал с задней стороны блока
    public static int getInputSignal(Level level, BlockPos pos, BlockState state) {
        Direction facing = state.getValue(FACING);
        Direction inputDir = facing.getOpposite();
        BlockPos inputPos = pos.relative(inputDir);

        // Аналоговый сигнал (компаратор, детектор блоков)
        BlockState inputState = level.getBlockState(inputPos);
        if (inputState.hasAnalogOutputSignal()) {
            return inputState.getAnalogOutputSignal(level, inputPos);
        }

        // Обычный редстоун сигнал идущий В нашу сторону
        // Сигнал который блок inputPos выдаёт в сторону facing (то есть к нам)
        int signal = level.getSignal(inputPos, facing);
        return signal;
    }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos,
                        BlockState oldState, boolean isMoving) {
        if (!level.isClientSide) {
            BlockEntity be = level.getBlockEntity(pos);
            if (be instanceof AnalogInverterBlockEntity inverter) {
                inverter.updateSignal(level, pos, state);
            }
        }
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new AnalogInverterBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level,
                                                                  BlockState state,
                                                                  BlockEntityType<T> type) {
        return createTickerHelper(type, ModBlockEntities.ANALOG_INVERTER.get(),
                AnalogInverterBlockEntity::tick);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.ENTITYBLOCK_ANIMATED;
    }
}