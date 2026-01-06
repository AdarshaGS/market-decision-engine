package com.market_decision_engine.stock;

import com.market_decision_engine.model.EconomicPhase;
import com.market_decision_engine.model.Sector;
import com.market_decision_engine.model.StockDetails;
import com.market_decision_engine.model.StockTag;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StockClassifier {

    public StockTag classifyStock(StockDetails stock, EconomicPhase currentPhase, List<Sector> preferredSectors) {
        // Rule 1: Must be in preferred sector
        if (!preferredSectors.contains(stock.getSector())) {
            return StockTag.AVOID;
        }

        // Rule 2: Strong fundamentals -> LONG_TERM_SIP
        if (stock.isStrongFundamentals() && stock.getRelativeStrength() > 50) {
            return StockTag.LONG_TERM_SIP;
        }

        // Rule 3: Decent RS but maybe weaker fundamentals (or just pure momentum) ->
        // SWING
        if (stock.getRelativeStrength() > 60) {
            return StockTag.SWING_ELIGIBLE;
        }

        return StockTag.AVOID;
    }
}
