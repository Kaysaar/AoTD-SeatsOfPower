package data.listeners.timeline.models;

import com.fs.starfarer.api.Global;
import data.scripts.models.BaseFactionTimelineEvent;
import data.scripts.managers.AoTDFactionManager;
import data.scripts.timelineevents.templates.FirstIndustryEvent;

public class FirstIndustryListener extends HistoryEventListener {
    String industryID;
    int romanNumeral;
    FirstIndustryEvent event;
    public FirstIndustryListener(String memoryFlagToCheck, String industryID,int numberForTitle) {
        super(memoryFlagToCheck+"_"+industryID);
        this.industryID = industryID;
        this.romanNumeral = numberForTitle;
    }
    public FirstIndustryListener(String memoryFlagToCheck, String industryID) {
        super(memoryFlagToCheck+"_"+industryID);
        this.industryID = industryID;
        this.romanNumeral = 0;
    }
    public FirstIndustryListener(String memoryFlagToCheck,FirstIndustryEvent event) {
        super(memoryFlagToCheck+"_"+event.getIndustryId());
        this.industryID = event.getIndustryId();
        this.event = event;
        this.romanNumeral = 0;
    }
    @Override
    public BaseFactionTimelineEvent createHistoryEvent(String entityId, String systemName) {
        if (Global.getSettings().getIndustrySpec(industryID) == null) return null;
        return industryEvent(entityId);
    }

    private FirstIndustryEvent industryEvent(String entityId) {
        if (event == null) return new FirstIndustryEvent(industryID, entityId);
        event.initEntityMemory(entityId);
        return event;
    }

    @Override
    public void advanceImpl(float amount) {
        AoTDFactionManager.getMarketsUnderPlayer().stream()
                .filter(x->x.hasIndustry(industryID)&&x.getIndustry(industryID).isFunctional())
                .findFirst()
                .ifPresent(x -> {
                    
                    event = industryEvent(x.getPrimaryEntity().getId());
                    AoTDFactionManager.getInstance().addEventToTimeline(event);
                    finish(event);
                });
    }
}
