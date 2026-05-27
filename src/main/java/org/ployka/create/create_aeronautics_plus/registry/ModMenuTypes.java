package org.ployka.create.create_aeronautics_plus.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.ployka.create.create_aeronautics_plus.Create_aeronautics_plus;
import org.ployka.create.create_aeronautics_plus.menu.*;
import org.ployka.create.create_aeronautics_plus.menu.RotationLimiterMenu;


public class ModMenuTypes {

    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(Registries.MENU, Create_aeronautics_plus.MODID);

    public static final DeferredHolder<MenuType<?>, MenuType<SpeedometerMenu>> SPEEDOMETER_MENU =
            MENUS.register("speedometer_menu",
                    () -> IMenuTypeExtension.create(SpeedometerMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<AutomationServerMenu>> AUTOMATION_SERVER_MENU =
            MENUS.register("automation_server_menu",
                    () -> IMenuTypeExtension.create(AutomationServerMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<RotationLimiterMenu>> ROTATION_LIMITER_MENU =
            MENUS.register("rotation_limiter_menu",
                    () -> IMenuTypeExtension.create(RotationLimiterMenu::new));

    public static void register(IEventBus eventBus) {
        MENUS.register(eventBus);
    }
}