package data.ui.patrolfleet.overview.dialogs;

import data.kaysaar.aotd.tot.ui.customprod.components.ArmoryCategories;

public class ArmoryTypesSection extends ArmoryCategories {
    public ArmoryTypesSection() {
        super(null, "priority selection",
                "Here you can prioritize ships to be used in faction fleets that are not part of the patrol system.",
                "Here you can prioritize weapons to be used on ships in faction fleets.",
                "Here you can prioritize fighters to be used on ships in faction fleets.");
    }
}
