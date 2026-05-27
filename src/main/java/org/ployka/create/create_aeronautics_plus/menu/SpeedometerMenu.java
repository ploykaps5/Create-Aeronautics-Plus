package org.ployka.create.create_aeronautics_plus.menu;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.BlockPos;
import org.ployka.create.create_aeronautics_plus.blockentity.SpeedometerBlockEntity;
import org.ployka.create.create_aeronautics_plus.registry.ModBlocks;
import org.ployka.create.create_aeronautics_plus.registry.ModMenuTypes;
import net.minecraft.world.level.block.entity.BlockEntity;

public class SpeedometerMenu extends AbstractContainerMenu {

    private final SpeedometerBlockEntity blockEntity;
    private final ContainerLevelAccess access;

    // Конструктор для открытия с сервера
    public SpeedometerMenu(int id, Inventory inventory, SpeedometerBlockEntity blockEntity) {
        super(ModMenuTypes.SPEEDOMETER_MENU.get(), id);
        this.blockEntity = blockEntity;
        this.access = ContainerLevelAccess.create(blockEntity.getLevel(),
                blockEntity.getBlockPos());
        addPlayerInventory(inventory);
        addPlayerHotbar(inventory);
    }

    // Конструктор для открытия с клиента (через FriendlyByteBuf)
    public SpeedometerMenu(int id, Inventory inventory, FriendlyByteBuf buf) {
        this(id, inventory, getBlockEntity(inventory, buf));
    }

    private static SpeedometerBlockEntity getBlockEntity(Inventory inventory,
                                                         FriendlyByteBuf buf) {
        BlockPos pos = buf.readBlockPos();
        BlockEntity be = inventory.player.level().getBlockEntity(pos);
        if (be instanceof SpeedometerBlockEntity speedometer) {
            return speedometer;
        }
        throw new IllegalStateException("No SpeedometerBlockEntity at " + pos);
    }

    public SpeedometerBlockEntity getBlockEntity() {
        return blockEntity;
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(access, player, ModBlocks.SPEEDOMETER.get());
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    // Инвентарь игрока (3 ряда по 9)
    private void addPlayerInventory(Inventory inventory) {
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(inventory,
                        col + row * 9 + 9,
                        8 + col * 18,
                        84 + row * 18));
            }
        }
    }

    // Хотбар игрока
    private void addPlayerHotbar(Inventory inventory) {
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(inventory, col, 8 + col * 18, 142));
        }
    }
}