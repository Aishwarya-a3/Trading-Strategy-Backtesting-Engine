package com.trading.config;

/** Central defaults; adjust here or replace with external configuration as needed. */
public final class BacktestConfig {
    private BacktestConfig() {}
    public static final double INITIAL_CAPITAL = 100_000.0;
    public static final double MAX_ALLOCATION = 0.20;
    public static final double TRANSACTION_COST = 0.001;
    public static final double STOP_LOSS_PERCENTAGE = 0.02;
    public static final double TAKE_PROFIT_PERCENTAGE = 0.04;
    public static final int FAST_MA_PERIOD = 5;
    public static final int SLOW_MA_PERIOD = 20;
}
