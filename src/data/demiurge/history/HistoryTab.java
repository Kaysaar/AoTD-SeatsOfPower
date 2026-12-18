package data.demiurge.history;

import data.kaysaar.aotd.hod.api.PreviewScope;
import data.kaysaar.aotd.hod.ui.creator.FactionCreatorDialog;
import ashlib.data.plugins.ui.models.resizable.ImageViewer;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.FactionAPI;
import com.fs.starfarer.api.campaign.StarSystemAPI;
import com.fs.starfarer.api.impl.campaign.ids.Industries;
import com.fs.starfarer.api.ui.*;
import com.fs.starfarer.api.util.Misc;
import com.fs.starfarer.campaign.CampaignClock;
import data.kaysaar.aotd.hod.api.CreatorTab;
import data.kaysaar.aotd.hod.api.CreatorTabs;
import data.kaysaar.aotd.hod.ui.creator.CreatorOptionTable;
import data.kaysaar.aotd.hod.world.SystemPlan;
import data.scripts.managers.AoTDFactionManager;
import data.scripts.models.BaseCustomTimelineEvent;
import data.scripts.models.BaseFactionTimelineEvent;
import data.scripts.models.CycleTimelineEvents;
import data.scripts.models.TimelineEventType;
import data.ui.timeline.FactionTimelineViewerComponent;
import data.ui.timeline.NoticeableEventComponent;

import java.io.IOException;
import java.util.*;
import java.util.function.Supplier;

import static data.memory.AoTDSopMemFlags.FIRST_COLONY_TIMELINE_FLAG;

public class HistoryTab implements CreatorTab {
    public static final String ID = "aotd_hod_history";
    private HistoryEntry selected;
    private float listOffset;
    private String[] draftDate;
    private PreviewScope restoreFactionName;

    public static void register() {
        CreatorTabs.register("aotd_sop", ID, HistoryTab::new);
    }

    @Override
    public void collectRequiredMods(SystemPlan plan, Map<String, String> data, Set<String> required) {
        HistoryCatalog.collectRequiredMods(plan.name, data.keySet(), required);
    }

    @Override
    public int getOrder() {
        return 20;
    }

    @Override
    public String getId() {
        return ID;
    }

    @Override
    public String getTitle() {
        return "History";
    }

    @Override
    public void show(CustomPanelAPI panel, SystemPlan plan, Map<String, String> data, FactionCreatorDialog creator) {
        FactionAPI faction = Global.getSector().getPlayerFaction();
        String previousName = faction.getDisplayNameOverride();
        restoreFactionName = () -> faction.setDisplayNameOverride(previousName);
        faction.setDisplayNameOverride(plan.factionName);
        float width = panel.getPosition().getWidth();
        float height = panel.getPosition().getHeight();
        FactionHistory history = new FactionHistory(plan);
        List<HistoryEntry> entries = entries(data);
        Map<Integer, CycleTimelineEvents> cycles = new TreeMap<>();
        Map<BaseFactionTimelineEvent, HistoryEntry> cards = new IdentityHashMap<>();
        for (HistoryEntry entry : entries) {
            BaseFactionTimelineEvent event = history.event(entry);
            if (event == null) {
                event = entry.dated(new BaseCustomTimelineEvent(entry.key(), entry.title(), "This event is no longer available.",
                        Global.getSettings().getIndustrySpec(Industries.POPULATION).getImageName(), entry.type()));
            }
            cards.put(event, entry);
            cycles.computeIfAbsent(event.cycle, CycleTimelineEvents::new).addNewEvent(event);
        }
        TooltipMakerAPI heading = panel.createUIElement(width, 22f, false);
        heading.addSectionHeading(plan.factionName + " timeline", Alignment.MID, 0f);
        panel.addUIElement(heading).inTL(0, 0);
        float top = cycles.isEmpty() ? 26f : 294f;
        Map<String, List<HistoryEntry>> targets = new LinkedHashMap<>();
        boolean hasFounding = data.containsKey(FIRST_COLONY_TIMELINE_FLAG);
        for (HistoryEntry entry : history.available(Collections.emptyMap())) {
            if (!hasFounding && !FIRST_COLONY_TIMELINE_FLAG.equals(entry.key())) continue;
            targets.computeIfAbsent(entry.key(), key -> new ArrayList<>()).add(entry);
        }
        List<HistoryEntry> available = new ArrayList<>();
        targets.forEach((key, choices) -> {
            if (!data.containsKey(key)) available.add(choices.get(0));
        });
        if (!hasFounding && selected != null && !FIRST_COLONY_TIMELINE_FLAG.equals(selected.key())) {
            selected = null;
            draftDate = null;
        }
        if (selected == null) {
            if (!available.isEmpty()) selected = available.get(0);
            else if (!entries.isEmpty()) selected = entries.get(0);
        }
        float listWidth = 325f;
        float bodyHeight = height - top;
        TooltipMakerAPI create = area(panel, listWidth, 36f, 0f, top, false);
        TooltipMakerAPI list = panel.createUIElement(listWidth, bodyHeight - 38f, true);
        Runnable redraw = () -> {
            listOffset = list.getExternalScroller().getYOffset();
            creator.refreshTab();
        };
        if (hasFounding) {
            button(create, "Create custom event", () -> select(new HistoryEntry(HistoryEntry.CUSTOM + UUID.randomUUID(), "",
                    new CampaignClock(), "", "", Global.getSettings().getIndustrySpec(Industries.POPULATION).getImageName(),
                    TimelineEventType.PROSPERITY), redraw));
        } else {
            create.addPara("Save New Beginning to unlock other events.", 6f);
        }
        if (!cycles.isEmpty()) {
            var timeline = new FactionTimelineViewerComponent(width, 260f, new ArrayList<>(cycles.values()),
                    event -> select(cards.get(event), redraw));
            panel.addComponent(timeline.getMainPanel()).inTL(0, 26f);
        }
        list.addSectionHeading("Available milestones", Alignment.MID, 0f);
        if (available.isEmpty()) list.addPara("No further milestones available.", 6f);
        else eventRows(list, available, history, redraw);
        panel.addUIElement(list).inTL(0f, top + 38f);
        list.getExternalScroller().setYOffset(listOffset);
        if (selected == null) return;

        HistoryEntry entry = selected;
        BaseFactionTimelineEvent event = history.event(entry);
        float left = listWidth + 12f;
        boolean milestone = event != null && !entry.custom();
        float sideWidth = 290f;
        float detailWidth = milestone ? NoticeableEventComponent.width + 20f : width - left - sideWidth - 12f;
        float formLeft = milestone ? left + detailWidth + 12f : left;
        float formWidth = milestone ? width - formLeft : detailWidth;
        TooltipMakerAPI detailsHeading = area(panel, formWidth, 22f, formLeft, top, false);
        detailsHeading.addSectionHeading(milestone ? "Timeline entry" : entry.custom() ? "Custom event" : "Event details", Alignment.MID, 0f);
        float formTop = top + 24f;
        float formHeight = bodyHeight - 24f - (entry.custom() ? 64f : 76f);
        TooltipMakerAPI form = area(panel, formWidth, formHeight, formLeft, formTop, true);
        TooltipMakerAPI actions = area(panel, formWidth, 68f, formLeft, formTop + formHeight + 8f, false);
        LabelAPI message = actions.addPara(" ", Misc.getNegativeHighlightColor(), 0f);
        message.getPosition().inTL(5f, 32f);
        if (event != null) {
            HistoryArtworkPicker artwork = null;
            if (milestone) {
                showMilestone(area(panel, detailWidth, bodyHeight, left, top, true), entry, event);
                String type = AoTDFactionManager.getStringType(event.getEventType());
                LabelAPI scope = form.addPara("%s   /   %s", 4f, Misc.getTextColor(), history.scopeLabel(entry), type);
                scope.setHighlightColors(Misc.getTextColor(), AoTDFactionManager.getColorForEvent(event.getEventType()).brighter().brighter());
                form.addSpacer(10f);
            } else {
                CustomPanelAPI art = panel.createCustomPanel(sideWidth, bodyHeight, null);
                panel.addComponent(art).inTR(0, top);
                artwork = new HistoryArtworkPicker(art, entry.image(), () -> message.setText(" "));
            }
            List<HistoryEntry> colonies = targets.getOrDefault(entry.key(), Collections.emptyList());
            drawForm(panel, form, actions, message, artwork, entry, data, history, colonies, redraw);
        } else {
            form.addPara("This event is no longer available.", Misc.getNegativeHighlightColor(), 5f);
        }
        if (data.containsKey(entry.key()) && (data.size() == 1 || !FIRST_COLONY_TIMELINE_FLAG.equals(entry.key()))) {
            ButtonAPI remove = button(actions, "Remove event", () -> {
                data.remove(entry.key());
                select(null, redraw);
            }, Math.min(160f, (formWidth - 18f) / 2f));
            remove.getPosition().inTL(event == null ? 5f : 13f + remove.getWidth(), 0f);
        }
        actions.getPosition().inTL(formLeft, formTop + Math.min(formHeight, form.getHeightSoFar()) + 8f);
    }

    private void showMilestone(TooltipMakerAPI details, HistoryEntry entry, BaseFactionTimelineEvent event) {
        float width = NoticeableEventComponent.width;
        float height = NoticeableEventComponent.height;
        CustomPanelAPI cover = Global.getSettings().createCustom(width, height, null);
        cover.addComponent(NoticeableEventComponent.createArtwork(width, height, event.getImagePath())).inTL(0f, 0f);
        String frame = Global.getSettings().getSpriteName("timeline_overlay", event.getEventType().toString());
        cover.addComponent(new ImageViewer(width, height, frame).getComponentPanel()).inTL(0f, 0f);
        details.addCustom(cover, 0f);

        details.setParaFont(Fonts.ORBITRON_24AABOLD);
        details.addPara(entry.title(), Misc.getTooltipTitleAndLightHighlightColor(), 8f);
        details.setParaFontDefault();
        if (event.showHistoryNote()) {
            details.addSpacer(4f);
            event.createSmallNoteForEvent(details);
            if (details.getPrev() instanceof LabelAPI note) note.setAlignment(Alignment.LMID);
        }
        details.addSpacer(8f);
        event.createPointSection(details);
    }

    private void eventRows(TooltipMakerAPI list, List<HistoryEntry> entries, FactionHistory history, Runnable refresh) {
        CreatorOptionTable table = new CreatorOptionTable(list, entries.size(), 54f, 88f);
        for (HistoryEntry entry : entries) {
            BaseFactionTimelineEvent event = history.event(entry);
            CustomPanelAPI image = NoticeableEventComponent.createArtwork(80f, 46f, event.getImagePath());
            String detail = AoTDFactionManager.getStringType(entry.type());
            boolean active = selected != null && selected.key().equals(entry.key());
            table.addDetail(entry.key(), entry.title(), detail, AoTDFactionManager.getColorForEvent(entry.type()).brighter().brighter(), image, active, () -> select(entry, refresh));
        }
        table.attach();
    }

    private void drawForm(CustomPanelAPI panel, TooltipMakerAPI form, TooltipMakerAPI actions, LabelAPI message, HistoryArtworkPicker artwork, HistoryEntry entry,
                          Map<String, String> data, FactionHistory history, List<HistoryEntry> colonies, Runnable refresh) {
        float width = form.getWidthSoFar() - 12f;
        CustomPanelAPI row = panel.createCustomPanel(width, 46f, null);
        Supplier<String[]> date = dateFields(row, entry);
        TextFieldAPI titleField;
        if (entry.custom()) {
            float nameWidth = width - 196f;
            TooltipMakerAPI name = row.createUIElement(nameWidth, 46f, false);
            name.addPara("Event name", 0f);
            titleField = new HistoryTextField(name, nameWidth - 5f, 3f, entry.title()).getField();
            row.addUIElement(name).inTL(191f, 0f);
        } else {
            titleField = null;
        }
        form.addCustom(row, 3f);
        if (colonies.size() > 1) {
            button(form, "Change colony", () -> new HistoryColonyPicker(history, colonies, entry.body(), colony -> {
                draftDate = date.get();
                selected = colony;
                refresh.run();
            }).open(panel), 160f);
        }
        HistoryEventTypePicker typePicker = entry.custom() ? new HistoryEventTypePicker(panel, form, entry.type()) : null;
        HistoryDescriptions descriptions = entry.custom() ? new HistoryDescriptions(form, width, entry) : null;
        ButtonAPI save = button(actions, "Save event", () -> {
            CampaignClock picked;
            try {
                picked = HistoryEntry.parseDate(String.join("-", date.get()));
            } catch (IllegalArgumentException e) {
                message.setText("Enter a valid cycle, month, and day.");
                return;
            }
            String name = entry.custom() ? titleField.getText().trim() : entry.title();
            String text = entry.custom() ? descriptions.getTimeline().trim() : "";
            String hover = entry.custom() ? descriptions.getHover().trim() : "";
            String path = entry.custom() ? artwork.getImage() : "";
            if (entry.custom() && (name.isBlank() || (text.isBlank() && hover.isBlank()))) {
                message.setText("Enter an event name and description.");
                return;
            }
            if (entry.custom() && !validImage(path)) {
                message.setText("Choose an existing image under graphics/.");
                return;
            }
            HistoryEntry updated = new HistoryEntry(entry.key(), entry.body(), picked, name, text, path,
                    entry.custom() ? typePicker.getSelected() : entry.type(), hover);
            List<HistoryEntry> proposed = entries(data);
            proposed.removeIf(other -> other.key().equals(entry.key()));
            proposed.add(updated);
            String reason = history.validate(proposed);
            if (reason != null) {
                message.setText(reason);
                return;
            }
            data.put(updated.key(), updated.encode());
            select(updated, refresh);
        }, data.containsKey(entry.key()) ? Math.min(160f, (actions.getWidthSoFar() - 18f) / 2f) : 160f);
        save.getPosition().inTL(5f, 0f);
    }

    private boolean validImage(String path) {
        if (!path.startsWith("graphics/") || path.contains("..") || path.contains("\\") || path.contains(":")) return false;
        try {
            Global.getSettings().loadTexture(path);
            return true;
        } catch (IOException | RuntimeException e) {
            return false;
        }
    }

    private void select(HistoryEntry entry, Runnable refresh) {
        selected = entry;
        draftDate = null;
        refresh.run();
    }

    private TooltipMakerAPI area(CustomPanelAPI panel, float width, float height, float x, float y, boolean scroll) {
        TooltipMakerAPI area = panel.createUIElement(width, height, scroll);
        area.setActionListenerDelegate((ignored, source) -> {
            if (!(source instanceof ButtonAPI button)) return;
            button.setChecked(false);
            if (button.getCustomData() instanceof Runnable action) action.run();
        });
        panel.addUIElement(area).inTL(x, y);
        return area;
    }

    private ButtonAPI button(TooltipMakerAPI area, String name, Runnable action) {
        return button(area, name, action, area.getWidthSoFar() - 12f);
    }

    private ButtonAPI button(TooltipMakerAPI area, String name, Runnable action, float width) {
        ButtonAPI button = area.addButton(name, null, Misc.getBasePlayerColor(), Misc.getDarkPlayerColor(), Alignment.MID,
                CutStyle.TL_BR, width, 26f, 4f);
        button.setCustomData(action);
        return button;
    }

    private Supplier<String[]> dateFields(CustomPanelAPI row, HistoryEntry entry) {
        String[] parts = draftDate == null ? entry.dateText().split("-") : draftDate;
        String[] names = {"Cycle", "Month", "Day"};
        TextFieldAPI[] inputs = new TextFieldAPI[names.length];
        float x = 0f;
        for (int i = 0; i < names.length; i++) {
            float width = i == 0 ? 64f : 54f;
            TooltipMakerAPI column = row.createUIElement(width, 46f, false);
            column.addPara(names[i], 0f);
            inputs[i] = column.addTextField(width, 26f, Fonts.INSIGNIA_LARGE, 3f);
            inputs[i].setText(parts[i]);
            row.addUIElement(column).inTL(x - 5f, 0f);
            x += width + 8f;
        }
        return () -> new String[]{inputs[0].getText(), inputs[1].getText(), inputs[2].getText()};
    }

    private List<HistoryEntry> entries(Map<String, String> data) {
        List<HistoryEntry> result = new ArrayList<>();
        data.forEach((key, value) -> result.add(HistoryEntry.read(key, value)));
        result.sort(Comparator.comparingLong((HistoryEntry entry) -> entry.date().getTimestamp())
                .thenComparing(entry -> !FIRST_COLONY_TIMELINE_FLAG.equals(entry.key())));
        return result;
    }

    @Override
    public void close() {
        if (restoreFactionName != null) {
            restoreFactionName.close();
            restoreFactionName = null;
        }
    }

    @Override
    public String validate(SystemPlan plan, Map<String, String> data) {
        return data.isEmpty() ? null : new FactionHistory(plan).validate(entries(data));
    }

    @Override
    public void apply(StarSystemAPI system, FactionAPI faction, Map<String, String> data) {
        if (data.isEmpty()) return;
        FactionHistory history = new FactionHistory(system, faction);
        for (HistoryEntry entry : entries(data)) {
            BaseFactionTimelineEvent event = history.event(entry);
            if (event != null) FactionHistory.record(entry.key(), event);
            else Global.getSector().getCampaignUI().addMessage(entry.title() + " is no longer available.");
        }
    }
}
