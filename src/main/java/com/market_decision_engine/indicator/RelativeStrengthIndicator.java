package com.market_decision_engine.indicator;

import com.market_decision_engine.model.Signal;
import com.market_decision_engine.model.SignalType;
import org.springframework.stereotype.Component;

@Component
public class RelativeStrengthIndicator implements Indicator {
    @Override
    public Signal calculate() {
        // Logic: Benchmark vs Nifty -> POSITIVE if outperforming
        return new Signal(SignalType.POSITIVE, 0.75);
    }

    @Override
    public String getName() {
        return "Relative Strength";
    }
}
