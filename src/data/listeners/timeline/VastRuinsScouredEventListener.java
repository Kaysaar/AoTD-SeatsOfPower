package data.listeners.timeline;

import data.scripts.models.BaseFactionTimelineEvent;
import com.fs.starfarer.api.campaign.econ.MarketAPI;
import com.fs.starfarer.api.campaign.rules.MemoryAPI;
import com.fs.starfarer.api.impl.campaign.ids.Conditions;
import data.listeners.timeline.models.HistoryEventListener;
import data.scripts.managers.AoTDFactionManager;
import data.scripts.timelineevents.research_explo.VastRuinsScouredEvent;

import static com.fs.starfarer.api.impl.campaign.ids.Stats.TECH_MINING_MULT;

public class VastRuinsScouredEventListener extends HistoryEventListener {
    public VastRuinsScouredEventListener(String memoryFlagToCheck) {
        super(memoryFlagToCheck);
    }

    @Override
    public BaseFactionTimelineEvent createHistoryEvent(String entityId, String systemName) {
        return new VastRuinsScouredEvent(entityId);
    }

    @Override
    public void advanceImpl(float amount) {
        AoTDFactionManager.getMarketsUnderPlayer().stream()
                .filter(x -> x.hasCondition(Conditions.RUINS_VAST))
                .filter(x -> getTechMiningMult(x) < 0.25f)
                .findFirst()
                .ifPresent(x -> {
                    addEvent(createHistoryEvent(x.getPlanetEntity().getId(), null));
                });
    }

    public float getTechMiningMult(MarketAPI market) {

        MemoryAPI mem = market.getMemoryWithoutUpdate();
        if (mem.contains(TECH_MINING_MULT)) {
            return mem.getFloat(TECH_MINING_MULT);
        }
        return 1f;
    }
}
