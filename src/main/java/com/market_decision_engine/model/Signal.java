package com.market_decision_engine.model;

import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Signal {
    private SignalType type;
    private double confidence; // 0.0 to 1.0
    private String reason;
    private Map<String, Object> metadata;

    public Signal(SignalType type, double confidence) {
        this.type = type;
        this.confidence = confidence;
    }

}
