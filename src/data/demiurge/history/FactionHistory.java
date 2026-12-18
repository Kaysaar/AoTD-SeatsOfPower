package data.demiurge.history;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.FactionAPI;
import com.fs.starfarer.api.campaign.PlanetAPI;
import com.fs.starfarer.api.campaign.StarSystemAPI;
import com.fs.starfarer.api.campaign.econ.MarketAPI;
import com.fs.starfarer.campaign.CampaignClock;
import data.kaysaar.aotd.hod.world.SystemBody;
import data.kaysaar.aotd.hod.world.SystemPlan;
import data.scripts.managers.AoTDFactionManager;
import data.scripts.models.BaseFactionTimelineEvent;
import data.scripts.models.CycleTimelineEvents;

import java.util.*;

import static data.memory.AoTDSopMemFlags.FIRST_COLONY_TIMELINE_FLAG;

public class FactionHistory {
    private static final String SYSTEM = "system";
    private static final String BODY_TAG = "aotd_hod_history_body_";
    private final Map<String, Map<String, BaseFactionTimelineEvent>> milestones = new LinkedHashMap<>();

    public FactionHistory(SystemPlan plan) {
        for (SystemBody body : plan.bodies) {
            if (body.colony == null) continue;
            String tag = body.getTags().stream().filter(id -> id.startsWith(BODY_TAG)).findFirst().orElse(null);
            if (tag == null) {
                tag = BODY_TAG + UUID.randomUUID();
                body.getTags().add(tag);
            }
            milestones.put(tag, HistoryCatalog.colony(null, body.name));
        }
        addSystem(plan.name);
    }

    public FactionHistory(StarSystemAPI system, FactionAPI faction) {
        for (PlanetAPI planet : system.getPlanets()) {
            MarketAPI market = planet.getMarket();
            if (market == null || !faction.getId().equals(market.getFactionId())) continue;
            for (String tag : planet.getTags()) {
                if (tag.startsWith(BODY_TAG)) milestones.put(tag, HistoryCatalog.colony(planet.getId(), market.getName()));
            }
        }
        addSystem(system.getBaseName());
    }

    private void addSystem(String name) {
        if (milestones.isEmpty()) milestones.put(BODY_TAG, HistoryCatalog.colony(null, "Former colony"));
        milestones.put(SYSTEM, HistoryCatalog.system(name));
    }

    public List<HistoryEntry> available(Map<String, String> saved) {
        List<HistoryEntry> result = new ArrayList<>();
        CampaignClock date = new CampaignClock();
        milestones.forEach((body, events) -> events.forEach((key, event) -> {
            if (!saved.containsKey(key)) result.add(new HistoryEntry(key, body, date, event.getTitleOfEvent(), "", "", event.getEventType()));
        }));
        return result;
    }

    public BaseFactionTimelineEvent event(HistoryEntry entry) {
        if (entry.custom()) return entry.dated(null);
        var events = milestones.get(entry.body());
        if (events == null && entry.body().startsWith(BODY_TAG)) events = HistoryCatalog.colony(null, "Former colony");
        return events == null ? null : entry.dated(events.get(entry.key()));
    }

    public String scopeLabel(HistoryEntry entry) {
        BaseFactionTimelineEvent event = event(entry);
        if (event == null) return SYSTEM.equals(entry.body()) ? "Star system" : "Colony";
        if (!SYSTEM.equals(entry.body())) return "Colony: " + event.getName();
        if (event.isFactionWideHistoryEvent()) return "Faction-wide";
        return "Star system: " + event.getName();
    }

    public String validate(List<HistoryEntry> entries) {
        if (entries.isEmpty()) return null;
        HistoryEntry founding = entries.stream().filter(entry -> FIRST_COLONY_TIMELINE_FLAG.equals(entry.key())).findFirst().orElse(null);
        if (founding == null) return "Save New Beginning as the first event.";
        long start = new CampaignClock().getTimestamp();
        for (HistoryEntry entry : entries) {
            if (entry.date().getTimestamp() > start) return "Choose a date on or before campaign start.";
            if (entry.date().getTimestamp() < founding.date().getTimestamp()) return entry.title() + " must be dated on or after New Beginning.";
            if (event(entry) == null) return entry.title() + " is no longer available.";
        }
        return null;
    }

    public static void record(String key, BaseFactionTimelineEvent event) {
        AoTDFactionManager manager = AoTDFactionManager.getInstance();
        boolean nativeXP = event.grantsXPOnOccurrence();
        String rewardFlag = nativeXP ? key : key + "_hod_xp";
        var memory = Global.getSector().getMemoryWithoutUpdate();
        boolean awarded = memory.getBoolean(rewardFlag);
        for (CycleTimelineEvents cycle : manager.getCycles()) {
            Iterator<BaseFactionTimelineEvent> iterator = cycle.getEventsDuringCycle().iterator();
            while (iterator.hasNext()) {
                BaseFactionTimelineEvent existing = iterator.next();
                if (existing.getID().equals(event.getID())) {
                    event.gotReward |= existing.gotReward;
                    if (nativeXP) awarded = true;
                    iterator.remove();
                }
            }
        }
        if (!awarded) {
            event.grantFactionXP();
            memory.set(rewardFlag, true);
        }
        manager.getCycle(event.cycle).addNewEvent(event);
        manager.getCycles().sort(Comparator.comparingInt(CycleTimelineEvents::getRecordedCycle));
        event.applyEffects(event.getEventsAffected());
        memory.set(key, true);
    }
}
