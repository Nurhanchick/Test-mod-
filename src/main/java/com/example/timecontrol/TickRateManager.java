package com.example.timecontrol;

/**
 * Управляет "скоростью времени" мира: заморозка, покадровый шаг и
 * произвольная скорость тиков (в тиках/сек), как командa /tick в 1.21.
 *
 * Работает без ASM/mixin: реальный серверный цикл всегда крутится на 20 тик/сек,
 * но мы решаем — пропустить логический тик мира (заморозка/замедление) или нет.
 * Это даёт эффект "слоу-мо" для мобов, редстоуна, роста растений и т.д.
 */
public class TickRateManager {

    public static final TickRateManager INSTANCE = new TickRateManager();

    private volatile boolean frozen = false;
    private volatile double tickRate = 20.0; // тиков в секунду, ваниль = 20.0
    private double accumulator = 0.0;
    private int stepTicksRemaining = 0;

    private TickRateManager() {
    }

    public boolean isFrozen() {
        return frozen;
    }

    public void setFrozen(boolean frozen) {
        this.frozen = frozen;
        if (!frozen) {
            this.stepTicksRemaining = 0;
        }
    }

    public double getTickRate() {
        return tickRate;
    }

    public void setTickRate(double rate) {
        this.tickRate = Math.max(1.0, Math.min(10000.0, rate));
        this.accumulator = 0.0;
    }

    public void resetToDefault() {
        setTickRate(20.0);
        setFrozen(false);
    }

    /** Добавляет N тиков, которые пройдут даже если мир заморожен. */
    public void step(int ticks) {
        this.stepTicksRemaining += ticks;
    }

    public int getStepTicksRemaining() {
        return stepTicksRemaining;
    }

    /**
     * Вызывается ровно один раз за реальный серверный тик (20 раз/сек).
     * Возвращает true, если в этот раз мир должен обработать логический тик.
     */
    public boolean shouldTick() {
        if (frozen) {
            if (stepTicksRemaining > 0) {
                stepTicksRemaining--;
                return true;
            }
            return false;
        }

        accumulator += tickRate / 20.0;
        if (accumulator >= 1.0) {
            accumulator -= 1.0;
            return true;
        }
        return false;
    }
}
