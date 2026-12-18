package data.demiurge.history;

import ashlib.data.plugins.ui.models.CustomButton;
import ashlib.data.plugins.ui.models.PopUpUI;
import com.fs.starfarer.api.ui.CustomPanelAPI;
import com.fs.starfarer.api.ui.LabelAPI;
import com.fs.starfarer.api.ui.TooltipMakerAPI;
import com.fs.starfarer.api.util.Misc;
import data.kaysaar.aotd.hod.ui.creator.CreatorOptionTable;
import data.scripts.managers.AoTDFactionManager;
import data.scripts.models.TimelineEventType;

public class HistoryEventTypePicker extends PopUpUI {
    private final CustomButton button;
    private final LabelAPI label;
    private TimelineEventType selected;

    public HistoryEventTypePicker(CustomPanelAPI parent, TooltipMakerAPI form, TimelineEventType selected) {
        this.selected = selected;
        button = new CustomButton(form.getWidthSoFar() - 12f, 26f, null, 0f,
                Misc.getBasePlayerColor(), Misc.getDarkPlayerColor(), Misc.getBrightPlayerColor());
        button.createUI();
        button.mainButton.getPosition().inTL(0f, 0f);
        label = form.createLabel(typeLabel(), Misc.getButtonTextColor());
        button.panel.addComponent(label).inLMid(6f);
        button.panelIndicator = button.panel.createCustomPanel(14f, 14f, null);
        button.panel.addComponent(button.panelIndicator).inRMid(6f);
        button.setListener(() -> {
            float height = TimelineEventType.values().length * 30f + 10f;
            float top = button.panel.getY() - parent.getY();
            if (top < height) top += button.height + height;
            init(parent, parent.createCustomPanel(button.width, height, this), button.panel.getX() - parent.getX(), top, false);
            button.setArrowPointDown(false);
        });
        form.addCustom(button.getPanel(), 4f);
    }

    private String typeLabel() {
        return "Event type: " + AoTDFactionManager.getStringType(selected);
    }

    public TimelineEventType getSelected() {
        return selected;
    }

    @Override
    public void createUI(CustomPanelAPI panel) {
        TooltipMakerAPI list = panel.createUIElement(panel.getWidth() - 10f, panel.getHeight(), false);
        var table = new CreatorOptionTable(list, TimelineEventType.values().length, 26f, 0f);
        for (TimelineEventType type : TimelineEventType.values()) {
            table.add(type.name(), AoTDFactionManager.getStringType(type), null, type == selected, () -> {
                selected = type;
                label.setText(typeLabel());
                label.autoSizeToWidth(button.width - 30f);
                pressedConfirmCancel = true;
            });
        }
        table.attach();
        panel.addUIElement(list).inTL(0f, 0f);
        addTooltip(list);
    }

    @Override
    public void onExit() {
        button.setArrowPointDown(true);
    }
}
