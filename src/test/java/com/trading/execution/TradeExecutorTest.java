package com.trading.execution;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import com.trading.model.Candle;

class TradeExecutorTest {
    private final TradeExecutor executor = new TradeExecutor(100000, .20, .001, .02, .04);
    @Test void buysWithinAllocationAndClosesAtTakeProfit() {
        executor.buy(new Candle("09:15", 100, 101, 99, 100, 1000));
        assertTrue(executor.hasOpenPosition());
        executor.checkStops(new Candle("09:16", 100, 105, 99, 104, 1000));
        assertFalse(executor.hasOpenPosition());
        assertEquals(1, executor.trades().size());
        assertTrue(executor.trades().get(0).netPnl() > 0);
    }
    @Test void bothLevelsTouchedUsesConservativeStop() {
        executor.buy(new Candle("09:15", 100, 100, 100, 100, 1000));
        executor.checkStops(new Candle("09:16", 100, 105, 97, 101, 1000));
        assertEquals("STOP LOSS (BOTH LEVELS TOUCHED)", executor.trades().get(0).exitReason());
    }
}
