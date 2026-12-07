package data.ui.patrolfleet.overview.dialogs;

import data.kaysaar.aotd.tot.produciton.specs.AoTDProductionSpec;
import data.kaysaar.aotd.tot.ui.customprod.components.ProductionBrowserSection;
import data.kaysaar.aotd.tot.ui.customprod.components.ArmoryRow;

public class ArmoryTabButton extends ArmoryRow {

    protected ArmoryBrowserSection browserSection;

    public ArmoryTabButton(
            float width,
            float height,
            AoTDProductionSpec buttonData,
            ProductionBrowserSection.ColumnLayout columnLayout
    ) {
        this(width, height, buttonData, columnLayout, null);
    }

    public ArmoryTabButton(
            float width,
            float height,
            AoTDProductionSpec buttonData,
            ProductionBrowserSection.ColumnLayout columnLayout,
            ArmoryBrowserSection browserSection
    ) {
        super(width, height, buttonData, columnLayout, browserSection);
        this.browserSection = browserSection;
    }

}
