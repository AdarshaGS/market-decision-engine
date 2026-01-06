package com.market_decision_engine.indicator;

import com.market_decision_engine.model.Signal;
import com.market_decision_engine.model.SignalType;
import org.springframework.stereotype.Component;

@Component
public class InterestRateIndicator implements Indicator {
    @Override
    public Signal calculate() {
        // Logic: If rates are falling -> POSITIVE, rising -> NEGATIVE
        // Placeholder: Returning POSITIVE
        return new Signal(SignalType.POSITIVE, 0.8);
    }

    @Override
    public String getName() {
        return "Interest Rate";
    }
}
