package data.demiurge.history;

import data.scripts.timeline.TimelineEventManager;
import data.scripts.timeline.TimelineScope;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.impl.campaign.ids.Industries;
import data.memory.AoTDSopMemFlags;
import data.scripts.models.BaseFactionTimelineEvent;
import data.scripts.timelineevents.templates.FirstIndustryEvent;
import data.scripts.timelineevents.templates.FirstItemInstalled;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Collections;
import java.util.Set;

public class HistoryCatalog {
    private static final Map<String, HistoryEventProvider> colonyEvents = new LinkedHashMap<>();
    private static final Map<String, HistoryEventProvider> systemEvents = new LinkedHashMap<>();

    public static void registerColonyEvents(String id, HistoryEventProvider provider) {
        register(colonyEvents, id, provider);
    }

    public static void registerSystemEvents(String id, HistoryEventProvider provider) {
        register(systemEvents, id, provider);
    }

    private static void register(Map<String, HistoryEventProvider> providers, String id,
                                 HistoryEventProvider provider) {
        if (id == null || id.isBlank() || provider == null || providers.putIfAbsent(id, provider) != null) {
            throw new IllegalArgumentException("Invalid or duplicate history provider: " + id);
        }
    }

    public static Map<String, BaseFactionTimelineEvent> colony(String id, String name) {
        return collect(TimelineScope.COLONY, colonyEvents, id, name);
    }

    public static Map<String, BaseFactionTimelineEvent> system(String name) {
        return collect(TimelineScope.SYSTEM, systemEvents, name, name);
    }

    private static Map<String, BaseFactionTimelineEvent> collect(TimelineScope scope, Map<String, HistoryEventProvider> providers,
                                                                String context, String name) {
        Map<String, BaseFactionTimelineEvent> events = TimelineEventManager.getInstance().getHistory(scope, context);
        events.values().forEach(event -> event.lastSavedName = name);
        providers.forEach((providerId, provider) -> provider.getEvents(context).forEach((key, event) -> {
            if (key == null || key.isBlank() || event == null || events.putIfAbsent(key, event) != null) {
                throw new IllegalArgumentException("Invalid or duplicate history event " + key + " from " + providerId);
            }
            event.lastSavedName = name;
        }));
        return events;
    }

    public static void collectRequiredMods(String system, Set<String> selected, Set<String> required) {
        var timeline = TimelineEventManager.getInstance();
        for (var mod : Global.getSettings().getModManager().getEnabledModsCopy()) {
            String id = mod.getId();
            if (!Collections.disjoint(selected, timeline.getHistory(id, TimelineScope.SYSTEM, system).keySet())
                    || !Collections.disjoint(selected, timeline.getHistory(id, TimelineScope.COLONY, null).keySet())) {
                required.add(id);
            }
        }
        systemEvents.forEach((id, provider) -> {
            if (!Collections.disjoint(selected, provider.getEvents(system).keySet())) required.add(id);
        });
        colonyEvents.forEach((id, provider) -> {
            if (!Collections.disjoint(selected, provider.getEvents(null).keySet())) required.add(id);
        });
    }

    public static void addIndustry(Map<String, BaseFactionTimelineEvent> events, String entity, FirstIndustryEvent event) {
        String industryId = event.getIndustryId();
        if (Global.getSettings().getIndustrySpec(industryId) == null) return;
        event.initEntityMemory(entity);
        events.put(AoTDSopMemFlags.FIRST_INDUSTRY + "_" + industryId, event);
    }

    public static void addItem(Map<String, BaseFactionTimelineEvent> events, String entity, FirstItemInstalled event) {
        event.initEntityMemory(entity);
        events.put(AoTDSopMemFlags.FIRST_ITEM + "_" + event.getID(), event);
    }

    public static Map<String, String> artwork() {
        Map<String, String> images = new LinkedHashMap<>();
        images.put("Population & Infrastructure", Global.getSettings().getIndustrySpec(Industries.POPULATION).getImageName());
        colony(null, "").values().forEach(event -> addArt(images, event));
        system("").values().forEach(event -> addArt(images, event));
        images.values().removeIf(path -> path == null || path.isBlank());
        return images;
    }

    public static void addArt(Map<String, String> images, BaseFactionTimelineEvent event) {
        images.put(event.getTitleOfEvent(), event.getImagePath());
    }
}
