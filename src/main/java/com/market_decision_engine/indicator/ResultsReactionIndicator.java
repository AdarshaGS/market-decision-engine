package com.market_decision_engine.indicator;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.market_decision_engine.model.Signal;
import com.market_decision_engine.model.SignalType;
import com.market_decision_engine.service.CorporateActionsProvider;
import com.market_decision_engine.service.MarketDataProvider;

@Component
public class ResultsReactionIndicator implements Indicator {

    private final MarketDataProvider marketDataProvider;
    private final CorporateActionsProvider corporateActionsProvider;

    // Monitor a basket of influential stocks
    private static final List<String> WATCHLIST = List.of(
            "RELIANCE.NS", "TCS.NS", "HDFCBANK.NS", "INFY.NS", "ICICIBANK.NS",
            "LT.NS", "BHARTIARTL.NS", "ITC.NS", "KOTAKBANK.NS", "AXISBANK.NS");

    @Autowired
    public ResultsReactionIndicator(MarketDataProvider marketDataProvider,
            CorporateActionsProvider corporateActionsProvider) {
        this.marketDataProvider = marketDataProvider;
        this.corporateActionsProvider = corporateActionsProvider;
    }

    @Override
    public Signal calculate() {
        // 1. Get Result Dates
        Map<String, List<LocalDate>> resultEvents = corporateActionsProvider.getRecentResultDates(WATCHLIST, 3);

        int totalEvents = 0;
        int positiveReactions = 0;
        int negativeReactions = 0;
        int neutralReactions = 0;

        List<Map<String, Object>> details = new ArrayList<>();

        // 2. Analyze each stock
        for (String symbol : WATCHLIST) {
            List<LocalDate> dates = resultEvents.getOrDefault(symbol, List.of());
            if (dates.isEmpty())
                continue;

            // Fetch History (enough to cover T+5)
            // 6 months is safe to cover recent lookbacks
            Map<String, Double> history = marketDataProvider.getHistoricalClosingPrices(symbol, 6);
            if (history.isEmpty())
                continue;

            // Sort dates for index lookup
            List<String> sortedDates = new ArrayList<>(history.keySet());
            Collections.sort(sortedDates);

            for (LocalDate resultDate : dates) {
                // Find Result Day Index
                int resultDayIndex = findIndexOfDate(sortedDates, resultDate);
                if (resultDayIndex == -1)
                    continue; // Data missing for that day

                // We need T+5 trading days
                if (resultDayIndex + 5 >= sortedDates.size())
                    continue; // Not enough data yet (future or too recent)

                String t0Date = sortedDates.get(resultDayIndex);
                String t5Date = sortedDates.get(resultDayIndex + 5);

                Double p0 = history.get(t0Date);
                Double p5 = history.get(t5Date);

                if (p0 == null || p5 == null)
                    continue;

                double reaction = (p5 - p0) / p0;

                // Classify
                String classification;
                if (reaction > 0.02) {
                    positiveReactions++;
                    classification = "POSITIVE";
                } else if (reaction < -0.02) {
                    negativeReactions++;
                    classification = "NEGATIVE";
                } else {
                    neutralReactions++;
                    classification = "NEUTRAL";
                }
                totalEvents++;

                Map<String, Object> eventDetail = new HashMap<>();
                eventDetail.put("symbol", symbol);
                eventDetail.put("date", resultDate.toString());
                eventDetail.put("reactionPercent", String.format("%.2f%%", reaction * 100));
                eventDetail.put("class", classification);
                details.add(eventDetail);
            }
        }

        // 3. Aggregate Signal
        if (totalEvents == 0) {
            return new Signal(SignalType.NEUTRAL, 0.0, "No recent result events found", Map.of());
        }

        double positiveRate = (double) positiveReactions / totalEvents;
        double negativeRate = (double) negativeReactions / totalEvents;

        SignalType signalType = SignalType.NEUTRAL;
        String signalMsg = "NEUTRAL_REACTION";
        double confidence = 0.5;

        if (positiveRate > 0.5) { // If > 50% stocks reacted positively (strong condition)
            signalType = SignalType.POSITIVE;
            signalMsg = "POSITIVE_REACTION";
            confidence = 0.5 + (positiveRate / 2); // Scales 0.5 to 1.0
        } else if (negativeRate > 0.5) {
            signalType = SignalType.NEGATIVE;
            signalMsg = "NEGATIVE_REACTION";
            confidence = 0.5 + (negativeRate / 2);
        }

        Map<String, Object> metadata = new HashMap<>();
        metadata.put("totalEvents", totalEvents);
        metadata.put("positiveReactions", positiveReactions);
        metadata.put("negativeReactions", negativeReactions);
        metadata.put("positiveRate", String.format("%.2f", positiveRate));
        metadata.put("details", details);

        return new Signal(signalType, confidence, "Market Result Reaction is " + signalMsg, metadata);
    }

    private int findIndexOfDate(List<String> sortedDates, LocalDate target) {
        // Simple search. Dates in list are strings YYYY-MM-DD
        String targetStr = target.toString();
        // Exact match
        int idx = Collections.binarySearch(sortedDates, targetStr);
        if (idx >= 0)
            return idx;

        // If exact match missing (e.g. results on Sunday), take next trading day?
        // Or insertion point.
        // binarySearch returns (-(insertion point) - 1)
        int insertionPoint = -(idx + 1);
        if (insertionPoint < sortedDates.size())
            return insertionPoint;

        return -1;
    }

    @Override
    public String getName() {
        return "Results Reaction";
    }
}
