package com.trading.execution;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import com.trading.model.Candle;
import com.trading.model.Trade;

public class TradeExecutor {
    private double cash;
    private final double maxAllocation, transactionCost, stopLossPct, takeProfitPct;
    private boolean open;
    private double entryPrice, entryFee;
    private int quantity;
    private String entryTimestamp;
    private final List<Trade> trades = new ArrayList<>();

    public TradeExecutor(double initialCapital, double maxAllocation, double transactionCost,
                         double stopLossPct, double takeProfitPct) {
        if (initialCapital <= 0 || maxAllocation <= 0 || maxAllocation > 1 || transactionCost < 0
                || stopLossPct <= 0 || takeProfitPct <= 0) throw new IllegalArgumentException("Invalid execution configuration");
        this.cash = initialCapital;
        this.maxAllocation = maxAllocation;
        this.transactionCost = transactionCost;
        this.stopLossPct = stopLossPct;
        this.takeProfitPct = takeProfitPct;
    }

    public void buy(Candle candle) {
        if (open) return;
        double budget = cash * maxAllocation;
        int shares = (int) Math.floor(budget / (candle.open() * (1 + transactionCost)));
        if (shares <= 0) return;
        double notional = shares * candle.open();
        entryFee = notional * transactionCost;
        cash -= notional + entryFee;
        entryPrice = candle.open(); quantity = shares; entryTimestamp = candle.timestamp(); open = true;
    }

    public void sell(Candle candle) {
        if (open) closePosition(candle.open(), candle.timestamp(), "SELL SIGNAL");
    }

    public void checkStops(Candle candle) {
        if (!open) return;
        double stop = entryPrice * (1 - stopLossPct);
        double target = entryPrice * (1 + takeProfitPct);
        // Gap-through fills use the opening price, which is the first available price.
        if (candle.open() <= stop) closePosition(candle.open(), candle.timestamp(), "STOP LOSS GAP");
        else if (candle.open() >= target) closePosition(candle.open(), candle.timestamp(), "TAKE PROFIT GAP");
        // If both levels are touched in one candle, assume stop-loss first (conservative).
        else if (candle.low() <= stop && candle.high() >= target) closePosition(stop, candle.timestamp(), "STOP LOSS (BOTH LEVELS TOUCHED)");
        else if (candle.low() <= stop) closePosition(stop, candle.timestamp(), "STOP LOSS");
        else if (candle.high() >= target) closePosition(target, candle.timestamp(), "TAKE PROFIT");
    }

    public void closeAt(double price, String timestamp) {
        if (open) closePosition(price, timestamp, "FINAL CANDLE CLOSE");
    }

    private void closePosition(double price, String timestamp, String reason) {
        double exitNotional = quantity * price;
        double exitFee = exitNotional * transactionCost;
        double gross = (price - entryPrice) * quantity;
        double net = gross - entryFee - exitFee;
        cash += exitNotional - exitFee;
        trades.add(new Trade(entryTimestamp, timestamp, entryPrice, price, quantity, gross, entryFee, exitFee, net, reason));
        open = false; entryPrice = 0; entryFee = 0; quantity = 0; entryTimestamp = null;
    }

    public double portfolioValue(double markPrice) { return cash + (open ? quantity * markPrice : 0); }
    public double cash() { return cash; }
    public boolean hasOpenPosition() { return open; }
    public List<Trade> trades() { return Collections.unmodifiableList(trades); }
}
