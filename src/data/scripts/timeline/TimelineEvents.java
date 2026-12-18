package data.scripts.timeline;

import data.scripts.models.BaseFactionTimelineEvent;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

public class TimelineEvents {
    final List<TimelineEventProvider> listeners = new ArrayList<>();
    final Map<TimelineScope, List<Function<String, Map<String, BaseFactionTimelineEvent>>>> history = new EnumMap<>(TimelineScope.class);

    TimelineEvents() {
    }
}
