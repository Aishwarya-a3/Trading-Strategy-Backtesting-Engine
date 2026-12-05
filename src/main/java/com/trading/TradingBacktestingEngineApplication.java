package com.trading;

import java.nio.file.Path;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import com.trading.config.BacktestConfig;
import com.trading.data.CsvDataReader;
import com.trading.execution.TradeExecutor;
import com.trading.report.BacktestReport;
import com.trading.strategy.MovingAverageStrategy;

@SpringBootApplication
public class TradingBacktestingEngineApplication {
    public static void main(String[] args) {
        SpringApplication.run(TradingBacktestingEngineApplication.class, args);
    }

    @Bean
    CommandLineRunner runBacktest() {
        return args -> {
            Path csvPath = args.length > 0 ? Path.of(args[0]) : Path.of("data/input/market_data.csv");
            var candles = new CsvDataReader().read(csvPath);
            System.out.println("Loaded valid candles: " + candles.size());
            if (candles.isEmpty()) {
                System.out.println("No valid candles found. Check the CSV path and contents.");
                return;
            }

            var strategy = new MovingAverageStrategy(
                    BacktestConfig.FAST_MA_PERIOD, BacktestConfig.SLOW_MA_PERIOD);
            var executor = new TradeExecutor(BacktestConfig.INITIAL_CAPITAL,
                    BacktestConfig.MAX_ALLOCATION, BacktestConfig.TRANSACTION_COST,
                    BacktestConfig.STOP_LOSS_PERCENTAGE, BacktestConfig.TAKE_PROFIT_PERCENTAGE);
            var equityCurve = new java.util.ArrayList<Double>();
            String pendingSignal = "HOLD";

            for (int i = 0; i < candles.size(); i++) {
                var candle = candles.get(i);
                // Execute only the signal produced by the previous completed candle.
                if ("BUY".equals(pendingSignal) && !executor.hasOpenPosition()) executor.buy(candle);
                else if ("SELL".equals(pendingSignal) && executor.hasOpenPosition()) executor.sell(candle);

                // Intrabar protective orders are checked after any opening execution.
                executor.checkStops(candle);

                pendingSignal = "HOLD";
                if (i >= strategy.getSlowPeriod()) {
                    double prevFast = strategy.movingAverage(candles, i - 1, strategy.getFastPeriod());
                    double prevSlow = strategy.movingAverage(candles, i - 1, strategy.getSlowPeriod());
                    double currentFast = strategy.movingAverage(candles, i, strategy.getFastPeriod());
                    double currentSlow = strategy.movingAverage(candles, i, strategy.getSlowPeriod());
                    pendingSignal = strategy.signal(prevFast, prevSlow, currentFast, currentSlow);
                }
                equityCurve.add(executor.portfolioValue(candle.close()));
            }

            var last = candles.get(candles.size() - 1);
            executor.closeAt(last.close(), last.timestamp());
            equityCurve.add(executor.cash());
            new BacktestReport().print(BacktestConfig.INITIAL_CAPITAL, executor.cash(),
                    executor.trades(), equityCurve);
        };
    }
}
