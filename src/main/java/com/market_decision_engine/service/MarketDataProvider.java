package com.market_decision_engine.service;

import java.util.Map;

public interface MarketDataProvider {
    /**
     * returns a map where key is date (iso string or similar) and value is close
     * price
     */
    Map<String, Double> getHistoricalClosingPrices(String symbol, int months);
}
