package com.trading.report;

import java.util.List;
import com.trading.model.Trade;

public class BacktestReport {
    public void print(double initialCapital, double finalCapital, List<Trade> trades, List<Double> equityCurve) {
        int wins = 0, losses = 0, breakeven = 0;
        double gross = 0, net = 0;
        for (Trade trade : trades) {
            gross += trade.grossPnl(); net += trade.netPnl();
            if (trade.netPnl() > 0) wins++; else if (trade.netPnl() < 0) losses++; else breakeven++;
        }
        double winRate = trades.isEmpty() ? 0 : wins * 100.0 / trades.size();
        double peak = initialCapital, maxDrawdown = 0;
        for (double value : equityCurve) {
            peak = Math.max(peak, value);
            if (peak > 0) maxDrawdown = Math.max(maxDrawdown, (peak - value) / peak * 100.0);
        }
        System.out.println("\n========== BACKTEST REPORT ==========");
        System.out.printf("Initial capital: INR %.2f%nFinal capital: INR %.2f%n", initialCapital, finalCapital);
        System.out.printf("Completed trades: %d%nProfitable: %d%nUnprofitable: %d%nBreakeven: %d%nWin rate: %.2f%%%n",
                trades.size(), wins, losses, breakeven, winRate);
        System.out.printf("Gross P&L: INR %.2f%nNet P&L: INR %.2f%nMaximum drawdown: %.2f%%%n", gross, net, maxDrawdown);
        System.out.println("\nTrade history:");
        if (trades.isEmpty()) System.out.println("No completed trades.");
        for (Trade t : trades) System.out.printf("%s -> %s | BUY %.2f | SELL %.2f | Qty %d | Net P&L INR %.2f | %s%n",
                t.entryTimestamp(), t.exitTimestamp(), t.entryPrice(), t.exitPrice(), t.quantity(), t.netPnl(), t.exitReason());
    }
}
