package data.ui.patrolfleet.overview.dialogs;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.FactionAPI;
import com.fs.starfarer.api.ui.*;
import data.kaysaar.aotd.tot.produciton.specs.AoTDProductionSpec;
import data.kaysaar.aotd.tot.ui.customprod.components.ArmoryBrowser;
import data.kaysaar.aotd.tot.ui.customprod.components.ProductionCustomButton;
import data.ui.patrolfleet.templates.shiplist.components.ShipPanelData;

import java.util.LinkedHashMap;
import java.util.Map;

public class ArmoryBrowserSection extends ArmoryBrowser {

    protected final LinkedHashMap<String, Boolean> priorityCache = new LinkedHashMap<>();

    public ArmoryBrowserSection(float width, float height, AoTDProductionSpec.AoTDProductionSpecType prodType) {
        super(width, height, prodType);
    }

    @Override
    protected ProductionCustomButton createProductionButtonForType(
            AoTDProductionSpec.AoTDProductionSpecType type,
            float width,
            float height,
            AoTDProductionSpec spec
    ) {
        if(type.equals(AoTDProductionSpec.AoTDProductionSpecType.SHIP)){
            if(ShipPanelData.learnedShips.contains(spec.getUnderlyingSpec())){
                return new ArmoryTabButton(width, height, spec, getColumnLayout(), this);

            }
            else {
                return null;
            }
        }
        else{
            return new ArmoryTabButton(width, height, spec, getColumnLayout(), this);

        }
    }

    public boolean isPriorityCached(AoTDProductionSpec spec) {
        if (spec == null) return false;

        String key = getCacheKey(spec);
        if (!priorityCache.containsKey(key)) {
            priorityCache.put(key, isPriorityOnFaction(Global.getSector().getPlayerFaction(), spec));
        }

        return Boolean.TRUE.equals(priorityCache.get(key));
    }

    public void setPriorityCached(AoTDProductionSpec spec, boolean priority) {
        if (spec == null) return;

        priorityCache.put(getCacheKey(spec), priority);
    }

    protected String getCacheKey(AoTDProductionSpec spec) {
        return spec.getProductionType().name() + "|" + spec.getId();
    }

    protected boolean isPriorityOnFaction(FactionAPI faction, AoTDProductionSpec spec) {
        if (faction == null || spec == null) return false;

        switch (spec.getProductionType()) {
            case SHIP:
                return faction.isShipPriority(spec.getId());
            case WEAPON:
                return faction.isWeaponPriority(spec.getId());
            case FIGHTER:
                return faction.isFighterPriority(spec.getId());
            default:
                return false;
        }
    }

    /**
     * Call this from your dialog confirm button.
     *
     * Until this runs, all changes are UI/cache-only.
     */
    public void confirmRun() {
        FactionAPI faction = Global.getSector().getPlayerFaction();
        if (faction == null) return;

        for (Map.Entry<String, Boolean> entry : priorityCache.entrySet()) {
            String key = entry.getKey();
            Boolean priority = entry.getValue();

            if (key == null || priority == null) continue;

            String[] split = key.split("\\|", 2);
            if (split.length != 2) continue;

            AoTDProductionSpec.AoTDProductionSpecType type;
            try {
                type = AoTDProductionSpec.AoTDProductionSpecType.valueOf(split[0]);
            } catch (Exception ex) {
                continue;
            }

            String id = split[1];
            applyPriorityToFaction(faction, type, id, priority);
        }
    }

    protected void applyPriorityToFaction(
            FactionAPI faction,
            AoTDProductionSpec.AoTDProductionSpecType type,
            String id,
            boolean priority
    ) {
        if (faction == null || type == null || id == null) return;

        switch (type) {
            case SHIP:
                if (priority) {
                    faction.addPriorityShip(id);
                } else {
                    faction.removePriorityShip(id);
                }
                break;

            case WEAPON:
                if (priority) {
                    faction.addPriorityWeapon(id);
                } else {
                    faction.removePriorityWeapon(id);
                }
                break;

            case FIGHTER:
                if (priority) {
                    faction.addPriorityFighter(id);
                } else {
                    faction.removePriorityFighter(id);
                }
                break;

            default:
                break;
        }
    }

}
