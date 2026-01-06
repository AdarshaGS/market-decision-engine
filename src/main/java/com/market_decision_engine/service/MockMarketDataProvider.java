package com.market_decision_engine.service;

import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

@Service
public class MockMarketDataProvider implements MarketDataProvider {

    @Override
    public Map<String, Double> getHistoricalClosingPrices(String symbol, int months) {
        // Mock data generation
        // Simulating data such that we can test specific scenarios.
        // For now, let's just generate a simple trend.
        Map<String, Double> prices = new HashMap<>();
        LocalDate today = LocalDate.now();
        double startPrice;
        double growthRate;

        if ("BANKNIFTY".equalsIgnoreCase(symbol)) {
            startPrice = 45000.0;
            growthRate = 0.001; // Daily growth
        } else { // NIFTY
            startPrice = 21000.0;
            growthRate = 0.0012; // Slightly higher growth to test 'TIGHT' liquidity if BankNifty underperforms
        }

        for (int i = 0; i < months * 30; i++) {
            LocalDate date = today.minusDays(i);
            // Reverse engineering price: Current = Start * (1+rate)^i (roughly)
            // Actually, let's just make it simple: Price_i = Start / (1+rate)^i
            // So recent prices are higher.
            double price = startPrice / Math.pow(1 + growthRate, i);
            prices.put(date.toString(), price);
        }
        return prices;
    }
}
