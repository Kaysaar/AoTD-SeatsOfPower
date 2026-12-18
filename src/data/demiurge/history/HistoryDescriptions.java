package data.demiurge.history;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.ui.*;
import com.fs.starfarer.api.util.Misc;

public class HistoryDescriptions {
    private final TextFieldAPI field;
    private final ButtonAPI timelineButton;
    private final ButtonAPI hoverButton;
    private String inactive;
    private boolean hover;

    public HistoryDescriptions(TooltipMakerAPI form, float width, HistoryEntry entry) {
        CustomPanelAPI row = Global.getSettings().createCustom(width, 24f, null);
        TooltipMakerAPI tabs = row.createUIElement(width, 24f, false);
        tabs.setActionListenerDelegate((ignored, source) -> select((ButtonAPI) source));
        float buttonWidth = (width - 4f) / 2f;
        timelineButton = tabs.addButton("Timeline description", null, Misc.getBasePlayerColor(), Misc.getDarkPlayerColor(),
                Alignment.MID, CutStyle.NONE, buttonWidth, 22f, 0f);
        hoverButton = tabs.addButton("Hover description", null, Misc.getBasePlayerColor(), Misc.getDarkPlayerColor(),
                Alignment.MID, CutStyle.NONE, buttonWidth, 22f, 0f);
        hoverButton.getPosition().rightOfMid(timelineButton, 4f);
        timelineButton.highlight();
        row.addUIElement(tabs).inTL(-5f, 0f);
        form.addCustom(row, 6f);
        field = new HistoryTextField(form, width, 128f, 2f, entry.description()).getField();
        inactive = entry.hoverDescription();
    }

    private void select(ButtonAPI button) {
        button.setChecked(false);
        if (hover == (button == hoverButton)) return;
        String previous = field.getText();
        field.setText(inactive);
        inactive = previous;
        hover = button == hoverButton;
        (hover ? timelineButton : hoverButton).unhighlight();
        button.highlight();
    }

    public String getTimeline() {
        return hover ? inactive : field.getText();
    }

    public String getHover() {
        return hover ? field.getText() : inactive;
    }
}
