package data.scripts.timelineevents.templates;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.impl.campaign.ids.Factions;
import com.fs.starfarer.api.util.Misc;
import data.scripts.models.BaseFactionTimelineEvent;
import data.scripts.models.TimelineEventType;

public class DefeatMajorFactionCrisisEvent extends BaseFactionTimelineEvent {

    @Override
    public boolean isFactionWideHistoryEvent() {
        return true;
    }



    public DefeatMajorFactionCrisisEvent(String factionId){
        this.entityId = factionId;
    }
    @Override
    public String getID() {
        return super.getID()+entityId;
    }

    @Override
    public int getPointsForGoal() {
        return 50;
    }

    @Override
    public String getImagePath() {
        var faction = Global.getSector().getFaction(entityId);
        return faction == null ? Global.getSettings().getFactionSpec(entityId).getLogo() : faction.getLogo();
    }

    @Override
    public void updateDataUponEntryOfUI() {
        lastSavedName = Global.getSector().getFaction(entityId).getDisplayNameLong();
    }

    @Override
    public TimelineEventType getEventType() {
        return TimelineEventType.MILITARY;
    }
    public boolean checkForCondition(){
        return false;
    }

}
