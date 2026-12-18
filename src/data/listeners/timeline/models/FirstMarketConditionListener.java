package data.listeners.timeline.models;

import data.scripts.models.BaseFactionTimelineEvent;
import data.scripts.managers.AoTDFactionManager;
import data.scripts.timelineevents.templates.FirstMarketCondition;

public class FirstMarketConditionListener extends HistoryEventListener {
    String marketCondition;
    FirstMarketCondition event;
    boolean includePrevWorlds;
    public FirstMarketConditionListener(String memoryFlagToCheck, String marketCondition, FirstMarketCondition event,boolean includePrevColonizedWorlds) {
        super(memoryFlagToCheck+"_"+marketCondition);
        this.marketCondition = marketCondition;
        this.event = event;
        this.includePrevWorlds = includePrevColonizedWorlds;
    }

    @Override
    public BaseFactionTimelineEvent createHistoryEvent(String entityId, String systemName) {
        event.init(entityId, marketCondition);
        return event;
    }

    @Override
    public void advanceImpl(float amount) {
        AoTDFactionManager.getMarketsUnderPlayer().stream()
                .filter(x->x.hasCondition(marketCondition))
                .filter(x->!x.getPrimaryEntity().getMemoryWithoutUpdate().is("$aotd_was_colonized",true)||includePrevWorlds)
                .findFirst()
                .ifPresent(x -> {
                    createHistoryEvent(x.getPrimaryEntity().getId(), null);
                    AoTDFactionManager.getInstance().addEventToTimeline(event);
                    finish(event);
                });

    }
}
