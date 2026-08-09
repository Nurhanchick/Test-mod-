package com.example.timecontrol;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.server.FMLServerStartingEvent;

@Mod(TimeControlMod.MODID)
public class TimeControlMod {

    public static final String MODID = "timecontrol";

    public TimeControlMod() {
        MinecraftForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    public void onServerStarting(FMLServerStartingEvent event) {
        TickCommand.register(event.getCommandDispatcher());
    }
}
