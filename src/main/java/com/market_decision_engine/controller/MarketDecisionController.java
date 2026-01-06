package com.market_decision_engine.controller;

import com.market_decision_engine.indicator.LiquidityIndicator;
import com.market_decision_engine.indicator.ResultsReactionIndicator;
import com.market_decision_engine.indicator.SectorLeadershipIndicator;
import com.market_decision_engine.model.*;
import com.market_decision_engine.phase.EconomicPhaseEngine;
import com.market_decision_engine.risk.RiskRulesEngine;
import com.market_decision_engine.sector.SectorMapper;
import com.market_decision_engine.stock.StockClassifier;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/decision")
public class MarketDecisionController {

    @Autowired
    private EconomicPhaseEngine phaseEngine;

    @Autowired
    private SectorMapper sectorMapper;

    @Autowired
    private StockClassifier stockClassifier;

    @Autowired
    private RiskRulesEngine riskRulesEngine;

    @Autowired
    private LiquidityIndicator liquidityIndicator;

    @GetMapping("/phase")
    public PhaseResult getCurrentPhase() {
        return phaseEngine.determinePhase();
    }

    @PostMapping("/analyze")
    public DecisionReport analyzeStock(@RequestBody AnalyzeRequest request) {
        // 1. Determine Phase
        PhaseResult phaseResult = phaseEngine.determinePhase();

        // 2. Get Preferred Sectors
        List<Sector> sectors = sectorMapper.getPreferredSectors(phaseResult.getPhase());

        // 3. Classify Stock
        StockTag tag = stockClassifier.classifyStock(request.getStockDetails(), phaseResult.getPhase(), sectors);

        // 4. Evaluate Risk
        RiskAssessment risk = riskRulesEngine.evaluateRisk(request.getTotalCapital(), request.getProposedTradeAmount(),
                tag);

        return new DecisionReport(phaseResult, sectors, tag, risk);
    }

    @GetMapping("/liquidity")
    public Signal getLiquidityAnalysis(@RequestParam(defaultValue = "3") int months) {
        return liquidityIndicator.calculateSignal(months);
    }

    @Autowired
    private ResultsReactionIndicator resultsReactionIndicator;

    @GetMapping("/results-reaction")
    public Signal getResultsReaction() {
        return resultsReactionIndicator.calculate();
    }

    @Autowired
    private SectorLeadershipIndicator sectorLeadershipIndicator;

    @GetMapping("/sector-leadership")
    public Signal getSectorLeadership(@RequestParam(defaultValue = "3") int months) {
        return sectorLeadershipIndicator.calculateSignal(months);
    }
}
