package com.market_decision_engine.risk;

import com.market_decision_engine.model.RiskAssessment;
import com.market_decision_engine.model.StockTag;
import org.springframework.stereotype.Service;

@Service
public class RiskRulesEngine {

    private static final double MAX_CAPITAL_PER_TRADE_PERCENT = 0.05; // 5% max
    private static final double DEFAULT_SL_PERCENT = 0.08; // 8% SL

    public RiskAssessment evaluateRisk(double totalCapital, double tradeAmount, StockTag tag) {
        if (tag == StockTag.AVOID) {
            return new RiskAssessment(false, 0, 0, "Stock is tagged as AVOID");
        }

        if (tradeAmount > totalCapital * MAX_CAPITAL_PER_TRADE_PERCENT) {
            double maxAllowed = totalCapital * MAX_CAPITAL_PER_TRADE_PERCENT;
            return new RiskAssessment(true, maxAllowed, DEFAULT_SL_PERCENT,
                    "Trade amount reduced to max allocation (5%)");
        }

        double sl = (tag == StockTag.SWING_ELIGIBLE) ? 0.05 : 0.10; // Tighter SL for Swing

        return new RiskAssessment(true, tradeAmount, sl, "Trade Approved");
    }
}
