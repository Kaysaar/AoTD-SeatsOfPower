package data.listeners.timeline.models;

import data.scripts.managers.AoTDFactionManager;
import data.scripts.models.BaseFactionTimelineEvent;
import data.scripts.timelineevents.templates.FirstIncomeThresholdEvent;

public class FirstIncomeColonyListener extends HistoryEventListener {
    int checkedSizeFor;
    int romanNumeral;
    public FirstIncomeColonyListener(String memoryFlagToCheck, int size,int numberForTitle) {
        super(memoryFlagToCheck+"_"+size);
        this.checkedSizeFor = size;
        this.romanNumeral = numberForTitle;
    }

    @Override
    public BaseFactionTimelineEvent createHistoryEvent(String entityId, String systemName) {
        return new FirstIncomeThresholdEvent(entityId, checkedSizeFor, romanNumeral);
    }

    @Override
    public void advanceImpl(float amount) {
        AoTDFactionManager.getMarketsUnderPlayer().stream()
                .filter(x->x.getNetIncome()>=checkedSizeFor)
                .findFirst()
                .ifPresent(x -> {
                    BaseFactionTimelineEvent event = createHistoryEvent(x.getPrimaryEntity().getId(), null);
                    AoTDFactionManager.getInstance().addEventToTimeline(event);
                    finish(event);
                });
    }
}
