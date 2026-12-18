package data.listeners.timeline;

import com.fs.starfarer.api.util.Misc;
import data.listeners.timeline.models.HistoryEventListener;
import data.scripts.managers.AoTDFactionManager;
import data.scripts.models.BaseFactionTimelineEvent;
import data.scripts.timelineevents.research_explo.ParadiseColonizationEvent;

public class ParadiseColonyListener extends HistoryEventListener {
    public ParadiseColonyListener(String memoryFlagToCheck) {
        super(memoryFlagToCheck);
    }

    @Override
    public BaseFactionTimelineEvent createHistoryEvent(String entityId, String systemName) {
        return new ParadiseColonizationEvent(entityId);
    }

    @Override
    public void advance(float amount) {
        if(isDone())return;
    }

    @Override
    public void advanceImpl(float amount) {
        if(!isDone()){
            AoTDFactionManager.getMarketsUnderPlayer().stream()
                    .filter(x -> x.getPlanetEntity() != null)
                    .filter(x->!x.getPrimaryEntity().getMemoryWithoutUpdate().is("$aotd_was_colonized",true))
                    .filter(x -> Misc.getPlanetSurveyClass(x.getPlanetEntity()).equals("Class V"))
                    .findFirst()
                    .ifPresent(x -> {
                        BaseFactionTimelineEvent event = createHistoryEvent(x.getPlanetEntity().getId(), null);
                        AoTDFactionManager.getInstance().addEventToTimeline(event);
                        finish(event);
                    });
        }

    }
}
