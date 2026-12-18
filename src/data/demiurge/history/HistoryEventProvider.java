package data.demiurge.history;

import data.scripts.models.BaseFactionTimelineEvent;

import java.util.Map;

public interface HistoryEventProvider {
    Map<String, BaseFactionTimelineEvent> getEvents(String context);
}
