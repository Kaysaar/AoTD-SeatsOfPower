package data.scripts.timeline;

import data.listeners.timeline.models.HistoryEventListener;

import java.util.function.Consumer;

public interface TimelineEventProvider {
    void create(boolean campaign, Consumer<HistoryEventListener> add);
}
