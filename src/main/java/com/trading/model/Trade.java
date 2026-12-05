package com.trading.model;

public record Trade(String entryTimestamp, String exitTimestamp, double entryPrice,
                    double exitPrice, int quantity, double grossPnl,
                    double entryFee, double exitFee, double netPnl, String exitReason) {}
