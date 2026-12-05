# Trading Strategy Backtesting Engine

A lightweight Java 21 / Spring Boot application for backtesting a 5-period / 20-period simple moving-average crossover strategy using one-minute OHLCV CSV data.

## Requirements
- Java 21
- Maven 3.9+

## Run
From the project root:

```bash
mvn clean test
mvn spring-boot:run
```

The default input is `data/input/market_data.csv`. To use another CSV file:

```bash
mvn spring-boot:run -Dspring-boot.run.arguments="path/to/your_data.csv"
```

Or package and run:

```bash
mvn clean package
java -jar target/trading-backtesting-engine-1.0.0.jar path/to/your_data.csv
```

## Strategy and execution rules
- Fast SMA = 5 closing prices; slow SMA = 20 closing prices.
- BUY on a crossover from fast SMA less-than-or-equal to slow SMA to fast SMA above slow SMA.
- SELL on the reverse crossover. Signals are calculated after a candle is complete and executed at the **next candle's open**.
- At most one long position is held; no short selling.
- Initial cash: INR 100,000. Each entry uses at most 20% of currently available cash, including the entry fee in the budget calculation.
- Transaction fee: 0.1% of notional on both entry and exit.
- Stop loss: 2% below entry; take profit: 4% above entry.
- Any open position is liquidated at the final candle's close.

## Data policy
- Expected columns: `Timestamp,Open,High,Low,Close,Volume` (header optional); comma and tab delimiters are accepted.
- Blank lines are ignored. Rows with the wrong number of columns, missing/unparseable values, non-finite or non-positive prices, negative volume, or inconsistent OHLC values are skipped with a warning to stderr.
- Duplicate timestamps: the first valid row is retained; later duplicates are ignored.
- Valid rows are sorted chronologically. `HH:mm` and `yyyy-MM-dd HH:mm:ss` timestamps are parsed; other timestamp strings fall back to lexical ordering and therefore should be consistently zero-padded.

## Execution assumptions
- A stop/target crossed by a gap at the candle open is filled at the open, not at the threshold.
- If both stop-loss and take-profit are touched within one candle and neither is crossed at the open, the stop-loss is assumed to occur first. This is conservative because OHLC data does not reveal the intraminute path.
- If only one protective level is touched, the trade is filled at that level.
- Equity is marked at each candle close using available cash plus the market value of any open quantity. Maximum drawdown is calculated from this close-of-candle equity curve; it does not model intrabar drawdown.
- Fees are deducted from cash and included in each trade's net P&L. Reported gross P&L excludes fees.

## Design
- `data/CsvDataReader`: parsing, validation, duplicate handling and chronological sorting.
- `strategy/MovingAverageStrategy`: rolling SMA and crossover signals.
- `execution/TradeExecutor`: position sizing, cash, fees, stop/target and liquidation.
- `report/BacktestReport`: summary metrics and trade history.
- `config/BacktestConfig`: configurable strategy and execution defaults.

## Tests
`mvn test` runs tests for CSV validation/sorting, moving-average calculations, crossover detection, trade execution and conservative same-candle stop/target handling.

## Limitations / trade-offs
- This is a single-instrument, long-only, bar-based simulator; no slippage, taxes beyond the configured transaction fee, corporate actions, partial fills or market impact are modeled.
- Floating-point arithmetic (`double`) is used for this lightweight assignment implementation; production accounting should use decimal arithmetic.
- A signal on the final candle has no subsequent candle on which it can execute and is therefore not executed.
