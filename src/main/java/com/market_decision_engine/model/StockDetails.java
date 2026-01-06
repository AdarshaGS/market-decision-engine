package com.market_decision_engine.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class StockDetails {
    private String symbol;
    private Sector sector;
    private double relativeStrength; // 0-100 or ratio
    private boolean strongFundamentals; // "Heavy" fundamentals
}
