package data.plugins;


import data.scripts.timeline.TimelineEventManager;
import data.scripts.timeline.TimelineScope;
import java.util.Map;
import data.scripts.models.BaseFactionTimelineEvent;
import com.fs.starfarer.api.BaseModPlugin;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.impl.campaign.ids.Conditions;
import com.fs.starfarer.api.impl.campaign.ids.Industries;
import data.industry.AoTDMilitaryBase;
import data.industry.AoTDRelay;
import data.industry.grandwonder.ReligionWonderType;
import data.industry.grandwonder.SeatOfPowerProjects;
import data.kaysaar.aotd.tot.grandwonders.GrandWonderTypeManager;
import data.listeners.CapitalReapplyListener;
import data.listeners.ChooseCapitalListener;
import data.listeners.PatrolReportListener;
import data.listeners.timeline.*;
import data.listeners.timeline.models.FirstIncomeColonyListener;
import data.listeners.timeline.models.FirstIndustryListener;
import data.listeners.timeline.models.FirstMarketConditionListener;
import data.listeners.timeline.models.FirstSizeColonyListener;
import data.plugins.coreui.FactionTabListener;
import data.plugins.coreui.PatrolTabListener;
import data.scripts.ambition.AmbitionManager;
import data.scripts.ambition.AmbitionSpecManager;
import data.scripts.listeners.CrisisReplacer;
import data.scripts.managers.TimelineListenerManager;
import data.memory.AoTDSopMemFlags;
import data.scripts.listeners.FactionAdvance;
import data.scripts.listeners.FactionHistoryUpdateListener;
import data.scripts.listeners.FactionMonthlyUpdateListenner;
import data.scripts.managers.*;
import data.scripts.models.TimelineEventType;
import data.scripts.policies.RapidIndustrialization;
import data.scripts.patrolfleet.everyframe.AoTDPatrolManagerMover;
import data.scripts.patrolfleet.managers.AoTDFactionPatrolsManager;
import data.scripts.patrolfleet.managers.PatrolTemplateManager;
import data.scripts.timelineevents.military.*;
import data.scripts.timelineevents.prosperity.*;
import data.scripts.timelineevents.research_explo.HexagonEvent;
import data.scripts.timelineevents.research_explo.MildConditionEvent;
import data.scripts.timelineevents.research_explo.NovaExplorariaEvent;
import data.scripts.timelineevents.special.*;
import data.scripts.timelineevents.research_explo.FirstVastRuins;
import data.scripts.timelineevents.templates.FactionExpansionEvent;
import data.scripts.timelineevents.templates.GroundDefenceModifierEvent;
import kaysaar.bmo.buildingmenu.upgradepaths.CustomUpgradePath;
import kaysaar.bmo.buildingmenu.upgradepaths.UpgradePathManager;
import org.apache.log4j.Logger;
import org.lwjgl.util.vector.Vector2f;

import java.io.IOException;

import static data.kaysaar.aotd.tot.misc.AoTDToolboxMisc.setIndustryOnPlanet;


public class AoDCapitalsModPlugin extends BaseModPlugin {
    private static final String MOD_ID = "aotd_sop";

    @Override
    public void onNewGame() {
        Global.getSector().getListenerManager().addListener(new CrisisReplacer(), true);
    }

    public long getWeightOfMarket(int size) {
        return (long) Math.sqrt(Math.pow(10, size - 3));
    }

    public static final Logger log = Logger.getLogger(AoDCapitalsModPlugin.class);

    public void onGameLoad(boolean newGame) {

        try {
            Global.getSettings().loadFont("graphics/fonts/orbitron16.fnt");
        } catch (IOException e) {

        }
        FactionPolicySpecManager.loadSpecs();
        if (!Global.getSector().hasScript(FactionAdvance.class)) {
            Global.getSector().addScript(new FactionAdvance());
        }

        if (!Global.getSector().hasScript(AoTDPatrolManagerMover.class)) {
            Global.getSector().addScript(new AoTDPatrolManagerMover());
        }
        Global.getSector().getListenerManager().addListener(new FactionMonthlyUpdateListenner(), true);
        if (!Global.getSector().getListenerManager().hasListenerOfClass(FactionHistoryUpdateListener.class)) {
            Global.getSector().getListenerManager().addListener(new FactionHistoryUpdateListener());
        }

        Global.getSector().getListenerManager().addListener(new CapitalReapplyListener(), true);
        Global.getSector().getListenerManager().addListener(new RapidIndustrialization(), true);
        addTransientScripts();
        TimelineListenerManager.getInstance().setNeedsResetAfterInterval(true);
        if (newGame) {
            Global.getSector().getEconomy().getMarketsCopy().forEach(x -> x.getPrimaryEntity().getMemoryWithoutUpdate().set("$aotd_was_colonized", true));
        }
        Global.getSector().getListenerManager().addListener(new ChooseCapitalListener(), true);
        Global.getSector().getListenerManager().addListener(new PatrolReportListener(), true);
        if (newGame && Global.getSettings().isDevMode()) {
            AoTDFactionManager.getInstance().addXP(100000);
        }
        AoTDFactionManager.getInstance().advance(0f);
        PatrolTemplateManager.loadAllExistingTemplates();
        if (newGame) {
            if (!Global.getSector().getMemoryWithoutUpdate().getBoolean("$nex_randomSector")) {
                setIndustryOnPlanet("Canaan", "Gilead", "aotd_shrine_of_gilead", null, null, false, null, null);

            }
        }
        if (newGame) {
            AoTDFactionPatrolsManager.getInstance().advanceAfterFleets(-1f);
        }
        Global.getSector().getListenerManager().addListener(new FactionTabListener(), true);
        Global.getSector().getListenerManager().addListener(new PatrolTabListener(), true);
        if (newGame) {
            AmbitionManager.getInstance();
            AmbitionManager.getInstance().setNewGameMode(true);
            Global.getSector().getPlayerFaction().getDoctrine().setOfficerQuality(1);
        }


    }

    @Override
    public void onApplicationLoad() throws Exception {
        if (Global.getSettings().getModManager().isModEnabled("aotd_hod")) {
            data.demiurge.history.HistoryTab.register();
        }
        TimelineEventManager.getInstance().loadTaggedIndustries();
        registerEvents();
        PatrolTemplateManager.ensureFileExists();
        AmbitionSpecManager.loadSpecs();
        GrandWonderTypeManager.addNewSpec(new SeatOfPowerProjects());
        GrandWonderTypeManager.addNewSpec(new ReligionWonderType());
    }

    @Override
    public void onAboutToStartGeneratingCodex() {
        Global.getSettings().getIndustrySpec(Industries.PATROLHQ).setPluginClass(AoTDMilitaryBase.class.getName());
        Global.getSettings().getIndustrySpec(Industries.MILITARYBASE).setPluginClass(AoTDMilitaryBase.class.getName());
        Global.getSettings().getIndustrySpec(Industries.HIGHCOMMAND).setPluginClass(AoTDMilitaryBase.class.getName());
        AoTDMilitaryBase.industriesValidForBase.add(Industries.PATROLHQ);
        AoTDMilitaryBase.industriesValidForBase.add(Industries.MILITARYBASE);
        AoTDMilitaryBase.industriesValidForBase.add(Industries.HIGHCOMMAND);
        AoTDMilitaryBase.industriesValidForBase.add("aotd_hexagon");

        if (Global.getSettings().getModManager().isModEnabled("IndEvo")) {
            Global.getSettings().getIndustrySpec("IndEvo_ComArray").setPluginClass(AoTDRelay.class.getName());
            Global.getSettings().getIndustrySpec("IndEvo_IntArray").setPluginClass(AoTDRelay.class.getName());
            AoTDMilitaryBase.industriesValidForBase.add("IndEvo_ComArray");
            AoTDMilitaryBase.industriesValidForBase.add("IndEvo_IntArray");
        }


    }

    public void addTransientScripts() {
        Global.getSector().getListenerManager().addListener(new ParadiseColonyListenerEnforcer(), true);
    }

    public static Map<String, BaseFactionTimelineEvent> colonyHistory(String id) {
        return TimelineEventManager.getInstance().getHistory(MOD_ID, TimelineScope.COLONY, id);
    }

    public static Map<String, BaseFactionTimelineEvent> systemHistory(String name) {
        return TimelineEventManager.getInstance().getHistory(MOD_ID, TimelineScope.SYSTEM, name);
    }

    private static void registerEvents() {
        TimelineEventManager manager = TimelineEventManager.getInstance();
        manager.registerEvent(MOD_ID, TimelineScope.COLONY, () -> new FirstColonyListener(AoTDSopMemFlags.FIRST_COLONY_TIMELINE_FLAG));
        manager.registerEvent(MOD_ID, TimelineScope.SYSTEM, () -> new GateHaulerWitness(AoTDSopMemFlags.GATE_ARRIVAL_WITNESS));
        manager.registerEvent(MOD_ID, TimelineScope.COLONY, () -> new ParadiseColonyListener(AoTDSopMemFlags.CLASS_V_COLONY));
        for (int i = 6; i <= 10; i++) {
            int size = i;
            manager.registerEvent(MOD_ID, TimelineScope.COLONY, () -> new FirstSizeColonyListener(AoTDSopMemFlags.SIZE_FLAG_COLONY, size, size - 5));
        }
        manager.registerEvent(MOD_ID, TimelineScope.COLONY, () -> new FirstIncomeColonyListener(AoTDSopMemFlags.REACHED_INCOME, 100000, 1));
        manager.registerEvent(MOD_ID, TimelineScope.COLONY, () -> new FirstIncomeColonyListener(AoTDSopMemFlags.REACHED_INCOME, 1000000, 2));
        manager.registerEvent(MOD_ID, TimelineScope.COLONY, () -> new FirstIncomeColonyListener(AoTDSopMemFlags.REACHED_INCOME, 10000000, 3));
        manager.registerEvent(MOD_ID, TimelineScope.COLONY, () -> new FirstMarketConditionListener(AoTDSopMemFlags.MARKET_CONDITION_COLONIZED, Conditions.RUINS_VAST, new FirstVastRuins(), false));
        manager.registerEvent(MOD_ID, TimelineScope.COLONY, () -> new FirstMarketConditionListener(AoTDSopMemFlags.MARKET_CONDITION_COLONIZED, Conditions.MILD_CLIMATE, new MildConditionEvent(), false));
        manager.registerEvent(MOD_ID, TimelineScope.COLONY, () -> new FirstMarketConditionListener(AoTDSopMemFlags.MARKET_CONDITION_COLONIZED, Conditions.SOLAR_ARRAY, new OrbitalShadeEvent(), false));
        manager.registerEvent(MOD_ID, TimelineScope.COLONY, () -> new VastRuinsScouredEventListener(AoTDSopMemFlags.VAST_RUINS_DEPLETED));
        manager.registerEvent(MOD_ID, TimelineScope.COLONY, () -> new FirstIndustryListener(AoTDSopMemFlags.FIRST_INDUSTRY, new FirstPlanetaryShieldEvent(null)));
        manager.registerEvent(MOD_ID, TimelineScope.COLONY, () -> new FirstIndustryListener(AoTDSopMemFlags.FIRST_INDUSTRY, new FirstHighCommand(null)));
        manager.registerEvent(MOD_ID, TimelineScope.COLONY, () -> new FirstIndustryListener(AoTDSopMemFlags.FIRST_INDUSTRY, new NovaExplorariaEvent(null)));
        manager.registerEvent(MOD_ID, TimelineScope.COLONY, () -> new FirstIndustryListener(AoTDSopMemFlags.FIRST_INDUSTRY, new HexagonEvent(null)));
        manager.registerEvent(MOD_ID, TimelineScope.SYSTEM, () -> new MiscEventListener(new HegemonyInspectionDefeat()));
        manager.registerEvent(MOD_ID, TimelineScope.SYSTEM, () -> new MiscEventListener(new TriTachyonFendingOffAttacks()));
        manager.registerEvent(MOD_ID, TimelineScope.SYSTEM, () -> new MiscEventListener(new LuddicChurchDefeat()));
        manager.registerEvent(MOD_ID, TimelineScope.SYSTEM, () -> new MiscEventListener(new LuddicPathDefeat()));
        manager.registerEvent(MOD_ID, TimelineScope.SYSTEM, () -> new MiscEventListener(new DefeatingPerseanLeague()));
        manager.registerEvent(MOD_ID, TimelineScope.SYSTEM, () -> new MiscEventListener(new TriTachyonDealEvent()));
        manager.registerEvent(MOD_ID, TimelineScope.SYSTEM, () -> new MiscEventListener(new SindiranDiktatDefeat()));
        manager.registerEvent(MOD_ID, TimelineScope.SYSTEM, () -> new MiscEventListener(new MostWanted()));
        manager.registerEvent(MOD_ID, TimelineScope.COLONY, () -> new MiscEventListener(AoTDSopMemFlags.FIRST_ITEM, new HypershuntInstallEvent()));
        manager.registerEvent(MOD_ID, TimelineScope.COLONY, () -> new MiscEventListener(AoTDSopMemFlags.FIRST_ITEM, new PristineNanoforgeEvent()));
        manager.registerEvent(MOD_ID, TimelineScope.COLONY, () -> new MiscEventListener(new FirstFourIndustries()));
        manager.registerEvent(MOD_ID, TimelineScope.COLONY, () -> new MiscEventListener(new TwelveSturcutresEvent()));
        manager.registerEvent(MOD_ID, TimelineScope.SYSTEM, () -> new MiscEventListener(new FoodMonopolyEvent(TimelineEventType.PROSPERITY, "food")));
        manager.registerEvent(MOD_ID, TimelineScope.SYSTEM, () -> new MiscEventListener(new UnderworldMonopolyEvent()));
        manager.registerEvent(MOD_ID, TimelineScope.SYSTEM, () -> new MiscEventListener(new MilitaryMonopolyEvent()));
        manager.registerEvent(MOD_ID, TimelineScope.SYSTEM, () -> new MiscEventListener(new ConsumerGoodsMonopolyEvent()));
        manager.registerEvent(MOD_ID, TimelineScope.COLONY, () -> new MiscEventListener(new GroundDefenceModifierEvent(1000, 1)));
        manager.registerEvent(MOD_ID, TimelineScope.COLONY, () -> new MiscEventListener(new GroundDefenceModifierEvent(10000, 2)));
        manager.registerEvent(MOD_ID, TimelineScope.COLONY, () -> new MiscEventListener(new GroundDefenceModifierEvent(50000, 3)));
        manager.registerEvent(MOD_ID, TimelineScope.COLONY, () -> new MiscEventListener(new GroundDefenceModifierEvent(100000, 4)));
        manager.registerEvent(MOD_ID, TimelineScope.SYSTEM, () -> new MiscEventListener(new FactionExpansionEvent(10, 1)));
        manager.registerEvent(MOD_ID, TimelineScope.SYSTEM, () -> new MiscEventListener(new FactionExpansionEvent(20, 2)));
        manager.registerEvent(MOD_ID, TimelineScope.SYSTEM, () -> new MiscEventListener(new FactionExpansionEvent(40, 3)));
        manager.registerEvent(MOD_ID, TimelineScope.SYSTEM, () -> new MiscEventListener(new FactionExpansionEvent(80, 4)));
    }
}
