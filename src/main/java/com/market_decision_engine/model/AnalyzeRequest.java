package com.market_decision_engine.model;

import lombok.Data;

@Data
public class AnalyzeRequest {
    private StockDetails stockDetails;
    private double totalCapital;
    private double proposedTradeAmount;
}
