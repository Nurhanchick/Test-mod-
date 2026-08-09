package com.example.timecontrol;

import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = TimeControlMod.MODID)
public class TickEventHandler {

    // Решение принимается один раз за реальный серверный тик,
    // затем применяется ко всем измерениям (WorldTickEvent вызывается на каждый мир).
    private static boolean allowThisTick = true;

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase == TickEvent.Phase.START) {
            allowThisTick = TickRateManager.INSTANCE.shouldTick();
        }
    }

    @SubscribeEvent
    public static void onWorldTick(TickEvent.WorldTickEvent event) {
        if (event.phase == TickEvent.Phase.START && !event.world.isRemote() && !allowThisTick) {
            event.setCanceled(true);
        }
    }
}
