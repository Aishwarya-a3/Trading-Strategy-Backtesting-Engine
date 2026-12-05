package com.trading.strategy;

import java.util.List;
import com.trading.model.Candle;

public class MovingAverageStrategy {
    private final int fastPeriod;
    private final int slowPeriod;

    public MovingAverageStrategy(int fastPeriod, int slowPeriod) {
        if (fastPeriod <= 0 || slowPeriod <= fastPeriod) throw new IllegalArgumentException("Periods must be positive and slow > fast");
        this.fastPeriod = fastPeriod;
        this.slowPeriod = slowPeriod;
    }
    public int getFastPeriod() { return fastPeriod; }
    public int getSlowPeriod() { return slowPeriod; }

    public double movingAverage(List<Candle> candles, int endIndex, int period) {
        if (period <= 0 || endIndex < period - 1 || endIndex >= candles.size())
            throw new IllegalArgumentException("Not enough candles or invalid index/period");
        double sum = 0;
        for (int i = endIndex - period + 1; i <= endIndex; i++) sum += candles.get(i).close();
        return sum / period;
    }

    public String signal(double previousFast, double previousSlow, double currentFast, double currentSlow) {
        if (previousFast <= previousSlow && currentFast > currentSlow) return "BUY";
        if (previousFast >= previousSlow && currentFast < currentSlow) return "SELL";
        return "HOLD";
    }
}
