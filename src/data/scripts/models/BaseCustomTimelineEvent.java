package data.scripts.models;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.ui.Alignment;
import com.fs.starfarer.api.ui.LabelAPI;
import com.fs.starfarer.api.ui.TooltipMakerAPI;
import com.fs.starfarer.api.util.Misc;

import java.io.IOException;

public class BaseCustomTimelineEvent extends BaseFactionTimelineEvent {
    private final String id;
    private final String title;
    private final String description;
    private final String hoverDescription;
    private final String image;
    private final TimelineEventType type;

    public BaseCustomTimelineEvent(String id, String title, String description, String image, TimelineEventType type) {
        this(id, title, description, image, type, description);
    }

    public BaseCustomTimelineEvent(String id, String title, String description, String image, TimelineEventType type, String hoverDescription) {
        this.hoverDescription = hoverDescription;
        this.id = id;
        this.title = title;
        this.description = description;
        this.image = image;
        this.type = type;
    }

    @Override
    public String getID() {
        return id;
    }

    @Override
    public String getTitleOfEvent() {
        return title;
    }

    @Override
    public String getImagePath() {
        try {
            Global.getSettings().loadTexture(image);
            return image;
        } catch (IOException | RuntimeException e) {
            return super.getImagePath();
        }
    }

    @Override
    public TimelineEventType getEventType() {
        return type;
    }

    @Override
    public void createDetailedTooltipOnHover(TooltipMakerAPI tooltip) {
        String text = hoverDescription == null ? description : hoverDescription;
        if (!text.isEmpty()) tooltip.addPara(text, Misc.getTextColor(), 5f);
    }

    @Override
    public void createSmallNoteForEvent(TooltipMakerAPI tooltip) {
        if (description.isEmpty()) return;
        float width = tooltip.getWidthSoFar();
        String note = description;
        LabelAPI measure = tooltip.createLabel(note, Misc.getTextColor());
        if (measure.autoSizeToWidth(width).getHeight() > 60f) {
            int low = 0;
            int high = note.codePointCount(0, note.length());
            while (low < high) {
                int middle = (low + high + 1) / 2;
                measure.setText(description.substring(0, description.offsetByCodePoints(0, middle)) + "...");
                if (measure.autoSizeToWidth(width).getHeight() <= 60f) low = middle;
                else high = middle - 1;
            }
            note = description.substring(0, description.offsetByCodePoints(0, low)).stripTrailing() + "...";
        }
        tooltip.addPara(note, Misc.getTextColor(), 0f).setAlignment(Alignment.MID);
    }
}
