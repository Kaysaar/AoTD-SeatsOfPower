package data.scripts.timeline;

import com.fs.starfarer.api.Global;
import data.scripts.managers.AoTDFactionManager;
import data.scripts.models.BaseFactionTimelineEvent;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;

public class TimelineEventTrigger<T> {
    private final Function<T, BaseFactionTimelineEvent> factory;
    private final Function<BaseFactionTimelineEvent, String> key;
    private final String fixedKey;

    TimelineEventTrigger(Function<T, BaseFactionTimelineEvent> factory, Function<BaseFactionTimelineEvent, String> key, String fixedKey) {
        this.fixedKey = fixedKey;
        this.factory = Objects.requireNonNull(factory);
        this.key = Objects.requireNonNull(key);
    }

    Map<String, BaseFactionTimelineEvent> history(Iterable<T> contexts) {
        Map<String, BaseFactionTimelineEvent> events = new LinkedHashMap<>();
        for (T context : contexts) {
            BaseFactionTimelineEvent event = factory.apply(context);
            TimelineEventManager.put(events, key.apply(event), event);
        }
        return events;
    }

    public void record(T context) {
        record(context, true);
    }

    public void record(T context, boolean oncePerSector) {
        var memory = Global.getSector().getMemoryWithoutUpdate();
        if (fixedKey != null && memory.is(fixedKey, true)) return;
        BaseFactionTimelineEvent event = factory.apply(context);
        String flag = key.apply(event);
        if (flag == null || flag.isBlank()) throw new IllegalArgumentException("Empty timeline event key");
        if (fixedKey == null && memory.is(flag, true)) return;
        if (event.grantsXPOnOccurrence()) event.createIntelEntryForUnlocking();
        AoTDFactionManager.getInstance().addEventToTimeline(event);
        if (oncePerSector) memory.set(flag, true);
    }
}
