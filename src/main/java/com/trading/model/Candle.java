package com.trading.model;

public record Candle(String timestamp, double open, double high, double low, double close, long volume) {}
