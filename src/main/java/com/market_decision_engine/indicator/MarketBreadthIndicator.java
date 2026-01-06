package com.market_decision_engine.indicator;

import com.market_decision_engine.model.Signal;
import com.market_decision_engine.model.SignalType;
import org.springframework.stereotype.Component;

@Component
public class MarketBreadthIndicator implements Indicator {
    @Override
    public Signal calculate() {
        // Logic: Adv/Dec ratio > 1 -> POSITIVE
        // Placeholder
        return new Signal(SignalType.POSITIVE, 0.9);
    }

    @Override
    public String getName() {
        return "Market Breadth";
    }
}
