package org.ployka.create.create_aeronautics_plus.menu;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.ployka.create.create_aeronautics_plus.blockentity.RotationLimiterBlockEntity;
import org.ployka.create.create_aeronautics_plus.registry.ModBlocks;
import org.ployka.create.create_aeronautics_plus.registry.ModMenuTypes;

public class RotationLimiterMenu extends AbstractContainerMenu {

    private final RotationLimiterBlockEntity blockEntity;
    private final ContainerLevelAccess access;

    public RotationLimiterMenu(int id, Inventory inventory,
                               RotationLimiterBlockEntity blockEntity) {
        super(ModMenuTypes.ROTATION_LIMITER_MENU.get(), id);
        this.blockEntity = blockEntity;
        this.access = ContainerLevelAccess.create(
                blockEntity.getLevel(), blockEntity.getBlockPos());
        addPlayerInventory(inventory);
        addPlayerHotbar(inventory);
    }

    public RotationLimiterMenu(int id, Inventory inventory, FriendlyByteBuf buf) {
        this(id, inventory, getBlockEntity(inventory, buf));
    }

    private static RotationLimiterBlockEntity getBlockEntity(Inventory inventory,
                                                             FriendlyByteBuf buf) {
        BlockPos pos = buf.readBlockPos();
        BlockEntity be = inventory.player.level().getBlockEntity(pos);
        if (be instanceof RotationLimiterBlockEntity limiter) return limiter;
        throw new IllegalStateException("No RotationLimiterBlockEntity at " + pos);
    }

    public RotationLimiterBlockEntity getBlockEntity() { return blockEntity; }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(access, player, ModBlocks.ROTATION_LIMITER.get());
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    private void addPlayerInventory(Inventory inventory) {
        for (int row = 0; row < 3; row++)
            for (int col = 0; col < 9; col++)
                this.addSlot(new Slot(inventory, col + row * 9 + 9,
                        8 + col * 18, 100 + row * 18));
    }

    private void addPlayerHotbar(Inventory inventory) {
        for (int col = 0; col < 9; col++)
            this.addSlot(new Slot(inventory, col, 8 + col * 18, 158));
    }
}