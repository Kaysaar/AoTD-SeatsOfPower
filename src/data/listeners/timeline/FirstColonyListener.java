package data.listeners.timeline;

import com.fs.starfarer.api.Global;
import data.listeners.timeline.models.HistoryEventListener;
import data.scripts.managers.AoTDFactionManager;
import data.scripts.models.BaseFactionTimelineEvent;
import data.scripts.timelineevents.special.FirstColonyEstablishment;

public class FirstColonyListener extends HistoryEventListener {
    public FirstColonyListener(String memoryFlagToCheck) {
        super(memoryFlagToCheck);
    }

    @Override
    public BaseFactionTimelineEvent createHistoryEvent(String entityId, String systemName) {
        return new FirstColonyEstablishment(entityId);
    }

    @Override
    public boolean isDone() {
        return Global.getSector().getMemory().is(memoryFlagToCheck, true);
    }

    @Override
    public void advanceImpl(float amount) {
        if (!AoTDFactionManager.getMarketsUnderPlayer().isEmpty()) {
            BaseFactionTimelineEvent event = createHistoryEvent(AoTDFactionManager.getMarketsUnderPlayer().stream().findFirst().get().getPrimaryEntity().getId(), null);
            AoTDFactionManager.getInstance().addEventToTimeline(event);
            finish(event);
        }
    }
}
