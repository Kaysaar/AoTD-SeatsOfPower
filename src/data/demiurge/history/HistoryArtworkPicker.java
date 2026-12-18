package data.demiurge.history;

import ashlib.data.plugins.ui.models.CustomButton;
import com.fs.starfarer.api.ui.*;
import com.fs.starfarer.api.util.Misc;
import data.kaysaar.aotd.hod.ui.creator.CreatorOptionTable;
import data.ui.timeline.NoticeableEventComponent;
import java.util.*;

public class HistoryArtworkPicker {
    private final Map<String, ButtonAPI> buttons = new LinkedHashMap<>();
    private final TextFieldAPI customPath;
    private String selected;

    public HistoryArtworkPicker(CustomPanelAPI panel, String current, Runnable changed) {
        float width = panel.getWidth();
        float height = panel.getHeight();
        selected = current;
        TooltipMakerAPI header = panel.createUIElement(width, 22f, false);
        header.addSectionHeading("Event artwork", Alignment.MID, 0f);
        panel.addUIElement(header).inTL(0, 0);
        Map<String, String> images = HistoryCatalog.artwork();
        String currentTitle = images.entrySet().stream().filter(entry -> entry.getValue().equals(current))
                .map(Map.Entry::getKey).findFirst().orElse(null);
        TooltipMakerAPI footer = panel.createUIElement(width, 48f, false);
        footer.addPara("Custom image path (optional override)", 0f);
        customPath = new HistoryTextField(footer, width - 10f, 3f, currentTitle == null ? current : "").getField();
        panel.addUIElement(footer).inBL(0, 0);
        TooltipMakerAPI list = panel.createUIElement(width, height - 76f, true);
        CreatorOptionTable table = new CreatorOptionTable(list, images.size(), 48f, 92f);
        images.forEach((title, path) -> {
            CustomPanelAPI icon = NoticeableEventComponent.createArtwork(84f, 44f, path);
            CustomPanelAPI row = table.add(path, title, icon, title.equals(currentTitle), () -> {
                choose(title, path);
                changed.run();
            }, 2f, Misc.getButtonTextColor());
            buttons.put(title, ((CustomButton) row.getPlugin()).mainButton);
        });
        table.attach();
        panel.addUIElement(list).inTL(0, 22f);
        int index = new ArrayList<>(images.keySet()).indexOf(currentTitle);
        if (index > 0) list.getExternalScroller().setYOffset(Math.max(0f, 52f * (index + 1) - list.getHeight()));
    }

    private void choose(String title, String path) {
        buttons.values().forEach(ButtonAPI::unhighlight);
        selected = path;
        buttons.get(title).highlight();
        customPath.setText("");
    }

    public String getImage() {
        String override = customPath.getText().trim();
        return override.isEmpty() ? selected : override;
    }
}
