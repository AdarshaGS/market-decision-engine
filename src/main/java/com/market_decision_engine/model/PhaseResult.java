package com.market_decision_engine.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PhaseResult {
    private EconomicPhase phase;
    private double confidence;
    private String reason;
}
