package com.market_decision_engine.indicator;

import com.market_decision_engine.model.Signal;

public interface Indicator {
    Signal calculate();

    String getName();
}
