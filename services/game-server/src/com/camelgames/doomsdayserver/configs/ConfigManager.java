package com.camelgames.doomsdayserver.configs;

import com.camelgames.doomsdayserver.GameEnums.NewMiniGameLevelType;
import com.camelgames.doomsdayserver.GameEnums.NewMiniGameUnlockType;
import com.camelgames.doomsdayserver.configs.dungeonexplorer.DungeonExplorerBuffConf;
import com.camelgames.doomsdayserver.configs.dungeonexplorer.DungeonExplorerItemConf;
import com.camelgames.doomsdayserver.configs.dungeonexplorer.DungeonExplorerMapCreateConf;
import com.camelgames.doomsdayserver.configs.dungeonexplorer.DungeonExplorerMonsterConf;
import com.camelgames.doomsdayserver.configs.dungeonexplorer.DungeonExplorerPlayerGrowConf;
import com.camelgames.doomsdayserver.configs.dungeonexplorer.DungeonExplorerRankingRewardConf;
import com.camelgames.doomsdayserver.configs.dungeonexplorer.DungeonExplorerShopConf;
import com.camelgames.doomsdayserver.configs.dungeonexplorer.DungeonNineteenthCellConf;
import com.camelgames.doomsdayserver.configs.minigame.MiniGameConf;
import com.camelgames.doomsdayserver.configs.minigame.PlayVideoConf;
import com.camelgames.doomsdayserver.configs.newminigame.NewMiniGameConf;
import com.camelgames.doomsdayserver.configs.newminigame.UnrivaledEmergencyEventAccumulateConf;
import com.camelgames.doomsdayserver.configs.newminigame.UnrivaledGameChallengeConf;
import com.camelgames.doomsdayserver.configs.newminigame.UnrivaledGameChallengeGroupConf;
import com.camelgames.doomsdayserver.configs.newminigame.UnrivaledGameDrop;
import com.camelgames.doomsdayserver.configs.newminigame.UnrivaledGameDropChallenge;
import com.camelgames.doomsdayserver.configs.newminigame.UnrivaledGameHero;
import com.camelgames.doomsdayserver.configs.newminigame.UnrivaledGameMonster;
import com.camelgames.doomsdayserver.configs.newminigame.UnrivaledGameSkill;
import com.camelgames.doomsdayserver.configs.newminigame.UnrivaledGameTalentConf;
import com.camelgames.doomsdayserver.configs.newminigame.UnrivaledGlobalConf;
import com.camelgames.doomsdayserver.configs.newminigame.UnrivaledMonthlyEnhanceConf;
import com.camelgames.doomsdayserver.configs.newminigame.UnrivaledMonthlyEnhanceLevelConf;
import com.camelgames.doomsdayserver.configs.newminigame.UnrivaledMonthlyItemConf;
import com.camelgames.doomsdayserver.configs.safecode.SafeCodeConf;
import com.camelgames.doomsdayserver.configs.survivalwar.SurvivalWarAlliLadderScoreConf;
import com.camelgames.doomsdayserver.configs.survivalwar.SurvivalWarAlliRewardConf;
import com.camelgames.doomsdayserver.configs.survivalwar.SurvivalWarConstantConf;
import com.camelgames.doomsdayserver.configs.survivalwar.SurvivalWarDomainNodeConfig;
import com.camelgames.doomsdayserver.configs.survivalwar.SurvivalWarInspireConf;
import com.camelgames.doomsdayserver.configs.survivalwar.SurvivalWarInspireCostConf;
import com.camelgames.doomsdayserver.configs.survivalwar.SurvivalWarItemConf;
import com.camelgames.doomsdayserver.configs.survivalwar.SurvivalWarKillConf;
import com.camelgames.doomsdayserver.configs.survivalwar.SurvivalWarMatchRoundConf;
import com.camelgames.doomsdayserver.configs.survivalwar.SurvivalWarMonsterConfig;
import com.camelgames.doomsdayserver.configs.survivalwar.SurvivalWarNodeConfig;
import com.camelgames.doomsdayserver.configs.survivalwar.SurvivalWarNodeLevelConfig;
import com.camelgames.doomsdayserver.configs.survivalwar.SurvivalWarPayStageRewardConf;
import com.camelgames.doomsdayserver.configs.survivalwar.SurvivalWarStageConfig;
import com.camelgames.doomsdayserver.configs.survivalwar.SurvivalWarStageRewardConf;
import com.camelgames.doomsdayserver.configs.survivalwar.SurvivalWarUserLadderScoreConf;
import com.camelgames.doomsdayserver.configs.survivalwar.SurvivalWarUserRewardConf;
import com.camelgames.doomsdayserver.configs.survivalwar.SurvivalWarZoneConfig;
import com.camelgames.doomsdayserver.configs.teamracing.TeamRacingCarLvlScoreConf;
import com.camelgames.doomsdayserver.configs.teamracing.TeamRacingMapConf;
import com.camelgames.doomsdayserver.configs.threekingdom.TKDiceBuffConf;
import com.camelgames.doomsdayserver.configs.threekingdom.TKDiceConf;
import com.camelgames.doomsdayserver.configs.threekingdom.TKGVGBreakConf;
import com.camelgames.doomsdayserver.configs.threekingdom.TKGVGInspireConf;
import com.camelgames.doomsdayserver.configs.threekingdom.TKGVGInspireCostConf;
import com.camelgames.doomsdayserver.configs.threekingdom.TKItemConf;
import com.camelgames.doomsdayserver.configs.threekingdom.TKKillPointsConf;
import com.camelgames.doomsdayserver.configs.valleywar.GvgInspireConf;
import com.camelgames.doomsdayserver.configs.valleywar.GvgInspireCostConf;
import com.camelgames.doomsdayserver.configs.valleywar.GvgItemConf;
import com.camelgames.doomsdayserver.configs.valleywar.GvgKillPointsConf;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityScorePoint;
import com.camelgames.doomsdayserver.messagepack.messages.conf.Conf;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.antiindulged.AntiIndulgedChargeConf;
import com.camelgames.doomsdayserver.service.antiindulged.AntiIndulgedConstantConf;
import com.camelgames.doomsdayserver.service.antiindulged.AntiIndulgedHolidayConf;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.RangeMap;
import com.google.common.collect.Sets;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Collectors;

public class ConfigManager {

    private static ConfigManager instance;
    public ConstantConfig constantConfig = new ConstantConfig();
    protected Map<Integer, TeamRacingCarLvlScoreConf> carLvlScoreParamMap = Maps.newHashMap();
    private final Map<Integer, BuildingConf> buildingConfMap = new TreeMap<Integer, BuildingConf>();
    private final Map<Integer, BuildingOpenCheckConf> buildingOpenCheckConfMap = new HashMap<Integer, BuildingOpenCheckConf>();
    private final Map<Integer, AllianceBuildingConf> allianceBuildingConfMap = new HashMap<Integer, AllianceBuildingConf>();
    private List<AllianceBuildingCarnivalConf> allianceBuildingCarnivalConfs = new ArrayList<>();
    private final Map<Integer, WarriorConf> warriorConfMap = new TreeMap<Integer, WarriorConf>();
    private final Map<Integer, WarriorAddSkillConf> warriorAddSkillConfMap = new TreeMap<Integer, WarriorAddSkillConf>();
    private BigMapParamsConf bigMapParamsConf = new BigMapParamsConf();
    private final Map<Integer, List<MapBuildingConf>> mapBuildingConfMap = new HashMap<Integer, List<MapBuildingConf>>();
    private List<MapBuildingConf> mapBuildingConfList = Lists.newArrayList();
    private Conf conf;
    private final Map<Integer, AcademyTechConf> academyTechConfMap = new TreeMap<Integer, AcademyTechConf>();
    private final Map<Integer, VehicleTechConf> vehicleTechConfMap = new TreeMap<Integer, VehicleTechConf>();

    private final Map<String, BattleSceneConf> battleSceneConfMap = new HashMap<String, BattleSceneConf>();
    private final Map<Integer, FarmPointConf> farmPointConfMap = new HashMap<Integer, FarmPointConf>();

    private final Map<Integer, PassiveSpellConf> passiveSpellConfMap = new TreeMap<Integer, PassiveSpellConf>();
    private final Map<Integer, ActiveSpellConf> activeSpellConfMap = new TreeMap<Integer, ActiveSpellConf>();
    private final Map<Integer, SpellBuffConf> spellBuffConfMap = new TreeMap<Integer, SpellBuffConf>();

    private final Map<Integer, ItemConf> itemConfMap = new TreeMap<Integer, ItemConf>();
    private final Map<Integer, UserTaskConf> userTaskConfMap = new HashMap<Integer, UserTaskConf>();
    private final Map<Integer, EquipConf> equipConfMap = Maps.newHashMap();
    private final Map<Integer, EquipSynthesisConf> equipSynthesisConfMap = Maps.newHashMap();
    private final Map<Integer, UserLevelConf> userLevelConfMap = Maps.newHashMap();
    private final Map<Integer, NewFunctionConf> newFunctionConfMap = Maps.newHashMap();
    private final Map<Integer, MaterialConf> materialConfMap = Maps.newTreeMap();
    private final Map<Integer, UserTechConf> userTechConfMap = Maps.newHashMap();
    private final Map<Integer, List<NpcConf>> npcConfigs = new HashMap<Integer, List<NpcConf>>();
    private final Map<Integer, AllianceTechConf> allianceTechConfMap = Maps.newTreeMap();
    private final Map<Integer, AllianceStoreConf> allianceStoreConfMap = Maps.newTreeMap();
    private final Map<Integer, WarriorFormationConf> warriorFormationConfMap = Maps.newTreeMap();
    private final Map<Integer, MapFixNodeConf> mapFixNodeConfigs = Maps.newTreeMap();
    private final Map<Integer, TutorialConf> tutorialConfMap = Maps.newTreeMap();
    private final Map<Integer, TutorialConf> tutorialConfMap1 = Maps.newTreeMap(); //用于A/B test所加的配置
    private final Map<Integer, TutorialConf> tutorialConfMap2 = Maps.newTreeMap(); //1.3.885 AB test C
    private final Map<Integer, TutorialConf> tutorialConfMap3 = Maps.newTreeMap(); //1.3.885 TLOUS
    private final Map<Integer, TutorialConf> tutorialConfMap4 = Maps.newTreeMap(); //1.3.885 TLOZ/TLOZHERO
    private final List<LandBlockConf> landBlockConfs1 = Lists.newArrayList(); //1.3.885 TLOZ block1
    private final Map<Integer, TutorialShowConf> tutorialShowConfMap = Maps.newHashMap();
    private final Map<Integer, TutorialTaskConf> tutorialTaskConfMap = Maps.newHashMap();
    private final Map<Integer, VipConf> vipConfMap = Maps.newHashMap();
    private final Map<Integer, VipXpConf> vipXpConfMap = Maps.newHashMap();
    private final Map<Integer, IntervalConf> troopIntervalConfMap = Maps.newHashMap();
    private final Map<Integer, IntervalConf> resourceIntervalConfMap = Maps.newHashMap();
    private final Map<Integer, OnlineRewardConf> onlineRewardConfMap = Maps.newHashMap();
    private final Map<Long, OfflineConf> offlineTextConfMap = Maps.newHashMap();
    private final Map<Long, OfflineTextConf> offlineWordConfMap = Maps.newHashMap();
    private Map<Integer, TickerConf> tickerConfMap = Maps.newHashMap();
    private final Map<Integer, DailyTaskConf> dailyTaskConfMap = Maps.newTreeMap();
    private final Map<Integer, DailyTaskScoreConf> dailyTaskScoreConfMap = Maps.newTreeMap();
    private final Map<Integer, UserProtectConf> userProtectConfMap = Maps.newHashMap();
    private final Map<Integer, UserSkillConf> userSkillConfMap = Maps.newHashMap();
    private final Map<Integer, ZombiePetConf> zombiePetConfMap = Maps.newHashMap();
    private final Map<Integer, List<ZombiePetExploreRewardConf>> zombiePetExploreConfMap = Maps.newHashMap();
    private final Map<Integer, ZombieTechConf> zombieTechConfMap = Maps.newHashMap();
    private final Map<Integer, ZombieGeneConf> zombieGeneConfMap = Maps.newHashMap();
    private final List<ZombiePetGiftConf> zombiePetGiftConfs = Lists.newArrayList();
    private final Map<Integer, TitanSkinConf> titanSkinConfMap = Maps.newHashMap();
    private final Map<Integer, TitanSkinStarConf> titanSkinStarConfMap = Maps.newHashMap();
    private final Map<Integer, TitanSkillStarConf> titanSkillStarConfMap = Maps.newHashMap();
    private final Map<Integer, TitanEquipPartsConf> titanEquipPartsConfMap = Maps.newHashMap();
    private final Map<Integer, TitanEquipSkillsConf> titanEquipSkillsConfMap = Maps.newHashMap();

    /**
     * key: 技能gid
     *
     * value: 按等级排列的技能配置数据
     */
    private final Map<Integer, List<ZombiePetSkillLevelConf>> zombiePetSkillConfMap = Maps.newTreeMap();
    //private Map<Integer, WeekCardShopConf> weekCardShopConfMap = Maps.newHashMap();

    private Map<String, IOSApnConfig> iosApnConfMap = Maps.newHashMap();
    private Map<String, ReviewPopConfig> reviewPopMap = Maps.newHashMap();
    private final Map<Integer, WorshipUserConf> worshipUserConfMap = Maps.newHashMap();
    private final Map<Integer, WorshipAllianceConf> worshipAllianceConfMap = Maps.newHashMap();
    private final Map<Integer, KingdomMemberConf> kingdomMemberConfMap = Maps.newHashMap();
    private final Map<Integer, KingdomPackageConf> kingdomPackageConfMap = Maps.newHashMap();
    private final Map<Integer, ViceCityPackageConf> viceCityPackageConfMap = Maps.newHashMap();
    private final Map<Integer, CityMemberConf> cityMemberConfMap = Maps.newHashMap();
    private final Map<Integer, InviteConf> inviteConfMap = Maps.newHashMap();
    private final Map<Integer, ReviewPopConditionConf> reviewPopConditionConfMap = Maps.newHashMap();
    private final Map<Integer, ReviewPopPointConf> reviewPopPointConfMap = Maps.newHashMap();
    private final Map<Integer, SeaBuyConf> seaBuyConfMap = Maps.newHashMap();
    private final Map<Integer, SeaSellConf> seaSellConfMap = Maps.newHashMap();
    private final Map<Integer, SeaExchangeConf> seaExchangeConfMap = Maps.newHashMap();

    private final Map<Integer, SeaBuyConf2> seaBuyConfMap2 = Maps.newHashMap();
    private final Map<Integer, SeaSellConf2> seaSellConfMap2 = Maps.newHashMap();
    private SeaGroupConf2 seaGroupConf2;

    private SeaGroupConf seaGroupConf;
    private Map<Integer, DrawGroupConf> drawGroupConfMap = Maps.newHashMap();
    private Map<Integer, DrawLuckyConf> drawLuckyConfMap = Maps.newHashMap();
    private Map<Integer, DrawProbConf> drawProbConfMap = Maps.newHashMap();
    private Map<Integer, DrawLuckyConf> drawDivineConfMap = Maps.newHashMap();
    private final Map<Integer, AllianceRankConf> allianceRankConfMap = Maps.newHashMap();
    private final List<AllianceBossWaveConf> waveConfList = new ArrayList<AllianceBossWaveConf>();
    private final List<AllianceBossRankRewardConf> allianceBossRankConfs = new ArrayList<AllianceBossRankRewardConf>();
    private final List<AllianceBossUserRankRewardConf> allianceBossUserRankConfs = new ArrayList<AllianceBossUserRankRewardConf>();
    private final List<AllianceBossHurtConf> allianceBossHurtConfs = new ArrayList<AllianceBossHurtConf>();

    private final Map<Integer, CrossIntervalConf> crossIntervalConfMap = Maps.newHashMap();
    private final Map<Integer, CrossMilitaryRankConf> crossMilitaryRankConfMap = Maps.newHashMap();
    private final Map<Integer, AllianceWarMapConf> allianceWarMaps = Maps.newHashMap();
    private final Map<Integer, AllianceRaidBaseConf> allianceRaidBaseConfMap = Maps.newHashMap();
    private final Map<Integer, AllianceRaidTroopConf> allianceRaidTroopConfMap = Maps.newHashMap();
    private final Map<Integer, AllianceRaidEffectConf> allianceRaidEffectConfMap = Maps.newHashMap();
    private final Map<Integer, ChatKeywordConf> chatKeywordConfMap = Maps.newHashMap();
    private final Map<Integer, AlliVsRewardConf> alliVsRewardConfMap = Maps.newHashMap();

    private final Map<Integer, AllianceSkillConf> allianceSkillConfMap = Maps.newHashMap();
    private final Map<Integer, CrossKingdomWarXpConf> crossKingdomWarXpConfMap = Maps.newHashMap();

    private final Map<Integer, RandomTaskConf> randomTaskMap = Maps.newHashMap();
    private final Map<Integer, RandomTaskExtReward> randomTaskExtRewardMap = Maps.newHashMap();
    private final Map<Integer, List<PetPassiveSpellConf>> shenshouSpellMap = Maps.newHashMap();
    private final Map<Integer, List<TitanPassiveSpellConf>> taitanSpellMap = Maps.newHashMap();
    private final Map<Integer, List<PetConf>> petConfMap = Maps.newHashMap();
    private final Map<Integer, List<TitanConf>> titanConfMap = Maps.newHashMap();
    private final Map<Integer, List<PetAdvanceConf>> petAdvancdConfMap = Maps.newHashMap();
    private final Map<Integer, List<TitanAdvanceConf>> titanAdvancdConfMap = Maps.newHashMap();
    private final List<RemKillConf> remKillConfs = Lists.newArrayList();
    private final List<BadgeConf> badgeConfList = Lists.newArrayList();
    private final List<STWarRewardConf> stWarAlliReward = Lists.newArrayList();
    private final List<STWarRewardConf> stWarUserReward = Lists.newArrayList();
    private final Map<Integer, Integer> stWarKillScore = Maps.newTreeMap();
    private final Map<Integer, AllianceMissionConf> allianceMissionConfMap = Maps.newHashMap();
    private final List<AllianceMissionRatioConf> allianceMissionRatioConfList = Lists.newArrayList();
    private final List<Map<Integer, QuestionSurveyConf>> questionSurveyConfs = Lists.newArrayList();

    private final List<SummonMonsterRewardConf> summonMonsterRewardConfs = Lists.newArrayList();
    private final Map<Integer, SummonMonsterLevelConf> summonMonsterLevelConfMap = Maps.newTreeMap();
    private final List<SummonMonsterDamageConf> summonMonsterDamageConfList = Lists.newArrayList();
    private final List<MonsterMinRewardConf> summonMonsterMinRewardConfs = Lists.newArrayList();

    private final Map<Integer, MonthCardShopConf> monthCardShopConfMap = Maps.newHashMap();
    private final Map<Integer, ChatLimitConfig> chatLimitConfMap = Maps.newHashMap();
    private final Map<Integer, PveConf> pveConfMap = Maps.newHashMap();
    private final Map<Integer, ShopinResConf> shopinResConfMap = Maps.newHashMap();
    private final Map<Integer, LandBlockConf> blockConfs = Maps.newTreeMap();
    private final Map<Integer, BlockCheckPointConf> blockCheckPointConfs = Maps.newTreeMap();
    private final Map<Integer, HeroConf> heroConfMap = Maps.newTreeMap();
    private final Map<Integer, HeroSkillConf> heroSkillConfMap = Maps.newTreeMap();
    private final Map<Integer, HeroActiveSkillConf> heroActiveSkillConfMap = Maps.newTreeMap();
    private final Map<Integer, HeroSuperAttributeConf> heroSuperAttributeConfMap = Maps.newTreeMap();
    private final List<HeroSuperAttributeExpConf> heroSuperAttributeExpConfs = Lists.newArrayList();

    private final Map<Integer, HeroSkinConf> heroSkinConfs = Maps.newHashMap();
    private final List<HeroLevelCostConf> heroLevelCostConfs = Lists.newArrayList();
    private final List<HeroSkillLevelCostConf> heroSkillLevelCostConfs = Lists.newArrayList();
    private final List<HeroRecruitConf> heroRecruitConfs = Lists.newArrayList();
    private final List<ProsperConf> prosperConfs = Lists.newArrayList();
    private final List<WorldStageConf> worldStageConfs = Lists.newArrayList();
    private final List<MapZoneConf> mapZoneConfs = Lists.newArrayList();
    /**
     * key: mission gid
     */
    private final Map<Integer, WorldMissionConf> worldMissionConfMap = Maps.newTreeMap();
    private final Map<Integer, List<WorldMissionRatioConf>> worldMissionRatioConfMap = Maps.newTreeMap();
    private final Map<Integer, RemKillBaseConf> remKillBaseConfMap = Maps.newTreeMap();
    private final Map<Integer, DefenceTowerConf> defenceTowerConfMap = Maps.newTreeMap();
    private final Map<Integer, DefenceTowerSpellConf> defenceTowerSpellConfMap = Maps.newTreeMap();

    /**
     * key: taskId
     * 
     * value: 对应配置
     */
    private final Map<Integer, StageTaskConf> stageTaskConfMap0 = Maps.newHashMap();

    /*
     * key: taskType
     * 
     * 
     * value: taskType对应的阶段任务配置列表，同一类型的任务共享数值
     */
    private final Map<Integer, List<StageTaskConf>> stageTaskTypetoMap0 = Maps.newHashMap();

    /*
     * 因为要做AB test，所以对应两套阶段任务配置
     */
    private final Map<Integer, StageTaskConf> stageTaskConfMap1 = Maps.newHashMap();
    private final Map<Integer, List<StageTaskConf>> stageTaskTypetoMap1 = Maps.newHashMap();
    private final Map<Integer, StageTaskConf> stageTaskConfMap2 = Maps.newHashMap();
    private final Map<Integer, List<StageTaskConf>> stageTaskTypetoMap2 = Maps.newHashMap();
    private final Map<Integer, StageTaskConf> stageTaskConfMap3 = Maps.newHashMap();
    private final Map<Integer, List<StageTaskConf>> stageTaskTypetoMap3 = Maps.newHashMap();
    private final Map<Integer, StageTaskConf> stageTaskConfMap4 = Maps.newHashMap();
    private final Map<Integer, List<StageTaskConf>> stageTaskTypetoMap4 = Maps.newHashMap();
    private final Map<Integer, StageTaskConf> stageTaskConfMap5 = Maps.newHashMap();
    private final Map<Integer, List<StageTaskConf>> stageTaskTypetoMap5 = Maps.newHashMap();

    private final Map<Integer, StagePlotConf> stagePlotConfMap = Maps.newHashMap();

    private final Map<Integer, AllianceStageTaskConf> allianceTaskConfMap = Maps.newHashMap();

    private final Map<Integer, SameGidConf> sameGidConfMap = Maps.newHashMap();

    private final Map<Integer, AchieveConf> achieveConfMap = Maps.newHashMap();

    private final Map<Integer, AchieveIconConf> achieveIconConfMap = Maps.newTreeMap();
    private final Map<Integer, WeekCardVipConf> weekCardVipConfMap = Maps.newTreeMap();

    private final List<HighEnergeOreFarmConf> highEnergeOreFarmList = Lists.newArrayList();

    private final Map<Integer, DiligenceConf> diligenceConfMap = Maps.newHashMap();

    private final Map<String, PacksGiftConf> packsGiftConfMap = Maps.newHashMap();

    private final Map<Integer, EffectOrderConf> effectOrderConfMap = Maps.newHashMap();
    public Set<Long> sysmailBlackList = Sets.newHashSet();
    private final List<WorldBossLevelConf> worldBossLevelConfs = Lists.newArrayList();
    private final List<WorldBossRankRewardConf> worldBossRankRewardConfs = Lists.newArrayList();
    private final List<WorldBossRankRewardConf> worldBossNewRankRewardConfs = Lists.newArrayList();
    private final Map<Integer, WarriorUpgradeConf> warriorUpgradeConfMap = Maps.newHashMap();
    private final List<GameHelpConf> gameHelpConfs = Lists.newArrayList();
    private final List<AllianceDailyBossIndexConf> allianceDailyBossConfs = Lists.newArrayList();
    private final Map<Integer, CrossChallengerConf> crossChallengerConfMap = Maps.newHashMap();
    private final Map<Integer, DiamondConf> diamondConfMap = Maps.newHashMap();
    private final Map<Integer, TowerDefenceLevelConf> towerDefenceLevelConfMap = Maps.newTreeMap();
    private final Map<Integer, TowerDefenceMonsterConf> towerDefenceMonsterConfMap = Maps.newTreeMap();
    private final Map<Integer, List<TowerConf>> towerConfMap = Maps.newTreeMap();
    private final List<TowerDefencePowerConf> towerDefencePowerConfs = Lists.newArrayList();
    private final Map<Integer, List<TowerDefenceItemConf>> towerDefenceItemConfMap = Maps.newTreeMap();
    private final Map<Integer, List<TowerDefenceEndlessWaveConf>> towerDefenceEndlessWaveConfMap = Maps.newTreeMap();
    private final Map<Integer, TowerDefenceEndlessRewardConf> towerDefenceEndlessRewardConfMap = Maps.newTreeMap();
    private final List<TowerDefenceEndlessWarningConf> towerDefenceEndlessWarningConfs = Lists.newArrayList();
    private final Map<Integer, EndlessShopConf> endlessShopConfMap = Maps.newHashMap();
    private final Map<Integer, CityPvpBuffConf> cityPvpBuffConfMap = Maps.newTreeMap();
    private final List<TowerDefenceWeekRankConf> towerDefenceWeekRankConfs = Lists.newArrayList();

    private final Map<Integer, InCityTDWaveConf> inCityTDWaveConfMap = Maps.newTreeMap();
    private final Map<Integer, InCityTDMonsterConf> inCityTDMonsterConfMap = Maps.newTreeMap();
    private final Map<Integer, InCityTDWeaponConf> inCityTDWeaponConfMap = Maps.newTreeMap();
    private final Map<Integer, InCityTDRewardsConf> inCityTDRewardConfMap = Maps.newTreeMap();
    private final Map<Integer, RangeMap<Integer, Integer>> inCityTDRewardConfRangeMap = Maps.newHashMap();
    private final Map<Integer, InCityTDStageConf> inCityTDStageConfMap = Maps.newTreeMap();


    private final Map<Integer, InCityWarActivityStageConf> inCityWarActivityStageConfMap = Maps.newTreeMap();
    private final Map<Integer, InCityWarActivityMonsterConf> inCityWarActivityMonsterConfMap = Maps.newTreeMap();
    private final List<InCityWarActivityWeaponConf> inCityWarActivityWeaponConfs = Lists.newArrayList();
    private final List<InCityWarActivityWeaponLevelConf> inCityWarActivityWeaponLevelConfs = Lists.newArrayList();
    private final List<InCityWarActivityWeaponSkillConf> inCityWarActivityWeaponSkillConfs = Lists.newArrayList();
    /**
     * key: level Id, 暂时只有1
     */
    private final Map<Integer, List<InCityWarActivityWaveConf>> inCityWarActivityWaveConfMap = Maps.newTreeMap();
    private final Map<Integer, InCityWarActivityCoreChipConf> inCityWarActivityCupLevelConfMap = Maps.newHashMap();
    private final Map<Integer, InCityWarActivityEnhanceChipConf> inCityWarActivityEnhanceChipConfMap = Maps.newHashMap();
    private final Map<Integer, InCityWarActivityEnhanceChipConf> inCityWarActivityNeedEnhanceChipConfMap = Maps.newHashMap();
    private final List<Integer> incityWarActityEtNeedPoints = Lists.newArrayList();

    private final List<ZombiePetPlayConf> zombiePetPlayConfs = Lists.newArrayList();
    private final List<ZombiePetPlotConf> zombiePetPlotConfs = Lists.newArrayList();
    private final List<ZombiePetQuestionConf> zombiePetQuestionConfs = Lists.newArrayList();
    private final List<ZombiePetHiConf> zombiePetHiConfs = Lists.newArrayList();
    private final Map<Integer, ZombiePetCollectConf> zombiePetCollectConfs = Maps.newHashMap();
    private final List<ZombieSoliderSkillConf> zombieSoliderSkillConfs = Lists.newArrayList();

    private final Map<Integer, ComebackGameRewardConf> comebackGameRewardConfMap = Maps.newHashMap();

    // 防沉迷
    private final Map<Integer, AntiIndulgedHolidayConf> antiIndulgedHolidayConfMap = Maps.newHashMap();
    private List<AntiIndulgedChargeConf> antiIndulgedChargeConfs = Lists.newArrayList();
    private AntiIndulgedConstantConf antiIndulgedConstantConf;

    private LegendBigMapParamsConf legendBigMapParamsConf = new LegendBigMapParamsConf();
    private final List<LegendWarGoalRangeConf> legendWarGoalRangeConf = Lists.newArrayList();
    private final Map<Integer, LegendWarKillConf> legendWarKillConfMap = Maps.newHashMap();
    private final List<STWarRewardConf> legendRelamReward = Lists.newArrayList();
    private final List<STWarRewardConf> legendAlliReward = Lists.newArrayList();
    private final List<STWarRewardConf> legendUserReward = Lists.newArrayList();
    private final Map<Integer, MapFixNodeConf> legendWarMapFixNodeConfigs = Maps.newHashMap();

    private final Map<Integer, ErrorTextConf> errorTextConfMap = Maps.newHashMap();
    private final Map<String, MultiLangTextConf> multiLangTextConfMap = Maps.newTreeMap();

    // 地牢探索配置内容定义
    private final Map<Long, DungeonExplorerItemConf> dungeonExplorerItemConfMap = Maps.newHashMap();
    private final Map<Long, DungeonExplorerBuffConf> dungeonExplorerBuffConfMap = Maps.newHashMap();
    private final Map<Integer, DungeonExplorerMapCreateConf> mapCreateConfMap = Maps.newHashMap();
    private final Map<Long, DungeonExplorerMonsterConf> monsterMap = Maps.newHashMap();
    private final Map<Integer, DungeonExplorerPlayerGrowConf> playerGrowMap = Maps.newHashMap();
    private final List<DungeonExplorerRankingRewardConf> rankingRewardConfList = Lists.newArrayList();
    private final Map<Long, DungeonExplorerShopConf> supplyShopConfMap = Maps.newHashMap();
    private final Map<Long, DungeonExplorerShopConf> dungeonExplorerTitanShopMap = Maps.newHashMap();
    private final List<DungeonNineteenthCellConf> nineteenthCellConfs = Lists.newArrayList();
    private int zomblieMonsterFloorNum;

    private AllianceDailyBigBossDamageConf allianceDailyBigBossDamageConf = null;
    private final List<AllianceDailyBigBossRankConf> allianceDailyBigBossRankConfList = Lists.newArrayList();
    private AllianceDailyBigBossConstantConf allianceDailyBigBossConstantConf = null;


    private final ExpeditionBigMapParamsConf expeditionBigMapParamsConf = new ExpeditionBigMapParamsConf();
    private final Map<Integer, MapFixNodeConf> expeditionWarMapFixNodeConfigs = Maps.newHashMap();
    private final Map<Integer, ExpeditionBuffConf> expeditionBuffConfMap = Maps.newHashMap();
    private final Map<Integer, ExpeditionBuildScoreConf> expeditionBuildScoreConfMap = Maps.newHashMap();
    private final List<ExpeditionWarRewardConf> expeditionRealmLoopRewardConfList = Lists.newArrayList();
    private final List<ExpeditionWarRewardConf> expeditionUserBattleRewardConfList = Lists.newArrayList();
    private final List<ExpeditionWarRewardConf> expeditionAlliLoopRewardConfList = Lists.newArrayList();
    private final Map<Integer, ExpeditionRealmScoreConf> expeditionRealmScoreConfMap = Maps.newHashMap();
    private final List<ExpeditionWarRewardConf> expeditionUserSeasonRewardConfList = Lists.newArrayList();
    private final List<ExpeditionWarRewardConf> expeditionRealmSeasonRewardConfList = Lists.newArrayList();
    private final Map<Integer, ExpeditionSuitConf> expeditionSuitConfMap = Maps.newLinkedHashMap();
    private final Map<Integer, ExpeditionWarItemConf> expeditionItemConfMap = Maps.newLinkedHashMap();
    private final List<ItemMojoConf> itemMojoConfList = Lists.newArrayList();
    private LegendWarConstantConf legendWarConstantConf;

    private final List<EnergyConf> energyConfList = Lists.newArrayList();

    private final Map<Integer, ArmamentBoxConf> armamentBoxConfMap = Maps.newHashMap();
    private final List<ArmamentBoxCertainConf> armamentBoxCertainConfList = Lists.newArrayList();
    private final Map<Integer, ArmamentAchievementConf> armamentAchievementConfMap = Maps.newHashMap();
    private final Map<Integer, ArmamentDetailsConf> armamentDetailsConfMap = Maps.newHashMap();
    private final Map<Integer, ArmamentSkillConf> armamentSkillConfMap = Maps.newHashMap();
    private final Map<Integer, SafeCodeConf> safeCodeConfMap = Maps.newHashMap();

    private final List<PowerLevelConf> powerLevelConfs = Lists.newArrayList();
    private final List<PowerTargetConf> powerTargetConfs = Lists.newArrayList();
    private final Map<Integer, List<Integer>> powerBuildingConfMap = Maps.newHashMap();
    private final List<PowerEquipConf> powerEquipConfs = Lists.newArrayList();
    private final List<PowerTitanConf> powerTitanConfs = Lists.newArrayList();
    private final List<PowerZombieConf> powerZombieConfs = Lists.newArrayList();
    private final List<PowerHeroConf> powerHeroConfs = Lists.newArrayList();
    private final List<PowerJumpConf> powerJumpConfs = Lists.newArrayList();
    private final List<PowerFighterConf> powerFighterConfs = Lists.newArrayList();
    private PowerDivisorConf powerDivisorConf;
    private final Map<Integer, TeamRacingMapConf> teamRacingMapConfMap = Maps.newHashMap();
    private final Map<Integer, GvgItemConf> gvgItemConfMap = Maps.newHashMap();
    private final Map<Integer, GvgInspireConf> gvgInspireConfMap = Maps.newHashMap();
    private final Map<Integer, GvgInspireCostConf> gvgInspireCostConfMap = Maps.newHashMap();
    private final Map<Integer, GvgKillPointsConf> gvgKillPointsConfMap = Maps.newHashMap();
    private final List<EmojiConf> emojiConfs = Lists.newArrayList();
    private final Map<Integer, DecorateConf> decoConfs = Maps.newHashMap();
    private final List<Integer> decoBlockConfs = Lists.newArrayList();
    private final Map<Integer, TransportLimitConf> transportLimitConf = Maps.newHashMap();
    private final Map<String,CnWxPayConf> cnWxPayConfMap = Maps.newHashMap();
    private final Map<Integer, DecoAccessConf> decoAccessConfMap = Maps.newHashMap();
    
    private final Map<Integer, TKGVGInspireConf> tkGVGInspireConfMap = Maps.newHashMap();
    private final Map<Integer, TKGVGInspireCostConf> tkGVGInspireCostConfMap = Maps.newHashMap();
    private final Map<Integer, TKGVGBreakConf> tkGVGBreakConfMap = Maps.newHashMap();
    private final Map<Integer, TKItemConf> tkItemConfMap = Maps.newHashMap();
    private final Map<Integer, TKKillPointsConf> tkKillPointsConfMap = Maps.newHashMap();
    private final Map<Integer, TKDiceConf> tkDiceConfMap = Maps.newHashMap();
    private final Map<Integer, TKDiceBuffConf> tkDiceBuffConfMap = Maps.newHashMap();
    
    private MiniGameConf miniGameConf;

    private List<NewMiniGameConf> newMiniGameConf = Lists.newArrayList();
    private Map<Integer, UnrivaledGameChallengeConf> unrivaledGameChallengeConfMap = Maps.newHashMap();
    private Map<Integer, Map<Integer, UnrivaledGameTalentConf>> unrivaledGameTalentConfs = Maps.newHashMap();
    private Map<Integer, UnrivaledGameChallengeGroupConf> unrivaledGameChallengeGroupConfMap = Maps.newHashMap();
    private Map<Integer, UnrivaledGameMonster> unrivaledGameMonsterConfMap = Maps.newHashMap();
    private Map<Integer, UnrivaledGameDrop> unrivaledGameDropConfMap = Maps.newHashMap();
    private Map<Integer, UnrivaledGameDropChallenge> unrivaledGameDropChallengeConfMap = Maps.newHashMap();
    private Map<Integer, UnrivaledGameHero> unrivaledGameHeroConfMap = Maps.newHashMap();
    private Map<Integer, UnrivaledGameSkill> unrivaledGameSkillConfMap = Maps.newHashMap();
    private UnrivaledGlobalConf unrivaledGlobalConf;
    private final Map<Integer, List<DecorateDockConf>> decoDockConf = Maps.newHashMap();
    private final Map<Integer, DecoratePatchConf> decoratePatchConfMap = Maps.newHashMap();
    
    private final Map<Integer, AlliancePopularityLevelConf> alliancePopularityLevelConfMap = new HashMap<Integer, AlliancePopularityLevelConf>();
    private final List<AlliancePopularityRewardConf> alliancePopularityRewardConfs = Lists.newArrayList();
    private final Map<Integer, AlliancePopularityEffectConf> alliancePopularityEffectConfMap = new HashMap<Integer, AlliancePopularityEffectConf>();

    // 吃鸡
    private RoyalBigMapParamsConf royalBigMapParamsConf = new RoyalBigMapParamsConf();
    private RoyalWarConstantConf royalWarConstantConf = new RoyalWarConstantConf();
    private final List<RoyalWarStageConf> royalWarStageConfs = Lists.newArrayList();
    private List<RoyalWarKillConf> royalWarKillConfList = Lists.newArrayList();
    private List<RoyalWarInspireCostConf> royalWarInspireCostConfList = Lists.newArrayList();
    private Map<Integer, RoyalWarInspireConf> royalWarInspireConfs = Maps.newHashMap();
    private Map<Integer, RoyalWarItemConf> royalWarItemConfs = Maps.newHashMap();
    private Map<Integer, List<RoyalWarAirdropConf>> royalWarAirdropConfMap = Maps.newHashMap();
//    private Map<Integer, RoyalWarMapBuildingConf> royalWarMapBuildingConfs = Maps.newHashMap();

	private final List<FighterLevelConf> fighterLevelConfs = Lists.newArrayList();
    private final List<FighterAdvanceConf> fighterAdvanceConfs = Lists.newArrayList();
    private final Map<Integer, FighterSkillConf> fighterSkillConfs = Maps.newHashMap();
    private final Map<Integer, FighterSkinConf> fighterSkinConfs = Maps.newHashMap();

    private final List<SpyLimitConf> spyLimitConfs = Lists.newArrayList();
    private final List<PlayVideoConf> playVideoConfs = Lists.newArrayList();

    private final Map<Integer, TrailMonsterConf> trailMonsterConfMap = Maps.newHashMap();
    private final Map<Integer, TrailBuffConf> trailBuffConfMap = Maps.newHashMap();
    private final Map<Integer, TrailSoldierConf> trailSoldierConfMap = Maps.newHashMap();
    private final Map<Integer, TrailHospitalConf> trailHospitalConfMap = Maps.newHashMap();
    private final Map<Integer, List<TrailTitanConf>> trailTitanConfMap = Maps.newHashMap();
    private final List<TrailWarplaneConf> trailWarplaneConfs = Lists.newArrayList();
    private final Map<Integer, TrailRandomGrowConf> trailRandomGrowConfMap = Maps.newHashMap();
    private final Map<Integer, TrailShopConf> trailShopConfMap = Maps.newHashMap();
    private final Map<Integer, TrailBoxConf> trailBoxConfMap = Maps.newHashMap();
    private final Map<Integer, TrailItemConf> trailItemConfMap = Maps.newHashMap();
    private final Map<Integer, TrailBuffGroupConf> trailBuffGroupConfMap = Maps.newHashMap();
    private final Map<Integer, TrailRandomEventConf> trailRandomEventConfMap = Maps.newHashMap();
    private final Map<Integer, TrailRandomEventValueConf> trailRandomEventValueConfMap = Maps.newHashMap();

    private final Map<Long, SurvivalWarNodeConfig> survivalWarNodeConfigIdMap = Maps.newHashMap();
    private final Map<String, SurvivalWarNodeConfig> survivalWarNodeConfigCoordinateMap = Maps.newHashMap();
    private final Map<Integer, SurvivalWarZoneConfig> survivalWarZoneConfigIdMap = Maps.newHashMap();
    private final Map<String, SurvivalWarZoneConfig> survivalWarZoneConfigCoordinateMap = Maps.newHashMap();
    private final Map<Integer, SurvivalWarNodeLevelConfig> survivalWarNodeLevelConfigMap = Maps.newHashMap();
    private final Map<Integer, SurvivalWarMonsterConfig> survivalWarMonsterConfigMap = Maps.newHashMap();
    private final Map<Integer, SurvivalWarStageConfig> survivalWarStageConfigMap = Maps.newHashMap();
    private final Map<Integer, SurvivalWarKillConf> survivalWarKillConfMap = Maps.newHashMap();
    private final Map<Integer, SurvivalWarAlliLadderScoreConf> survivalWarAlliLadderScoreMap = Maps.newHashMap();
    private final List<SurvivalWarUserLadderScoreConf> survivalWarUserLadderScoreConfs = Lists.newArrayList();
    private final Map<Integer, SurvivalWarAlliRewardConf> survivalWarAlliRewardConfMap = Maps.newHashMap();
    private final List<SurvivalWarUserRewardConf> survivalWarUserRewardConfs = Lists.newArrayList();
    private SurvivalWarConstantConf survivalWarConstantConf = new SurvivalWarConstantConf();
    private final Map<Long, List<SurvivalWarStageRewardConf>> survivalWarStageRewardConfMap = Maps.newTreeMap();
    private final Map<Integer, SurvivalWarPayStageRewardConf> survivalWarPayStageRewardConfMap = Maps.newHashMap();
    private final Map<Integer, List<SurvivalWarAirdropConf>> survivalWarAirdropConfMap = Maps.newHashMap();
    private final Map<Integer, SurvivalWarItemConf> survivalWarItemConfMap = Maps.newHashMap();
    private final Map<Integer, SurvivalWarInspireConf> survivalWarInspireConfMap = Maps.newHashMap();
    private final Map<Integer, SurvivalWarMatchRoundConf> survivalWarMatchRoundConfMap = Maps.newHashMap();
    private final Map<Integer, SurvivalWarInspireCostConf> survivalWarInspireCostConfMap = Maps.newHashMap();
    private final Map<Long, SurvivalWarDomainNodeConfig> survivalWarDomainNodeConfigMap = Maps.newHashMap();
	private final Map<Integer, UnrivaledEmergencyEventAccumulateConf> unrivaledEmergencyEventAccumulateConfMap = Maps.newHashMap();
    private final Map<Integer, UnrivaledMonthlyEnhanceLevelConf> unrivaledMonthlyEnhanceLevelConfMap = Maps.newHashMap();
    private final List<UnrivaledMonthlyEnhanceConf> unrivaledMonthlyEnhanceConfList = Lists.newArrayList();
    private final Map<Integer, UnrivaledMonthlyItemConf> unrivaledMonthlyItemConf = Maps.newHashMap();

	public static ConfigManager getInstance() {
        return instance;
    }

    public Map<Integer, DecoAccessConf> getDecoAccessConfMap() {
        return decoAccessConfMap;
    }

    public Map<String, CnWxPayConf> getCnWxPayConfMap() {
        return cnWxPayConfMap;
    }

    public Map<Integer, TransportLimitConf> getTransportLimitConfMap() {
        return transportLimitConf;
    }

    public List<Integer> getDecoBlockConfList() {
        return decoBlockConfs;
    }

    public int getZomblieMonsterFloorNum() {
        return zomblieMonsterFloorNum;
    }

    public void setZomblieMonsterFloorNum(int floor) {
        this.zomblieMonsterFloorNum = floor;
    }

    public Map<Integer, DecorateConf> getDecoConfMap() {
        return decoConfs;
    }

    public List<EmojiConf> getEmojiConfList() {
        return emojiConfs;
    }

    public Map<Integer, TeamRacingCarLvlScoreConf> getCarLvlScoreParamMap() {
        return carLvlScoreParamMap;
    }

    public Map<Integer, ArmamentBoxConf> getArmamentBoxConfMap() {
        return armamentBoxConfMap;
    }

    public List<ArmamentBoxCertainConf> getArmamentBoxCertainConfList() {
        return armamentBoxCertainConfList;
    }

    public Map<Integer, ArmamentAchievementConf> getArmamentAchievementConfMap() {
        return armamentAchievementConfMap;
    }

    public Map<Integer, ArmamentDetailsConf> getArmamentDetailsConfMap() {
        return armamentDetailsConfMap;
    }

    public Map<Integer, ArmamentSkillConf> getArmamentSkillConfMap() {
        return armamentSkillConfMap;
    }
    public Map<Integer, BuildingConf> getBuildingConfMap() {
        return buildingConfMap;
    }

    public Map<Integer, AllianceBuildingConf> getAllianceBuildingConfMap() {
        return allianceBuildingConfMap;
    }
    
    public List<AllianceBuildingCarnivalConf> getAllianceBuildingCarnivalConfs(){
    	return allianceBuildingCarnivalConfs;
    }

    public Map<Integer, WarriorConf> getWarriorConfMap() {
        return warriorConfMap;
    }

    public Map<Integer, WarriorAddSkillConf> getWarriorAddSkillConfMap() {
        return warriorAddSkillConfMap;
    }

    public BigMapParamsConf getBigMapParamsConf() {
        return bigMapParamsConf;
    }

    public ConstantConfig getConstantConfig() {
        return constantConfig;
    }

    public Map<Integer, List<MapBuildingConf>> getMapBuildingConfMap() {
        return mapBuildingConfMap;
    }

    public List<MapBuildingConf> getMapBuildingConfList() {
        return mapBuildingConfList;
    }

    public void setMapBuildingConfList(List<MapBuildingConf> mapBuildingConfList) {
        this.mapBuildingConfList = mapBuildingConfList;
    }

    public Map<Integer, AcademyTechConf> getAcademyTechConfMap() {
        return academyTechConfMap;
    }

    public Map<Integer, VehicleTechConf> getVehicleTechConfMap() {
        return vehicleTechConfMap;
    }

    public Map<String, BattleSceneConf> getBattleSceneConfMap() {
        return battleSceneConfMap;
    }

    public Map<Integer, FarmPointConf> getFarmPointConfMap() {
        return farmPointConfMap;
    }

    public Map<Integer, PassiveSpellConf> getPassiveSpellConfMap() {
        return passiveSpellConfMap;
    }

    public Map<Integer, ActiveSpellConf> getActiveSpellConfMap() {
        return activeSpellConfMap;
    }

    public Map<Integer, SpellBuffConf> getSpellBuffConfMap() {
        return spellBuffConfMap;
    }

    public Map<Integer, BuildingOpenCheckConf> getBuildingOpenCheckConfMap() {
        return buildingOpenCheckConfMap;
    }

    public Map<Integer, ItemConf> getItemConfMap() {
        return itemConfMap;
    }

    public Map<Integer, List<NpcConf>> getNpcConfigs() {
        return npcConfigs;
    }

    public Map<Integer, AllianceTechConf> getAllianceTechConfMap() {
        return allianceTechConfMap;
    }

    public Map<Integer, UserTaskConf> getUserTaskConfMap() {
        return userTaskConfMap;
    }

    public Map<Integer, EquipConf> getEquipConfMap() {
        return equipConfMap;
    }

    public Map<Integer, EquipSynthesisConf> getEquipSynthesisConfMap() {
        return equipSynthesisConfMap;
    }

    public Map<Integer, UserLevelConf> getUserLevelConfMap() {
        return userLevelConfMap;
    }

    public Map<Integer, NewFunctionConf> getNewFunctionConfMap() {
        return newFunctionConfMap;
    }


    public Map<Integer, MaterialConf> getMaterialConfMap() {
        return materialConfMap;
    }

    public Map<Integer, UserTechConf> getUserTechConfMap() {
        return userTechConfMap;
    }

    public Map<Integer, ZombieTechConf> getZombieTechConfMap() {
        return zombieTechConfMap;
    }

    public Map<Integer, ZombieGeneConf> getZombieGeneConfMap() {
        return zombieGeneConfMap;
    }

    public Map<Integer, AllianceStoreConf> getAllianceStoreConfMap() {
        return allianceStoreConfMap;
    }

    public Map<Integer, WarriorFormationConf> getWarriorFormationConfMap() {
        return warriorFormationConfMap;
    }

    public Map<Integer, MapFixNodeConf> getMapFixNodeConfigs() {
        return mapFixNodeConfigs;
    }

    public Map<Integer, TutorialConf> getTutorialConfMap() {
        return tutorialConfMap;
    }

    public Map<Integer, TutorialConf> getTutorialConfMap1() {
        return tutorialConfMap1;
    }

    public Map<Integer, TutorialConf> getTutorialConfMapByIndex(int index) {
        if (index == 1 || index == 2) {
            return tutorialConfMap1.isEmpty() ? tutorialConfMap : tutorialConfMap1;
        } else if (index == 3) {
            return tutorialConfMap2.isEmpty() ? tutorialConfMap1 : tutorialConfMap2;
        } else if (index == 4 || index == 5 || index == 7) {
            return tutorialConfMap3.isEmpty() ? tutorialConfMap1 : tutorialConfMap3;
        } else if (index == 6 || index == 8 || index == 9 || index == 10) {
            return tutorialConfMap4.isEmpty() ? tutorialConfMap1 : tutorialConfMap4;
        }
        return tutorialConfMap;
    }

    public Map<Integer, TutorialShowConf> getTutorialShowConfMap() {
        return tutorialShowConfMap;
    }

    public Map<Integer, TutorialTaskConf> getTutorialTaskConfMap() {
        return tutorialTaskConfMap;
    }

    public Map<Integer, VipConf> getVipConfMap() {
        return vipConfMap;
    }

    public Map<Integer, VipXpConf> getVipXpConfMap() {
        return vipXpConfMap;
    }

    public Map<Integer, IntervalConf> getTroopIntervalConfMap() {
        return troopIntervalConfMap;
    }

    public Map<Integer, IntervalConf> getResourceIntervalConfMap() {
        return resourceIntervalConfMap;
    }

    public Map<Integer, OnlineRewardConf> getOnlineRewardConfMap() {
        return onlineRewardConfMap;
    }

    public Map<Long, OfflineConf> getOfflineTextConfMap() {
        return offlineTextConfMap;
    }

    public Map<Long, OfflineTextConf> getOfflineWordConfMap() {
        return offlineWordConfMap;
    }

    public Map<Integer, TickerConf> getTickerConfMap() {
        return tickerConfMap;
    }

    public void setTickerConfMap(Map<Integer, TickerConf> tickerConfMap) {
        this.tickerConfMap = tickerConfMap;
    }

    public Map<Integer, DailyTaskConf> getDailyTaskConfMap() {
        return dailyTaskConfMap;
    }

    public Map<Integer, DailyTaskScoreConf> getDailyTaskScoreConfMap() {
        return dailyTaskScoreConfMap;
    }

    public Map<Integer, UserProtectConf> getUserProtectConfMap() {
        return userProtectConfMap;
    }

    public Map<Integer, UserSkillConf> getUserSkillConfMap() {
        return userSkillConfMap;
    }

    public Map<String, IOSApnConfig> getIosApnConfMap() {
        return iosApnConfMap;
    }

    public void setIosApnConfMap(Map<String, IOSApnConfig> iosApnConfMap) {
        this.iosApnConfMap = iosApnConfMap;
    }

    public Map<String, ReviewPopConfig> getReviewPopConfMap() {
        return reviewPopMap;
    }

    public void setReviewPopConfMap(Map<String, ReviewPopConfig> reviewPopConfMap) {
        this.reviewPopMap = reviewPopConfMap;
    }


    public Map<Integer, WorshipUserConf> getWorshipUserConfMap() {
        return worshipUserConfMap;
    }

    public Map<Integer, WorshipAllianceConf> getWorshipAllianceConfMap() {
        return worshipAllianceConfMap;
    }

    public Map<Integer, KingdomMemberConf> getKingdomMemberConfMap() {
        return kingdomMemberConfMap;
    }

    public Map<Integer, KingdomPackageConf> getKingdomPackageConfMap() {
        return kingdomPackageConfMap;
    }

    public Map<Integer, ViceCityPackageConf> getViceCityPackageConfMap() {
        return viceCityPackageConfMap;
    }

    public Map<Integer, CityMemberConf> getCityMemberConfMap() {
        return cityMemberConfMap;
    }

    public Map<Integer, InviteConf> getInviteConfMap() {
        return inviteConfMap;
    }

    public Map<Integer, ReviewPopConditionConf> getReviewPopConditionConfMap() {
        return reviewPopConditionConfMap;
    }

    public Map<Integer, ReviewPopPointConf> getReviewPopPointConfMap() {
        return reviewPopPointConfMap;
    }

    public Map<Integer, SeaBuyConf> getSeaBuyConfMap() {
        return seaBuyConfMap;
    }

    public Map<Integer, SeaSellConf> getSeaSellConfMap() {
        return seaSellConfMap;
    }

    public SeaGroupConf getSeaGroupConf() {
        return seaGroupConf;
    }

    public void setSeaGroupConf(SeaGroupConf seaGroupConf) {
        this.seaGroupConf = seaGroupConf;
    }

    public SeaGroupConf2 getSeaGroupConf2() {
        return seaGroupConf2;
    }

    public void setSeaGroupConf2(SeaGroupConf2 seaGroupConf2) {
        this.seaGroupConf2 = seaGroupConf2;
    }

    public Map<Integer, SeaBuyConf2> getSeaBuyConfMap2() {
        return seaBuyConfMap2;
    }

    public Map<Integer, SeaSellConf2> getSeaSellConfMap2() {
        return seaSellConfMap2;
    }


    public Map<Integer, DrawGroupConf> getDrawGroupConfMap() {
        return drawGroupConfMap;
    }

    public Map<Integer, DrawLuckyConf> getDrawLuckyConfMap() {
        return drawLuckyConfMap;
    }

    public Map<Integer, DrawProbConf> getDrawProbConfMap() {
        return drawProbConfMap;
    }

    public Map<Integer, DrawLuckyConf> getDrawDivineConfMap() {
        return drawDivineConfMap;
    }

    public void setDrawGroupConfMap(Map<Integer, DrawGroupConf> drawGroupConfMap) {
        this.drawGroupConfMap = drawGroupConfMap;
    }

    public void setDrawLuckyConfMap(Map<Integer, DrawLuckyConf> drawLuckyConfMap) {
        this.drawLuckyConfMap = drawLuckyConfMap;
    }

    public void setDrawProbConfMap(Map<Integer, DrawProbConf> drawProbConfMap) {
        this.drawProbConfMap = drawProbConfMap;
    }

    public void setDrawDivinationConfMap(Map<Integer, DrawLuckyConf> drawDivinationConfMap) {
        this.drawDivineConfMap = drawDivinationConfMap;
    }

    public Map<Integer, AllianceRankConf> getAllianceRankConfMap() {
        return allianceRankConfMap;
    }

    public List<AllianceBossWaveConf> getAllianceBossWaveList() {
        return waveConfList;
    }

    public List<AllianceBossRankRewardConf> getAllianceBossRankConfs() {
        return allianceBossRankConfs;
    }

    public List<AllianceBossUserRankRewardConf> getAllianceBossUserRankConfs() {
        return allianceBossUserRankConfs;
    }

    public List<AllianceBossHurtConf> getAllianceBossHurtConfs() {
        return allianceBossHurtConfs;
    }

    public Map<Integer, CrossIntervalConf> getCrossIntervalConfMap() {
        return crossIntervalConfMap;
    }

    public Map<Integer, CrossMilitaryRankConf> getCrossMilitaryRankConfMap() {
        return crossMilitaryRankConfMap;
    }

    public Map<Integer, AllianceWarMapConf> getAllianceWarConfMap() {
        return allianceWarMaps;
    }

    public Map<Integer, AllianceRaidBaseConf> getAllianceRaidBaseConfMap() {
        return allianceRaidBaseConfMap;
    }

    public Map<Integer, AllianceRaidTroopConf> getAllianceRaidTroopConfMap() {
        return allianceRaidTroopConfMap;
    }

    public Map<Integer, AllianceRaidEffectConf> getAllianceRaidEffectConfMap() {
        return allianceRaidEffectConfMap;
    }

    public Map<Integer, ChatKeywordConf> getChatKeywordConfMap() {
        return chatKeywordConfMap;
    }

    public Map<Integer, AlliVsRewardConf> getAlliVsRewardConfMap() {
        return alliVsRewardConfMap;
    }

    public Map<Integer, AllianceSkillConf> getAllianceSkillConfMap() {
        return allianceSkillConfMap;
    }

    public Map<Integer, CrossKingdomWarXpConf> getCrossKingdomWarXpConfMap() {
        return crossKingdomWarXpConfMap;
    }

    public Map<Integer, RandomTaskConf> getRandomTaskMap() {
        return randomTaskMap;
    }

    public Map<Integer, RandomTaskExtReward> getRandomTaskExtRewardMap() {
        return randomTaskExtRewardMap;
    }

    public Map<Integer, List<PetPassiveSpellConf>> getShenshouSpellMap() {
        return shenshouSpellMap;
    }

    public Map<Integer, List<TitanPassiveSpellConf>> getTitanSpellMap() {
        return taitanSpellMap;
    }

    public Map<Integer, List<PetConf>> getPetConfMap() {
        return petConfMap;
    }

    public Map<Integer, List<TitanConf>> getTitanConfMap() {
        return titanConfMap;
    }


    public Map<Integer, List<PetAdvanceConf>> getPetAdvancdConfMap() {
        return petAdvancdConfMap;
    }

    public Map<Integer, List<TitanAdvanceConf>> getTitanAdvancdConfMap() {
        return titanAdvancdConfMap;
    }

    public List<RemKillConf> getRemKillConfs() {
        return remKillConfs;
    }

    public List<BadgeConf> getBadgeConfList() {
        return badgeConfList;
    }

    public List<STWarRewardConf> getStWarAlliReward() {
        return stWarAlliReward;
    }

    public List<STWarRewardConf> getStWarUserReward() {
        return stWarUserReward;
    }

    public List<Map<Integer, QuestionSurveyConf>> getQuestionSurveyConfs() {
        return questionSurveyConfs;
    }

    public Map<Integer, Integer> getStWarKillScore() {
        return stWarKillScore;
    }

    public Map<Integer, SeaExchangeConf> getSeaExchangeConfMap() {
        return seaExchangeConfMap;
    }

    public Map<Integer, AllianceMissionConf> getAllianceMissionConfMap() {
        return allianceMissionConfMap;
    }

    public List<AllianceMissionRatioConf> getAllianceMissionRatioConfList() {
        return allianceMissionRatioConfList;
    }

    public List<SummonMonsterRewardConf> getSummonMonsterRewardConfs() {
        return summonMonsterRewardConfs;
    }

    public Map<Integer, MonthCardShopConf> getMonthCardShopConfMap() {
        return monthCardShopConfMap;
    }


    public Map<Integer, ChatLimitConfig> getChatLimitConfMap() {
        return chatLimitConfMap;
    }

    public Map<Integer, PveConf> getPveConfMap() {
        return pveConfMap;
    }
    public Map<Integer, ShopinResConf> getShopinResConfMap() {
        return shopinResConfMap;
    }

    public List<AllianceBossHurtConf> getRevertAllianceBossHurtConfs() {
        List<AllianceBossHurtConf> retList = new ArrayList<AllianceBossHurtConf>();
        for (int index = allianceBossHurtConfs.size() - 1; index >= 0; index--) {
            retList.add(allianceBossHurtConfs.get(index));
        }
        return retList;
    }

    public Map<Integer, LandBlockConf> getLandBlockConfs() {
        return blockConfs;
    }

    public Map<Integer, BlockCheckPointConf> getBlockCheckPointConfs() {
        return blockCheckPointConfs;
    }

    public Map<Integer, HeroConf> getHeroConfMap() {
        return heroConfMap;
    }

    public Map<Integer, HeroSkillConf> getHeroSkillConfMap(){
        return heroSkillConfMap;
    }

    public Map<Integer, HeroActiveSkillConf> getHeroActiveSkillConfMap(){
        return heroActiveSkillConfMap;
    }


    public List<HeroLevelCostConf> getHeroLevelCostConfs() {
        return heroLevelCostConfs;
    }

    public List<HeroSkillLevelCostConf> getHeroSkillLevelCostConfs(){
        return heroSkillLevelCostConfs;
    }

    public List<HeroRecruitConf> getHeroRecruitConfs() {
        return this.heroRecruitConfs;
    }

    public Map<Integer, HeroSuperAttributeConf> getHeroSuperAttributeConfMap() {
        return heroSuperAttributeConfMap;
    }

    public List<HeroSuperAttributeExpConf> getHeroSuperAttributeExpConfs() {
        return heroSuperAttributeExpConfs;
    }

    public Map<Integer, HeroSkinConf> getHeroSkinConfs() {
        return heroSkinConfs;
    }

    public List<ProsperConf> getProsperConfs() {
        return prosperConfs;
    }

    public List<WorldStageConf> getWorldStageConfs() {
        return worldStageConfs;
    }

    public List<MapZoneConf> getMapZoneConfs() {
        return mapZoneConfs;
    }

    public Map<Integer, WorldMissionConf> getWorldMissionConfMap() {
        return worldMissionConfMap;
    }

    public Map<Integer, List<WorldMissionRatioConf>> getWorldMissionRatioConfMap() {
        return worldMissionRatioConfMap;
    }

    public Map<Integer, RemKillBaseConf> getRemKillBaseConfMap() {
        return remKillBaseConfMap;
    }

    public Map<Integer, SameGidConf> getSameGidConfMap(){
        return sameGidConfMap;
    }

    public Map<Integer, DefenceTowerConf> getDefenceTowerConfMap() {
        return defenceTowerConfMap;
    }

    public Map<Integer, DefenceTowerSpellConf> getDefenceTowerSpellConfMap() {
        return defenceTowerSpellConfMap;
    }

    public Map<Integer, StageTaskConf> getStageTaskConfMapForLoad(int slot) {
        return (slot == 1) ? stageTaskConfMap1 : stageTaskConfMap0;
    }

    public Map<Integer, List<StageTaskConf>> getStageTaskTypetoMapForLoad(int slot) {
        return (slot == 1) ? stageTaskTypetoMap1 : stageTaskTypetoMap0;
    }

    public Map<Integer, StageTaskConf> getStageTaskConfMap(int index) {
        if (index == 2) {
            return stageTaskConfMap1.isEmpty() ? stageTaskConfMap0 : stageTaskConfMap1;
        } else if (index == 3) {
            return stageTaskConfMap2.isEmpty() ? stageTaskConfMap0 : stageTaskConfMap2;
        } else if (index == 4 || index == 5 || index == 7) {
            return stageTaskConfMap3.isEmpty() ? stageTaskConfMap1 : stageTaskConfMap3;
        } else if (index == 6) {
            return stageTaskConfMap4.isEmpty() ? stageTaskConfMap1 : stageTaskConfMap4;
        } else if (index == 8 || index == 9 || index == 10) {
            return stageTaskConfMap5.isEmpty() ? stageTaskConfMap1 : stageTaskConfMap5;
        }
        return stageTaskConfMap0;
    }

    public Map<Integer, List<StageTaskConf>> getStageTaskTypetoMap(int index) {
        if (index == 2) {
            return stageTaskTypetoMap1.isEmpty() ? stageTaskTypetoMap0 : stageTaskTypetoMap1;
        } else if (index == 3) {
            return stageTaskTypetoMap2.isEmpty() ? stageTaskTypetoMap0 : stageTaskTypetoMap2;
        } else if (index == 4 || index == 5 || index == 7) {
            return stageTaskTypetoMap3.isEmpty() ? stageTaskTypetoMap1 : stageTaskTypetoMap3;
        } else if (index == 6) {
            return stageTaskTypetoMap4.isEmpty() ? stageTaskTypetoMap1 : stageTaskTypetoMap4;
        } else if (index == 8 || index == 9 || index == 10) {
            return stageTaskTypetoMap5.isEmpty() ? stageTaskTypetoMap1 : stageTaskTypetoMap5;
        }
        return stageTaskTypetoMap0;
    }

    public Map<Integer, StagePlotConf> getStagePlotConfMap() {
        return stagePlotConfMap;
    }

    public Map<Integer, AllianceStageTaskConf> getAllianceStageTaskConfMap() {
        return allianceTaskConfMap;
    }

    public Map<Integer,DiligenceConf> getDiligenceConfMap(){
        return diligenceConfMap;
    }

    public Map<String, PacksGiftConf> getPacksGiftConfMap(){
        return packsGiftConfMap;
    }

    public Map<Integer,EffectOrderConf> getEffectOrderConfMap(){
        return effectOrderConfMap;
    }


    public WorldStageConf getWorldStageConf(int stage) {
        if (stage >= 0 && stage < worldStageConfs.size()) {
            return worldStageConfs.get(stage);
        } else {
            return null;
        }
    }

    public Map<Integer, AchieveConf> getAchieveConfMap() {
        return achieveConfMap;
    }

    public AchieveConf getAchieveConf(int gid) {
        return achieveConfMap.get(gid);
    }

    public Map<Integer, AchieveIconConf> getAchieveIconConfMap() {
        return achieveIconConfMap;
    }

    public Map<Integer, WeekCardVipConf> getWeekCardVipConfMap() {
        return weekCardVipConfMap;
    }

    public List<HighEnergeOreFarmConf> getHighEnergeOreFarmList() {
        return highEnergeOreFarmList;
    }

    public List<WorldBossLevelConf> getWorldBossLevelConfs() {
        return worldBossLevelConfs;
    }

    public List<WorldBossRankRewardConf> getWorldBossRankRewardConfs() {
        return worldBossRankRewardConfs;
    }

    public List<WorldBossRankRewardConf> getWorldBossNewRankRewardConfs() {
        return worldBossNewRankRewardConfs;
    }

    public Map<Integer, WarriorUpgradeConf> getWarriorUpgradeConfMap() {
        return warriorUpgradeConfMap;
    }

    public List<GameHelpConf> getGameHelpConfs() {
        return gameHelpConfs;
    }

    public List<SummonMonsterDamageConf> getSummonMonsterDamageConfList() {
        return summonMonsterDamageConfList;
    }

    public List<MonsterMinRewardConf> getSummonMonsterMinRewardConfs() {
        return summonMonsterMinRewardConfs;
    }

    public Map<Integer, SummonMonsterLevelConf> getSummonMonsterLevelConfMap() {
        return summonMonsterLevelConfMap;
    }

    public List<AllianceDailyBossIndexConf> getAllianceDailyBossConfs() {
        return allianceDailyBossConfs;
    }

    public Map<Integer, CrossChallengerConf> getCrossChallengerConfMap() {
        return crossChallengerConfMap;
    }

    public Map<Integer, DiamondConf> getDiamondConfMap() {
        return diamondConfMap;
    }

    public Map<Integer, TowerDefenceLevelConf> getTowerDefenceLevelConfMap() {
        return towerDefenceLevelConfMap;
    }

    public Map<Integer, TowerDefenceMonsterConf> getTowerDefenceMonsterConfMap() {
        return towerDefenceMonsterConfMap;
    }

    public Map<Integer, List<TowerConf>> getTowerConfMap() {
        return towerConfMap;
    }

    public List<TowerDefencePowerConf> getTowerDefencePowerConfs() {
        return towerDefencePowerConfs;
    }

    public Map<Integer, List<TowerDefenceItemConf>> getTowerDefenceItemConfMap() {
        return towerDefenceItemConfMap;
    }

    public Map<Integer, List<TowerDefenceEndlessWaveConf>> getTowerDefenceEndlessWaveConfMap() {
        return towerDefenceEndlessWaveConfMap;
    }

    public Map<Integer, InCityTDWaveConf> getInCityTDWaveConfMap() {
        return inCityTDWaveConfMap;
    }

    public Map<Integer, InCityTDMonsterConf> getInCityTDMonsterConfMap() {
        return inCityTDMonsterConfMap;
    }

    public Map<Integer, InCityTDWeaponConf> getInCityTDWeaponConfMap() {
        return inCityTDWeaponConfMap;
    }

    public Map<Integer,InCityTDRewardsConf> getInCityTDRewardConfMap() {
        return inCityTDRewardConfMap;
    }

    public Map<Integer,RangeMap<Integer, Integer>> getInCityTDRewardConfRangeMap() {
        return inCityTDRewardConfRangeMap;
    }

    public Map<Integer, InCityTDStageConf> getInCityTDStageConfMap() {
        return inCityTDStageConfMap;
    }

    public Map<Integer, InCityWarActivityStageConf> getInCityWarActivityStageConfMap() {
        return inCityWarActivityStageConfMap;
    }

    public List<Integer> getInCityWarActivityEtNeedPoints(){
        return incityWarActityEtNeedPoints;
    }

    public Map<Integer, InCityWarActivityMonsterConf> getInCityWarActivityMonsterConfMap() {
        return inCityWarActivityMonsterConfMap;
    }

    public List<InCityWarActivityWeaponConf> getInCityWarActivityWeaponConfs() {
        return inCityWarActivityWeaponConfs;
    }

    public List<InCityWarActivityWeaponLevelConf> getInCityWarActivityWeaponLevelConfs() {
        return inCityWarActivityWeaponLevelConfs;
    }
    
    public InCityWarActivityWeaponLevelConf getInCityWarActivityWeaponLevelConf(int level) {
        Optional<InCityWarActivityWeaponLevelConf> weaponLevelConfOptional = this.inCityWarActivityWeaponLevelConfs.stream().filter(c -> c.getLevel() == level).findFirst();
        if (weaponLevelConfOptional.isPresent()) {
            return weaponLevelConfOptional.get();
        }
        return null;
    }

    public List<InCityWarActivityWeaponSkillConf> getInCityWarActivityWeaponSkillConfs() {
        return inCityWarActivityWeaponSkillConfs;
    }

    public Map<Integer, List<InCityWarActivityWaveConf>> getInCityWarActivityWaveConfMap() {
        return inCityWarActivityWaveConfMap;
    }

    public Map<Integer, InCityWarActivityCoreChipConf> getInCityWarActivityCupLevelConfMap(){
        return inCityWarActivityCupLevelConfMap;
    }

    public Map<Integer,InCityWarActivityEnhanceChipConf> getInCityWarActivityEnhanceChipMap(){
        return inCityWarActivityEnhanceChipConfMap;
    }

    public Map<Integer,InCityWarActivityEnhanceChipConf> getInCityWarActivityNeedEnhanceChipMap(){
        return inCityWarActivityNeedEnhanceChipConfMap;
    }

    public Map<Integer, TowerDefenceEndlessRewardConf> getTowerDefenceEndlessRewardConfMap() {
        return towerDefenceEndlessRewardConfMap;
    }

    public Map<Integer, EndlessShopConf> getEndlessShopConfMap() {
        return endlessShopConfMap;
    }

    public Map<Integer, ZombiePetConf> getZombiePetConfMap() {
        return zombiePetConfMap;
    }

    public Map<Integer, List<ZombiePetExploreRewardConf>> getZombiePetExploreConfMap() {
        return zombiePetExploreConfMap;
    }

    public List<TowerDefenceEndlessWarningConf> getTowerDefenceEndlessWarningConfs() {
        return towerDefenceEndlessWarningConfs;
    }

    public Map<Integer, CityPvpBuffConf> getCityPvpBuffConfMap() {
        return cityPvpBuffConfMap;
    }

    public List<TowerDefenceWeekRankConf> getTowerDefenceWeekRankConfs() {
        return towerDefenceWeekRankConfs;
    }

    public List<ZombiePetPlayConf> getZombiePetPlayConfs() {
        return zombiePetPlayConfs;
    }

    public List<ZombiePetHiConf> getZombiePetHiConfs() {
        return zombiePetHiConfs;
    }

    public Map<Integer,ZombiePetCollectConf> getZombiePetCollectConfs() {
        return zombiePetCollectConfs;
    }

    public List<ZombiePetPlotConf> getZombiePetPlotConfs() {
        return zombiePetPlotConfs;
    }

    public List<ZombiePetQuestionConf> getZombiePetQuestionConfs() {
        return zombiePetQuestionConfs;
    }

    public List<ZombieSoliderSkillConf> getZombieSoliderSkillConfs() {
        return zombieSoliderSkillConfs;
    }

    public Map<Integer, ComebackGameRewardConf> getComebackGameRewardConfMap() {
        return comebackGameRewardConfMap;
    }

    public Map<Integer, AntiIndulgedHolidayConf> getAntiIndulgedHolidayConfMap() {
        return antiIndulgedHolidayConfMap;
    }

    public List<AntiIndulgedChargeConf> getAntiIndulgedChargeConfs() {
        return antiIndulgedChargeConfs;
    }

    public AntiIndulgedConstantConf getAntiIndulgedConstantConf() {
        return antiIndulgedConstantConf;
    }

    public void setAntiIndulgedChargeConfs(List<AntiIndulgedChargeConf> antiIndulgedChargeConfs) {
        this.antiIndulgedChargeConfs = antiIndulgedChargeConfs;
    }

    public void setAntiIndulgedConstantConf(AntiIndulgedConstantConf antiIndulgedConstantConf) {
        this.antiIndulgedConstantConf = antiIndulgedConstantConf;
    }

    public Map<Integer, ErrorTextConf> getErrorTextConfMap() {
        return errorTextConfMap;
    }

    public Map<String, MultiLangTextConf> getMultiLangTextConfMap() {
        return multiLangTextConfMap;
    }

    public LegendBigMapParamsConf getLegendBigMapParamsConf() {
        return legendBigMapParamsConf;
    }

    public List<LegendWarGoalRangeConf> getLegendWarGoalRangeConfigs() {
        return legendWarGoalRangeConf;
    }

    public Map<Integer, LegendWarKillConf> getLegendWarKillConfMap() {
        return legendWarKillConfMap;
    }

    public List<STWarRewardConf> getLegendRelamReward() {
        return legendRelamReward;
    }

    public List<STWarRewardConf> getLegendAlliReward() {
        return legendAlliReward;
    }

    public List<STWarRewardConf> getLegendUserReward() {
        return legendUserReward;
    }

    public Map<Integer, MapFixNodeConf> getLegendWarMapFixNodeConfigs() {
        return legendWarMapFixNodeConfigs;
    }

    public Map<Long, DungeonExplorerItemConf> getDungeonExplorerItemConfMap() {
        return dungeonExplorerItemConfMap;
    }

    public Map<Long, DungeonExplorerBuffConf> getDungeonExplorerBuffConfMap() {
        return dungeonExplorerBuffConfMap;
    }

    public Map<Integer, DungeonExplorerMapCreateConf> getDungeonExplorerMapCreateConfMap(){
        return mapCreateConfMap;
    }

    public Map<Long, DungeonExplorerMonsterConf> getDungeonExplorerMonsterConfMap() {
        return monsterMap;
    }

    public Map<Integer, DungeonExplorerPlayerGrowConf> getDungeonExplorerPlayerGrowConfMap(){
        return playerGrowMap;
    }

    public List<DungeonExplorerRankingRewardConf> getDungeonExplorerRankingRewardConfList() {
        return rankingRewardConfList;
    }

    public Map<Long, DungeonExplorerShopConf> getDungeonExplorerShopConfMap() {
        return supplyShopConfMap;
    }

    public Map<Long, DungeonExplorerShopConf> getDungeonExplorerTitanShopMap() {
        return dungeonExplorerTitanShopMap;
    }

    public List<DungeonNineteenthCellConf> getNineteenthCellConfs() {
        return nineteenthCellConfs;
    }

    public Map<Integer, MapFixNodeConf> getExpeditionWarMapFixNodeConfigs() {
        return expeditionWarMapFixNodeConfigs;
    }

    public Map<Integer, ExpeditionBuffConf> getExpeditionBuffConfMap() {
        return expeditionBuffConfMap;
    }

    public Map<Integer, ExpeditionBuildScoreConf> getExpeditionBuildScoreConfMap() {
        return expeditionBuildScoreConfMap;
    }

    public List<ExpeditionWarRewardConf> getExpeditionRealmLoopRewardConfList() {
        return expeditionRealmLoopRewardConfList;
    }

    public List<ExpeditionWarRewardConf> getExpeditionUserBattleRewardConfList() {
        return expeditionUserBattleRewardConfList;
    }

    public List<ExpeditionWarRewardConf> getExpeditionAlliLoopRewardConfList() {
        return expeditionAlliLoopRewardConfList;
    }

    public Map<Integer, ExpeditionRealmScoreConf> getExpeditionRealmScoreConfMap() {
        return expeditionRealmScoreConfMap;
    }

    public List<ExpeditionWarRewardConf> getExpeditionUserSeasonRewardConfList() {
        return expeditionUserSeasonRewardConfList;
    }

    public List<ExpeditionWarRewardConf> getExpeditionRealmSeasonRewardConfList() {
        return expeditionRealmSeasonRewardConfList;
    }

    public ExpeditionBigMapParamsConf getExpeditionBigMapParamsConf() {
        return expeditionBigMapParamsConf;
    }

    public Map<Integer, ExpeditionSuitConf> getExpeditionSuitConfMap() {
        return expeditionSuitConfMap;
    }
    
    public Map<Integer, ExpeditionWarItemConf> getExpeditionItemConfMap() {
        return expeditionItemConfMap;
    }

    public List<ItemMojoConf> getItemMojoConfList() {
        return itemMojoConfList;
    }

    public LegendWarConstantConf getLegendWarConstantConf() {
        return legendWarConstantConf;
    }

    public void setLegendWarConstantConf(LegendWarConstantConf legendWarConstantConf) {
        this.legendWarConstantConf = legendWarConstantConf;
    }

    public List<ZombiePetGiftConf> getZombiePetGiftConfs() {
        return zombiePetGiftConfs;
    }

    public Map<Integer, List<ZombiePetSkillLevelConf>> getZombiePetSkillConfMap() {
        return zombiePetSkillConfMap;
    }

    public List<AllianceDailyBigBossRankConf> getAllianceDailyBigBossRankConfList() {
        return allianceDailyBigBossRankConfList;
    }

    public AllianceDailyBigBossDamageConf getAllianceDailyBigBossDamageConf() {
        return allianceDailyBigBossDamageConf;
    }

    public void setAllianceDailyBigBossDamageConf(AllianceDailyBigBossDamageConf conf) {
        this.allianceDailyBigBossDamageConf = conf;
    }

    public AllianceDailyBigBossConstantConf getAllianceDailyBigBossConstantConf() {
        return allianceDailyBigBossConstantConf;
    }

    public void setAllianceDailyBigBossConstantConf(AllianceDailyBigBossConstantConf allianceDailyBigBossConstantConf) {
        this.allianceDailyBigBossConstantConf = allianceDailyBigBossConstantConf;
    }

    public Map<Integer, TitanSkinConf> getTitanSkinConfMap() {
        return titanSkinConfMap;
    }

    public Map<Integer, TitanSkinStarConf> getTitanSkinStarConfMap() {
        return titanSkinStarConfMap;
    }

    public Map<Integer, TitanSkillStarConf> getTitanSkillStarConfMap() {
        return titanSkillStarConfMap;
    }

    public Map<Integer, TitanEquipPartsConf> getTitanEquipPartsConfMap() {
        return titanEquipPartsConfMap;
    }
    
    public Map<Integer, TitanEquipSkillsConf> getTitanEquipSkillsConfMap() {
        return titanEquipSkillsConfMap;
    }
    
    public List<EnergyConf> getEnergyConfList() {
        return energyConfList;
    }

    public List<PowerLevelConf> getPowerLevelConfs() {
        return powerLevelConfs;
    }

    public List<PowerTargetConf> getPowerTargetConfs() {
        return powerTargetConfs;
    }

    public Map<Integer, List<Integer>> getPowerBuildingConfMap() {
        return powerBuildingConfMap;
    }

    public List<PowerEquipConf> getPowerEquipConfs() {
        return powerEquipConfs;
    }

    public List<PowerTitanConf> getPowerTitanConfs() {
        return powerTitanConfs;
    }

    public List<PowerZombieConf> getPowerZombieConfs() {
        return powerZombieConfs;
    }

    public List<PowerHeroConf> getPowerHeroConfs() {
        return powerHeroConfs;
    }

    public List<PowerJumpConf> getPowerJumpConfs() {
        return powerJumpConfs;
    }

    public List<PowerFighterConf> getPowerFighterConfs() {
        return powerFighterConfs;
    }

    public PowerDivisorConf getPowerDivisorConf() {
        return powerDivisorConf;
    }
    
    public void setPowerDivisorConf(PowerDivisorConf powerDivisorConf) {
        this.powerDivisorConf = powerDivisorConf;
    }

    public Map<Integer, TeamRacingMapConf> getTeamRacingMapConfMap() {
        return teamRacingMapConfMap;
    }

    public Map<Integer, SafeCodeConf> getSafeCodeConfMap() {
        return safeCodeConfMap;
    }


    public Map<Integer, GvgItemConf> getGvgItemConfMap() {
        return gvgItemConfMap;
    }

    public List<GvgItemConf> getGvgItemConfs() {
        return Lists.newArrayList(gvgItemConfMap.values());
    }

    public Map<Integer, GvgInspireConf> getGvgInspireConfMap() {
        return gvgInspireConfMap;
    }

    public Map<Integer, GvgInspireCostConf> getGvgInspireCostConfMap() {
        return gvgInspireCostConfMap;
    }
    
    public Map<Integer, GvgKillPointsConf> getGvgKillPointsConfMap(){
    	return gvgKillPointsConfMap;
    }
    
    public Map<Integer, TKGVGInspireConf> getTKGVGInspireConfMap() {
        return tkGVGInspireConfMap;
    }
    
    public Map<Integer, TKGVGInspireCostConf> getTKGVGInspireCostConfMap() {
        return tkGVGInspireCostConfMap;
    }
    
    public Map<Integer, TKGVGBreakConf> getTKGVGBreakConfMap() {
        return tkGVGBreakConfMap;
    }
    
    public Map<Integer, TKItemConf> getTKItemConfMap() {
        return tkItemConfMap;
    }

    public List<TKItemConf> getTKItemConfs() {
        return Lists.newArrayList(tkItemConfMap.values());
    }

    public Map<Integer, TKKillPointsConf> getTKKillPointsConfMap(){
    	return tkKillPointsConfMap;
    }
    
    public MiniGameConf getMiniGameConf() {
        return miniGameConf;
    }

    public void setMiniGameConf(MiniGameConf miniConf) {
        this.miniGameConf = miniConf;
    }

    public List<NewMiniGameConf> getNewMiniGameConf() {
        return newMiniGameConf;
    }

    public UnrivaledGlobalConf getUnrivaledGlobalConf() {
        return unrivaledGlobalConf;
    }

    public void setUnrivaledGlobalConf(UnrivaledGlobalConf unrivaledGlobalConf) {
        this.unrivaledGlobalConf = unrivaledGlobalConf;
    }

    public Map<Integer, Map<Integer, UnrivaledGameTalentConf>> getUnrivaledGameTalentConfs() {
        return unrivaledGameTalentConfs;
    }

    public UnrivaledGameTalentConf getUnrivaledGameTalentConf(int id) {
        for (Entry<Integer, Map<Integer, UnrivaledGameTalentConf>> entry : unrivaledGameTalentConfs.entrySet()) {
            Map<Integer, UnrivaledGameTalentConf> map = entry.getValue();
            if (map.containsKey(id)) {
                return map.get(id);
            }
        }
        return null;
    }

    public NewMiniGameConf getNewMiniGameConf(int levelId) {
        List<NewMiniGameConf> newMiniGameConfs = getNewMiniGameConf();
        for (NewMiniGameConf gameConf : newMiniGameConfs) {
            if (gameConf.getLevelId() == levelId) {
                return gameConf;
            }
        }
        return null;
    }

    public List<NewMiniGameConf> getNewMiniGameThemeConf() {
        return getNewMiniGameConf().stream().filter(NewMiniGameConf::isTheme).collect(Collectors.toList());
    }

    public NewMiniGameConf getNewMiniGameThemeConf(int beforeLevelId) {
        // 根据条件获取关卡
        return getNewMiniGameThemeConf().stream()
                .filter(conf -> conf.getUnlock().stream()
                        .filter(unlockConf -> unlockConf.getType() == NewMiniGameUnlockType.finishBeforeLevel.id() && unlockConf.getParam() == beforeLevelId)
                        .findFirst().isPresent())
                .findFirst().orElse(null);
    }

    public List<NewMiniGameConf> getNewMiniGameEmergencyEvent() {
        return getNewMiniGameConf().stream().filter(e -> e.getType() == NewMiniGameLevelType.Quest.id()).collect(Collectors.toList());
    }
    
    public List<NewMiniGameConf> getNewMiniGameMonthlyActivityLevel() {
        return getNewMiniGameConf().stream().filter(e -> e.getType() == NewMiniGameLevelType.MonthlyActivity.id()).collect(Collectors.toList());
    }


    public Map<Integer, TKDiceConf> getTkDiceConfMap() {
		return tkDiceConfMap;
	}

	public Map<Integer, TKDiceBuffConf> getTkDiceBuffConfMap() {
		return tkDiceBuffConfMap;
	}
	
	public Map<Integer, List<DecorateDockConf>> getDecorateDockConf() {
	    return decoDockConf;
	}

    public Map<Integer, DecoratePatchConf> getDecoratePatchConfMap() {
        return decoratePatchConfMap;
    }
    
    public Map<Integer, AlliancePopularityLevelConf> getAlliancePopularityLevelConfMap() {
		return alliancePopularityLevelConfMap;
	}
    
    public List<AlliancePopularityRewardConf> getAlliancePopularityRewardConfs(){
    	return alliancePopularityRewardConfs;
    }
    
    public Map<Integer, AlliancePopularityEffectConf> getAlliancePopularityEffectConfMap() {
		return alliancePopularityEffectConfMap;
	}
    
    public Map<Integer, Integer> getAlliancePopularityEffectGidOrderByCount() {
        TreeMap<Integer, Integer> gidOrderMap = new TreeMap<>(Comparator.reverseOrder());
        for (AlliancePopularityEffectConf conf : this.alliancePopularityEffectConfMap.values()) {
            gidOrderMap.put(conf.getPickEffect().size(), conf.getGid());
        }
        return gidOrderMap;
    }

    public RoyalWarConstantConf getRoyalWarConstantConf() {
        return royalWarConstantConf;
    }

    public void setRoyalWarConstantConf(RoyalWarConstantConf royalWarConstantConf) {
        this.royalWarConstantConf = royalWarConstantConf;
    }

    public List<RoyalWarStageConf> getRoyalWarStageConfs() {
        return royalWarStageConfs;
    }

    public RoyalBigMapParamsConf getRoyalBigMapParamsConf() {
        return royalBigMapParamsConf;
    }

    public void setRoyalBigMapParamsConf(RoyalBigMapParamsConf royalBigMapParamsConf) {
        this.royalBigMapParamsConf = royalBigMapParamsConf;
    }

    public List<RoyalWarInspireCostConf> getRoyalWarInspireCostConfList() {
        return royalWarInspireCostConfList;
    }

    public Map<Integer, RoyalWarInspireConf> getRoyalWarInspireConfs() {
        return royalWarInspireConfs;
    }

    public Map<Integer, RoyalWarItemConf> getRoyalWarItemConfs() {
        return royalWarItemConfs;
    }
    
    public Map<Integer, List<RoyalWarAirdropConf>> getRoyalWarAirdropConfMap() {
		return royalWarAirdropConfMap;
	}

//    public Map<Integer, RoyalWarMapBuildingConf> getRoyalWarMapBuildingConfs() {
//        return royalWarMapBuildingConfs;
//    }

    public List<RoyalWarKillConf> getRoyalWarKillConfList() {
        return royalWarKillConfList;
    }

    public List<FighterLevelConf> getFighterLevelConfs() {
        return fighterLevelConfs;
    }
    public List<FighterAdvanceConf> getFighterAdvanceConfs() {
        return fighterAdvanceConfs;
    }
    public Map<Integer, FighterSkillConf> getFighterSkillConfs() {
        return fighterSkillConfs;
    }

    public Map<Integer, FighterSkinConf> getFighterSkinConfs() {
        return fighterSkinConfs;
    }

    public List<SpyLimitConf> getSpyLimitConfs() {
        return spyLimitConfs;
    }
    public SpyLimitConf getSpyLimitConf(int cityLevel) {
        for (SpyLimitConf spyLimitConf : getSpyLimitConfs()) {
            if (cityLevel == spyLimitConf.getCityLevel()) {
                return spyLimitConf;
            }
        }
        return null;
    }

    public List<PlayVideoConf> getPlayVideoConfs() {
        return playVideoConfs;
    }

    public Map<Integer, TrailMonsterConf> getTrailMonsterConfMap() {
        return trailMonsterConfMap;
    }

    public Map<Integer, TrailBuffConf> getTrailBuffConfMap() {
        return trailBuffConfMap;
    }

    public Map<Integer, TrailSoldierConf> getTrailSoldierConfMap() {
        return trailSoldierConfMap;
    }

    public Map<Integer, TrailHospitalConf> getTrailHospitalConfMap() {
        return trailHospitalConfMap;
    }

    public Map<Integer, List<TrailTitanConf>> getTrailTitanConfMap() {
        return trailTitanConfMap;
    }

    public TrailTitanConf getTrailTitanConf(int type, int id) {
        List<TrailTitanConf> lst = trailTitanConfMap.get(type);
        for (TrailTitanConf conf : lst) {
            if (conf.getId() == id) {
                return conf;
            }
        }
        return null;
    }

    public List<TrailWarplaneConf> getTrailWarplaneConfs() {
        return trailWarplaneConfs;
    }

    public TrailWarplaneConf getTrailWarplaneConf(int gid) {
        for (TrailWarplaneConf conf : trailWarplaneConfs) {
            if (conf.getId() == gid) {
                return conf;
            }
        }
        return null;
    }

    public TrailTitanConf getTitanConf(int gid) {
        Map<Integer, List<TrailTitanConf>> map = ConfigManager.getInstance().getTrailTitanConfMap();
        for (List<TrailTitanConf> confs : map.values()) {
            for (TrailTitanConf conf : confs) {
                if (conf.getId() == gid) {
                    return conf;
                }
            }
        }
        return null;
    }

    public Map<Integer, TrailRandomGrowConf> getTrailRandomGrowConfMap() {
        return trailRandomGrowConfMap;
    }

    public Map<Integer, TrailShopConf> getTrailShopConfMap() {
        return trailShopConfMap;
    }

    public Map<Integer, TrailBoxConf> getTrailBoxConfMap() {
        return trailBoxConfMap;
    }

    public Map<Integer, TrailItemConf> getTrailItemConfMap() {
        return trailItemConfMap;
    }

    public Map<Integer, TrailBuffGroupConf> getTrailBuffGroupConfMap() {
        return trailBuffGroupConfMap;
    }

    public Map<Integer, TrailRandomEventConf> getTrailRandomEventConfMap() {
        return trailRandomEventConfMap;
    }

    public Map<Integer, TrailRandomEventValueConf> getTrailRandomEventValueConfMap() {
        return trailRandomEventValueConfMap;
    }

    public Map<Integer, UnrivaledGameChallengeConf> getUnrivaledGameChallengeConfMap() {
        return unrivaledGameChallengeConfMap;
    }

    public List<UnrivaledGameChallengeConf> getUnrivaledGameChallengeConfs(int chapterId) {
        List<UnrivaledGameChallengeConf> lst = unrivaledGameChallengeConfMap.values().stream()
                .filter(conf -> conf.getChapterId() == chapterId)
                .collect(Collectors.toList());
        return lst;
    }

    public Map<Integer, UnrivaledGameChallengeGroupConf> getUnrivaledGameChallengeGroupConfMap() {
        return unrivaledGameChallengeGroupConfMap;
    }

    public Map<Integer, UnrivaledGameMonster> getUnrivaledGameMonsterConfMap() {
        return unrivaledGameMonsterConfMap;
    }

    public Map<Integer, UnrivaledGameDrop> getUnrivaledGameDropConfMap() {
        return unrivaledGameDropConfMap;
    }

    public Map<Integer, UnrivaledGameDropChallenge> getUnrivaledGameDropChallengeConfMap() {
        return unrivaledGameDropChallengeConfMap;
    }

    public Map<Integer, UnrivaledGameHero> getUnrivaledGameHeroConfMap() {
        return unrivaledGameHeroConfMap;
    }

    public Map<Integer, UnrivaledGameSkill> getUnrivaledGameSkillConfMap() {
        return unrivaledGameSkillConfMap;
    }

    public int getUnrivaledChallengeChapterLevelCount(int chapterId) {
        int count = 0;
        for (UnrivaledGameChallengeConf conf : unrivaledGameChallengeConfMap.values()) {
            if (conf.getChapterId() == chapterId) {
                count++;
            }
        }
        return count;
    }

    public Map<Long, SurvivalWarNodeConfig> getSurvivalWarNodeConfigIdMap() {
        return survivalWarNodeConfigIdMap;
    }

    public Map<String, SurvivalWarNodeConfig> getSurvivalWarNodeConfigCoordinateMap() {
        return survivalWarNodeConfigCoordinateMap;
    }

    public Map<Integer, SurvivalWarZoneConfig> getSurvivalWarZoneConfigIdMap() {
        return survivalWarZoneConfigIdMap;
    }

    public Map<String, SurvivalWarZoneConfig> getSurvivalWarZoneConfigCoordinateMap() {
        return survivalWarZoneConfigCoordinateMap;
    }
    
    public SurvivalWarConstantConf getSurvivalWarConstantConf() {
        return survivalWarConstantConf;
    }
    
    public void setSurvivalWarConstantConf(SurvivalWarConstantConf conf) {
        survivalWarConstantConf = conf;
    }

    public Map<Integer, SurvivalWarNodeLevelConfig> getSurvivalWarNodeLevelConfigMap() {
        return survivalWarNodeLevelConfigMap;
    }

    public Map<Integer, UnrivaledEmergencyEventAccumulateConf> getUnrivaledEmergencyEventAccumulateConfMap() {
        return unrivaledEmergencyEventAccumulateConfMap;
    }

    public Map<Integer, SurvivalWarMonsterConfig> getSurvivalWarMonsterConfigMap() {
        return survivalWarMonsterConfigMap;
    }

    public Map<Integer, SurvivalWarStageConfig> getSurvivalWarStageConfigMap() {
        return survivalWarStageConfigMap;
    }
    
    public Map<Integer, SurvivalWarKillConf> getSurvivalWarKillConfMap() {
        return survivalWarKillConfMap;
    }
    
    public Map<Integer, SurvivalWarAlliLadderScoreConf> getSurvivalWarAlliLadderScoreConfMap() {
        return survivalWarAlliLadderScoreMap;
    }

    public Map<Integer, SurvivalWarAlliRewardConf> getSurvivalWarAlliRewardConfMap() {
        return survivalWarAlliRewardConfMap;
    }

    public List<SurvivalWarAlliRewardConf> getSurvivalWarAlliRewardConfs() {
        return Collections.unmodifiableList(Lists.newArrayList(this.survivalWarAlliRewardConfMap.values()));
    }

    public List<SurvivalWarUserLadderScoreConf> getSurvivalWarUserLadderScoreConfs() {
        return survivalWarUserLadderScoreConfs;
    }

    public List<SurvivalWarUserRewardConf> getSurvivalWarUserRewardConfs() {
        return survivalWarUserRewardConfs;
    }

    public Map<Integer, List<SurvivalWarAirdropConf>> getSurvivalWarAirdropConfMap() {
        return survivalWarAirdropConfMap;
    }

    public Map<Integer, SurvivalWarInspireConf> getSurvivalWarInspireConfMap() {
        return survivalWarInspireConfMap;
    }
    
    public Map<Integer, SurvivalWarMatchRoundConf> getSurvivalWarMatchRoundConfMap(){
    	return survivalWarMatchRoundConfMap;
    }

    public Map<Integer, SurvivalWarInspireCostConf> getSurvivalWarInspireCostConfMap() {
        return survivalWarInspireCostConfMap;
    }

    public Map<Long, List<SurvivalWarStageRewardConf>> getSurvivalWarStageRewardConfMap() {
        return survivalWarStageRewardConfMap;
    }

    public List<SurvivalWarStageRewardConf> getSurvivalWarStageRewardConf(long score) {
        return survivalWarStageRewardConfMap.get(score);
    }

    public Map<Integer, SurvivalWarPayStageRewardConf> getSurvivalWarPayStageRewardConfMap() {
        return survivalWarPayStageRewardConfMap;
    }

    public SurvivalWarPayStageRewardConf getSurvivalWarPayStageRewardConf(int stage) {
        return survivalWarPayStageRewardConfMap.get(stage);
    }

    public boolean checkSWPayStageRewardUnlock(int stage, int score) {
        SurvivalWarPayStageRewardConf conf = getSurvivalWarPayStageRewardConf(stage);
        boolean unlock = score >= conf.getScore();
        if (unlock && conf.getLock() > 0) {
            unlock = checkSWPayStageRewardUnlock(conf.getLock(), score);
        }
        return unlock;
    }

    public List<SurvivalWarPayStageRewardConf> getSurvivalWarPayStageRewardConfs() {
        return Collections.unmodifiableList(Lists.newArrayList(this.survivalWarPayStageRewardConfMap.values()));
    }

    public Map<Integer, SurvivalWarItemConf> getSurvivalWarItemConfMap() {
        return survivalWarItemConfMap;
    }

    public Map<Integer, SurvivalWarAlliLadderScoreConf> getSurvivalWarAlliLadderScoreMap() {
        return survivalWarAlliLadderScoreMap;
    }
    
    public Map<Long, SurvivalWarDomainNodeConfig> getSurvivalWarDomainNodeConfigMap() {
		return survivalWarDomainNodeConfigMap;
	}

    public Map<Integer, UnrivaledMonthlyEnhanceLevelConf> getUnrivaledMonthlyEnhanceLevelConfMap() {
        return unrivaledMonthlyEnhanceLevelConfMap;
    }

    public List<UnrivaledMonthlyEnhanceConf> getUnrivaledMonthlyEnhanceConfList() {
        return unrivaledMonthlyEnhanceConfList;
    }

    public Map<Integer, UnrivaledMonthlyItemConf> getUnrivaledMonthlyItemConf() {
        return unrivaledMonthlyItemConf;
    }

    public void init() throws Exception {
        instance = this;
        ConstantConfig.loadSystemConf();
        XMLConfigLoader.load();
        AlliBattleMapConfigLoader.load();
        loadOfficial13885TutorialAndStageTaskConfs();
        buildConfMessage();
        LandBlockConfManager.instance.init();
        HeroConfManager.instance.init();
    }

    public Conf getConf() {
        return conf;
    }

    private void buildConfMessage() {
        conf = new Conf();
        conf.setVersion(ConstantConfig.config_version);
        conf.getBuildingConfs().addAll(buildingConfMap.values());
        conf.getBuildingOpenCheckConfs().addAll(buildingOpenCheckConfMap.values());
        conf.getWarriorConfs().addAll(warriorConfMap.values());
        conf.getWarriorAddSkillConfs().addAll(warriorAddSkillConfMap.values());
        conf.getMapBuildingConfs().addAll(mapBuildingConfList);

        conf.getAcademyTechConfs().addAll(academyTechConfMap.values());
        conf.getVehicleTechConfs().addAll(vehicleTechConfMap.values());
        conf.getItemConfs().addAll(itemConfMap.values());
        conf.getUserTaskConfs().addAll(userTaskConfMap.values());
        conf.getEquipConfs().addAll(equipConfMap.values());
        conf.getZombiePetConfs().addAll(zombiePetConfMap.values());
        conf.getEquipSynthesisConfs().addAll(equipSynthesisConfMap.values());
        conf.getUserLevelConfs().addAll(userLevelConfMap.values());
        conf.getNewFunctionConfs().addAll(newFunctionConfMap.values());
        conf.getUserTechConfs().addAll(userTechConfMap.values());
        conf.getAllianceTechConfs().addAll(allianceTechConfMap.values());

        conf.setBigMapParamsConf(bigMapParamsConf);
        conf.setGlobalConf(GlobalConf.instance);
        conf.getWarriorFormationConfs().addAll(warriorFormationConfMap.values());
        conf.getTutorialConfs().addAll(tutorialConfMap.values());
        conf.getTutorialConfs1().addAll(tutorialConfMap1.values());
        conf.getTutorialConfs2().addAll(tutorialConfMap2.values());
        conf.getTutorialConfs3().addAll(tutorialConfMap3.values());
        conf.getTutorialConfs4().addAll(tutorialConfMap4.values());
        conf.getTutorialShowConfs().addAll(tutorialShowConfMap.values());
        conf.getVipConfs().addAll(vipConfMap.values());
        conf.getTickers().addAll(tickerConfMap.values());
        conf.getDailyTaskConfs().addAll(dailyTaskConfMap.values());
        conf.getDailyTaskScoreConfs().addAll(dailyTaskScoreConfMap.values());
        conf.getUserSkillConfs().addAll(this.userSkillConfMap.values());
        conf.getWorshipAllianceConfs().addAll(this.worshipAllianceConfMap.values());
        conf.getKingdomMemberConfs().addAll(this.kingdomMemberConfMap.values());
        conf.getKingdomPackageConfs().addAll(this.kingdomPackageConfMap.values());
        conf.getViceCityConfs().addAll(this.viceCityPackageConfMap.values());
        conf.getCityMemberConfs().addAll(this.cityMemberConfMap.values());
        conf.getInviteConfs().addAll(this.inviteConfMap.values());
        conf.getAllianceRankConfs().addAll(this.allianceRankConfMap.values());
        conf.getMaterialConfs().addAll(Lists.newArrayList(this.materialConfMap.keySet()));
        conf.getMilitaryRankConfs().addAll(Lists.newArrayList(this.crossMilitaryRankConfMap.values()));
        conf.getAllianceRaidBaseConfs().addAll(Lists.newArrayList(this.allianceRaidBaseConfMap.values()));
        conf.getAllianceRaidTroopConfs().addAll(Lists.newArrayList(this.allianceRaidTroopConfMap.values()));
        conf.getAllianceRaidEffectConfs().addAll(Lists.newArrayList(this.allianceRaidEffectConfMap.values()));
        conf.getAllianceHieronSkillConfs().addAll(this.allianceSkillConfMap.values());
        conf.getRandomTask().addAll(this.randomTaskMap.values());
        conf.getRandomTaskExtReward().addAll(this.randomTaskExtRewardMap.values());
        conf.setPetConfs(new PetConfs());
        conf.getBadgeConfs().addAll(badgeConfList);
        conf.getPveConfs().addAll(this.pveConfMap.values());
        conf.getShopinResConfs().addAll(this.shopinResConfMap.values());
        conf.getBlockConfs().addAll(this.blockConfs.values());
        conf.getBlockCheckPointConfs().addAll(this.blockCheckPointConfs.values());
        conf.getHeroConfs().addAll(this.heroConfMap.values());
        conf.getHeroSkinConfs().addAll(this.heroSkinConfs.values());
        conf.getHeroSkillConfs().addAll(this.heroSkillConfMap.values());
        conf.getHeroActiveSkillConfs().addAll(this.heroActiveSkillConfMap.values());
        conf.getHeroLevelCostConfs().addAll(this.heroLevelCostConfs);
        conf.getHeroSkillLevelCostConfs().addAll(this.heroSkillLevelCostConfs);
        conf.getHeroSuperAttributeConfs().addAll(this.heroSuperAttributeConfMap.values());
        conf.getHeroSuperAttributeExpConfs().addAll(this.heroSuperAttributeExpConfs);
        conf.getProsperConfs().addAll(this.prosperConfs);
        conf.getSpellBuffConfs().addAll(this.spellBuffConfMap.values());
        conf.getActiveSpellConfs().addAll(this.activeSpellConfMap.values());
        conf.getPassiveSpellConfs().addAll(this.passiveSpellConfMap.values());
        conf.getWorldStageConfs().addAll(this.worldStageConfs);
        conf.getMapZoneConfs().addAll(this.mapZoneConfs);
        conf.getWorldMissionConfs().addAll(this.worldMissionConfMap.values());
        conf.getDefenceTowerConfs().addAll(this.defenceTowerConfMap.values());
        conf.getDefenceTowerSpellConfs().addAll(this.defenceTowerSpellConfMap.values());
        conf.getRemKillBaseConfs().addAll(this.remKillBaseConfMap.values());
        conf.getSameGidConfs().addAll(this.sameGidConfMap.values());
        conf.getHighEnergeOreFarmConfs().addAll(this.highEnergeOreFarmList);
        conf.getDiligenceConfs().addAll(this.diligenceConfMap.values());
        conf.getPacksGiftConfs().addAll(this.packsGiftConfMap.values());
        conf.getEffectOrderConfs().addAll(this.effectOrderConfMap.values());
        conf.getWorldBossLevelCofns().addAll(this.worldBossLevelConfs);
        conf.getWorldBossRankRewardConfs().addAll(this.getWorldBossRankRewardConfs());
        conf.getWorldBossNewRankRewardConfs().addAll(this.getWorldBossNewRankRewardConfs());
        conf.getWarriorUpgradeConfs().addAll(this.warriorUpgradeConfMap.values());
        conf.getGameHelpConfs().addAll(this.gameHelpConfs);
        conf.getSummonMonsterLevelConf().addAll(this.summonMonsterLevelConfMap.values());
        conf.getAllianceDailyBossConf().addAll(this.allianceDailyBossConfs);
        conf.getDiamondConfs().addAll(this.diamondConfMap.values());
        for (List<TowerConf> confList : this.towerConfMap.values()) {
            conf.getTowerConfs().addAll(confList);
        }
        conf.getTowerDefenceLevelConfs().addAll(this.towerDefenceLevelConfMap.values());
        conf.getTowerDefenceMonsterConfs().addAll(this.towerDefenceMonsterConfMap.values());
        conf.getTowerDefencePowerConfs().addAll(this.towerDefencePowerConfs);
        conf.getEndlessShopConfs().addAll(this.endlessShopConfMap.values());
        for (List<TowerDefenceItemConf> itemConfs : this.towerDefenceItemConfMap.values()) {
            conf.getTowerDefenceItemConfs().addAll(itemConfs);
        }
        conf.getTowerDefenceWeekRankConfs().addAll(this.towerDefenceWeekRankConfs);

        //conf.getZombieTechConfs().addAll(zombieTechConfMap.values());
        conf.getZombieTechConfs().addAll(zombieGeneConfMap.values());

        conf.getInCityTDMonsterConfs().addAll(inCityTDMonsterConfMap.values());
        conf.getInCityTDWeaponConfs().addAll(inCityTDWeaponConfMap.values());
        conf.getInCityTDStageConfs().addAll(inCityTDStageConfMap.values());

        conf.getInCityWarActivityMonsterConfs().addAll(inCityWarActivityMonsterConfMap.values());
        conf.getInCityWarActivityStageConfs().addAll(inCityWarActivityStageConfMap.values());
        conf.getInCityWarActivityWeaponConfs().addAll(inCityWarActivityWeaponConfs);
        conf.getInCityWarActivityWeaponLevelConfs().addAll(inCityWarActivityWeaponLevelConfs);
        conf.getInCityWarActivityWeaponSkillConfs().addAll(inCityWarActivityWeaponSkillConfs);
        conf.getInCityWarActivityCpuLevels().addAll(inCityWarActivityCupLevelConfMap.values());
        conf.getInCityWarActivityEnhanceChips().addAll(inCityWarActivityEnhanceChipConfMap.values());
        conf.getStageLevels().addAll(incityWarActityEtNeedPoints);

        conf.getZombiePetPlayConfs().addAll(this.zombiePetPlayConfs);
        conf.getZombiePetPlotConfs().addAll(this.zombiePetPlotConfs);
        conf.getZombiePetHiConfs().addAll(this.zombiePetHiConfs);
        conf.getZombiePetQuestionConfs().addAll(this.zombiePetQuestionConfs);
        conf.getZombiePetCollectConfs().addAll(this.zombiePetCollectConfs.values());
        conf.getZombieSoliderSkillConfs().addAll(this.zombieSoliderSkillConfs);
        conf.getComebackGameRewardConfs().addAll(this.comebackGameRewardConfMap.values());

        conf.setLegendBigMapParamsConf(this.legendBigMapParamsConf);
        conf.setLegendWarConstantConf(this.legendWarConstantConf);

        //地牢探索配置加载
        conf.getDungeonExplorerItemConfList().addAll(this.getDungeonExplorerItemConfMap().values());
        conf.getDungeonExplorerBuffConfList().addAll(this.getDungeonExplorerBuffConfMap().values());
        conf.getDungeonExplorerRankingRewardList().addAll(this.getDungeonExplorerRankingRewardConfList());
        conf.setDungeonCureArmyCostMojo(GlobalConf.instance.getDungeonCureGold());
        conf.setDungeonZombiesRate(GlobalConf.instance.getDungeonZombiesRate());
        conf.setDungeonClearOutCost(GlobalConf.instance.getDungeonClearCost());
        conf.getStagePlotConfs().addAll(this.stagePlotConfMap.values());
        conf.getStageTaskConfs().addAll(this.stageTaskConfMap0.values());
        conf.getStageTaskConfs1().addAll(this.stageTaskConfMap1.values());
        conf.getAllianceStageTaskConfs().addAll(this.getAllianceStageTaskConfMap().values());

        conf.setExpeditionBigMapParamsConf(this.expeditionBigMapParamsConf);
        conf.getZombiePetGiftConfs().addAll(this.getZombiePetGiftConfs());
        for (Entry<Integer, List<ZombiePetSkillLevelConf>> entry : this.zombiePetSkillConfMap.entrySet()) {
            conf.getZombiePetSkillLevelConfs().addAll(entry.getValue());
        }
        conf.setTitanConfs(new TitanConfs());
        conf.getTitanSkinConfs().addAll(titanSkinConfMap.values());
        conf.getTitanSkinStarConfs().addAll(titanSkinStarConfMap.values());
        conf.getTitanSkillStarConfs().addAll(titanSkillStarConfMap.values());
        conf.getTitanEquipPartsConfs().addAll(titanEquipPartsConfMap.values());
        conf.getTitanEquipSkillsConfs().addAll(titanEquipSkillsConfMap.values());
        List<ActivityScorePoint> stWarKillScores = new ArrayList<>();
        for (Entry<Integer, Integer> entry : this.stWarKillScore.entrySet()) {
            ActivityScorePoint point = new ActivityScorePoint();
            point.level = entry.getKey();
            point.score = entry.getValue();
            stWarKillScores.add(point);
        }
        conf.setStWarKillScores(stWarKillScores);
        conf.getEnergyConfs().addAll(energyConfList);

        conf.getArmamentAchievementConfs().addAll(armamentAchievementConfMap.values());
        conf.getArmamentBoxCertainConfs().addAll(armamentBoxCertainConfList);
        conf.getArmamentBoxConfs().addAll(armamentBoxConfMap.values());
        conf.getArmamentDetailsConfs().addAll(armamentDetailsConfMap.values());
        conf.getArmamentSkillConfs().addAll(armamentSkillConfMap.values());

        conf.getPowerLevelConfs().addAll(powerLevelConfs);
        conf.getPowerTargetConfs().addAll(powerTargetConfs);
        conf.setPowerBuildingConfMap(powerBuildingConfMap);
        conf.getPowerEquipConfs().addAll(powerEquipConfs);
        conf.getPowerTitanConfs().addAll(powerTitanConfs);
        conf.getPowerZombieConfs().addAll(powerZombieConfs);
        conf.getPowerHeroConfs().addAll(powerHeroConfs);
        conf.getPowerJumpConfs().addAll(powerJumpConfs);
        conf.getPowerFighterConfs().addAll(powerFighterConfs);
        conf.setPowerDivisorConf(powerDivisorConf);
        conf.getGvgItemConfs().addAll(gvgItemConfMap.values());
        conf.getEmojiConfs().addAll(emojiConfs);
        conf.getDecoConfs().addAll(decoConfs.values());
        conf.getDecoBlockConfs().addAll(decoBlockConfs);
        conf.getDecoAccessConfList().addAll(decoAccessConfMap.values());
        conf.getTKItemConfs().addAll(tkItemConfMap.values());
        conf.getTkDiceConfs().addAll(tkDiceConfMap.values());
        conf.getTKDiceBuffConfs().addAll(tkDiceBuffConfMap.values());
        for (List<DecorateDockConf> v : decoDockConf.values()) {
            conf.getDecorateDockConfs().addAll(v);
        }
        conf.getDecoratePatchConfs().addAll(decoratePatchConfMap.values());
        conf.getAlliancePopularityLevelConfs().addAll(alliancePopularityLevelConfMap.values());
        conf.getAlliancePopularityRewardConfs().addAll(alliancePopularityRewardConfs);
        conf.getAlliancePopularityEffectConfs().addAll(alliancePopularityEffectConfMap.values());
        // 吃鸡
        conf.getRoyalWarStageConfs().addAll(royalWarStageConfs);
        conf.setRoyalBigMapParamsConf(royalBigMapParamsConf);
        conf.setRoyalWarConstantConf(royalWarConstantConf);
        conf.getRoyalWarInspireCostConfs().addAll(royalWarInspireCostConfList);
        conf.getRoyalWarInspireConfs().addAll(royalWarInspireConfs.values());
        conf.getRoyalWarItemConfs().addAll(royalWarItemConfs.values());
        for(List<RoyalWarAirdropConf> rwAirdropConfs : royalWarAirdropConfMap.values()) {
        	conf.getRoyalWarAirdropConfs().addAll(rwAirdropConfs);
        }
        conf.setFighterConfs(new FighterConfs());
        conf.getPlayVideoConfs().addAll(playVideoConfs);
        conf.getTrailItemConfs().addAll(trailItemConfMap.values());
        for (List<TrailTitanConf> trailTitanConfs : trailTitanConfMap.values()) {
            conf.getTrailTitanConfs().addAll(trailTitanConfs);
        }
        conf.getTrailWarplaneConfs().addAll(trailWarplaneConfs);
        conf.getTrailBuffGroupConfs().addAll(trailBuffGroupConfMap.values());
        for (Map<Integer, UnrivaledGameTalentConf> talentConfMap : unrivaledGameTalentConfs.values()) {
            conf.getUnrivaledGameTalentConfs().addAll(talentConfMap.values());
        }
        conf.getSeaBuyConf2Lists().addAll(seaBuyConfMap2.values());
        // 地格争夺战
        conf.setSurvivalWarConstantConf(survivalWarConstantConf);
        conf.getSurvivalWarNodeLevelConfigs().addAll(survivalWarNodeLevelConfigMap.values());
        conf.getSurvivalWarItemConfs().addAll(survivalWarItemConfMap.values());
        conf.getSurvivalWarAlliLadderScoreConfs().addAll(survivalWarAlliLadderScoreMap.values());
        conf.getSurvivalWarUserLadderScoreConfs().addAll(survivalWarUserLadderScoreConfs);
        conf.getSurvivalWarNodeConfigs().addAll(survivalWarNodeConfigIdMap.values());
        for(List<SurvivalWarAirdropConf> swAirdropConfs : survivalWarAirdropConfMap.values()) {
        	conf.getSurvivalWarAirdropConfs().addAll(swAirdropConfs);
        }
        List<SurvivalWarInspireCostConf> sortedSwInspireCosts = Lists.newArrayList(survivalWarInspireCostConfMap.values());
        sortedSwInspireCosts.sort(java.util.Comparator.comparingInt(SurvivalWarInspireCostConf::getTimes));
        conf.getSurvivalWarInspireCostConfs().addAll(sortedSwInspireCosts);
        conf.getSurvivalWarInspireConfs().addAll(survivalWarInspireConfMap.values());
        conf.getSurvivalWarKillConfs().addAll(survivalWarKillConfMap.values());
        conf.getSurvivalWarStageConfigs().addAll(survivalWarStageConfigMap.values());
        conf.getSurvivalWarAlliRewardConfs().addAll(survivalWarAlliRewardConfMap.values());
        conf.getUnrivaledMonthlyEnhanceLevelConfList().addAll(unrivaledMonthlyEnhanceLevelConfMap.values());
        conf.getUnrivaledMonthlyEnhanceConf().addAll(unrivaledMonthlyEnhanceConfList);
        conf.getUnrivaledMonthlyItemConf().addAll(unrivaledMonthlyItemConf.values());
        
        conf.getExpeditionWarItemConfs().addAll(expeditionItemConfMap.values());
        conf.getTimeLimitTaskConfs().addAll(com.camelgames.doomsdayserver.gameplay13885.TimeLimitTaskService.instance.getTaskConfs());
        conf.getTimeLimitTaskGroupConfs().addAll(com.camelgames.doomsdayserver.gameplay13885.TimeLimitTaskService.instance.getGroupConfs());
        conf.getHeroEquipLevelConfs().putAll(com.camelgames.doomsdayserver.gameplay13885.HeroEquipmentService.instance.getEquipLevelConfMap());
        conf.getHeroEquipMasteryLevelConfs().putAll(com.camelgames.doomsdayserver.gameplay13885.HeroEquipmentService.instance.getMasteryLevelConfMap());
        conf.getCityGuardColorConfs().putAll(com.camelgames.doomsdayserver.gameplay13885.ForeverGuardianService.instance.getCityGuardColorConfs());
        conf.getCityGuardLevelConfs().putAll(com.camelgames.doomsdayserver.gameplay13885.ForeverGuardianService.instance.getCityGuardLevelConfs());
        conf.getForeverCitySkillConfs().addAll(com.camelgames.doomsdayserver.gameplay13885.ForeverGuardianService.instance.getForeverCitySkillConfs());
        conf.getZombiePetPotentialConfs().addAll(com.camelgames.doomsdayserver.gameplay13885.ForeverGuardianService.instance.getZombiePetPotentialConfs());
        conf.getZombiePetBattleSkillConfs().addAll(com.camelgames.doomsdayserver.gameplay13885.ForeverGuardianService.instance.getZombiePetBattleSkillConfs());
        conf.setZombiePetParamConf(com.camelgames.doomsdayserver.gameplay13885.ForeverGuardianService.instance.getZombiePetParamConf());
        // Phase 5 Wave 5.1: 联盟对决 (3085) + 远古大陆狂欢 (3071) 静态配置
        conf.getAllianceDuelThemes().addAll(com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.instance.getAllianceDuelThemeConfs());
        conf.getAllianceDuelTasks().addAll(com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.instance.getAllianceDuelTaskConfs());
        conf.getAllianceDuelWeekRewards().addAll(com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.instance.getAllianceDuelWeekRewardConfs());
        conf.getAllianceDuelRankRewards().addAll(com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.instance.getAllianceDuelRankRewardConfs());
        conf.setAllianceDuelConst(com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.instance.getAllianceDuelConstConf());
        conf.getAncientWoundRewards().addAll(com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.instance.getAncientWoundRewardConfs());
        conf.setAncientConstant(com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.instance.getAncientConstantConf());
        // Phase 5 Wave 5.2: 领主争霸 (3077) + 联盟争霸赛 (3095) 静态配置
        conf.setLordWarConf(com.camelgames.doomsdayserver.gameplay13885.Batch6Wave52Service.instance.getLordWarConf());
        conf.setLeagueWarConf(com.camelgames.doomsdayserver.gameplay13885.Batch6Wave52Service.instance.getLeagueWarConf());
        // Phase 5 Wave 5.3: 世界对决 (3087) + 阵营对抗 (3075) + 绝境战场 (3094) 静态配置
        conf.setDuelWarConf(com.camelgames.doomsdayserver.gameplay13885.Batch6Wave53AService.instance.getDuelWarConf());
        conf.setCampWarConstantConf(com.camelgames.doomsdayserver.gameplay13885.Batch6Wave53AService.instance.getCampWarConstantConf());
        conf.getCampWarNodeConfs().addAll(com.camelgames.doomsdayserver.gameplay13885.Batch6Wave53AService.instance.getCampWarNodeConfs());
        conf.getCampWarConnectConfs().addAll(com.camelgames.doomsdayserver.gameplay13885.Batch6Wave53AService.instance.getCampWarConnectConfs());
        conf.getCampWarPeerageConfs().addAll(com.camelgames.doomsdayserver.gameplay13885.Batch6Wave53AService.instance.getCampWarPeerageConfs());
        conf.getCampWarKillPointConfs().addAll(com.camelgames.doomsdayserver.gameplay13885.Batch6Wave53AService.instance.getCampWarKillPointConfs());
        conf.getCampWarItemConfs().addAll(com.camelgames.doomsdayserver.gameplay13885.Batch6Wave53AService.instance.getCampWarItemConfs());
        conf.getCampWarInspireConfs().addAll(com.camelgames.doomsdayserver.gameplay13885.Batch6Wave53AService.instance.getCampWarInspireConfs());
        conf.getCampWarBpTaskConfs().addAll(com.camelgames.doomsdayserver.gameplay13885.Batch6Wave53AService.instance.getCampWarBpTaskConfs());
        conf.getCampWarNodeLevelConfs().addAll(com.camelgames.doomsdayserver.gameplay13885.Batch6Wave53AService.instance.getCampWarNodeLevelConfs());
        conf.getCampWarBattleStageConfs().addAll(com.camelgames.doomsdayserver.gameplay13885.Batch6Wave53AService.instance.getCampWarBattleStageConfs());
        conf.setMatchWarConf(com.camelgames.doomsdayserver.gameplay13885.Batch6Wave53BService.instance.getMatchWarConf());
        // Phase 2: 每日礼包里程碑静态配置 (gift_pack_m_c)
        conf.getPackageMsConfs().addAll(com.camelgames.doomsdayserver.gameplay13885.Phase2SocialAndCityService.instance.getPackageMilestoneConfs());
        // Phase 3: 远征试炼静态配置 (ets_global / ets_levels / ets_monster / ets_regions / ets_shop / ets_target)
        conf.setEtsGlobalConf(com.camelgames.doomsdayserver.gameplay13885.Phase3GameplayService.instance.getETrialsGlobalConf());
        conf.getEtsLevelConfs().addAll(com.camelgames.doomsdayserver.gameplay13885.Phase3GameplayService.instance.getETrialsLevelConfs());
        conf.getEtsMonsterConfs().addAll(com.camelgames.doomsdayserver.gameplay13885.Phase3GameplayService.instance.getETrialsMonsterConfs());
        conf.getEtsRegionConfs().addAll(com.camelgames.doomsdayserver.gameplay13885.Phase3GameplayService.instance.getETrialsRegionConfs());
        conf.getEtsShopConfs().addAll(com.camelgames.doomsdayserver.gameplay13885.Phase3GameplayService.instance.getETrialsShopConfs());
        conf.getEtsTargetConfs().addAll(com.camelgames.doomsdayserver.gameplay13885.Phase3GameplayService.instance.getETrialsTargetConfs());
        // Phase 4: 世界Boss伤害里程碑静态配置 (wrd_bs_q_m_c / wrd_bs_i_m_c)
        conf.getWorldBossQueenMilestoneConfs().addAll(com.camelgames.doomsdayserver.gameplay13885.Phase4ActivityService.instance.getWorldBossQueenMilestoneConfs());
        conf.getWorldBossIronMilestoneConfs().addAll(com.camelgames.doomsdayserver.gameplay13885.Phase4ActivityService.instance.getWorldBossIronMilestoneConfs());
        // Phase 5: Uncharted 2.0 / TLOUS / TLOZ / TLOUSUncharted / TowerDefence 2.0 静态配置
        conf.getBlockConfs1().addAll(this.landBlockConfs1.isEmpty() ? conf.getBlockConfs() : this.landBlockConfs1);
        conf.getStageTaskConfs2().addAll(this.stageTaskConfMap2.isEmpty() ? this.stageTaskConfMap0.values() : this.stageTaskConfMap2.values());
        conf.getStageTaskConfs3().addAll(this.stageTaskConfMap3.isEmpty() ? this.stageTaskConfMap1.values() : this.stageTaskConfMap3.values());
        conf.getStageTaskConfs4().addAll(this.stageTaskConfMap4.isEmpty() ? this.stageTaskConfMap1.values() : this.stageTaskConfMap4.values());
        conf.getStageTaskConfs5().addAll(this.stageTaskConfMap5.isEmpty() ? this.stageTaskConfMap1.values() : this.stageTaskConfMap5.values());
        conf.getTlousUIOpenConfsC().addAll(
                com.camelgames.doomsdayserver.gameplay13885.Phase5MinigameService.instance.getTlousUIOpenConfs("m_u_o_c.json"));
        conf.getTlousUIOpenConfsD().addAll(
                com.camelgames.doomsdayserver.gameplay13885.Phase5MinigameService.instance.getTlousUIOpenConfs("m_u_o_c_1.json"));
        conf.getTlousUIOpenConfsF().addAll(
                com.camelgames.doomsdayserver.gameplay13885.Phase5MinigameService.instance.getTlousUIOpenConfs("m_u_o_c_2.json"));
        conf.getTlousUIOpenConfsH().addAll(
                com.camelgames.doomsdayserver.gameplay13885.Phase5MinigameService.instance.getTlousUIOpenConfs("m_u_o_c_3.json"));
        conf.getTlousUnchartedLevelConfs().addAll(
                com.camelgames.doomsdayserver.gameplay13885.Phase5MinigameService.instance.getTlousUnchartedLevelConfs(false));
        conf.getBlockTlousUnchartedLevelConfs().addAll(
                com.camelgames.doomsdayserver.gameplay13885.Phase5MinigameService.instance.getTlousUnchartedLevelConfs(true));
        conf.setTdArenaConst(com.camelgames.doomsdayserver.gameplay13885.Phase5MinigameService.instance.getTdArenaConst());
        conf.getTowerConfs2().addAll(
                com.camelgames.doomsdayserver.gameplay13885.Phase5MinigameService.instance.buildTdTower2Confs(conf.getTowerConfs()));
        conf.getTdTower2SkinMap().addAll(
                com.camelgames.doomsdayserver.gameplay13885.Phase5MinigameService.instance.getTdTower2SkinMap());
    }

    public void reload() throws Exception {
        long begin = Time.nowLong();
        clearAllConfig();
        com.camelgames.doomsdayserver.gameplay13885.HeroEquipmentService.instance.reloadConfs();
        com.camelgames.doomsdayserver.gameplay13885.Phase5MinigameService.instance.clearStaticConfCaches();
        init();
        long end = Time.nowLong();
        LoggerService.debug("ConfigManager.reload " + end + " use " + (end - begin) + "ms");
    }

    public void clearAllConfig() {
        buildingConfMap.clear();
        buildingOpenCheckConfMap.clear();
        allianceBuildingConfMap.clear();
        warriorConfMap.clear();
        warriorAddSkillConfMap.clear();
        bigMapParamsConf = new BigMapParamsConf();
        mapBuildingConfMap.clear();
        mapBuildingConfList.clear();
        conf = new Conf();
        academyTechConfMap.clear();
        battleSceneConfMap.clear();
        farmPointConfMap.clear();
        passiveSpellConfMap.clear();
        itemConfMap.clear();
        userTaskConfMap.clear();
        equipConfMap.clear();
        equipSynthesisConfMap.clear();
        userLevelConfMap.clear();
        newFunctionConfMap.clear();
        materialConfMap.clear();
        userTechConfMap.clear();
        npcConfigs.clear();
        allianceTechConfMap.clear();
        allianceStoreConfMap.clear();
        warriorFormationConfMap.clear();
        mapFixNodeConfigs.clear();
        tutorialConfMap.clear();
        tutorialConfMap1.clear();
        tutorialConfMap2.clear();
        tutorialConfMap3.clear();
        tutorialConfMap4.clear();
        landBlockConfs1.clear();
        stageTaskConfMap2.clear();
        stageTaskTypetoMap2.clear();
        stageTaskConfMap3.clear();
        stageTaskTypetoMap3.clear();
        stageTaskConfMap4.clear();
        stageTaskTypetoMap4.clear();
        stageTaskConfMap5.clear();
        stageTaskTypetoMap5.clear();
        tutorialShowConfMap.clear();
        tutorialTaskConfMap.clear();
        vipConfMap.clear();
        vipXpConfMap.clear();
        troopIntervalConfMap.clear();
        resourceIntervalConfMap.clear();
        onlineRewardConfMap.clear();
        offlineTextConfMap.clear();
        offlineWordConfMap.clear();
        tickerConfMap.clear();
        dailyTaskConfMap.clear();
        dailyTaskScoreConfMap.clear();
        userProtectConfMap.clear();
        userSkillConfMap.clear();
        this.iosApnConfMap.clear();
        this.reviewPopMap.clear();
        this.worshipUserConfMap.clear();
        this.worshipAllianceConfMap.clear();
        this.kingdomMemberConfMap.clear();
        this.kingdomPackageConfMap.clear();
        this.viceCityPackageConfMap.clear();
        this.cityMemberConfMap.clear();
        this.inviteConfMap.clear();
        this.reviewPopConditionConfMap.clear();
        this.reviewPopPointConfMap.clear();
        this.seaBuyConfMap.clear();
        this.seaGroupConf = null;
        this.seaSellConfMap.clear();
        this.seaBuyConfMap2.clear();
        this.seaGroupConf2 = null;
        this.seaSellConfMap2.clear();
        this.drawDivineConfMap.clear();
        this.drawGroupConfMap.clear();
        this.drawLuckyConfMap.clear();
        this.drawProbConfMap.clear();
        this.allianceRankConfMap.clear();
        this.crossIntervalConfMap.clear();
        this.crossMilitaryRankConfMap.clear();
        this.allianceRaidBaseConfMap.clear();
        this.allianceRaidTroopConfMap.clear();
        this.allianceRaidEffectConfMap.clear();
        this.chatKeywordConfMap.clear();
        this.allianceSkillConfMap.clear();
        this.randomTaskMap.clear();
        this.randomTaskExtRewardMap.clear();
        this.shenshouSpellMap.clear();
        this.taitanSpellMap.clear();
        this.petConfMap.clear();
        this.titanConfMap.clear();
        this.petAdvancdConfMap.clear();
        this.titanAdvancdConfMap.clear();
        this.remKillConfs.clear();
        this.badgeConfList.clear();
        this.stWarAlliReward.clear();
        this.stWarUserReward.clear();
        this.stWarKillScore.clear();
        this.allianceMissionConfMap.clear();
        this.allianceMissionRatioConfList.clear();
        this.questionSurveyConfs.clear();
        this.summonMonsterRewardConfs.clear();
        this.monthCardShopConfMap.clear();
        this.shopinResConfMap.clear();
        this.sameGidConfMap.clear();
        this.achieveConfMap.clear();
        this.achieveIconConfMap.clear();
        this.summonMonsterLevelConfMap.clear();
        this.diamondConfMap.clear();
        this.towerConfMap.clear();
        this.towerDefenceLevelConfMap.clear();
        this.towerDefenceMonsterConfMap.clear();
        this.towerDefencePowerConfs.clear();
        this.endlessShopConfMap.clear();
        this.zombiePetConfMap.clear();
        this.zombiePetExploreConfMap.clear();
        //this.zombieTechConfMap.clear();
        this.zombieGeneConfMap.clear();
        this.inCityTDWaveConfMap.clear();
        this.inCityTDMonsterConfMap.clear();
        this.inCityTDWeaponConfMap.clear();
        this.inCityTDRewardConfMap.clear();
        this.inCityTDRewardConfRangeMap.clear();
        this.inCityTDStageConfMap.clear();
        this.dungeonExplorerBuffConfMap.clear();
        this.dungeonExplorerItemConfMap.clear();
        this.mapCreateConfMap.clear();
        this.monsterMap.clear();
        this.playerGrowMap.clear();
        this.rankingRewardConfList.clear();
        this.supplyShopConfMap.clear();

        this.dungeonExplorerTitanShopMap.clear();

        this.zombiePetPlayConfs.clear();
        this.zombiePetPlotConfs.clear();
        this.zombiePetHiConfs.clear();
        this.zombiePetCollectConfs.clear();
        this.zombiePetQuestionConfs.clear();
        this.zombieSoliderSkillConfs.clear();
        this.comebackGameRewardConfMap.clear();
        this.antiIndulgedHolidayConfMap.clear();
        this.antiIndulgedChargeConfs.clear();
        antiIndulgedConstantConf = new AntiIndulgedConstantConf();
        this.errorTextConfMap.clear();

        this.legendBigMapParamsConf = new LegendBigMapParamsConf();
        this.stagePlotConfMap.clear();
        this.stageTaskConfMap0.clear();
        this.stageTaskTypetoMap0.clear();
        this.stageTaskConfMap1.clear();
        this.stageTaskTypetoMap1.clear();
        this.titanSkinConfMap.clear();
        this.titanSkinStarConfMap.clear();
        this.titanSkillStarConfMap.clear();
        this.titanEquipPartsConfMap.clear();
        this.titanEquipSkillsConfMap.clear();

        this.armamentAchievementConfMap.clear();
        this.armamentBoxCertainConfList.clear();
        this.armamentBoxConfMap.clear();
        this.armamentDetailsConfMap.clear();
        this.armamentSkillConfMap.clear();

        this.powerLevelConfs.clear();
        this.powerTargetConfs.clear();
        this.powerBuildingConfMap.clear();
        this.powerEquipConfs.clear();
        this.powerTitanConfs.clear();
        this.powerZombieConfs.clear();
        this.powerHeroConfs.clear();
        this.powerJumpConfs.clear();
        this.powerFighterConfs.clear();
        this.gvgItemConfMap.clear();
        this.emojiConfs.clear();
        this.decoConfs.clear();
        this.decoBlockConfs.clear();
        this.transportLimitConf.clear();
        this.tkItemConfMap.clear();
        this.tkDiceConfMap.clear();
        this.tkDiceBuffConfMap.clear();
        this.decoDockConf.clear();
        this.decoratePatchConfMap.clear();
        this.alliancePopularityLevelConfMap.clear();
        this.alliancePopularityEffectConfMap.clear();
        this.fighterLevelConfs.clear();
        this.fighterAdvanceConfs.clear();
        this.fighterSkillConfs.clear();
        this.fighterSkinConfs.clear();
        
        this.survivalWarKillConfMap.clear();
        this.survivalWarStageConfigMap.clear();
        this.survivalWarAlliRewardConfMap.clear();
        // Clear remaining collections so reload() is idempotent without duplicate-level assertion failures
        this.carLvlScoreParamMap.clear();
        this.allianceBuildingCarnivalConfs.clear();
        this.vehicleTechConfMap.clear();
        this.activeSpellConfMap.clear();
        this.spellBuffConfMap.clear();
        this.zombiePetGiftConfs.clear();
        this.zombiePetSkillConfMap.clear();
        this.seaExchangeConfMap.clear();
        this.waveConfList.clear();
        this.allianceBossRankConfs.clear();
        this.allianceBossUserRankConfs.clear();
        this.allianceBossHurtConfs.clear();
        this.allianceWarMaps.clear();
        this.alliVsRewardConfMap.clear();
        this.crossKingdomWarXpConfMap.clear();
        this.summonMonsterDamageConfList.clear();
        this.summonMonsterMinRewardConfs.clear();
        this.chatLimitConfMap.clear();
        this.pveConfMap.clear();
        this.blockConfs.clear();
        this.blockCheckPointConfs.clear();
        this.heroConfMap.clear();
        this.heroSkillConfMap.clear();
        this.heroActiveSkillConfMap.clear();
        this.heroSuperAttributeConfMap.clear();
        this.heroSuperAttributeExpConfs.clear();
        this.heroSkinConfs.clear();
        this.heroLevelCostConfs.clear();
        this.heroSkillLevelCostConfs.clear();
        this.heroRecruitConfs.clear();
        this.prosperConfs.clear();
        this.worldStageConfs.clear();
        this.mapZoneConfs.clear();
        this.worldMissionConfMap.clear();
        this.worldMissionRatioConfMap.clear();
        this.remKillBaseConfMap.clear();
        this.defenceTowerConfMap.clear();
        this.defenceTowerSpellConfMap.clear();
        this.allianceTaskConfMap.clear();
        this.weekCardVipConfMap.clear();
        this.highEnergeOreFarmList.clear();
        this.diligenceConfMap.clear();
        this.packsGiftConfMap.clear();
        this.effectOrderConfMap.clear();
        this.sysmailBlackList.clear();
        this.worldBossLevelConfs.clear();
        this.worldBossRankRewardConfs.clear();
        this.worldBossNewRankRewardConfs.clear();
        this.warriorUpgradeConfMap.clear();
        this.gameHelpConfs.clear();
        this.allianceDailyBossConfs.clear();
        this.crossChallengerConfMap.clear();
        this.towerDefenceItemConfMap.clear();
        this.towerDefenceEndlessWaveConfMap.clear();
        this.towerDefenceEndlessRewardConfMap.clear();
        this.towerDefenceEndlessWarningConfs.clear();
        this.cityPvpBuffConfMap.clear();
        this.towerDefenceWeekRankConfs.clear();
        this.inCityWarActivityStageConfMap.clear();
        this.inCityWarActivityMonsterConfMap.clear();
        this.inCityWarActivityWeaponConfs.clear();
        this.inCityWarActivityWeaponLevelConfs.clear();
        this.inCityWarActivityWeaponSkillConfs.clear();
        this.inCityWarActivityWaveConfMap.clear();
        this.inCityWarActivityCupLevelConfMap.clear();
        this.inCityWarActivityEnhanceChipConfMap.clear();
        this.inCityWarActivityNeedEnhanceChipConfMap.clear();
        this.incityWarActityEtNeedPoints.clear();
        this.legendWarGoalRangeConf.clear();
        this.legendWarKillConfMap.clear();
        this.legendRelamReward.clear();
        this.legendAlliReward.clear();
        this.legendUserReward.clear();
        this.legendWarMapFixNodeConfigs.clear();
        this.nineteenthCellConfs.clear();
        this.allianceDailyBigBossRankConfList.clear();
        this.expeditionWarMapFixNodeConfigs.clear();
        this.expeditionBuffConfMap.clear();
        this.expeditionBuildScoreConfMap.clear();
        this.expeditionRealmLoopRewardConfList.clear();
        this.expeditionUserBattleRewardConfList.clear();
        this.expeditionAlliLoopRewardConfList.clear();
        this.expeditionRealmScoreConfMap.clear();
        this.expeditionUserSeasonRewardConfList.clear();
        this.expeditionRealmSeasonRewardConfList.clear();
        this.expeditionSuitConfMap.clear();
        this.expeditionItemConfMap.clear();
        this.itemMojoConfList.clear();
        this.energyConfList.clear();
        this.safeCodeConfMap.clear();
        this.teamRacingMapConfMap.clear();
        this.gvgInspireConfMap.clear();
        this.gvgInspireCostConfMap.clear();
        this.gvgKillPointsConfMap.clear();
        this.cnWxPayConfMap.clear();
        this.decoAccessConfMap.clear();
        this.tkGVGInspireConfMap.clear();
        this.tkGVGInspireCostConfMap.clear();
        this.tkGVGBreakConfMap.clear();
        this.tkKillPointsConfMap.clear();
        this.newMiniGameConf.clear();
        this.unrivaledGameChallengeConfMap.clear();
        this.unrivaledGameTalentConfs.clear();
        this.unrivaledGameChallengeGroupConfMap.clear();
        this.unrivaledGameMonsterConfMap.clear();
        this.unrivaledGameDropConfMap.clear();
        this.unrivaledGameDropChallengeConfMap.clear();
        this.unrivaledGameHeroConfMap.clear();
        this.unrivaledGameSkillConfMap.clear();
        this.alliancePopularityRewardConfs.clear();
        this.royalWarStageConfs.clear();
        this.royalWarKillConfList.clear();
        this.royalWarInspireCostConfList.clear();
        this.royalWarInspireConfs.clear();
        this.royalWarItemConfs.clear();
        this.royalWarAirdropConfMap.clear();
        this.spyLimitConfs.clear();
        this.playVideoConfs.clear();
        this.trailMonsterConfMap.clear();
        this.trailBuffConfMap.clear();
        this.trailSoldierConfMap.clear();
        this.trailHospitalConfMap.clear();
        this.trailTitanConfMap.clear();
        this.trailWarplaneConfs.clear();
        this.trailRandomGrowConfMap.clear();
        this.trailShopConfMap.clear();
        this.trailBoxConfMap.clear();
        this.trailItemConfMap.clear();
        this.trailBuffGroupConfMap.clear();
        this.trailRandomEventConfMap.clear();
        this.trailRandomEventValueConfMap.clear();
        this.survivalWarNodeConfigIdMap.clear();
        this.survivalWarNodeConfigCoordinateMap.clear();
        this.survivalWarZoneConfigIdMap.clear();
        this.survivalWarZoneConfigCoordinateMap.clear();
        this.survivalWarNodeLevelConfigMap.clear();
        this.survivalWarMonsterConfigMap.clear();
        this.survivalWarAlliLadderScoreMap.clear();
        this.survivalWarUserLadderScoreConfs.clear();
        this.survivalWarUserRewardConfs.clear();
        this.survivalWarStageRewardConfMap.clear();
        this.survivalWarPayStageRewardConfMap.clear();
        this.survivalWarAirdropConfMap.clear();
        this.survivalWarItemConfMap.clear();
        this.survivalWarInspireConfMap.clear();
        this.survivalWarMatchRoundConfMap.clear();
        this.survivalWarInspireCostConfMap.clear();
        this.survivalWarDomainNodeConfigMap.clear();
        this.unrivaledEmergencyEventAccumulateConfMap.clear();
        this.unrivaledMonthlyEnhanceLevelConfMap.clear();
        this.unrivaledMonthlyEnhanceConfList.clear();
        this.unrivaledMonthlyItemConf.clear();
        ETGraphConfManager.instance.getGraphConfMap().clear();
    }

    private void loadOfficial13885TutorialAndStageTaskConfs() {
        loadTutorialJson("tutorials2.json", tutorialConfMap2);
        loadTutorialJson("tutorials3.json", tutorialConfMap3);
        loadTutorialJson("tutorials4.json", tutorialConfMap4);
        loadStageTaskJson("stage_task_c2.json", stageTaskConfMap2, stageTaskTypetoMap2, 0);
        loadStageTaskJson("stage_task_c3.json", stageTaskConfMap3, stageTaskTypetoMap3, 1);
        loadStageTaskJson("stage_task_c4.json", stageTaskConfMap4, stageTaskTypetoMap4, 2);
        loadStageTaskJson("stage_task_c5.json", stageTaskConfMap5, stageTaskTypetoMap5, 2);
        int heroTlozBound = loadOfficial13885HeroTlozSkills();
        loadOfficial13885Block1();
        LoggerService.info("[ConfigManager] Loaded 1.3.885 tutorials2={} tutorials3={} tutorials4={} stage_task_c2={} c3={} c4={} c5={} hero_tloz_sk={} block1={}",
                tutorialConfMap2.size(), tutorialConfMap3.size(), tutorialConfMap4.size(),
                stageTaskConfMap2.size(), stageTaskConfMap3.size(), stageTaskConfMap4.size(), stageTaskConfMap5.size(),
                heroTlozBound, landBlockConfs1.size());
    }

    private static String resolveOfficial13885Path(String fileName) {
        if (XMLConfigLoader.path != null && !XMLConfigLoader.path.isEmpty()) {
            String base = XMLConfigLoader.path.endsWith("/") || XMLConfigLoader.path.endsWith(java.io.File.separator)
                    ? XMLConfigLoader.path : (XMLConfigLoader.path + java.io.File.separator);
            String candidate = base + "official_13885" + java.io.File.separator + fileName;
            if (new java.io.File(candidate).exists()) {
                return candidate;
            }
        }
        return "conf" + java.io.File.separator + "official_13885" + java.io.File.separator + fileName;
    }

    private int loadOfficial13885HeroTlozSkills() {
        String path = resolveOfficial13885Path("heros.json");
        java.io.File f = new java.io.File(path);
        if (!f.exists()) return 0;
        String text = com.camelgames.tools.FileUtils.readAllText(path);
        if (text == null || text.isEmpty()) return 0;
        com.alibaba.fastjson.JSONArray arr = com.alibaba.fastjson.JSON.parseArray(text);
        if (arr == null) return 0;
        int count = 0;
        for (int i = 0; i < arr.size(); i++) {
            com.alibaba.fastjson.JSONObject obj = arr.getJSONObject(i);
            if (obj == null) continue;
            int gid = obj.getIntValue("gid");
            HeroConf hc = heroConfMap.get(gid);
            if (hc == null) continue;
            com.alibaba.fastjson.JSONArray sk = obj.getJSONArray("tloz_sk");
            if (sk != null && sk.size() > 0) {
                List<Integer> list = Lists.newArrayList();
                for (int j = 0; j < sk.size(); j++) {
                    list.add(sk.getIntValue(j));
                }
                hc.setTlozHeroSkill(list);
                count++;
            }
        }
        return count;
    }

    private void loadOfficial13885Block1() {
        String path = resolveOfficial13885Path("block1.json");
        java.io.File f = new java.io.File(path);
        if (!f.exists()) return;
        String text = com.camelgames.tools.FileUtils.readAllText(path);
        if (text == null || text.isEmpty()) return;
        com.alibaba.fastjson.JSONArray arr = com.alibaba.fastjson.JSON.parseArray(text);
        if (arr == null) return;
        landBlockConfs1.clear();
        for (int i = 0; i < arr.size(); i++) {
            com.alibaba.fastjson.JSONObject obj = arr.getJSONObject(i);
            if (obj == null) continue;
            landBlockConfs1.add(LandBlockConf.fromJson(obj));
        }
    }

    private void loadTutorialJson(String fileName, Map<Integer, TutorialConf> targetMap) {
        String path = resolveOfficial13885Path(fileName);
        java.io.File f = new java.io.File(path);
        if (!f.exists()) {
            return;
        }
        String text = com.camelgames.tools.FileUtils.readAllText(path);
        if (text == null || text.isEmpty()) {
            return;
        }
        com.alibaba.fastjson.JSONArray arr = com.alibaba.fastjson.JSON.parseArray(text);
        if (arr == null) {
            return;
        }
        targetMap.clear();
        for (int i = 0; i < arr.size(); i++) {
            com.alibaba.fastjson.JSONObject obj = arr.getJSONObject(i);
            if (obj == null) continue;
            TutorialConf c = TutorialConf.fromJson(obj);
            targetMap.put(c.getId(), c);
        }
    }

    private void loadStageTaskJson(String fileName, Map<Integer, StageTaskConf> targetMap,
            Map<Integer, List<StageTaskConf>> typeMap, int remapMode) {
        String path = resolveOfficial13885Path(fileName);
        java.io.File f = new java.io.File(path);
        if (!f.exists()) {
            return;
        }
        String text = com.camelgames.tools.FileUtils.readAllText(path);
        if (text == null || text.isEmpty()) {
            return;
        }
        com.alibaba.fastjson.JSONArray arr = com.alibaba.fastjson.JSON.parseArray(text);
        if (arr == null) {
            return;
        }
        targetMap.clear();
        typeMap.clear();
        for (int i = 0; i < arr.size(); i++) {
            com.alibaba.fastjson.JSONObject obj = arr.getJSONObject(i);
            if (obj == null) continue;
            int id = obj.getIntValue("id");
            StageTaskConf fb = stageTaskConfMap1.get(id);
            if (fb == null) fb = stageTaskConfMap0.get(id);
            StageTaskConf c = StageTaskConf.fromJson(obj, fb, remapMode);
            targetMap.put(c.getTaskId(), c);
            List<StageTaskConf> list = typeMap.get(c.getRequireType());
            if (list == null) {
                list = Lists.newArrayList();
                typeMap.put(c.getRequireType(), list);
            }
            list.add(c);
        }
    }

    public static void testInit() {
        instance = new ConfigManager();
    }

}
