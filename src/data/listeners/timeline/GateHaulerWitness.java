package data.listeners.timeline;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.StarSystemAPI;
import com.fs.starfarer.api.campaign.comm.IntelInfoPlugin;
import com.fs.starfarer.api.impl.campaign.intel.misc.GateHaulerIntel;
import data.listeners.timeline.models.HistoryEventListener;
import data.scripts.managers.AoTDFactionManager;
import data.scripts.models.BaseFactionTimelineEvent;
import data.scripts.timelineevents.research_explo.GateHaulerWitnessed;

import java.util.List;

public class GateHaulerWitness extends HistoryEventListener {


    public GateHaulerWitness(String memoryFlagToCheck) {
        super(memoryFlagToCheck);
    }

    @Override
    public BaseFactionTimelineEvent createHistoryEvent(String entityId, String systemName) {
        return new GateHaulerWitnessed(systemName);
    }

    @Override
    public void advanceImpl(float amount) {
        List<IntelInfoPlugin> gates = Global.getSector().getIntelManager().getIntel(GateHaulerIntel.class);
        if (gates.isEmpty()) return;
        for (IntelInfoPlugin gate : gates) {
            if (gate instanceof GateHaulerIntel) {
                if (((GateHaulerIntel) gate).getAction() != null && ((GateHaulerIntel) gate).getAction() == GateHaulerIntel.GateHaulerAction.INBOUND) {
                    StarSystemAPI system = ((GateHaulerIntel) gate).getGateHauler().getStarSystem();
                    if (system == null) continue;
                    Global.getSector().getEconomy().getMarkets(system).stream().filter(x -> x.getFaction() != null && x.getFaction().isPlayerFaction()).findFirst().ifPresent(x -> {
                        BaseFactionTimelineEvent event = createHistoryEvent(null, system.getBaseName());
                        AoTDFactionManager.getInstance().addEventToTimeline(event);
                        finish(event);
                    });
                }
            }
        }

    }
}
