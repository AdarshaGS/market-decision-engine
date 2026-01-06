package com.market_decision_engine.phase;

import com.market_decision_engine.indicator.Indicator;
import com.market_decision_engine.model.EconomicPhase;
import com.market_decision_engine.model.PhaseResult;
import com.market_decision_engine.model.Signal;
import com.market_decision_engine.model.SignalType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class EconomicPhaseEngine {

    private final List<Indicator> indicators;

    @Autowired
    public EconomicPhaseEngine(List<Indicator> indicators) {
        this.indicators = indicators;
    }

    public PhaseResult determinePhase() {
        Map<String, Signal> signals = indicators.stream()
                .collect(Collectors.toMap(Indicator::getName, Indicator::calculate));

        long positiveCount = signals.values().stream()
                .filter(s -> s.getType() == SignalType.POSITIVE)
                .count();

        // Calculate average confidence
        double avgConfidence = signals.values().stream()
                .mapToDouble(Signal::getConfidence)
                .average()
                .orElse(0.0);

        if (positiveCount >= 4) {
            return new PhaseResult(EconomicPhase.EXPANSION, avgConfidence,
                    "Strong positive signals (" + positiveCount + "/6)");
        }

        // Simple logic for Recovery: If Interest Rates are POSITIVE (falling) but
        // overall is mixed
        Signal interestRate = signals.get("Interest Rate");
        if (interestRate != null && interestRate.getType() == SignalType.POSITIVE && positiveCount >= 2) {
            return new PhaseResult(EconomicPhase.RECOVERY, avgConfidence,
                    "Interest rates supportive with mixed signals");
        }

        if (positiveCount <= 1) {
            return new PhaseResult(EconomicPhase.RECESSION, avgConfidence, "Majority negative/neutral signals");
        }

        return new PhaseResult(EconomicPhase.SLOWDOWN, avgConfidence, "Mixed signals, caution advised");
    }
}
