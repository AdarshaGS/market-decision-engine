package com.market_decision_engine.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DecisionReport {
    private PhaseResult economicPhase;
    private List<Sector> preferredSectors;
    private StockTag classification;
    private RiskAssessment riskAssessment;
}
