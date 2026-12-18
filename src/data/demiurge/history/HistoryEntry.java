package data.demiurge.history;

import com.fs.starfarer.campaign.CampaignClock;
import data.scripts.models.BaseCustomTimelineEvent;
import data.scripts.models.BaseFactionTimelineEvent;
import data.scripts.models.TimelineEventType;
import org.json.JSONArray;
import org.json.JSONException;

import java.util.List;

public record HistoryEntry(String key, String body, CampaignClock date, String title, String description, String image, TimelineEventType type, String hoverDescription) {
    public HistoryEntry(String key, String body, CampaignClock date, String title, String description, String image, TimelineEventType type) {
        this(key, body, date, title, description, image, type, description);
    }

    public static final String CUSTOM = "$aotd_hod_custom_history_";

    public static CampaignClock parseDate(String text) {
        String[] parts = text.trim().split("-", -1);
        if (parts.length != 3) throw new IllegalArgumentException("Expected cycle-month-day");
        int cycle = Integer.parseInt(parts[0]);
        int month = Integer.parseInt(parts[1]);
        int day = Integer.parseInt(parts[2]);
        CampaignClock date = new CampaignClock();
        date.set(cycle, month - 1, day);
        if (cycle < 1 || date.getCycle() != cycle || date.getMonth() != month || date.getDay() != day) {
            throw new IllegalArgumentException("Invalid campaign date");
        }
        return date;
    }

    public String dateText() {
        return date.getCycle() + "-" + date.getMonth() + "-" + date.getDay();
    }

    public static HistoryEntry read(String key, String value) {
        try {
            JSONArray fields = new JSONArray(value);
            return new HistoryEntry(key, fields.getString(0), parseDate(fields.getString(1)), fields.getString(2),
                    fields.getString(3), fields.getString(4), TimelineEventType.valueOf(fields.getString(5)), fields.optString(6, fields.getString(3)));
        } catch (JSONException e) {
            throw new IllegalArgumentException("Invalid timeline entry", e);
        }
    }

    public String encode() {
        return new JSONArray(List.of(body, dateText(), title, description, image, type.name(), hoverDescription)).toString();
    }

    public boolean custom() {
        return key.startsWith(CUSTOM);
    }

    public BaseFactionTimelineEvent dated(BaseFactionTimelineEvent milestone) {
        BaseFactionTimelineEvent event = custom() ? new BaseCustomTimelineEvent(key, title, description, image, type, hoverDescription) : milestone;
        if (event != null) event.setDate(date.getCycle(), date.getDay(), date.getMonth());
        return event;
    }
}
