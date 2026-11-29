package data.scripts.policies;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.econ.Industry;
import com.fs.starfarer.api.campaign.econ.MarketAPI;
import com.fs.starfarer.api.impl.campaign.econ.impl.BaseIndustry;
import com.fs.starfarer.api.impl.campaign.ids.Industries;
import com.fs.starfarer.api.ui.Alignment;
import com.fs.starfarer.api.ui.TooltipMakerAPI;
import com.fs.starfarer.api.util.Misc;
import data.scripts.managers.AoTDFactionManager;
import data.scripts.models.BaseFactionPolicy;
import data.scripts.models.TimelineEventType;

import kaysaar.bmo.listeners.BuildingMenuListener;

import java.util.HashSet;

public class RapidIndustrialization extends BaseFactionPolicy implements BuildingMenuListener {
    private static final float CONSTRUCTION_SPEED_BONUS = 0.5f;

    private boolean affectsIndustry(Industry industry) {
        return industry instanceof BaseIndustry && !Industries.POPULATION.equals(industry.getId());
    }

    @Override
    public HashSet<String> addBuildingsToBeHidden(MarketAPI market) {
        return new HashSet<>();
    }

    @Override
    public float getIndustryConstructionSpeedBonus(Industry ind, MarketAPI market, boolean isForUpgrade) {
        if (affectsIndustry(ind) && market.isInEconomy() && market.getFaction().isPlayerFaction()
                && !market.hasTag("nex_playerOutpost") && AoTDFactionManager.getInstance().doesHavePolicyEnabled("aotd_rapid")) {
            return CONSTRUCTION_SPEED_BONUS;
        }
        return 0f;
    }

    @Override
    public void createTooltipDescription(TooltipMakerAPI tooltip) {
        tooltip.addPara("Increase market upkeep multiplier by %s", 0f, Misc.getNegativeHighlightColor(), "1.5").setAlignment(Alignment.MID);
        tooltip.addPara("Increase build speed for all industries by %s", 0f, Misc.getPositiveHighlightColor(), "50%").setAlignment(Alignment.MID);

        super.createTooltipDescription(tooltip);
    }

    @Override
    public void createDetailedTooltipDescription(TooltipMakerAPI tooltip) {
        tooltip.addPara("Increase market upkeep multiplier by %s", 0f, Misc.getNegativeHighlightColor(), "1.5");
        tooltip.addPara("Increase build speed for all industries by %s", 0f, Misc.getPositiveHighlightColor(), "50%");

        super.createDetailedTooltipDescription(tooltip);
    }

    @Override
    public void advance(float amount) {
        super.advance(amount);
        float bonusDays = Global.getSector().getClock().convertToDays(amount) * CONSTRUCTION_SPEED_BONUS;
        for (MarketAPI market : AoTDFactionManager.getMarketsUnderPlayer()) {
            for (Industry industry : market.getIndustries()) {
                if (affectsIndustry(industry) && (industry.isUpgrading() || industry.isBuilding())) {
                    BaseIndustry base = (BaseIndustry) industry;
                    base.setBuildProgress(base.getBuildProgress() + bonusDays);
                }
            }
        }
    }
    @Override
    public void applyForMarket(MarketAPI x) {
        x.getUpkeepMult().modifyMult(getID(), 1.5f, "Rapid industrialization");
    }

    @Override
    public void unapplyForMarket(MarketAPI x) {
        x.getUpkeepMult().unmodifyMult(getID());
    }

    @Override
    public void applyPolicy() {
    }

    @Override
    public void unapplyPolicy() {

    }

    @Override
    public boolean showInUI() {
        return AoTDFactionManager.getInstance().getScriptForGoal(TimelineEventType.PROSPERITY).reachedGoal("goal_1");
    }
}
