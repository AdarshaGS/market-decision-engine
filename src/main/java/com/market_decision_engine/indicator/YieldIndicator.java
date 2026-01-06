package com.market_decision_engine.indicator;

import com.market_decision_engine.model.Signal;
import com.market_decision_engine.model.SignalType;
import org.springframework.stereotype.Component;

@Component
public class YieldIndicator implements Indicator {
    @Override
    public Signal calculate() {
        // Logic: Yield curve inversion -> NEGATIVE, steeping -> POSITIVE
        // Placeholder
        return new Signal(SignalType.NEUTRAL, 0.5);
    }

    @Override
    public String getName() {
        return "Bond Yield";
    }
}
