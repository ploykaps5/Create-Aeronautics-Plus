package org.ployka.create.create_aeronautics_plus.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.ployka.create.create_aeronautics_plus.Create_aeronautics_plus;

public class ModCreativeTabs {

    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Create_aeronautics_plus.MODID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MAIN_TAB =
            CREATIVE_TABS.register("main_tab", () ->
                    CreativeModeTab.builder()
                            .title(Component.translatable("itemGroup.create_aeronautics_plus"))
                            .icon(() -> new net.minecraft.world.item.ItemStack(ModItems.DESTINATION_CONFIGURATOR.get()))
                            .displayItems((params, output) -> {
                                output.accept(ModItems.DESTINATION_CONFIGURATOR.get());
                                output.accept(ModItems.ELECTRIC_ADHESIVE.get());
                                output.accept(ModBlocks.HARPOON_ITEM.get());
                                output.accept(ModBlocks.STICKY_HARPOON_ITEM.get());
                                output.accept(ModBlocks.SPEEDOMETER_ITEM.get());
                                output.accept(ModBlocks.AUTOMATION_SERVER_ITEM.get());
                                output.accept(ModBlocks.ANALOG_INVERTER_ITEM.get());
                                output.accept(ModBlocks.ROTATION_LIMITER_ITEM.get());
                            })
                            .build());

    public static void register(IEventBus eventBus) {
        CREATIVE_TABS.register(eventBus);
    }
}