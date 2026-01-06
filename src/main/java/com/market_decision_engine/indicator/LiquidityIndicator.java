package com.market_decision_engine.indicator;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.market_decision_engine.model.Signal;
import com.market_decision_engine.model.SignalType;
import com.market_decision_engine.service.MarketDataProvider;

@Component
public class LiquidityIndicator implements Indicator {

    private final MarketDataProvider marketDataProvider;

    @Autowired
    public LiquidityIndicator(MarketDataProvider marketDataProvider) {
        this.marketDataProvider = marketDataProvider;
    }

    @Override
    public Signal calculate() {
        return calculateSignal(3); // Default to 3 months
    }

    public Signal calculateSignal(int periodMonths) {
        // 1. Fetch Prices
        // Note: NseIndiaService returns sparse map: {Today, 1WAgo, 1MAgo, 1YAgo}
        Map<String, Double> niftyPrices = marketDataProvider.getHistoricalClosingPrices("NIFTY", periodMonths);
        Map<String, Double> bankNiftyPrices = marketDataProvider.getHistoricalClosingPrices("BANKNIFTY", periodMonths);

        if (niftyPrices.isEmpty() || bankNiftyPrices.isEmpty()) {
            return new Signal(SignalType.NEUTRAL, 0.0, "Insufficient Data/Fetch Error", Map.of());
        }

        // 2. Find Start and End Values
        // Since we don't have a daily series, we can't do strict intersection.
        // We look for 'Today' and the 'Target Start Date'.

        LocalDate today = LocalDate.now();

        // Check if we have today's price, else try closest recent
        double niftyEnd = findPriceForDate(niftyPrices, today);
        double bankNiftyEnd = findPriceForDate(bankNiftyPrices, today);

        // Find Start Price based on period
        // NSE Service provides 1M (30d) and 1Y (365d).
        // If 3M is requested, we might fail or default to 1M if data missing.
        // For Liquidity Indicator (1M short term is key), let's prioritize what's
        // available.

        LocalDate targetStart;
        if (periodMonths >= 12) {
            // Look for approx 1 year ago
            targetStart = today.minusYears(1);
        } else {
            // Default to 1 Month for anything < 12M because that's what API gives
            targetStart = today.minusDays(30);
        }

        double niftyStart = findPriceForDate(niftyPrices, targetStart);
        double bankNiftyStart = findPriceForDate(bankNiftyPrices, targetStart);

        if (niftyStart == 0 || niftyEnd == 0 || bankNiftyStart == 0 || bankNiftyEnd == 0) {
            return new Signal(SignalType.NEUTRAL, 0.0, "Missing Start/End Data Points", Map.of());
        }

        // 3. Calculate Returns
        double niftyReturn = (niftyEnd - niftyStart) / niftyStart;
        double bankNiftyReturn = (bankNiftyEnd - bankNiftyStart) / bankNiftyStart;

        // 4. Relative Performance
        double relativePerformance = bankNiftyReturn - niftyReturn;
        double relativePerformancePercent = relativePerformance * 100;

        // 5. Determine Signal
        SignalType type;
        String liquiditySignal;
        double confidence = 0.75;

        if (relativePerformancePercent > 2.0) {
            type = SignalType.POSITIVE;
            liquiditySignal = "LIQUIDITY_IMPROVING";
        } else if (relativePerformancePercent < -2.0) {
            type = SignalType.NEGATIVE;
            liquiditySignal = "LIQUIDITY_TIGHT";
        } else {
            type = SignalType.NEUTRAL;
            liquiditySignal = "LIQUIDITY_NEUTRAL";
            confidence = 0.6;
        }

        // 6. Response Construction
        Map<String, Object> metadata = new HashMap<>();
        metadata.put("signal", liquiditySignal);
        metadata.put("relativePerformance", relativePerformancePercent);
        metadata.put("niftyReturn", niftyReturn * 100);
        metadata.put("bankNiftyReturn", bankNiftyReturn * 100);
        metadata.put("period", periodMonths >= 12 ? "1Y" : "1M (API Limit)");
        metadata.put("lastUpdated", LocalDateTime.now().toString());

        return new Signal(type, confidence, "Liquidity is " + liquiditySignal, metadata);
    }

    private double findPriceForDate(Map<String, Double> prices, LocalDate target) {
        // Tries to find exat date, or within 3 days (weekend/holiday)
        // Since NSE Service returns 'parsed dates' from the API (which are trading
        // days),
        // we might match exactly if we use logic? No, the '30d ago' date is relative.
        // The safest best with the sparse map is to iterate and find the date closest
        // to target.

        String bestDate = null;
        long minDiff = Long.MAX_VALUE;
        double price = 0.0;

        for (Map.Entry<String, Double> entry : prices.entrySet()) {
            LocalDate entryDate = LocalDate.parse(entry.getKey());
            long diff = Math.abs(java.time.temporal.ChronoUnit.DAYS.between(target, entryDate));
            if (diff < minDiff) {
                minDiff = diff;
                bestDate = entry.getKey();
                price = entry.getValue();
            }
        }

        // Only accept if within decent range (e.g. 5 days)
        if (minDiff <= 5)
            return price;
        return 0.0;
    }

    @Override
    public String getName() {
        return "Liquidity (Bank Nifty vs Nifty)";
    }
}
