package data.demiurge.history;

import ashlib.data.plugins.ui.models.BasePopUpDialog;
import com.fs.starfarer.api.ui.ButtonAPI;
import com.fs.starfarer.api.ui.CustomPanelAPI;
import com.fs.starfarer.api.ui.TooltipMakerAPI;
import data.kaysaar.aotd.hod.ui.creator.CreatorOptionTable;

import java.util.List;
import java.util.function.Consumer;

public class HistoryColonyPicker extends BasePopUpDialog {
    private final FactionHistory history;
    private final List<HistoryEntry> colonies;
    private final String current;
    private final Consumer<HistoryEntry> choose;

    public HistoryColonyPicker(FactionHistory history, List<HistoryEntry> colonies, String current, Consumer<HistoryEntry> choose) {
        super("Choose colony");
        this.history = history;
        this.colonies = colonies;
        this.current = current;
        this.choose = choose;
    }

    public void open(CustomPanelAPI parent) {
        float width = 400f;
        float height = 340f;
        CustomPanelAPI panel = parent.createCustomPanel(width, height, this);
        init(parent, panel, (parent.getWidth() - width) / 2f, (parent.getHeight() + height) / 2f, true);
    }

    @Override
    public void createUI(CustomPanelAPI panel) {
        createHeaader(panel);
        TooltipMakerAPI list = panel.createUIElement(panel.getWidth() - 2f * x, panel.getHeight() - y - 50f, true);
        CreatorOptionTable table = new CreatorOptionTable(list, colonies.size(), 36f, 0f);
        for (HistoryEntry colony : colonies) {
            table.add(colony.body(), history.event(colony).getName(), null, current.equals(colony.body()), () -> {
                if (pressedConfirmCancel) return;
                pressedConfirmCancel = true;
                choose.accept(colony);
            });
        }
        table.attach();
        panel.addUIElement(list).inTL(x, y);
        addTooltip(list);
        createConfirmAndCancelSection(panel);
    }

    @Override
    public ButtonAPI generateConfirmButton(TooltipMakerAPI tooltip) {
        return null;
    }
}
