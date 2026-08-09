package com.example.timecontrol;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.command.CommandSource;
import net.minecraft.command.Commands;
import net.minecraft.util.text.StringTextComponent;

public class TickCommand {

    public static void register(CommandDispatcher<CommandSource> dispatcher) {
        dispatcher.register(Commands.literal("tick")
            .requires(source -> source.hasPermissionLevel(2))

            // /tick rate <1.0-10000.0>
            .then(Commands.literal("rate")
                .then(Commands.argument("rate", FloatArgumentType.floatArg(1.0F, 10000.0F))
                    .executes(ctx -> {
                        float rate = FloatArgumentType.getFloat(ctx, "rate");
                        TickRateManager.INSTANCE.setFrozen(false);
                        TickRateManager.INSTANCE.setTickRate(rate);
                        ctx.getSource().sendFeedback(
                            new StringTextComponent("Скорость тика установлена: " + rate + " тик/сек"), true);
                        return 1;
                    })))

            // /tick freeze
            .then(Commands.literal("freeze")
                .executes(ctx -> {
                    TickRateManager.INSTANCE.setFrozen(true);
                    ctx.getSource().sendFeedback(new StringTextComponent("Время заморожено"), true);
                    return 1;
                }))

            // /tick unfreeze
            .then(Commands.literal("unfreeze")
                .executes(ctx -> {
                    TickRateManager.INSTANCE.setFrozen(false);
                    ctx.getSource().sendFeedback(new StringTextComponent("Время разморожено"), true);
                    return 1;
                }))

            // /tick step <ticks>
            .then(Commands.literal("step")
                .then(Commands.argument("ticks", IntegerArgumentType.integer(1, 1_000_000))
                    .executes(ctx -> {
                        int ticks = IntegerArgumentType.getInteger(ctx, "ticks");
                        TickRateManager.INSTANCE.setFrozen(true);
                        TickRateManager.INSTANCE.step(ticks);
                        ctx.getSource().sendFeedback(
                            new StringTextComponent("Шаг вперёд на " + ticks + " тик(ов)"), true);
                        return 1;
                    })))

            // /tick reset — вернуть 20 тик/сек и разморозить
            .then(Commands.literal("reset")
                .executes(ctx -> {
                    TickRateManager.INSTANCE.resetToDefault();
                    ctx.getSource().sendFeedback(new StringTextComponent("Скорость времени сброшена (20 тик/сек)"), true);
                    return 1;
                }))

            // /tick query
            .then(Commands.literal("query")
                .executes(ctx -> {
                    TickRateManager m = TickRateManager.INSTANCE;
                    ctx.getSource().sendFeedback(new StringTextComponent(
                        "Скорость: " + m.getTickRate() + " тик/сек, заморожено: " + m.isFrozen()
                            + (m.isFrozen() ? (", шагов в очереди: " + m.getStepTicksRemaining()) : "")
                    ), false);
                    return 1;
                }))
        );
    }
                      }
