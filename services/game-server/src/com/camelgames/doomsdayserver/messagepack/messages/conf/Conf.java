package com.camelgames.doomsdayserver.messagepack.messages.conf;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.msgpack.annotation.Message;

import com.camelgames.doomsdayserver.configs.*;
import com.camelgames.doomsdayserver.configs.dungeonexplorer.DungeonExplorerBuffConf;
import com.camelgames.doomsdayserver.configs.dungeonexplorer.DungeonExplorerItemConf;
import com.camelgames.doomsdayserver.configs.dungeonexplorer.DungeonExplorerRankingRewardConf;
import com.camelgames.doomsdayserver.configs.minigame.PlayVideoConf;
import com.camelgames.doomsdayserver.configs.newminigame.UnrivaledGameTalentConf;
import com.camelgames.doomsdayserver.configs.newminigame.UnrivaledMonthlyEnhanceConf;
import com.camelgames.doomsdayserver.configs.newminigame.UnrivaledMonthlyEnhanceLevelConf;
import com.camelgames.doomsdayserver.configs.newminigame.UnrivaledMonthlyItemConf;
import com.camelgames.doomsdayserver.configs.survivalwar.SurvivalWarAlliLadderScoreConf;
import com.camelgames.doomsdayserver.configs.survivalwar.SurvivalWarAlliRewardConf;
import com.camelgames.doomsdayserver.configs.survivalwar.SurvivalWarConstantConf;
import com.camelgames.doomsdayserver.configs.survivalwar.SurvivalWarInspireConf;
import com.camelgames.doomsdayserver.configs.survivalwar.SurvivalWarInspireCostConf;
import com.camelgames.doomsdayserver.configs.survivalwar.SurvivalWarItemConf;
import com.camelgames.doomsdayserver.configs.survivalwar.SurvivalWarKillConf;
import com.camelgames.doomsdayserver.configs.survivalwar.SurvivalWarNodeConfig;
import com.camelgames.doomsdayserver.configs.survivalwar.SurvivalWarNodeLevelConfig;
import com.camelgames.doomsdayserver.configs.survivalwar.SurvivalWarPayStageRewardConf;
import com.camelgames.doomsdayserver.configs.survivalwar.SurvivalWarStageConfig;
import com.camelgames.doomsdayserver.configs.survivalwar.SurvivalWarStageRewardConf;
import com.camelgames.doomsdayserver.configs.survivalwar.SurvivalWarUserLadderScoreConf;
import com.camelgames.doomsdayserver.configs.threekingdom.TKDiceBuffConf;
import com.camelgames.doomsdayserver.configs.threekingdom.TKDiceConf;
import com.camelgames.doomsdayserver.configs.threekingdom.TKItemConf;
import com.camelgames.doomsdayserver.configs.valleywar.GvgItemConf;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityScorePoint;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

@Message
public class Conf extends MessageBase {
    int version;
    List<WarriorConf> warriorConfs = new ArrayList<WarriorConf>();
    List<WarriorAddSkillConf> warriorAddSkillConfs = new ArrayList<WarriorAddSkillConf>();
    List<BuildingConf> buildingConfs = new ArrayList<BuildingConf>();
    List<BuildingOpenCheckConf> buildingOpenCheckConfs = new ArrayList<BuildingOpenCheckConf>();
    List<MapBuildingConf> mapBuildingConfs = new ArrayList<MapBuildingConf>();
    List<AcademyTechConf> academyTechConfs = new ArrayList<AcademyTechConf>();
    List<VehicleTechConf> vehicleTechConfs = new ArrayList<VehicleTechConf>();
    List<ItemConf> itemConfs = new ArrayList<ItemConf>();
    List<UserTaskConf> userTaskConfs = Lists.newArrayList();
    List<EquipConf> equipConfs = Lists.newArrayList();
    List<EquipSynthesisConf> equipSynthesisConfs = Lists.newArrayList();
    List<UserLevelConf> userLevelConfs = Lists.newArrayList();
    List<NewFunctionConf> newFunctionConfs = Lists.newArrayList();
    List<UserTechConf> userTechConfs = Lists.newArrayList();
    List<AllianceTechConf> allianceTechConfs = Lists.newArrayList();
    List<WarriorFormationConf> warriorFormationConfs = Lists.newArrayList();
    List<TutorialConf> tutorialConfs = Lists.newArrayList();
    List<TutorialConf> tutorialConfs1 = Lists.newArrayList();
    List<TutorialConf> tutorialConfs2 = Lists.newArrayList();
    List<TutorialConf> tutorialConfs3 = Lists.newArrayList();
    List<TutorialConf> tutorialConfs4 = Lists.newArrayList();
    List<TutorialShowConf> tutorialShowConfs = Lists.newArrayList();
    List<VipConf> vipConfs = Lists.newArrayList();
    List<TickerConf> tickers = Lists.newArrayList();
    List<DailyTaskConf> dailyTaskConfs = Lists.newArrayList();
    List<DailyTaskScoreConf> dailyTaskScoreConfs = Lists.newArrayList();
    List<UserSkillConf> userSkillConfs = Lists.newArrayList();
    List<WorshipAllianceConf> worshipAllianceConfs = Lists.newArrayList();
    List<KingdomMemberConf> kingdomMemberConfs = Lists.newArrayList();
    List<KingdomPackageConf> kingdomPackageConfs = Lists.newArrayList();
    List<ViceCityPackageConf> viceCityPackageConfs = Lists.newArrayList();
    List<CityMemberConf> cityMemberConfs = Lists.newArrayList();
    List<InviteConf> inviteConfs = Lists.newArrayList();
    List<AllianceBossUserRankRewardConf> allianceBossUserRankConfs = new ArrayList<AllianceBossUserRankRewardConf>();
    List<AllianceRankConf> allianceRankConfs = Lists.newArrayList();
    List<Integer> materialConfs = Lists.newArrayList();
    List<CrossMilitaryRankConf> militaryRankConfs = Lists.newArrayList();
    List<AllianceRaidBaseConf> allianceRaidBaseConfs = Lists.newArrayList();
    List<AllianceRaidTroopConf> allianceRaidTroopConfs = Lists.newArrayList();
    List<AllianceRaidEffectConf> allianceRaidEffectConfs = Lists.newArrayList();
    List<AllianceSkillConf> allianceHieronSkillConfs = Lists.newArrayList();
    List<RandomTaskConf> randomTask = Lists.newArrayList();
    List<RandomTaskExtReward> randomTaskExtReward = Lists.newArrayList();
    GlobalConf globalConf;
    BigMapParamsConf bigMapParamsConf;
    PetConfs petConfs;
    List<BadgeConf> badgeConfs = Lists.newArrayList();
    List<PveConf> pveConfs = Lists.newArrayList();
    List<ShopinResConf> shopinResConfs = Lists.newArrayList();
    List<LandBlockConf> blockConfs = Lists.newArrayList();
    List<LandBlockConf> blockConfs1 = Lists.newArrayList();
    List<BlockCheckPointConf> blockCheckPointConfs = Lists.newArrayList();
    List<HeroConf> heroConfs = Lists.newArrayList();
    List<HeroSkinConf> heroSkinConfs = Lists.newArrayList();
    List<HeroSkillConf> heroSkillConfs = Lists.newArrayList();
    List<HeroActiveSkillConf> heroActiveSkillConfs = Lists.newArrayList();
    List<HeroLevelCostConf> heroLevelCostConfs = Lists.newArrayList();
    List<HeroSkillLevelCostConf> heroSkillLevelCostConfs = Lists.newArrayList();
    List<HeroSuperAttributeConf> heroSuperAttributeConfs = Lists.newArrayList();
    List<HeroSuperAttributeExpConf> heroSuperAttributeExpConfs = Lists.newArrayList();
    List<ProsperConf> prosperConfs = Lists.newArrayList();
    List<SpellBuffConf> spellBuffConfs = Lists.newArrayList();
    List<ActiveSpellConf> activeSpellConfs = Lists.newArrayList();
    List<PassiveSpellConf> passiveSpellConfs = Lists.newArrayList();
    List<WorldStageConf> worldStageConfs = Lists.newArrayList();
    List<MapZoneConf> mapZoneConfs = Lists.newArrayList();
    List<WorldMissionConf> worldMissionConfs = Lists.newArrayList();
    List<DefenceTowerConf> defenceTowerConfs = Lists.newArrayList();
    List<DefenceTowerSpellConf> defenceTowerSpellConfs = Lists.newArrayList();
    List<RemKillBaseConf> remKillBaseConfs = Lists.newArrayList();
    List<SameGidConf> sameGidConfs = Lists.newArrayList();
    List<HighEnergeOreFarmConf> highEnergeFarmConfs = Lists.newArrayList();
    List<DiligenceConf> diligenceConfs = Lists.newArrayList();
    List<PacksGiftConf> packsGiftConfs = Lists.newArrayList();
    List<EffectOrderConf> effectOrderConfs = Lists.newArrayList();
    List<WorldBossLevelConf> worldBossLevelCofns = Lists.newArrayList();
    List<WorldBossRankRewardConf> worldBossRankRewardConfs = Lists.newArrayList();
    List<WorldBossRankRewardConf> worldBossNewRankRewardConfs = Lists.newArrayList();
    List<WarriorUpgradeConf> warriorUpgradeConfs = Lists.newArrayList();
    List<GameHelpConf> gameHelpConfs = Lists.newArrayList();
    List<SummonMonsterLevelConf> summonMonsterLevelConf = Lists.newArrayList();
    List<AllianceDailyBossIndexConf> allianceDailyBossConf = Lists.newArrayList();
    List<DiamondConf> diamondConfs = Lists.newArrayList();
    List<TowerConf> towerConfs = Lists.newArrayList();
    List<TowerDefenceMonsterConf> towerDefenceMonsterConfs = Lists.newArrayList();
    List<TowerDefenceLevelConf> towerDefenceLevelConfs = Lists.newArrayList();
    List<TowerDefencePowerConf> towerDefencePowerConfs = Lists.newArrayList();
    List<TowerDefenceItemConf> towerDefenceItemConfs = Lists.newArrayList();
    List<EndlessShopConf> endlessShopConfs = Lists.newArrayList();
    List<TowerDefenceWeekRankConf> towerDefenceWeekRankConfs = Lists.newArrayList();
    List<ZombiePetConf> zombiePetConfs = Lists.newArrayList();
    //List<ZombieTechConf> zombieTechConfs = Lists.newArrayList();
    List<ZombieGeneConf> zombieGeneConfs = Lists.newArrayList();

    List<InCityTDWeaponConf> inCityTDWeaponConfs = Lists.newArrayList();
    List<InCityTDMonsterConf> inCityTDMonsterConfs = Lists.newArrayList();
    List<InCityTDStageConf> inCityTDStageConfs = Lists.newArrayList();

    List<InCityWarActivityStageConf> inCityWarActivityStageConfs = Lists.newArrayList();
    List<InCityWarActivityMonsterConf> inCityWarActivityMonsterConfs = Lists.newArrayList();
    List<InCityWarActivityWeaponConf> inCityWarActivityWeaponConfs = Lists.newArrayList();
    List<InCityWarActivityWeaponLevelConf> inCityWarActivityWeaponLevelConfs = Lists.newArrayList();
    List<InCityWarActivityWeaponSkillConf> inCityWarActivityWeaponSkillConfs = Lists.newArrayList();
    List<InCityWarActivityRankConf> inCityWarActivityRankConfs = Lists.newArrayList();
    List<InCityWarActivityCoreChipConf> inCityWarActivityCoreChipConfs = Lists.newArrayList();
    List<InCityWarActivityEnhanceChipConf> inCityWarActivityEnhanceChipConfs = Lists.newArrayList();
    List<Integer> incityWarActivityEtNeedPoints = Lists.newArrayList();

    List<ZombiePetPlayConf> zombiePetPlayConfs = Lists.newArrayList();
    List<ZombiePetPlotConf> zombiePetPlotConfs = Lists.newArrayList();
    List<ZombiePetQuestionConf> zombiePetQuestionConfs = Lists.newArrayList();
    List<ZombiePetHiConf> zombiePetHiConfs = Lists.newArrayList();
    List<ZombiePetCollectConf> zombiePetCollectConfs = Lists.newArrayList();
    List<ZombieSoliderSkillConf> zombieSoliderSkillConfs = Lists.newArrayList();
    List<ZombiePetSkillLevelConf> zombiePetSkillLevelConfs = Lists.newArrayList();
    List<ComebackGameRewardConf> comebackGameRewardConfs = Lists.newArrayList();
    List<DungeonExplorerItemConf> dungeonExplorerItemConfList = Lists.newArrayList();
    List<DungeonExplorerBuffConf> dungeonExplorerBuffConfList = Lists.newArrayList();
    List<DungeonExplorerRankingRewardConf> dungeonExplorerRankingRewardList = Lists.newArrayList();


    Integer dungeonZombiesRate = 5;
    Integer dungeonClearOutCost = 40;
    LegendBigMapParamsConf legendBigMapParamsConf;
    LegendWarConstantConf legendWarConstantConf;

    List<StagePlotConf> stagePlotConfs = Lists.newArrayList();
    List<StageTaskConf> stageTaskConfs = Lists.newArrayList();
    List<StageTaskConf> stageTaskConfs1 = Lists.newArrayList();

    List<AllianceStageTaskConf> allianceStageTaskConfs = Lists.newArrayList();

    ExpeditionBigMapParamsConf expeditionBigMapParamsConf;

    List<ZombiePetGiftConf> zombiePetGiftConfs = Lists.newArrayList();
    
    List<TitanSkinConf> titanSkinConfs = Lists.newArrayList();
	List<TitanSkinStarConf> titanSkinStarConfs = Lists.newArrayList();
	List<TitanSkillStarConf> titanSkillStarConfs = Lists.newArrayList();
	List<TitanEquipPartsConf> titanEquipPartsConfs = Lists.newArrayList();
	List<TitanEquipSkillsConf> titanEquipSkillsConfs = Lists.newArrayList();
	List<EnergyConf> energyConfs = Lists.newArrayList();

    int dungeonCureArmyCostMojo;
    
    TitanConfs titanConfs;
    List<ActivityScorePoint> stWarKillScores;
    List<ArmamentAchievementConf> armamentAchievementConfs = Lists.newArrayList();
	List<ArmamentBoxConf> armamentBoxConfs = Lists.newArrayList();
    List<ArmamentSkillConf> armamentSkillConfs = Lists.newArrayList();
    List<ArmamentBoxCertainConf> armamentBoxCertainConfs = Lists.newArrayList();
    List<ArmamentDetailsConf> armamentDetailsConfs = Lists.newArrayList();

    List<PowerLevelConf> powerLevelConfs = Lists.newArrayList();
    List<PowerTargetConf> powerTargetConfs = Lists.newArrayList();
    Map<Integer, List<Integer>> powerBuildingConfMap = new HashMap<>();
    List<PowerEquipConf> powerEquipConfs = Lists.newArrayList();
    List<PowerTitanConf> powerTitanConfs = Lists.newArrayList();
    List<PowerZombieConf> powerZombieConfs = Lists.newArrayList();
    List<PowerHeroConf> powerHeroConfs = Lists.newArrayList();
    List<PowerJumpConf> powerJumpConfs = Lists.newArrayList();
    List<PowerFighterConf> powerFighterConfs = Lists.newArrayList();
    PowerDivisorConf powerDivisorConf;
    List<GvgItemConf> gvgItemConfs = Lists.newArrayList();
    List<EmojiConf> emojiConfs = Lists.newArrayList();
    List<DecorateConf> decoConfs = Lists.newArrayList();
    List<Integer> decoBlockConfs = Lists.newArrayList();
    List<DecoAccessConf> decoAccessConfList = Lists.newArrayList();
    List<TKItemConf> tkItemConfs = Lists.newArrayList();
    List<TKDiceConf> tkDiceConfs = Lists.newArrayList();
	List<TKDiceBuffConf> TKDiceBuffConfs = Lists.newArrayList();
	List<DecorateDockConf> decoDockConfList = Lists.newArrayList();
    List<DecoratePatchConf> decoratePatchConfList = Lists.newArrayList();
    List<AlliancePopularityLevelConf> alliancePopularityLevelConfs = Lists.newArrayList();
    List<AlliancePopularityRewardConf> alliancePopularityRewardConfs = Lists.newArrayList();
    List<AlliancePopularityEffectConf> alliancePopularityEffectConfs = Lists.newArrayList();

    List<RoyalWarStageConf> royalWarStageConfs = Lists.newArrayList();
    RoyalWarConstantConf royalWarConstantConf;
    RoyalBigMapParamsConf royalBigMapParamsConf;
    List<RoyalWarInspireCostConf> royalWarInspireCostConfs = Lists.newArrayList();
    List<RoyalWarInspireConf> royalWarInspireConfs = Lists.newArrayList();
    List<RoyalWarItemConf> royalWarItemConfs = Lists.newArrayList();
    List<RoyalWarAirdropConf> royalWarAirdropConfs = Lists.newArrayList();
	FighterConfs fighterConfs;
    List<PlayVideoConf> playVideoConfs = Lists.newArrayList();
    List<TrailItemConf> trailItemConfs = Lists.newArrayList();
    List<TrailTitanConf> trailTitanConfs = Lists.newArrayList();
    List<TrailWarplaneConf> trailWarplaneConfs = Lists.newArrayList();

    List<TrailBuffGroupConf> trailBuffGroupConfs = Lists.newArrayList();

    List<UnrivaledGameTalentConf> unrivaledGameTalentConfs = Lists.newArrayList();
    List<SeaBuyConf2> seaBuyConf2Lists = Lists.newArrayList();
    // 地格争夺战
    SurvivalWarConstantConf survivalWarConstantConf;
    List<SurvivalWarNodeLevelConfig> survivalWarNodeLevelConfigs = Lists.newArrayList();
    List<SurvivalWarItemConf> survivalWarItemConfs = Lists.newArrayList();
    List<SurvivalWarAirdropConf> survivalWarAirdropConfs = Lists.newArrayList();
    List<SurvivalWarPayStageRewardConf> survivalWarPayStageRewardConfs = Lists.newArrayList();
    List<SurvivalWarStageRewardConf> survivalWarStageRewardConfs = Lists.newArrayList();
    List<SurvivalWarAlliLadderScoreConf> survivalWarAlliLadderScoreConfs = Lists.newArrayList();
    List<SurvivalWarUserLadderScoreConf> survivalWarUserLadderScoreConfs = Lists.newArrayList();
    List<SurvivalWarNodeConfig> survivalWarNodeConfigs = Lists.newArrayList();
    List<SurvivalWarInspireCostConf> survivalWarInspireCostConfs = Lists.newArrayList();
    List<SurvivalWarInspireConf> survivalWarInspireConfs = Lists.newArrayList();
    List<SurvivalWarKillConf> survivalWarKillConfs = Lists.newArrayList();
    List<SurvivalWarStageConfig> survivalWarStageConfs = Lists.newArrayList();
    List<SurvivalWarAlliRewardConf> survivalWarAlliRewardConfs = Lists.newArrayList();
    List<UnrivaledMonthlyEnhanceConf> unrivaledMonthlyEnhanceConf = Lists.newArrayList();
    List<UnrivaledMonthlyEnhanceLevelConf> unrivaledMonthlyEnhanceLevelConfList = Lists.newArrayList();
    List<UnrivaledMonthlyItemConf> unrivaledMonthlyItemConf = Lists.newArrayList();
    
    //远征
    List<ExpeditionWarItemConf> expeditionWarItemConfs = Lists.newArrayList();

    // AOZ 1.3.885 泰坦计划限时任务配置
    List<TimeLimitTaskConf> timeLimitTaskConfs = Lists.newArrayList();
    List<TimeLimitTaskGroupConf> timeLimitTaskGroupConfs = Lists.newArrayList();

    // AOZ 1.3.885 Phase 2: 副官专属装备/专精 + 永久戍卫/主堡技能/宝宝潜能
    Map<Integer, List<com.camelgames.doomsdayserver.gameplay13885.HeroEquipmentModels.HeroEquipLevelConf>> heroEquipLevelConfs = new java.util.LinkedHashMap<>();
    Map<Integer, List<com.camelgames.doomsdayserver.gameplay13885.HeroEquipmentModels.HeroEquipMasteryLevelConf>> heroEquipMasteryLevelConfs = new java.util.LinkedHashMap<>();
    Map<Integer, List<com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCForeverGuardian.CityGuardColorConf>> cityGuardColorConfs = new java.util.LinkedHashMap<>();
    Map<Integer, List<com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCForeverGuardian.CityGuardLevelConf>> cityGuardLevelConfs = new java.util.LinkedHashMap<>();
    List<com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCForeverGuardian.ForeverCitySkillConf> foreverCitySkillConfs = Lists.newArrayList();
    List<com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCForeverGuardian.ZombiePetPotentialConf> zombiePetPotentialConfs = Lists.newArrayList();
    List<com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCForeverGuardian.ZombiePetBattleSkillConf> zombiePetBattleSkillConfs = Lists.newArrayList();
    com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCForeverGuardian.ZombiePetParamConf zombiePetParamConf;

    // AOZ 1.3.885 Phase 5 Wave 5.1: 联盟对决 (3085) + 远古大陆狂欢 (3071) 静态配置
    List<com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave51.ConfAllianceDuelTheme> allianceDuelThemes = Lists.newArrayList();
    List<com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave51.ConfAllianceDuelTask> allianceDuelTasks = Lists.newArrayList();
    List<com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave51.ConfAllianceDuelWeekReward> allianceDuelWeekRewards = Lists.newArrayList();
    List<com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave51.ConfAllianceDuelRankReward> allianceDuelRankRewards = Lists.newArrayList();
    com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave51.ConfAllianceDuelConst allianceDuelConst;
    List<com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave51.ConfAncientWoundReward> ancientWoundRewards = Lists.newArrayList();
    com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave51.ConfAncientConstant ancientConstant;

    // AOZ 1.3.885 Phase 5 Wave 5.2: 领主争霸 (3077) + 联盟争霸赛 (3095) 静态配置
    com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave52.ConfLordWar lordWarConf;
    com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave52.ConfLeagueWar leagueWarConf;

    // AOZ 1.3.885 Phase 5 Wave 5.3: 世界对决 (3087) + 阵营对抗 (3075) + 绝境战场 (3094) 静态配置
    com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53A.ConfDuelWar duelWarConf;
    com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53A.ConfCampWarConstant campWarConstantConf;
    List<com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53A.ConfCampWarNode> campWarNodeConfs = Lists.newArrayList();
    List<com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53A.ConfCampWarConnect> campWarConnectConfs = Lists.newArrayList();
    List<com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53A.ConfCampWarPeerage> campWarPeerageConfs = Lists.newArrayList();
    List<com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53A.ConfCampWarKillPoint> campWarKillPointConfs = Lists.newArrayList();
    List<com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53A.ConfCampWarItem> campWarItemConfs = Lists.newArrayList();
    List<com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53A.ConfCampWarInspire> campWarInspireConfs = Lists.newArrayList();
    List<com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53A.ConfCampWarBpTask> campWarBpTaskConfs = Lists.newArrayList();
    List<com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53A.ConfCampWarNodeLevel> campWarNodeLevelConfs = Lists.newArrayList();
    List<com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53A.ConfCampWarBattleStage> campWarBattleStageConfs = Lists.newArrayList();
    com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53B.ConfMatchWar matchWarConf;

    // AOZ 1.3.885 Phase 2: 每日礼包里程碑配置
    List<com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPhase2.ConfPackageMilestone> packageMsConfs = Lists.newArrayList();

    // AOZ 1.3.885 Phase 3: 远征试炼 (ExpeditionTrials) 静态配置
    com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPhase3.ConfETrialsGlobal etsGlobalConf;
    List<com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPhase3.ConfETrialsLevel> etsLevelConfs = Lists.newArrayList();
    List<com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPhase3.ConfETrialsMonster> etsMonsterConfs = Lists.newArrayList();
    List<com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPhase3.ConfETrialsRegion> etsRegionConfs = Lists.newArrayList();
    List<com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPhase3.ConfETrialsShop> etsShopConfs = Lists.newArrayList();
    List<com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPhase3.ConfETrialsTarget> etsTargetConfs = Lists.newArrayList();

    // AOZ 1.3.885 Phase 4: 世界Boss伤害里程碑静态配置 (wrd_bs_q_m_c / wrd_bs_i_m_c)
    List<com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPhase4.ConfWorldBossMilestone> worldBossQueenMilestoneConfs = Lists.newArrayList();
    List<com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPhase4.ConfWorldBossMilestone> worldBossIronMilestoneConfs = Lists.newArrayList();

    // AOZ 1.3.885 Phase 5: TLOUS / TLOZ / TLOUSUncharted / TowerDefence 2.0 静态配置
    List<StageTaskConf> stageTaskConfs2 = Lists.newArrayList();
    List<StageTaskConf> stageTaskConfs3 = Lists.newArrayList();
    List<StageTaskConf> stageTaskConfs4 = Lists.newArrayList();
    List<StageTaskConf> stageTaskConfs5 = Lists.newArrayList();
    List<com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPhase5.ConfTLOUSUIOpen> tlousUIOpenConfsC = Lists.newArrayList();
    List<com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPhase5.ConfTLOUSUIOpen> tlousUIOpenConfsD = Lists.newArrayList();
    List<com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPhase5.ConfTLOUSUIOpen> tlousUIOpenConfsF = Lists.newArrayList();
    List<com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPhase5.ConfTLOUSUIOpen> tlousUIOpenConfsH = Lists.newArrayList();
    List<com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPhase5.ConfGLevel> tlousUnchartedLevelConfs = Lists.newArrayList();
    List<com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPhase5.ConfGLevel> blockTlousUnchartedLevelConfs = Lists.newArrayList();
    com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPhase5.ConfTDArenaConst tdArenaConst;
    List<TowerConf> towerConfs2 = Lists.newArrayList();
    List<com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPhase5.ConfTDTowerSkinMap> tdTower2SkinMap = Lists.newArrayList();
    

	@MessageField(name = "v")
    public int getVersion() {
        return version;
    }

    public void setVersion(int version) {
        this.version = version;
    }

    @MessageField(name = "warrior")
    public List<WarriorConf> getWarriorConfs() {
        return warriorConfs;
    }
    
    @MessageField(name = "warrior_add_skill")
    public List<WarriorAddSkillConf> getWarriorAddSkillConfs() {
        return warriorAddSkillConfs;
    }
    
    public void setWarriorConfs(List<WarriorConf> warriorConfs) {
        this.warriorConfs = warriorConfs;
    }

    @MessageField(name = "building")
    public List<BuildingConf> getBuildingConfs() {
        return buildingConfs;
    }

    public void setBuildingConfs(List<BuildingConf> buildingConf) {
        this.buildingConfs = buildingConf;
    }

    @MessageField(name = "global")
    public GlobalConf getGlobalConf() {
        return this.globalConf;
    }

    public void setGlobalConf(GlobalConf globalConf) {
        this.globalConf = globalConf;
    }

    @MessageField(name = "bigmap")
    public BigMapParamsConf getBigMapParamsConf() {
        return this.bigMapParamsConf;
    }

    public void setBigMapParamsConf(BigMapParamsConf bigMapParamsConf) {
        this.bigMapParamsConf = bigMapParamsConf;
    }

    @MessageField(name = "mapbuilding")
    public List<MapBuildingConf> getMapBuildingConfs() {
        return mapBuildingConfs;
    }

    public void addMapBuildingConfs(MapBuildingConf mapBuildingConfs) {
        this.mapBuildingConfs.add(mapBuildingConfs);
    }

    @MessageField(name = "acade_tech")
    public List<AcademyTechConf> getAcademyTechConfs() {
        return academyTechConfs;
    }

    @MessageField(name = "veh_tech")
    public List<VehicleTechConf> getVehicleTechConfs() {
        return vehicleTechConfs;
    }

    @MessageField(name = "building_open")
    public List<BuildingOpenCheckConf> getBuildingOpenCheckConfs() {
        return buildingOpenCheckConfs;
    }

    @MessageField(name = "items")
    public List<ItemConf> getItemConfs() {
        return itemConfs;
    }

    @MessageField(name = "user_tasks")
    public List<UserTaskConf> getUserTaskConfs() {
        return userTaskConfs;
    }

    @MessageField(name = "equips")
    public List<EquipConf> getEquipConfs() {
        return equipConfs;
    }
    
    @MessageField(name = "zombie_pets")
    public List<ZombiePetConf> getZombiePetConfs() {
        return zombiePetConfs;
    }

    @MessageField(name = "equip_synth")
    public List<EquipSynthesisConf> getEquipSynthesisConfs() {
        return equipSynthesisConfs;
    }

    @MessageField(name = "user_lv")
    public List<UserLevelConf> getUserLevelConfs() {
        return userLevelConfs;
    }
    
    @MessageField(name = "new_func")
    public List<NewFunctionConf> getNewFunctionConfs() {
        return newFunctionConfs;
    }

    @MessageField(name = "user_tech")
    public List<UserTechConf> getUserTechConfs() {
        return userTechConfs;
    }
    
    /*@MessageField(name = "zombie_tech")
    public List<ZombieTechConf> getZombieTechConfs() {
        return zombieTechConfs;
    }*/

    @MessageField(name = "zombie_gene", comments = "生化基因配置下发")
    public List<ZombieGeneConf> getZombieTechConfs() {
        return zombieGeneConfs;
    }

    @MessageField(name = "alliance_tech")
    public List<AllianceTechConf> getAllianceTechConfs() {
        return allianceTechConfs;
    }

    @MessageField(name = "warrior_formation")
    public List<WarriorFormationConf> getWarriorFormationConfs() {
        return warriorFormationConfs;
    }

    @MessageField(name = "tutorials")
    public List<TutorialConf> getTutorialConfs() {
        return tutorialConfs;
    }
    
    @MessageField(name = "tutorials1", comments = "用于AB test的引导配置")
    public List<TutorialConf> getTutorialConfs1() {
        return tutorialConfs1;
    }

    @MessageField(name = "tutorials2", comments = "1.3.885 AB test C 引导配置")
    public List<TutorialConf> getTutorialConfs2() {
        return tutorialConfs2;
    }

    @MessageField(name = "tutorials3", comments = "1.3.885 TLOUS 引导配置")
    public List<TutorialConf> getTutorialConfs3() {
        return tutorialConfs3;
    }

    @MessageField(name = "tutorials4", comments = "1.3.885 TLOZ/TLOZHERO 引导配置")
    public List<TutorialConf> getTutorialConfs4() {
        return tutorialConfs4;
    }

    @MessageField(name = "tutorials_show")
    public List<TutorialShowConf> getTutorialShowConfs() {
        return tutorialShowConfs;
    }


    @MessageField(name = "vips")
    public List<VipConf> getVipConfs() {
        return vipConfs;
    }

    @MessageField(name = "tickers")
    public List<TickerConf> getTickers() {
        return tickers;
    }

    @MessageField(name = "dtcs")
    public List<DailyTaskConf> getDailyTaskConfs() {
        return dailyTaskConfs;
    }

    @MessageField(name = "dtsc")
    public List<DailyTaskScoreConf> getDailyTaskScoreConfs() {
        return dailyTaskScoreConfs;
    }

    public void setTickers(List<TickerConf> tickers) {
        this.tickers = tickers;
    }

    @MessageField(name = "uscs")
    public List<UserSkillConf> getUserSkillConfs() {
        return userSkillConfs;
    }

    @MessageField(name = "wacs")
    public List<WorshipAllianceConf> getWorshipAllianceConfs() {
        return worshipAllianceConfs;
    }

    @MessageField(name = "kmc")
    public List<KingdomMemberConf> getKingdomMemberConfs() {
        return kingdomMemberConfs;
    }

    @MessageField(name = "kpc")
    public List<KingdomPackageConf> getKingdomPackageConfs() {
        return kingdomPackageConfs;
    }
    
    @MessageField(name = "vcpc")
    public List<ViceCityPackageConf> getViceCityConfs() {
        return viceCityPackageConfs;
    }
    
    @MessageField(name = "c_m_c")
    public List<CityMemberConf> getCityMemberConfs() {
        return cityMemberConfs;
    }


    @MessageField(name = "ics")
    public List<InviteConf> getInviteConfs() {
        return inviteConfs;
    }

    @MessageField(name = "arcs")
    public List<AllianceRankConf> getAllianceRankConfs() {
        return allianceRankConfs;
    }

    @MessageField(name = "matcs")
    public List<Integer> getMaterialConfs() {
        return materialConfs;
    }

    @MessageField(name = "mrcs")
    public List<CrossMilitaryRankConf> getMilitaryRankConfs() {
        return militaryRankConfs;
    }

    @MessageField(name = "arbc")
    public List<AllianceRaidBaseConf> getAllianceRaidBaseConfs() {
        return allianceRaidBaseConfs;
    }

    @MessageField(name = "artc")
    public List<AllianceRaidTroopConf> getAllianceRaidTroopConfs() {
        return allianceRaidTroopConfs;
    }

    @MessageField(name = "arec")
    public List<AllianceRaidEffectConf> getAllianceRaidEffectConfs() {
        return allianceRaidEffectConfs;
    }

    @MessageField(name = "alliance_hieron_skill")
    public List<AllianceSkillConf> getAllianceHieronSkillConfs() {
        return allianceHieronSkillConfs;
    }

    @MessageField(name = "random_task")
    public List<RandomTaskConf> getRandomTask() {
        return randomTask;
    }

    @MessageField(name = "random_task_ext_rwd")
    public List<RandomTaskExtReward> getRandomTaskExtReward() {
        return randomTaskExtReward;
    }

    @MessageField(name = "pet")
    public PetConfs getPetConfs() {
        return petConfs;
    }
    public void setPetConfs(PetConfs petConfs) {
        this.petConfs = petConfs;
    }

    @MessageField(name = "badges")
    public List<BadgeConf> getBadgeConfs() {
        return badgeConfs;
    }


    @MessageField(name = "pve")
    public List<PveConf> getPveConfs() {
        return pveConfs;
    }
    @MessageField(name = "shopin")
    public List<ShopinResConf> getShopinResConfs() {
        return shopinResConfs;
    }


    @MessageField(name = "block")
    public List<LandBlockConf> getBlockConfs() {
        return blockConfs;
    }

    @MessageField(name = "block1")
    public List<LandBlockConf> getBlockConfs1() {
        return blockConfs1;
    }

    @MessageField(name = "block_cp")
    public List<BlockCheckPointConf> getBlockCheckPointConfs() {
        return blockCheckPointConfs;
    }


    @MessageField(name = "heros")
    public List<HeroConf> getHeroConfs() {
        return heroConfs;
    }

    @MessageField(name = "heroskins")
    public List<HeroSkinConf> getHeroSkinConfs() {
        return heroSkinConfs;
    }
    
    @MessageField(name = "hero_skills")
    public List<HeroSkillConf> getHeroSkillConfs() {
        return heroSkillConfs;
    }
    
    @MessageField(name = "hero_active_skills")
    public List<HeroActiveSkillConf> getHeroActiveSkillConfs() {
        return heroActiveSkillConfs;
    }

    @MessageField(name = "heros_lv")
    public List<HeroLevelCostConf> getHeroLevelCostConfs() {
        return heroLevelCostConfs;
    }
    
    @MessageField(name = "heros_skill_lv")
    public List<HeroSkillLevelCostConf> getHeroSkillLevelCostConfs(){
        return heroSkillLevelCostConfs;
    }
    
    @MessageField(name="hero_super_attr")
    public List<HeroSuperAttributeConf> getHeroSuperAttributeConfs() {
        return heroSuperAttributeConfs;
    }
    
    @MessageField(name="hero_super_exp")
    public List<HeroSuperAttributeExpConf> getHeroSuperAttributeExpConfs() {
        return heroSuperAttributeExpConfs;
    }
    
    @MessageField(name = "pros")
    public List<ProsperConf> getProsperConfs() {
        return prosperConfs;
    }

    @MessageField(name = "buff")
    public List<SpellBuffConf> getSpellBuffConfs() {
        return spellBuffConfs;
    }

    @MessageField(name = "a_spe")
    public List<ActiveSpellConf> getActiveSpellConfs() {
        return activeSpellConfs;
    }

    @MessageField(name = "p_spe")
    public List<PassiveSpellConf> getPassiveSpellConfs() {
        return passiveSpellConfs;
    }

    @MessageField(name = "w_s")
    public List<WorldStageConf> getWorldStageConfs() {
        return worldStageConfs;
    }

    @MessageField(name = "zones")
    public List<MapZoneConf> getMapZoneConfs() {
        return mapZoneConfs;
    }

    @MessageField(name = "w_missions")
    public List<WorldMissionConf> getWorldMissionConfs() {
        return worldMissionConfs;
    }

    @MessageField(name = "d_tower")
    public List<DefenceTowerConf> getDefenceTowerConfs() {
        return defenceTowerConfs;
    }

    @MessageField(name = "d_tower_spell")
    public List<DefenceTowerSpellConf> getDefenceTowerSpellConfs() {
        return defenceTowerSpellConfs;
    }

    @MessageField(name = "rem_kill")
    public List<RemKillBaseConf> getRemKillBaseConfs() {
        return remKillBaseConfs;
    }
    
    @MessageField(name = "same_gids")
    public List<SameGidConf> getSameGidConfs(){
        return sameGidConfs;
    }

    @MessageField(name = "energe_ore")
    public List<HighEnergeOreFarmConf> getHighEnergeOreFarmConfs() {
        return highEnergeFarmConfs;
    }
    
    @MessageField(name = "diligence")
    public List<DiligenceConf> getDiligenceConfs() {
        return diligenceConfs;
    }
    
    @MessageField(name = "eff_order")
    public List<EffectOrderConf> getEffectOrderConfs(){
        return effectOrderConfs;
    }
    
    @MessageField(name = "packs_gift")
    public List<PacksGiftConf> getPacksGiftConfs(){
        return packsGiftConfs;
    }

    @MessageField(name = "wrd_bs_d_r")
    public List<WorldBossLevelConf> getWorldBossLevelCofns() {
        return worldBossLevelCofns;
    }

    @MessageField(name = "wrd_bs_r_r")
    public List<WorldBossRankRewardConf> getWorldBossRankRewardConfs() {
        return worldBossRankRewardConfs;
    }
    
    @MessageField(name = "wrd_bs_n_r_r")
    public List<WorldBossRankRewardConf> getWorldBossNewRankRewardConfs() {
        return worldBossNewRankRewardConfs;
    }

    @MessageField(name = "wuc")
    public List<WarriorUpgradeConf> getWarriorUpgradeConfs() {
        return warriorUpgradeConfs;
    }

    @MessageField(name = "help")
    public List<GameHelpConf> getGameHelpConfs() {
        return gameHelpConfs;
    }

    @MessageField(name = "smlc")
    public List<SummonMonsterLevelConf> getSummonMonsterLevelConf() {
        return summonMonsterLevelConf;
    }

    @MessageField(name = "a_d_b_c")
    public List<AllianceDailyBossIndexConf> getAllianceDailyBossConf() {
        return allianceDailyBossConf;
    }
    
    @MessageField(name = "diamonds")
    public List<DiamondConf> getDiamondConfs() {
        return diamondConfs;
    }

    @MessageField(name = "td_t")
    public List<TowerConf> getTowerConfs() {
        return towerConfs;
    }

    @MessageField(name = "td_m")
    public List<TowerDefenceMonsterConf> getTowerDefenceMonsterConfs() {
        return towerDefenceMonsterConfs;
    }

    @MessageField(name = "td_l")
    public List<TowerDefenceLevelConf> getTowerDefenceLevelConfs() {
        return towerDefenceLevelConfs;
    }

    @MessageField(name = "td_p")
    public List<TowerDefencePowerConf> getTowerDefencePowerConfs() {
        return towerDefencePowerConfs;
    }

    @MessageField(name = "td_item")
    public List<TowerDefenceItemConf> getTowerDefenceItemConfs() {
        return towerDefenceItemConfs;
    }
    
    @MessageField(name = "end_sh")
    public List<EndlessShopConf> getEndlessShopConfs() {
        return endlessShopConfs;
    }

    @MessageField(name = "td_w_rank")
    public List<TowerDefenceWeekRankConf> getTowerDefenceWeekRankConfs() {
        return towerDefenceWeekRankConfs;
    }

    @MessageField(name = "city_weapon")
    public List<InCityTDWeaponConf> getInCityTDWeaponConfs() {
        return inCityTDWeaponConfs;
    }

    @MessageField(name = "city_monster")
    public List<InCityTDMonsterConf> getInCityTDMonsterConfs() {
        return inCityTDMonsterConfs;
    }
    
    @MessageField(name = "city_stage")
    public List<InCityTDStageConf> getInCityTDStageConfs() {
        return inCityTDStageConfs;
    }
    
    
    @MessageField(name = "ca_stage", comments = "城内战活动关卡")
    public List<InCityWarActivityStageConf> getInCityWarActivityStageConfs() {
        return inCityWarActivityStageConfs;
    }

    @MessageField(name = "ca_monster", comments = "城内战活动怪物")
    public List<InCityWarActivityMonsterConf> getInCityWarActivityMonsterConfs() {
        return inCityWarActivityMonsterConfs;
    }

    @MessageField(name = "ca_weapon", comments = "城内战活动武器")
    public List<InCityWarActivityWeaponConf> getInCityWarActivityWeaponConfs() {
        return inCityWarActivityWeaponConfs;
    }

    @MessageField(name="ca_lvs", comments = "城内战难度等级,格式：point")
    public List<Integer> getStageLevels(){
        return incityWarActivityEtNeedPoints;
    };

    @MessageField(name = "ca_weapon_l", comments = "城内战活动武器升级")
    public List<InCityWarActivityWeaponLevelConf> getInCityWarActivityWeaponLevelConfs() {
        return inCityWarActivityWeaponLevelConfs;
    }

    @MessageField(name = "ca_weapon_s", comments = "城内战活动武器技能")
    public List<InCityWarActivityWeaponSkillConf> getInCityWarActivityWeaponSkillConfs() {
        return inCityWarActivityWeaponSkillConfs;
    }

    @MessageField(name = "ca_rank", comments = "城内战排名奖励")
    public List<InCityWarActivityRankConf> getInCityWarActivityRankConfs() {
        return inCityWarActivityRankConfs;
    }

    @MessageField(name = "ca_c_l", comments = "城内战核心芯片配置")
    public List<InCityWarActivityCoreChipConf> getInCityWarActivityCpuLevels() {
        return inCityWarActivityCoreChipConfs;
    }

    @MessageField(name = "ca_e_c", comments = "城内战强化芯片配置")
    public List<InCityWarActivityEnhanceChipConf> getInCityWarActivityEnhanceChips() {
        return inCityWarActivityEnhanceChipConfs;
    }
    @MessageField(name = "zombie_p_play_c")
    public List<ZombiePetPlayConf> getZombiePetPlayConfs() {
        return zombiePetPlayConfs;
    }
    
    @MessageField(name = "zombie_p_hi_c")
    public List<ZombiePetHiConf> getZombiePetHiConfs() {
        return zombiePetHiConfs;
    }
    
    @MessageField(name = "zombie_p_plot_c")
    public List<ZombiePetPlotConf> getZombiePetPlotConfs() {
        return zombiePetPlotConfs;
    }
    
    @MessageField(name = "zombie_p_que_c")
    public List<ZombiePetQuestionConf> getZombiePetQuestionConfs() {
        return zombiePetQuestionConfs;
    }
    
    @MessageField(name = "zombie_p_collect_c")
    public List<ZombiePetCollectConf> getZombiePetCollectConfs() {
        return zombiePetCollectConfs;
    }
    
    @MessageField(name = "bio_skills")
    public List<ZombieSoliderSkillConf> getZombieSoliderSkillConfs() {
        return zombieSoliderSkillConfs;
    }

    @MessageField(name = "comeback_reward_c")
    public List<ComebackGameRewardConf> getComebackGameRewardConfs() {
        return comebackGameRewardConfs;
    }
    
    @MessageField(name = "wildmap")
    public LegendBigMapParamsConf getLegendBigMapParamsConf() {
        return legendBigMapParamsConf;
    }
    
    public void setLegendBigMapParamsConf(LegendBigMapParamsConf legendBigMapParamsConf) {
        this.legendBigMapParamsConf = legendBigMapParamsConf;
    }

    @MessageField(name = "lw_c_c")
    public LegendWarConstantConf getLegendWarConstantConf() {
        return legendWarConstantConf;
    }

    public void setLegendWarConstantConf(LegendWarConstantConf legendWarConstantConf) {
        this.legendWarConstantConf = legendWarConstantConf;
    }

    @MessageField(name = "stage_plot_c")
    public List<StagePlotConf> getStagePlotConfs() {
        return stagePlotConfs;
    }
    
    @MessageField(name = "stage_task_c", comments = "阶段任务默认配置")
    public List<StageTaskConf> getStageTaskConfs() {
        return stageTaskConfs;
    }

    @MessageField(name = "stage_task_c1", comments = "阶段任务ABtest的对比配置")
    public List<StageTaskConf> getStageTaskConfs1() {
        return stageTaskConfs1;
    }

    @MessageField(name="d_e_i")
    public List<DungeonExplorerItemConf> getDungeonExplorerItemConfList(){
        return dungeonExplorerItemConfList;
    }

    @MessageField(name = "d_e_b")
    public List<DungeonExplorerBuffConf> getDungeonExplorerBuffConfList() {
        return dungeonExplorerBuffConfList;
    }

    @MessageField(name = "d_e_r")
    public List<DungeonExplorerRankingRewardConf> getDungeonExplorerRankingRewardList() {
        return dungeonExplorerRankingRewardList;
    }

    @MessageField(name = "d_z_r")
    public int getDungeonZombiesRate() {
        return dungeonZombiesRate;
    }

    @MessageField(name = "all_sta_task_c")
    public List<AllianceStageTaskConf> getAllianceStageTaskConfs() {
        return allianceStageTaskConfs;
    }

    @MessageField(name = "expemap")
    public ExpeditionBigMapParamsConf getExpeditionBigMapParamsConf() {
        return expeditionBigMapParamsConf;
    }

    public void setExpeditionBigMapParamsConf(ExpeditionBigMapParamsConf expeditionBigMapParamsConf) {
        this.expeditionBigMapParamsConf = expeditionBigMapParamsConf;
    }

    @MessageField(name = "zom_p_g_c")
    public List<ZombiePetGiftConf> getZombiePetGiftConfs() {
        return zombiePetGiftConfs;
    }

    @MessageField(name = "zom_p_skill_c")
    public List<ZombiePetSkillLevelConf> getZombiePetSkillLevelConfs() {
        return zombiePetSkillLevelConfs;
    }

    @MessageField(name = "d_c_g", comments = "地牢治疗部队花费")
    public int getDungeonCureArmyCostMojo() {
        return dungeonCureArmyCostMojo;
    }

    public void setDungeonCureArmyCostMojo(int dungeonCureArmyCostMojo) {
        this.dungeonCureArmyCostMojo = dungeonCureArmyCostMojo;
    }

    public void setDungeonClearOutCost(int cost) {
        this.dungeonClearOutCost = cost;
    }

    @MessageField(name = "d_c_o_c", comments = "地牢扫荡金额")
    public int getDungeonClearOutCost() {
        return dungeonClearOutCost;
    }

    @MessageField(name = "d_c_t_l", comments = "地牢治疗次数限制")
    public Integer getDungeonCrueTimesLimit() {
        return GlobalConf.instance.getDungeonCureTimesLimit();
    }

    @MessageField(name = "d_f_b_t_l", comments = "地牢战斗于boss的次数限制")
    public Integer getDungeonFightBossTimesLimit() {
        return GlobalConf.instance.getDungeonFightBossTimesLimit();
    }

    @MessageField(name = "d_c_o_b_l", comments = "地牢扫荡上次基础等级")
    public Integer getDungeonCanClearOutBaseValue() {
        return GlobalConf.instance.getDungeonCanClearOutBaseValue();
    }

    public void setDungeonZombiesRate(Integer dungeonZombiesRate) {
        this.dungeonZombiesRate = dungeonZombiesRate;
    }

    @MessageField(name = "titan_confs")
    public TitanConfs getTitanConfs() {
        return titanConfs;
    }

	public void setTitanConfs(TitanConfs titanConfs) {
		this.titanConfs = titanConfs;
	}
	
	@MessageField(name = "titan_skin_cs")
	public List<TitanSkinConf> getTitanSkinConfs() {
		return titanSkinConfs;
	}
	
	@MessageField(name = "titan_skin_star_cs")
	public List<TitanSkinStarConf> getTitanSkinStarConfs() {
		return titanSkinStarConfs;
	}

	@MessageField(name = "titan_skill_star_cs")
	public List<TitanSkillStarConf> getTitanSkillStarConfs() {
		return titanSkillStarConfs;
	}
	
	@MessageField(name = "titan_equip_p_cs")
	public List<TitanEquipPartsConf> getTitanEquipPartsConfs() {
		return titanEquipPartsConfs;
	}
	
	@MessageField(name = "titan_equip_sk_cs")
	public List<TitanEquipSkillsConf> getTitanEquipSkillsConfs() {
		return titanEquipSkillsConfs;
	}

    @MessageField(name = "st_war_k_s")
    public List<ActivityScorePoint> getStWarKillScores() {
        return stWarKillScores;
    }

    public void setStWarKillScores(List<ActivityScorePoint> stWarKillScores) {
        this.stWarKillScores = stWarKillScores;
    }
    
    @MessageField(name = "eng_confs")
    public List<EnergyConf> getEnergyConfs() {
        return energyConfs;
    }
    
    @MessageField(name = "a_a_c")
    public List<ArmamentAchievementConf> getArmamentAchievementConfs() {
		return armamentAchievementConfs;
	}

    @MessageField(name = "a_b_c")
	public List<ArmamentBoxConf> getArmamentBoxConfs() {
		return armamentBoxConfs;
	}

    @MessageField(name = "a_s_c")
	public List<ArmamentSkillConf> getArmamentSkillConfs() {
		return armamentSkillConfs;
	}

    @MessageField(name = "a_b_c_c")
	public List<ArmamentBoxCertainConf> getArmamentBoxCertainConfs() {
		return armamentBoxCertainConfs;
	}

    @MessageField(name = "a_d_c")
	public List<ArmamentDetailsConf> getArmamentDetailsConfs() {
		return armamentDetailsConfs;
	}
    
    @MessageField(name = "pow_lv")
    public List<PowerLevelConf> getPowerLevelConfs() {
        return powerLevelConfs;
    }
    
    @MessageField(name = "pow_ta")
    public List<PowerTargetConf> getPowerTargetConfs() {
        return powerTargetConfs;
    }
    
    @MessageField(name = "pow_bu")
    public Map<Integer, List<Integer>> getPowerBuildingConfMap() {
        return powerBuildingConfMap;
    }
    
    public void setPowerBuildingConfMap(Map<Integer, List<Integer>> confMap) {
        powerBuildingConfMap = confMap;
    }
    
    @MessageField(name = "pow_eq")
    public List<PowerEquipConf> getPowerEquipConfs() {
        return powerEquipConfs;
    }
    
    @MessageField(name = "pow_ti")
    public List<PowerTitanConf> getPowerTitanConfs() {
        return powerTitanConfs;
    }
    
    @MessageField(name = "pow_zo")
    public List<PowerZombieConf> getPowerZombieConfs() {
        return powerZombieConfs;
    }
    
    @MessageField(name = "pow_he")
    public List<PowerHeroConf> getPowerHeroConfs() {
        return powerHeroConfs;
    }
    
    @MessageField(name = "pow_ju")
    public List<PowerJumpConf> getPowerJumpConfs() {
        return powerJumpConfs;
    }

    @MessageField(name = "pow_fi")
    public List<PowerFighterConf> getPowerFighterConfs() {
        return powerFighterConfs;
    }
    
    @MessageField(name = "pow_div")
    public PowerDivisorConf getPowerDivisorConf() {
        return powerDivisorConf;
    }
    
    public void setPowerDivisorConf(PowerDivisorConf powerDivisorConf) {
        this.powerDivisorConf = powerDivisorConf;
    }
    
    @MessageField(name = "gvg_item")
    public List<GvgItemConf> getGvgItemConfs() {
        return gvgItemConfs;
    }

    @MessageField(name = "emoji")
    public List<EmojiConf> getEmojiConfs() {
        return emojiConfs;
    }
    
    @MessageField(name = "deco")
    public List<DecorateConf> getDecoConfs() {
        return decoConfs;
    }
    
    @MessageField(name = "deco_block")
    public List<Integer> getDecoBlockConfs() {
        return decoBlockConfs;
    }

    @MessageField(name = "deco_access_list")
    public List<DecoAccessConf> getDecoAccessConfList() {
        return decoAccessConfList;
    }
    
    @MessageField(name = "tk_item")
    public List<TKItemConf> getTKItemConfs() {
        return tkItemConfs;
    }
    
    @MessageField(name = "tk_dice")
    public List<TKDiceConf> getTkDiceConfs() {
		return tkDiceConfs;
	}

    @MessageField(name = "tk_dice_buff")
	public List<TKDiceBuffConf> getTKDiceBuffConfs() {
		return TKDiceBuffConfs;
	}
    
    @MessageField(name = "deco_dock")
    public List<DecorateDockConf> getDecorateDockConfs() {
        return decoDockConfList;
    }

    @MessageField(name = "deco_patch")
    public List<DecoratePatchConf> getDecoratePatchConfs() {
        return decoratePatchConfList;
    }
    
    @MessageField(name = "all_popolarity_lvs")
    public List<AlliancePopularityLevelConf> getAlliancePopularityLevelConfs() {
		return alliancePopularityLevelConfs;
	}
    
    @MessageField(name = "all_popolarity_rewards")
    public List<AlliancePopularityRewardConf> getAlliancePopularityRewardConfs() {
		return alliancePopularityRewardConfs;
	}

    @MessageField(name = "all_popolarity_effs")
    public List<AlliancePopularityEffectConf> getAlliancePopularityEffectConfs() {
		return alliancePopularityEffectConfs;
	}

    @MessageField(name = "rw_stage")
    public List<RoyalWarStageConf> getRoyalWarStageConfs() {
        return royalWarStageConfs;
    }

    @MessageField(name = "royalemap")
    public RoyalBigMapParamsConf getRoyalBigMapParamsConf() {
        return royalBigMapParamsConf;
    }

    @MessageField(name = "rw_inspire_cost")
    public List<RoyalWarInspireCostConf> getRoyalWarInspireCostConfs() {
        return royalWarInspireCostConfs;
    }

    @MessageField(name = "rw_inspire")
    public List<RoyalWarInspireConf> getRoyalWarInspireConfs() {
        return royalWarInspireConfs;
    }

    @MessageField(name = "rw_item")
    public List<RoyalWarItemConf> getRoyalWarItemConfs() {
        return royalWarItemConfs;
    }
    
    @MessageField(name = "rw_airdrops")
    public List<RoyalWarAirdropConf> getRoyalWarAirdropConfs() {
		return royalWarAirdropConfs;
	}

    public void setRoyalBigMapParamsConf(RoyalBigMapParamsConf royalBigMapParamsConf) {
        this.royalBigMapParamsConf = royalBigMapParamsConf;
    }

    @MessageField(name = "r_w_c_c")
    public RoyalWarConstantConf getRoyalWarConstantConf() {
        return royalWarConstantConf;
    }

    public void setRoyalWarConstantConf(RoyalWarConstantConf conf) {
        this.royalWarConstantConf = conf;
    }

    public void setFighterConfs(FighterConfs fighterConfs) {
        this.fighterConfs = fighterConfs;
    }

    @MessageField(name = "fighter_confs")
    public FighterConfs getFighterConfs() {
        return fighterConfs;
    }

    @MessageField(name = "pv_cnf")
    public List<PlayVideoConf> getPlayVideoConfs() {
        return playVideoConfs;
    }

    @MessageField(name = "trail_item")
    public List<TrailItemConf> getTrailItemConfs() {
        return trailItemConfs;
    }

    @MessageField(name = "trail_titan")
    public List<TrailTitanConf> getTrailTitanConfs() {
        return trailTitanConfs;
    }

    @MessageField(name = "trail_warplane")
    public List<TrailWarplaneConf> getTrailWarplaneConfs() {
        return trailWarplaneConfs;
    }

    @MessageField(name = "trail_buff")
    public List<TrailBuffGroupConf> getTrailBuffGroupConfs() {
        return trailBuffGroupConfs;
    }

    @MessageField(name = "ug_t_c")
    public List<UnrivaledGameTalentConf> getUnrivaledGameTalentConfs() {
        return unrivaledGameTalentConfs;
    }

    @MessageField(name = "ex_sb")
    public List<SeaBuyConf2> getSeaBuyConf2Lists() {
        return seaBuyConf2Lists;
    }
    
    @MessageField(name = "sur_w_c_c")
    public SurvivalWarConstantConf getSurvivalWarConstantConf() {
        return survivalWarConstantConf;
    }

    public void setSurvivalWarConstantConf(SurvivalWarConstantConf conf) {
        this.survivalWarConstantConf = conf;
    }

    @MessageField(name = "sur_w_node_lv_c")
    public List<SurvivalWarNodeLevelConfig> getSurvivalWarNodeLevelConfigs() {
        return survivalWarNodeLevelConfigs;
    }

    @MessageField(name = "sur_w_item_c")
    public List<SurvivalWarItemConf> getSurvivalWarItemConfs() {
        return survivalWarItemConfs;
    }

    @MessageField(name = "sur_w_a_c")
    public List<SurvivalWarAirdropConf> getSurvivalWarAirdropConfs() {
        return survivalWarAirdropConfs;
    }

    public List<SurvivalWarPayStageRewardConf> getSurvivalWarPayStageRewardConfs() {
        return survivalWarPayStageRewardConfs;
    }

    public List<SurvivalWarStageRewardConf> getSurvivalWarStageRewardConfs() {
        return survivalWarStageRewardConfs;
    }

    @MessageField(name = "sur_alli_ladder_conf")
    public List<SurvivalWarAlliLadderScoreConf> getSurvivalWarAlliLadderScoreConfs() {
        return survivalWarAlliLadderScoreConfs;
    }

    @MessageField(name = "sur_user_ladder_conf")
    public List<SurvivalWarUserLadderScoreConf> getSurvivalWarUserLadderScoreConfs() {
        return survivalWarUserLadderScoreConfs;
    }

    @MessageField(name = "sur_w_n_c")
    public List<SurvivalWarNodeConfig> getSurvivalWarNodeConfigs() {
        return survivalWarNodeConfigs;
    }
    
    @MessageField(name = "sw_inspire_cost")
    public List<SurvivalWarInspireCostConf> getSurvivalWarInspireCostConfs() {
        return survivalWarInspireCostConfs;
    }

    @MessageField(name = "sw_inspire")
    public List<SurvivalWarInspireConf> getSurvivalWarInspireConfs() {
        return survivalWarInspireConfs;
    }
    
    @MessageField(name = "sw_kill_c")
    public List<SurvivalWarKillConf> getSurvivalWarKillConfs(){
    	return survivalWarKillConfs;
    }
    
    @MessageField(name = "s_w_stage_c")
    public List<SurvivalWarStageConfig> getSurvivalWarStageConfigs(){
    	return survivalWarStageConfs;
    }
    
    @MessageField(name = "sw_alli_r_c")
    public List<SurvivalWarAlliRewardConf> getSurvivalWarAlliRewardConfs(){
    	return survivalWarAlliRewardConfs;
    }

    @MessageField(name = "u_m_e_c")
    public List<UnrivaledMonthlyEnhanceConf> getUnrivaledMonthlyEnhanceConf() {
        return unrivaledMonthlyEnhanceConf;
    }

    @MessageField(name = "u_m_e_l_c")
    public List<UnrivaledMonthlyEnhanceLevelConf> getUnrivaledMonthlyEnhanceLevelConfList() {
        return unrivaledMonthlyEnhanceLevelConfList;
    }

    @MessageField(name = "u_m_i_c")
    public List<UnrivaledMonthlyItemConf> getUnrivaledMonthlyItemConf() {
        return unrivaledMonthlyItemConf;
    }
    
    @MessageField(name = "e_w_item_c")
    public List<ExpeditionWarItemConf> getExpeditionWarItemConfs() {
        return expeditionWarItemConfs;
    }

    @MessageField(name = "t_l_t_c")
    public List<TimeLimitTaskConf> getTimeLimitTaskConfs() {
        return timeLimitTaskConfs;
    }

    @MessageField(name = "t_l_t_g_c")
    public List<TimeLimitTaskGroupConf> getTimeLimitTaskGroupConfs() {
        return timeLimitTaskGroupConfs;
    }

    @MessageField(name = "e_l_c")
    public Map<Integer, List<com.camelgames.doomsdayserver.gameplay13885.HeroEquipmentModels.HeroEquipLevelConf>> getHeroEquipLevelConfs() {
        return heroEquipLevelConfs;
    }

    @MessageField(name = "e_m_l_c")
    public Map<Integer, List<com.camelgames.doomsdayserver.gameplay13885.HeroEquipmentModels.HeroEquipMasteryLevelConf>> getHeroEquipMasteryLevelConfs() {
        return heroEquipMasteryLevelConfs;
    }

    @MessageField(name = "c_g_c_c")
    public Map<Integer, List<com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCForeverGuardian.CityGuardColorConf>> getCityGuardColorConfs() {
        return cityGuardColorConfs;
    }

    @MessageField(name = "c_g_l_c")
    public Map<Integer, List<com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCForeverGuardian.CityGuardLevelConf>> getCityGuardLevelConfs() {
        return cityGuardLevelConfs;
    }

    @MessageField(name = "fcs_c")
    public List<com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCForeverGuardian.ForeverCitySkillConf> getForeverCitySkillConfs() {
        return foreverCitySkillConfs;
    }

    @MessageField(name = "zom_p_po_c")
    public List<com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCForeverGuardian.ZombiePetPotentialConf> getZombiePetPotentialConfs() {
        return zombiePetPotentialConfs;
    }

    @MessageField(name = "zom_p_bs_c")
    public List<com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCForeverGuardian.ZombiePetBattleSkillConf> getZombiePetBattleSkillConfs() {
        return zombiePetBattleSkillConfs;
    }

    @MessageField(name = "zom_p_param_c")
    public com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCForeverGuardian.ZombiePetParamConf getZombiePetParamConf() {
        return zombiePetParamConf;
    }

    public void setZombiePetParamConf(com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCForeverGuardian.ZombiePetParamConf conf) {
        this.zombiePetParamConf = conf;
    }

    @MessageField(name = "alli_d_so")
    public List<com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave51.ConfAllianceDuelTheme> getAllianceDuelThemes() {
        return allianceDuelThemes;
    }

    @MessageField(name = "alli_d_tl")
    public List<com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave51.ConfAllianceDuelTask> getAllianceDuelTasks() {
        return allianceDuelTasks;
    }

    @MessageField(name = "alli_d_wr")
    public List<com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave51.ConfAllianceDuelWeekReward> getAllianceDuelWeekRewards() {
        return allianceDuelWeekRewards;
    }

    @MessageField(name = "alli_d_r")
    public List<com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave51.ConfAllianceDuelRankReward> getAllianceDuelRankRewards() {
        return allianceDuelRankRewards;
    }

    @MessageField(name = "alli_d_const")
    public com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave51.ConfAllianceDuelConst getAllianceDuelConst() {
        return allianceDuelConst;
    }

    public void setAllianceDuelConst(com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave51.ConfAllianceDuelConst c) {
        this.allianceDuelConst = c;
    }

    @MessageField(name = "an_wrc")
    public List<com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave51.ConfAncientWoundReward> getAncientWoundRewards() {
        return ancientWoundRewards;
    }

    @MessageField(name = "aw_c_c")
    public com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave51.ConfAncientConstant getAncientConstant() {
        return ancientConstant;
    }

    public void setAncientConstant(com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave51.ConfAncientConstant c) {
        this.ancientConstant = c;
    }

    @MessageField(name = "lord_w_c")
    public com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave52.ConfLordWar getLordWarConf() {
        return lordWarConf;
    }

    public void setLordWarConf(com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave52.ConfLordWar c) {
        this.lordWarConf = c;
    }

    @MessageField(name = "l_w_c")
    public com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave52.ConfLeagueWar getLeagueWarConf() {
        return leagueWarConf;
    }

    public void setLeagueWarConf(com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave52.ConfLeagueWar c) {
        this.leagueWarConf = c;
    }

    @MessageField(name = "dw_conf")
    public com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53A.ConfDuelWar getDuelWarConf() {
        return duelWarConf;
    }

    public void setDuelWarConf(com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53A.ConfDuelWar c) {
        this.duelWarConf = c;
    }

    @MessageField(name = "camp_w_const")
    public com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53A.ConfCampWarConstant getCampWarConstantConf() {
        return campWarConstantConf;
    }

    public void setCampWarConstantConf(com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53A.ConfCampWarConstant c) {
        this.campWarConstantConf = c;
    }

    @MessageField(name = "camp_w_n_c")
    public List<com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53A.ConfCampWarNode> getCampWarNodeConfs() {
        return campWarNodeConfs;
    }

    @MessageField(name = "cw_connects")
    public List<com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53A.ConfCampWarConnect> getCampWarConnectConfs() {
        return campWarConnectConfs;
    }

    @MessageField(name = "camp_w_ulr")
    public List<com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53A.ConfCampWarPeerage> getCampWarPeerageConfs() {
        return campWarPeerageConfs;
    }

    @MessageField(name = "camp_w_kp")
    public List<com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53A.ConfCampWarKillPoint> getCampWarKillPointConfs() {
        return campWarKillPointConfs;
    }

    @MessageField(name = "camp_w_item")
    public List<com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53A.ConfCampWarItem> getCampWarItemConfs() {
        return campWarItemConfs;
    }

    @MessageField(name = "cw_inspire")
    public List<com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53A.ConfCampWarInspire> getCampWarInspireConfs() {
        return campWarInspireConfs;
    }

    @MessageField(name = "camp_w_bp")
    public List<com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53A.ConfCampWarBpTask> getCampWarBpTaskConfs() {
        return campWarBpTaskConfs;
    }

    @MessageField(name = "camp_w_node_lv")
    public List<com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53A.ConfCampWarNodeLevel> getCampWarNodeLevelConfs() {
        return campWarNodeLevelConfs;
    }

    @MessageField(name = "camp_w_stage")
    public List<com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53A.ConfCampWarBattleStage> getCampWarBattleStageConfs() {
        return campWarBattleStageConfs;
    }

    @MessageField(name = "mw_conf")
    public com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53B.ConfMatchWar getMatchWarConf() {
        return matchWarConf;
    }

    public void setMatchWarConf(com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch6Wave53B.ConfMatchWar c) {
        this.matchWarConf = c;
    }

    @MessageField(name = "gift_pack_m_c")
    public List<com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPhase2.ConfPackageMilestone> getPackageMsConfs() {
        return packageMsConfs;
    }

    @MessageField(name = "ets_global")
    public com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPhase3.ConfETrialsGlobal getEtsGlobalConf() {
        return etsGlobalConf;
    }

    public void setEtsGlobalConf(com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPhase3.ConfETrialsGlobal c) {
        this.etsGlobalConf = c;
    }

    @MessageField(name = "ets_levels")
    public List<com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPhase3.ConfETrialsLevel> getEtsLevelConfs() {
        return etsLevelConfs;
    }

    @MessageField(name = "ets_monster")
    public List<com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPhase3.ConfETrialsMonster> getEtsMonsterConfs() {
        return etsMonsterConfs;
    }

    @MessageField(name = "ets_regions")
    public List<com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPhase3.ConfETrialsRegion> getEtsRegionConfs() {
        return etsRegionConfs;
    }

    @MessageField(name = "ets_shop")
    public List<com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPhase3.ConfETrialsShop> getEtsShopConfs() {
        return etsShopConfs;
    }

    @MessageField(name = "ets_target")
    public List<com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPhase3.ConfETrialsTarget> getEtsTargetConfs() {
        return etsTargetConfs;
    }

    @MessageField(name = "wrd_bs_q_m_c")
    public List<com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPhase4.ConfWorldBossMilestone> getWorldBossQueenMilestoneConfs() {
        return worldBossQueenMilestoneConfs;
    }

    @MessageField(name = "wrd_bs_i_m_c")
    public List<com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPhase4.ConfWorldBossMilestone> getWorldBossIronMilestoneConfs() {
        return worldBossIronMilestoneConfs;
    }

    @MessageField(name = "stage_task_c2", comments = "阶段任务C配置")
    public List<StageTaskConf> getStageTaskConfs2() {
        return stageTaskConfs2;
    }

    @MessageField(name = "stage_task_c3", comments = "阶段任务D(TLOUS)配置")
    public List<StageTaskConf> getStageTaskConfs3() {
        return stageTaskConfs3;
    }

    @MessageField(name = "stage_task_c4", comments = "阶段任务F(TLOZ)配置")
    public List<StageTaskConf> getStageTaskConfs4() {
        return stageTaskConfs4;
    }

    @MessageField(name = "stage_task_c5", comments = "阶段任务H(Block/TLOZHero)配置")
    public List<StageTaskConf> getStageTaskConfs5() {
        return stageTaskConfs5;
    }

    @MessageField(name = "m_u_o_c", comments = "TLOUS主界面UI解锁配置C")
    public List<com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPhase5.ConfTLOUSUIOpen> getTlousUIOpenConfsC() {
        return tlousUIOpenConfsC;
    }

    @MessageField(name = "m_u_o_c_1", comments = "TLOUS主界面UI解锁配置D")
    public List<com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPhase5.ConfTLOUSUIOpen> getTlousUIOpenConfsD() {
        return tlousUIOpenConfsD;
    }

    @MessageField(name = "m_u_o_c_2", comments = "TLOUS主界面UI解锁配置F")
    public List<com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPhase5.ConfTLOUSUIOpen> getTlousUIOpenConfsF() {
        return tlousUIOpenConfsF;
    }

    @MessageField(name = "m_u_o_c_3", comments = "TLOUS主界面UI解锁配置H")
    public List<com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPhase5.ConfTLOUSUIOpen> getTlousUIOpenConfsH() {
        return tlousUIOpenConfsH;
    }

    @MessageField(name = "g_l_c", comments = "TLOUSUncharted混合关卡配置")
    public List<com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPhase5.ConfGLevel> getTlousUnchartedLevelConfs() {
        return tlousUnchartedLevelConfs;
    }

    @MessageField(name = "g_l_c1", comments = "BlockTLOUSUncharted混合关卡配置")
    public List<com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPhase5.ConfGLevel> getBlockTlousUnchartedLevelConfs() {
        return blockTlousUnchartedLevelConfs;
    }

    @MessageField(name = "tda_const", comments = "塔防争霸常量配置")
    public com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPhase5.ConfTDArenaConst getTdArenaConst() {
        return tdArenaConst;
    }

    public void setTdArenaConst(com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPhase5.ConfTDArenaConst c) {
        this.tdArenaConst = c;
    }

    @MessageField(name = "td_t2", comments = "塔防争霸2.0皮肤炮塔配置")
    public List<TowerConf> getTowerConfs2() {
        return towerConfs2;
    }

    @MessageField(name = "td_t2_skin", comments = "塔防争霸2.0炮塔类型与皮肤道具GID映射")
    public List<com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPhase5.ConfTDTowerSkinMap> getTdTower2SkinMap() {
        return tdTower2SkinMap;
    }
}
