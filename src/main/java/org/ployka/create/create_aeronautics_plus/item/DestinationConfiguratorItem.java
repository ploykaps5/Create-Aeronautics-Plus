package org.ployka.create.create_aeronautics_plus.item;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.nbt.CompoundTag;

import java.util.List;

public class DestinationConfiguratorItem extends Item {

    // Ключи для хранилища
    public static final String TAG_X = "DestX";
    public static final String TAG_Y = "DestY";
    public static final String TAG_Z = "DestZ";
    public static final String TAG_NAME = "DestName";
    public static final String TAG_DIMENSION = "DestDimension";

    public DestinationConfiguratorItem(Properties properties) {
        super(properties);
    }

    // Записать точку назначения в предмет через CustomData компонент
    public static void setDestination(ItemStack stack, BlockPos pos,
                                      String name, String dimension) {
        // Получаем существующий CustomData или создаём новый
        CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)
                .copyTag();
        tag.putInt(TAG_X, pos.getX());
        tag.putInt(TAG_Y, pos.getY());
        tag.putInt(TAG_Z, pos.getZ());
        tag.putString(TAG_NAME, name);
        tag.putString(TAG_DIMENSION, dimension);
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
    }

    // Проверить есть ли записанная точка
    public static boolean hasDestination(ItemStack stack) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        if (data == null) return false;
        return data.copyTag().contains(TAG_X);
    }

    // Вспомогательный метод — получить тег
    private static CompoundTag getTag(ItemStack stack) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        if (data == null) return new CompoundTag();
        return data.copyTag();
    }

    // Получить координаты из предмета
    public static BlockPos getDestination(ItemStack stack) {
        if (!hasDestination(stack)) return BlockPos.ZERO;
        CompoundTag tag = getTag(stack);
        return new BlockPos(
                tag.getInt(TAG_X),
                tag.getInt(TAG_Y),
                tag.getInt(TAG_Z)
        );
    }

    // Получить имя точки
    public static String getDestinationName(ItemStack stack) {
        if (!hasDestination(stack)) return "";
        return getTag(stack).getString(TAG_NAME);
    }

    // Получить измерение
    public static String getDestinationDimension(ItemStack stack) {
        if (!hasDestination(stack)) return "";
        return getTag(stack).getString(TAG_DIMENSION);
    }

    // Подсказка при наведении в инвентаре
    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context,
                                List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        if (hasDestination(stack)) {
            BlockPos pos = getDestination(stack);
            String name = getDestinationName(stack);
            String dim = getDestinationDimension(stack);

            tooltipComponents.add(Component.translatable(
                    "item.create_aeronautics_plus.destination_configurator.tooltip.name",
                    name).withStyle(ChatFormatting.GOLD));
            tooltipComponents.add(Component.translatable(
                    "item.create_aeronautics_plus.destination_configurator.tooltip.coords",
                    pos.getX(), pos.getY(), pos.getZ()).withStyle(ChatFormatting.GRAY));
            tooltipComponents.add(Component.translatable(
                    "item.create_aeronautics_plus.destination_configurator.tooltip.dim",
                    dim).withStyle(ChatFormatting.DARK_GRAY));
        } else {
            tooltipComponents.add(Component.translatable(
                            "item.create_aeronautics_plus.destination_configurator.tooltip.empty")
                    .withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
        }
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
    }
}