package com.market_decision_engine.sector;

import com.market_decision_engine.model.EconomicPhase;
import com.market_decision_engine.model.Sector;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SectorMapper {

    public List<Sector> getPreferredSectors(EconomicPhase phase) {
        switch (phase) {
            case EXPANSION:
                return List.of(Sector.IT, Sector.AUTO, Sector.FMCG, Sector.BANKING, Sector.REALTY);
            case RECOVERY:
                return List.of(Sector.BANKING, Sector.AUTO, Sector.INFRA);
            case SLOWDOWN:
                return List.of(Sector.FMCG, Sector.PHARMA, Sector.ENERGY); // Defensive
            case RECESSION:
                return List.of(Sector.FMCG, Sector.PHARMA); // Strictly defensive
            default:
                return List.of();
        }
    }
}
