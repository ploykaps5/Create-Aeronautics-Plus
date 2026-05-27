package org.ployka.create.create_aeronautics_plus.blockentity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.ployka.create.create_aeronautics_plus.block.HarpoonBlock;
import org.ployka.create.create_aeronautics_plus.block.StickyHarpoonBlock;
import org.ployka.create.create_aeronautics_plus.registry.ModBlockEntities;
import software.bernie.geckolib.animatable.GeoBlockEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.*;
import software.bernie.geckolib.util.GeckoLibUtil;

public class HarpoonBlockEntity extends net.minecraft.world.level.block.entity.BlockEntity
        implements GeoBlockEntity {

    // Анимации
    private static final RawAnimation FIRE_ANIM =
            RawAnimation.begin().then("fire", Animation.LoopType.PLAY_ONCE);
    private static final RawAnimation RETRACT_ANIM =
            RawAnimation.begin().then("retract", Animation.LoopType.PLAY_ONCE);
    private static final RawAnimation IDLE_ANIM =
            RawAnimation.begin().then("idle", Animation.LoopType.LOOP);
    private static final RawAnimation REEL_FIRE_ANIM =
            RawAnimation.begin().then("reel_fire", Animation.LoopType.LOOP);
    private static final RawAnimation REEL_RETRACT_ANIM =
            RawAnimation.begin().then("reel_retract", Animation.LoopType.LOOP);

    private final AnimatableInstanceCache cache =
            GeckoLibUtil.createInstanceCache(this);

    // ==========================================
    // Углы наведения
    // ==========================================
    // body — вращение по Y (горизонталь), в градусах
    private float bodyYaw = 0f;
    // trunk — вращение по X (вертикаль), в градусах, ограничено [-45, 45]
    private float trunkPitch = 0f;

    // ==========================================
    // Состояние снаряда
    // ==========================================
    private boolean fired = false;
    private boolean attached = false;
    private boolean reeling = false;

    // Прогресс полёта снаряда (0.0 = у ствола, 1.0 = максимальная дальность)
    private float spearProgress = 0f;
    private static final float SPEAR_SPEED = 0.08f; // блоков за тик
    private static final int MAX_RANGE = 40;

    // Позиция куда прикрепился snаряд
    private BlockPos attachedPos = null;

    public HarpoonBlockEntity(BlockPos pos, BlockState state) {
        super(state.getBlock() instanceof StickyHarpoonBlock
                        ? ModBlockEntities.STICKY_HARPOON.get()
                        : ModBlockEntities.HARPOON.get(),
                pos, state);
    }
    // ==========================================
    // Управление выстрелом
    // ==========================================

    public void fire() {
        if (fired) return;
        fired = true;
        reeling = true;
        spearProgress = 0f;
        attachedPos = null;
        setChanged();
        if (level != null) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
    }

    public void retract() {
        fired = false;
        attached = false;
        reeling = false;
        attachedPos = null;
        spearProgress = 0f;
        setChanged();
        if (level != null) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
    }

    // ==========================================
    // Наведение
    // ==========================================

    public void setBodyYaw(float yaw) {
        this.bodyYaw = yaw % 360f;
        setChanged();
    }

    public void setTrunkPitch(float pitch) {
        // Ограничиваем вертикальный угол
        this.trunkPitch = Math.max(-45f, Math.min(45f, pitch));
        setChanged();
    }

    public float getBodyYaw() { return bodyYaw; }
    public float getTrunkPitch() { return trunkPitch; }

    // ==========================================
    // Состояние
    // ==========================================

    public boolean isFired() { return fired; }
    public boolean isAttached() { return attached; }
    public boolean isReeling() { return reeling; }
    public float getSpearProgress() { return spearProgress; }
    public BlockPos getAttachedPos() { return attachedPos; }

    public boolean isSticky() {
        return getBlockState().getBlock() instanceof StickyHarpoonBlock;
    }

    // Позиция spear в мировых координатах (для рендера цепи)
    public net.minecraft.world.phys.Vec3 getSpearWorldPos() {
        Direction facing = getBlockState().getValue(HarpoonBlock.FACING);
        double distance = spearProgress * MAX_RANGE;
        return net.minecraft.world.phys.Vec3.atCenterOf(worldPosition)
                .add(facing.getStepX() * distance,
                        facing.getStepY() * distance,
                        facing.getStepZ() * distance);
    }

    // ==========================================
    // Тик сервера — движение snаряда
    // ==========================================

    public static void tick(Level level, BlockPos pos,
                            BlockState state, HarpoonBlockEntity be) {
        if (level.isClientSide) return;
        if (!be.fired || be.attached) return;

        be.spearProgress += SPEAR_SPEED;

        if (be.spearProgress >= 1f) {
            be.spearProgress = 1f;
            be.attached = true;
            be.reeling = false;
            Direction facing = state.getValue(HarpoonBlock.FACING);
            be.attachedPos = pos.relative(facing, MAX_RANGE);
            be.setChanged();
            level.sendBlockUpdated(pos, state, state, 3); // отправляем клиенту
            return;
        }

        Direction facing = state.getValue(HarpoonBlock.FACING);
        int currentDist = (int)(be.spearProgress * MAX_RANGE);
        BlockPos checkPos = pos.relative(facing, currentDist + 1);

        if (!level.getBlockState(checkPos).isAir()) {
            be.spearProgress = (float)(currentDist + 1) / MAX_RANGE;
            be.attached = true;
            be.reeling = false;
            be.attachedPos = checkPos;
            be.setChanged();
            level.sendBlockUpdated(pos, state, state, 3);
            return;
        }

        // Отправляем обновление клиенту каждый тик пока летит
        level.sendBlockUpdated(pos, state, state, 3);
        be.setChanged();
    }

    // ==========================================
    // GeckoLib — регистрация анимаций
    // ==========================================

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public net.minecraft.nbt.CompoundTag getUpdateTag(net.minecraft.core.HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {

        // Контроллер снаряда
        controllers.add(new AnimationController<>(
                this, "main_controller", 0, state -> {
            if (fired && !attached) {
                return state.setAndContinue(FIRE_ANIM);
            }
            if (!fired && spearProgress > 0) {
                return state.setAndContinue(RETRACT_ANIM);
            }
            return state.setAndContinue(IDLE_ANIM);
        }));

        // Контроллер катушки
        controllers.add(new AnimationController<>(
                this, "reel_controller", 2, state -> {
            if (reeling) return state.setAndContinue(REEL_FIRE_ANIM);
            if (!fired && spearProgress > 0) return state.setAndContinue(REEL_RETRACT_ANIM);
            return state.setAndContinue(IDLE_ANIM);
        }));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }

    // ==========================================
    // NBT
    // ==========================================

    @Override
    protected void saveAdditional(CompoundTag tag,
                                  net.minecraft.core.HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putBoolean("Fired", fired);
        tag.putBoolean("Attached", attached);
        tag.putBoolean("Reeling", reeling);
        tag.putFloat("BodyYaw", bodyYaw);
        tag.putFloat("TrunkPitch", trunkPitch);
        tag.putFloat("SpearProgress", spearProgress);
        if (attachedPos != null) {
            tag.putInt("AttachedX", attachedPos.getX());
            tag.putInt("AttachedY", attachedPos.getY());
            tag.putInt("AttachedZ", attachedPos.getZ());
        }
    }

    @Override
    public void loadAdditional(CompoundTag tag,
                               net.minecraft.core.HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        fired = tag.getBoolean("Fired");
        attached = tag.getBoolean("Attached");
        reeling = tag.getBoolean("Reeling");
        bodyYaw = tag.getFloat("BodyYaw");
        trunkPitch = tag.getFloat("TrunkPitch");
        spearProgress = tag.getFloat("SpearProgress");
        if (tag.contains("AttachedX")) {
            attachedPos = new BlockPos(
                    tag.getInt("AttachedX"),
                    tag.getInt("AttachedY"),
                    tag.getInt("AttachedZ"));
        }
    }
}