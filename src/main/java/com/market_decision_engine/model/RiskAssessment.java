package com.market_decision_engine.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RiskAssessment {
    private boolean tradeAllowed;
    private double suggestedPositionSize;
    private double stopLossPercentage;
    private String warning;
}
