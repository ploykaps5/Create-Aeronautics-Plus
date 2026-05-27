package org.ployka.create.create_aeronautics_plus.registry;

import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.ployka.create.create_aeronautics_plus.Create_aeronautics_plus;
import org.ployka.create.create_aeronautics_plus.item.DestinationConfiguratorItem;

public class ModItems {

    public static final DeferredRegister.Items ITEMS =
            DeferredRegister.createItems(Create_aeronautics_plus.MODID);

    // Установщик пункта назначения
    public static final DeferredItem<DestinationConfiguratorItem> DESTINATION_CONFIGURATOR =
            ITEMS.register("destination_configurator",
                    () -> new DestinationConfiguratorItem(new Item.Properties().stacksTo(1)));

    // Электрический клей
    public static final DeferredItem<Item> ELECTRIC_ADHESIVE =
            ITEMS.register("electric_adhesive",
                    () -> new Item(new Item.Properties().stacksTo(16)));


    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}