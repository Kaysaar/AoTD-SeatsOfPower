package data.ui.timeline;

import ashlib.data.plugins.ui.models.resizable.ImageViewer;
import ashlib.data.plugins.ui.models.resizable.PartialImageViewer;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.graphics.SpriteAPI;
import com.fs.starfarer.api.input.InputEventAPI;
import com.fs.starfarer.api.ui.*;
import com.fs.starfarer.api.util.Misc;
import data.scripts.managers.AoTDFactionManager;
import data.scripts.models.BaseFactionTimelineEvent;
import data.ui.basecomps.ExtendUIPanelPlugin;

import java.awt.*;
import java.util.List;

public class NoticeableEventComponent implements ExtendUIPanelPlugin {
    CustomPanelAPI mainPanel;
    CustomPanelAPI contentPanel;
    BaseFactionTimelineEvent timelineEvent;
    public static float width = 300;
    public static float height = 150;
    private final Runnable onSelect;

    public NoticeableEventComponent(BaseFactionTimelineEvent event){
        this(event, null);
    }

    public NoticeableEventComponent(BaseFactionTimelineEvent event, Runnable onSelect){
        this.onSelect = onSelect;
        mainPanel = Global.getSettings().createCustom(width,height,this);
        timelineEvent = event;
        createUI();
    }
    public static CustomPanelAPI createArtwork(float width, float height, String path) {
        SpriteAPI sprite = Global.getSettings().getSprite(path);
        if (sprite == null) return Global.getSettings().createCustom(width, height, null);
        float sourceWidth = sprite.getWidth();
        float sourceHeight = sprite.getHeight();
        PartialImageViewer viewer = new PartialImageViewer(width, height, path, sourceWidth, sourceHeight);
        float scale = Math.min(sourceWidth / width, sourceHeight / height);
        float cropWidth = width * scale;
        float cropHeight = height * scale;
        viewer.setRegion((sourceWidth - cropWidth) / 2f, (sourceHeight - cropHeight) / 2f, cropWidth, cropHeight);
        return viewer.getComponentPanel();
    }

    public void createUI(){
        if(contentPanel!=null){
            mainPanel.removeComponent(contentPanel);
        }
        contentPanel = Global.getSettings().createCustom(mainPanel.getPosition().getWidth(),mainPanel.getPosition().getHeight(),null);
        TooltipMakerAPI tooltip = contentPanel.createUIElement(contentPanel.getPosition().getWidth(),contentPanel.getPosition().getHeight(),false);
        tooltip.addCustom(createArtwork(contentPanel.getWidth(), contentPanel.getHeight(), timelineEvent.getImagePath()),0f).getPosition().inTL(0,0);
        if (onSelect != null) tooltip.setActionListenerDelegate((ignored, source) -> {
            ((ButtonAPI) source).setChecked(false);
            onSelect.run();
        });
        ButtonAPI button = tooltip.addAreaCheckbox("",null, Misc.getBasePlayerColor(),Misc.getDarkPlayerColor(),Misc.getBrightPlayerColor(),contentPanel.getPosition().getWidth(),contentPanel.getPosition().getHeight(),0f);
        button.getPosition().inTL(0,0);;
        button.setClickable(onSelect != null);
        tooltip.setParaFont(Fonts.ORBITRON_20AA);
        LabelAPI labelAPI = tooltip.addPara(timelineEvent.getTitleOfEvent(), Misc.getTooltipTitleAndLightHighlightColor(),0f);
        labelAPI.getPosition().inTL(0,2);
        labelAPI.setAlignment(Alignment.MID);
        labelAPI = tooltip.addPara(getShortMonthString(timelineEvent.getMonth())+"  "+timelineEvent.getDay() + " . "+timelineEvent.getCycle()+"c", Color.ORANGE,0f);
        labelAPI.getPosition().inTL(0,contentPanel.getPosition().getHeight()-labelAPI.getPosition().getHeight()-30);
        labelAPI.setAlignment(Alignment.MID);
        TooltipMakerAPI tl = tooltip.beginSubTooltip(contentPanel.getPosition().getWidth()-20);
        timelineEvent.createSmallNoteForEvent(tl);
        tooltip.endSubTooltip();
        tooltip.addCustom(tl,0f).getPosition().inTL(10,(height-15)/2-(tl.getHeightSoFar()/2));
        ImageViewer viewer1 = new ImageViewer(contentPanel.getPosition().getWidth(),contentPanel.getPosition().getHeight(),Global.getSettings().getSpriteName("timeline_overlay",timelineEvent.getEventType().toString()));
        tooltip.addCustom(viewer1.getComponentPanel(),0f).getPosition().inTL(0,0);
        contentPanel.addUIElement(tooltip).inTL(0,0);
        tooltip.addTooltipTo(new TooltipMakerAPI.TooltipCreator() {
            @Override
            public boolean isTooltipExpandable(Object tooltipParam) {
                return false;
            }

            @Override
            public float getTooltipWidth(Object tooltipParam) {
                return 400f;
            }

            @Override
            public void createTooltip(TooltipMakerAPI tooltip, boolean expanded, Object tooltipParam) {
                tooltip.setTitleOrbitronLarge();
                tooltip.addTitle(timelineEvent.getTitleOfEvent());
                tooltip.addPara("Event type : %s", 5f, Misc.getGrayColor(), AoTDFactionManager.getColorForEvent(timelineEvent.getEventType()).brighter(), AoTDFactionManager.getStringType(timelineEvent.getEventType()));
                timelineEvent.createDetailedTooltipOnHover(tooltip);
                timelineEvent.createPointSection(tooltip);
            }
        },contentPanel, TooltipMakerAPI.TooltipLocation.BELOW,false);
        mainPanel.addComponent(contentPanel).inTL(0,0);
    }
    @Override
    public CustomPanelAPI getMainPanel() {
        return mainPanel;
    }

    @Override
    public void positionChanged(PositionAPI position) {

    }

    @Override
    public void renderBelow(float alphaMult) {

    }

    @Override
    public void render(float alphaMult) {

    }

    @Override
    public void advance(float amount) {

    }

    @Override
    public void processInput(List<InputEventAPI> events) {

    }

    @Override
    public void buttonPressed(Object buttonId) {

    }
    public String getShortMonthString(int month) {
        switch (month) {
            case 1 -> {
                return "Jan";
            }
            case 2 -> {
                return "Feb";
            }
            case 3 -> {
                return "Mar";
            }
            case 4 -> {
                return "Apr";
            }
            case 5 -> {
                return "May";
            }
            case 6 -> {
                return "Jun";
            }
            case 7 -> {
                return "Jul";
            }
            case 8 -> {
                return "Aug";
            }
            case 9 -> {
                return "Sep";
            }
            case 10 -> {
                return "Oct";
            }
            case 11 -> {
                return "Nov";
            }
            case 12 -> {
                return "Dec";
            }
            default -> {
                return "Unk: [" + month + "]";
            }
        }
    }
}
