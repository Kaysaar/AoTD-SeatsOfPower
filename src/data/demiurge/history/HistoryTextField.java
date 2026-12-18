package data.demiurge.history;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.BaseCustomUIPanelPlugin;
import com.fs.starfarer.api.input.InputEventAPI;
import com.fs.starfarer.api.ui.*;
import org.lwjgl.input.Keyboard;

import java.util.List;

public class HistoryTextField extends BaseCustomUIPanelPlugin {
    private final TextFieldAPI field;
    private final float width;
    private final float height;
    private String previousText;
    private boolean focused;
    private float textTop;

    public HistoryTextField(TooltipMakerAPI form, float width, float pad, String value) {
        this(form, width, 22f, pad, value);
    }

    public HistoryTextField(TooltipMakerAPI form, float width, float height, float pad, String value) {
        this.width = width;
        this.height = height;
        CustomPanelAPI panel = Global.getSettings().createCustom(width, height, height > 22f ? null : this);
        TooltipMakerAPI input = panel.createUIElement(width, height, true);
        field = input.addTextField(width, height, Fonts.DEFAULT_SMALL, 0f);
        field.setLimitByStringWidth(false);
        field.setText(value);
        field.getPosition().inTL(0f, 0f);
        panel.addUIElement(input).inTL(0f, 0f);
        ScrollPanelAPI viewport = input.getExternalScroller();
        viewport.setShowScrollbars(false);
        viewport.setUseMWheel(false);
        viewport.setMaxShadowHeight(0f);
        if (height > 22f) panel.addComponent(panel.createCustomPanel(width, height, this)).inTL(0f, 0f);
        form.addCustom(panel, pad);
        advance(0f);
    }

    public TextFieldAPI getField() {
        return field;
    }

    @Override
    public void advance(float amount) {
        String text = field.getText();
        if (text.equals(previousText) && focused == field.hasFocus()) return;
        previousText = text;
        focused = field.hasFocus();
        LabelAPI label = field.getTextLabelAPI();
        if (height > 22f) {
            label.autoSizeToWidth(width - 12f);
            textTop = focused ? Math.min(4f, height - label.getHeight() - 4f) : 4f;
            label.getPosition().inTL(5f, textTop);
            return;
        }
        float left = focused ? Math.min(5f, width - label.computeTextWidth(text) - 8f) : 5f;
        label.getPosition().inLMid(left);
    }
    @Override
    public void processInput(List<InputEventAPI> events) {
        if (height <= 22f) return;
        for (InputEventAPI event : events) {
            if (event.isConsumed()) continue;
            if (field.hasFocus() && event.isKeyDownEvent()
                    && (event.getEventValue() == Keyboard.KEY_RETURN || event.getEventValue() == Keyboard.KEY_NUMPADENTER)) {
                field.setText(field.getText() + "\n");
                event.consume();
            } else if (event.isMouseScrollEvent() && field.getPosition().containsEvent(event)) {
                LabelAPI label = field.getTextLabelAPI();
                float top = Math.min(4f, Math.max(height - label.getHeight() - 4f, textTop + Math.signum(event.getEventValue()) * 30f));
                if (top != textTop) {
                    textTop = top;
                    label.getPosition().inTL(5f, top);
                    event.consume();
                }
            }
        }
    }

}
