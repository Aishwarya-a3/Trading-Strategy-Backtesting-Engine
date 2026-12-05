package com.trading.strategy;

import static org.junit.jupiter.api.Assertions.*;
import java.util.List;
import org.junit.jupiter.api.Test;
import com.trading.model.Candle;

class MovingAverageStrategyTest {
    @Test void calculatesRollingAverage() {
        var candles = List.of(new Candle("09:15", 10, 10, 10, 10, 1), new Candle("09:16", 20, 20, 20, 20, 1), new Candle("09:17", 30, 30, 30, 30, 1));
        assertEquals(20.0, new MovingAverageStrategy(2, 3).movingAverage(candles, 2, 2), 0.0001);
    }
    @Test void detectsCrossovers() {
        var s = new MovingAverageStrategy(5, 20);
        assertEquals("BUY", s.signal(10, 10, 11, 10));
        assertEquals("SELL", s.signal(11, 10, 9, 10));
        assertEquals("HOLD", s.signal(10, 10, 10, 10));
    }
}
