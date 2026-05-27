package org.ployka.create.create_aeronautics_plus.compat.journeymap;

import journeymap.api.v2.client.IClientAPI;
import journeymap.api.v2.client.IClientPlugin;
import journeymap.api.v2.client.event.WaypointEvent;
import journeymap.api.v2.common.event.ClientEventRegistry;
import journeymap.api.v2.common.waypoint.Waypoint;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import org.ployka.create.create_aeronautics_plus.item.DestinationConfiguratorItem;

@journeymap.api.v2.client.JourneyMapPlugin(apiVersion = "2.0.0")
public class JourneyMapCompat implements IClientPlugin {

    private IClientAPI api;

    @Override
    public String getModId() {
        return "create_aeronautics_plus";
    }

    @Override
    public void initialize(IClientAPI api) {
        this.api = api;
        // Подписываемся на события меток
        ClientEventRegistry.WAYPOINT_EVENT.subscribe(
                getModId(), this::onWaypointEvent);
    }

    private void onWaypointEvent(WaypointEvent event) {
        // Реагируем только на READ (клик по метке в GUI)
        if (event.getContext() != WaypointEvent.Context.READ) return;

        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;

        // Проверяем что у игрока в руке установщик
        ItemStack mainHand = mc.player.getMainHandItem();
        ItemStack offHand = mc.player.getOffhandItem();

        ItemStack configurator = ItemStack.EMPTY;
        if (mainHand.getItem() instanceof DestinationConfiguratorItem) {
            configurator = mainHand;
        } else if (offHand.getItem() instanceof DestinationConfiguratorItem) {
            configurator = offHand;
        }

        if (configurator.isEmpty()) return;

        Waypoint waypoint = event.getWaypoint();
        if (waypoint == null) return;

        BlockPos pos = waypoint.getBlockPos();
        String name = waypoint.getName();
        String dim = waypoint.getPrimaryDimension();

        // Записываем метку в предмет
        DestinationConfiguratorItem.setDestination(configurator, pos, name, dim);

        // Сообщение игроку
        mc.player.sendSystemMessage(
                net.minecraft.network.chat.Component.literal(
                        "§aМетка записана: §f" + name +
                                " §7(" + pos.getX() + ", " + pos.getY() + ", " + pos.getZ() + ")")
        );

        // Закрываем карту
        mc.setScreen(null);
    }
}