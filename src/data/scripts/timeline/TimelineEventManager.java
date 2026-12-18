package data.scripts.timeline;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.loading.IndustrySpecAPI;
import data.listeners.timeline.models.FirstIndustryListener;
import data.listeners.timeline.models.HistoryEventListener;
import data.memory.AoTDSopMemFlags;
import data.scripts.models.BaseFactionTimelineEvent;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.function.Supplier;

public class TimelineEventManager {
    private static final TimelineEventManager instance = new TimelineEventManager();
    private final Map<String, TimelineEvents> mods = new LinkedHashMap<>();

    private final Map<String, String> taggedIndustries = new LinkedHashMap<>();

    private TimelineEventManager() {
    }

    public static TimelineEventManager getInstance() {
        return instance;
    }

    private TimelineEvents getModEvents(String modId) {
        if (modId == null || modId.isBlank()) throw new IllegalArgumentException("Empty timeline mod ID");
        return mods.computeIfAbsent(modId, id -> new TimelineEvents());
    }

    public void registerEvent(String modId, TimelineScope scope, Supplier<? extends HistoryEventListener> factory) {
        Objects.requireNonNull(factory);
        registerEvent(modId, scope, (campaign, add) -> add.accept(factory.get()));
    }

    public void registerEvent(String modId, TimelineScope scope, TimelineEventProvider provider) {
        Objects.requireNonNull(provider);
        TimelineEvents mod = getModEvents(modId);
        mod.history.computeIfAbsent(scope, unused -> new ArrayList<>()).add(context -> {
            Map<String, BaseFactionTimelineEvent> events = new LinkedHashMap<>();
            provider.create(false, listener -> listener.addToHistory(events, scope == TimelineScope.COLONY ? context : null,
                    scope == TimelineScope.SYSTEM ? context : null));
            return events;
        });
        mod.listeners.add(provider);
    }

    public TimelineEventTrigger<String> registerEvent(String modId, TimelineScope scope, String key, Function<String, BaseFactionTimelineEvent> factory) {
        if (key == null || key.isBlank()) throw new IllegalArgumentException("Empty timeline event key");
        return registerTrigger(modId, scope, Collections::singletonList, new TimelineEventTrigger<>(factory, event -> key, key));
    }

    public <T> TimelineEventTrigger<T> registerEvent(String modId, TimelineScope scope, Function<String, Iterable<T>> contexts,
                                                        Function<T, BaseFactionTimelineEvent> factory, Function<BaseFactionTimelineEvent, String> key) {
        return registerTrigger(modId, scope, contexts, new TimelineEventTrigger<>(factory, key, null));
    }

    private <T> TimelineEventTrigger<T> registerTrigger(String modId, TimelineScope scope, Function<String, Iterable<T>> contexts, TimelineEventTrigger<T> trigger) {
        Objects.requireNonNull(contexts);
        TimelineEvents mod = getModEvents(modId);
        mod.history.computeIfAbsent(scope, unused -> new ArrayList<>()).add(context -> trigger.history(contexts.apply(context)));
        return trigger;
    }

    public void loadTaggedIndustries() {
        taggedIndustries.clear();
        for (IndustrySpecAPI spec : Global.getSettings().getAllIndustrySpecs()) {
            if (spec.hasTag("aotd_record_build_date")) {
                String modId = spec.getSourceMod() == null ? "starsector" : spec.getSourceMod().getId();
                taggedIndustries.put(spec.getId(), modId);
            }
        }
    }

    private <T> void addTaggedIndustries(String modId, Map<String, T> events, Function<FirstIndustryListener, T> create) {
        taggedIndustries.forEach((id, source) -> {
            if (modId == null || modId.equals(source)) {
                FirstIndustryListener listener = new FirstIndustryListener(AoTDSopMemFlags.FIRST_INDUSTRY, id);
                events.computeIfAbsent(listener.memoryFlagToCheck, key -> create.apply(listener));
            }
        });
    }

    public Map<String, BaseFactionTimelineEvent> getHistory(String modId, TimelineScope scope, String context) {
        Map<String, BaseFactionTimelineEvent> events = new LinkedHashMap<>();
        mods.forEach((id, mod) -> {
            if (modId == null || modId.equals(id)) {
                for (var provider : mod.history.getOrDefault(scope, List.of())) {
                    provider.apply(context).forEach((key, event) -> put(events, key, event));
                }
            }
        });
        if (scope == TimelineScope.COLONY) {
            addTaggedIndustries(modId, events, listener -> listener.createHistoryEvent(context, null));
        }
        return events;
    }

    public Map<String, BaseFactionTimelineEvent> getHistory(TimelineScope scope, String context) {
        return getHistory(null, scope, context);
    }

    public Map<String, HistoryEventListener> getCampaignListeners() {
        Map<String, HistoryEventListener> events = new LinkedHashMap<>();
        for (TimelineEvents mod : mods.values()) {
            for (TimelineEventProvider provider : mod.listeners) {
                provider.create(true, listener -> put(events, listener.memoryFlagToCheck, listener));
            }
        }
        addTaggedIndustries(null, events, listener -> listener);
        return events;
    }

    static <T> void put(Map<String, T> entries, String key, T value) {
        if (key == null || key.isBlank() || value == null || entries.putIfAbsent(key, value) != null) {
            throw new IllegalArgumentException("Invalid or duplicate timeline event key: " + key);
        }
    }
}
