package data.listeners.timeline.models;

import java.util.Map;
import data.scripts.models.BaseFactionTimelineEvent;

public abstract class HistoryEventListener extends BaseOneTimeListener {
    public HistoryEventListener(String memoryFlagToCheck) {
        super(memoryFlagToCheck);
    }

    public abstract BaseFactionTimelineEvent createHistoryEvent(String entityId, String systemName);

    public void addToHistory(Map<String, BaseFactionTimelineEvent> events, String entityId, String systemName) {
        BaseFactionTimelineEvent event = createHistoryEvent(entityId, systemName);
        if (event != null && events.putIfAbsent(memoryFlagToCheck, event) != null) {
            throw new IllegalStateException("Duplicate timeline event: " + memoryFlagToCheck);
        }
    }
}
