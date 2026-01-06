package com.market_decision_engine.indicator;

import com.market_decision_engine.model.Sector;
import com.market_decision_engine.model.Signal;
import com.market_decision_engine.model.SignalType;
import com.market_decision_engine.service.MarketDataProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

@Component
public class SectorLeadershipIndicator implements Indicator {

    private final MarketDataProvider marketDataProvider;

    @Autowired
    public SectorLeadershipIndicator(MarketDataProvider marketDataProvider) {
        this.marketDataProvider = marketDataProvider;
    }

    @Override
    public Signal calculate() {
        return calculateSignal(3); // Default 3M
    }

    public Signal calculateSignal(int months) {
        // 1. Fetch Nifty Data (Benchmark)
        Map<String, Double> benchmarkPrices = marketDataProvider.getHistoricalClosingPrices("NIFTY", months);
        if (benchmarkPrices.isEmpty()) {
            return new Signal(SignalType.NEUTRAL, 0.0, "Benchmark Data Missing", Map.of());
        }

        double benchmarkReturn = calculateSimpleReturn(benchmarkPrices);

        // 2. Analyze Sectors
        List<Map<String, Object>> ranking = new ArrayList<>();
        int outperformingSectors = 0;
        int totalSectors = 0;

        for (Sector sector : Sector.values()) {
            Map<String, Double> sectorPrices = marketDataProvider.getHistoricalClosingPrices(sector.name(), months);
            if (sectorPrices.isEmpty())
                continue;

            double sectorReturn = calculateSimpleReturn(sectorPrices);
            double relativeStrength = sectorReturn - benchmarkReturn;

            if (relativeStrength > 0)
                outperformingSectors++;
            totalSectors++;

            Map<String, Object> data = new HashMap<>();
            data.put("sector", sector.name());
            data.put("return", sectorReturn);
            data.put("relativeStrength", relativeStrength);
            ranking.add(data);
        }

        // 3. Sort Ranking
        ranking.sort((a, b) -> Double.compare((Double) b.get("relativeStrength"), (Double) a.get("relativeStrength")));

        // 4. Format Output
        List<String> topPerformers = ranking.stream()
                .limit(3)
                .map(m -> (String) m.get("sector"))
                .collect(Collectors.toList());

        List<String> laggards = ranking.stream()
                .skip(Math.max(0, ranking.size() - 3))
                .map(m -> (String) m.get("sector"))
                .collect(Collectors.toList());

        // 5. Determine Signal
        // If Cyclical sectors (Auto, Realty, Bank, Metal) are leading -> EXPANSION
        // (Positive)
        // If Defensive sectors (FMCG, Pharma, IT) are leading -> SLOWDOWN/DEFENSIVE
        // (Negative/Neutral)

        boolean cyclicalsLeading = topPerformers.stream()
                .anyMatch(s -> List.of("AUTO", "BANKING", "REALTY", "METAL").contains(s));

        boolean defensivesLeading = topPerformers.stream()
                .anyMatch(s -> List.of("FMCG", "PHARMA", "IT").contains(s));

        SignalType type = SignalType.NEUTRAL;
        String msg = "MIXED_LEADERSHIP";

        if (cyclicalsLeading && !defensivesLeading) {
            type = SignalType.POSITIVE;
            msg = "CYCLICAL_LEADERSHIP"; // Bullish
        } else if (defensivesLeading && !cyclicalsLeading) {
            // Strong defensive leadership often implies market caution
            type = SignalType.NEUTRAL;
            msg = "DEFENSIVE_LEADERSHIP";
        }

        // 6. Metadata
        Map<String, Object> metadata = new HashMap<>();
        metadata.put("benchmarkReturn", String.format("%.2f%%", benchmarkReturn * 100));
        metadata.put("outperformingSectorsCount", outperformingSectors + "/" + totalSectors);
        metadata.put("topPerformers", topPerformers);
        metadata.put("laggards", laggards);

        // Detailed top 5 for UI
        List<Map<String, Object>> top5Details = ranking.stream().limit(5).peek(m -> {
            m.put("return", String.format("%.2f%%", (Double) m.get("return") * 100));
            m.put("relativeStrength", String.format("%.2f%%", (Double) m.get("relativeStrength") * 100));
        }).collect(Collectors.toList());

        metadata.put("details", top5Details);

        return new Signal(type, 0.7, "Leadership: " + msg, metadata);
    }

    private double calculateSimpleReturn(Map<String, Double> prices) {
        if (prices.size() < 2)
            return 0.0;

        List<String> sortedDates = new ArrayList<>(prices.keySet());
        Collections.sort(sortedDates);

        double start = prices.get(sortedDates.get(0));
        double end = prices.get(sortedDates.get(sortedDates.size() - 1));

        return (end - start) / start;
    }

    @Override
    public String getName() {
        return "Sector Leadership";
    }
}
