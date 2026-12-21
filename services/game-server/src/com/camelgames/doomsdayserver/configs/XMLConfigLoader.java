package com.camelgames.doomsdayserver.configs;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.apache.commons.lang.StringUtils;
import org.dom4j.DocumentException;

import com.camelgames.Assertion;
import com.camelgames.UnknownException;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.configs.EnergyConf.EnergyLevelConf;
import com.camelgames.doomsdayserver.configs.dungeonexplorer.DungeonExplorerBuffConf;
import com.camelgames.doomsdayserver.configs.dungeonexplorer.DungeonExplorerItemConf;
import com.camelgames.doomsdayserver.configs.dungeonexplorer.DungeonExplorerMapCreateConf;
import com.camelgames.doomsdayserver.configs.dungeonexplorer.DungeonExplorerMonsterConf;
import com.camelgames.doomsdayserver.configs.dungeonexplorer.DungeonExplorerPlayerGrowConf;
import com.camelgames.doomsdayserver.configs.dungeonexplorer.DungeonExplorerRankingRewardConf;
import com.camelgames.doomsdayserver.configs.dungeonexplorer.DungeonExplorerShopConf;
import com.camelgames.doomsdayserver.configs.dungeonexplorer.DungeonNineteenthCellConf;
import com.camelgames.doomsdayserver.configs.minigame.MiniGameChapterConf;
import com.camelgames.doomsdayserver.configs.minigame.MiniGameChapterRewardConf;
import com.camelgames.doomsdayserver.configs.minigame.MiniGameConf;
import com.camelgames.doomsdayserver.configs.minigame.MiniGameLevelConf;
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
import com.camelgames.doomsdayserver.configs.newminigame.UnrivaledGameTalentConf.UnrivaledGameTalentLevelConf;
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
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.antiindulged.AntiIndulgedChargeConf;
import com.camelgames.doomsdayserver.service.antiindulged.AntiIndulgedConstantConf;
import com.camelgames.doomsdayserver.service.antiindulged.AntiIndulgedHolidayConf;
import com.camelgames.doomsdayserver.utils.MD5Util;
import com.camelgames.tools.JsonUtils;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Range;
import com.google.common.collect.RangeMap;
import com.google.common.collect.TreeRangeMap;

public class XMLConfigLoader {
    public static String path = "conf/";

    public static void load() throws Exception {
        loadTeamRacingLevelScoreConf();
        loadWarriorConfig();
        loadBuildingConfig();
        loadDefenceTowerConfig();
        loadGlobal();
        loadWorldInfoConfig();
        loadAllianceBuildingConfig();
        loadBattleSceneConfig();
        loadTechAcademyConfig();
        loadTechVehicleConfig();
        loadSpellConfig();
        loadItemConfig();
        loadUserTaskConfig();
        loadEquipConf();
        loadEquipSynthesisConf();
        loadUserLevelConf();
        loadNewFunctionConf();
        loadMaterialConf();
        loadUserTechConf();
        loadNpcConf();
        loadAllianceTechConfig();
        loadAllianceStoreConfig();
        loadWarriorFormationConfig();
        loadMapFixNodeConfig();
        loadTutorialConfig();
        loadVipConfig();
        loadVipXpConfig();
        loadTroopIntervalConfig();
        loadResourceIntervalConf();
        loadOnlineRewardConfMap();
        loadOfflineMsgConfMap();
        loadTickerConfMap();
        ResourceMineManager.instance.load();
        loadDailyTaskConfMap();
        loadDailyTaskScoreConfMap();
        loadUserProtectConfMap();
        loadUserSkillConfMap();
        loadIOSApnConfMap();
        loadWorshipUserConfMap();
        loadWorshipAllianceConfMap();
        loadKingdomMemberConfMap();
        loadKingdomPackageConfMap();
        loadInviteConfMap();
        loadReviewPopConfMap();
        loadSeaConf();
        loadSeaConf2();
        loadDrawConf();
        loadAllianceRankConf();
        loadAllianceBossConf();
        loadCrossIntervalConfig();
        loadCrossMilitaryRankConfig();
        loadAllianceRaidBaseConfig();
        loadAllianceRaidTroopConfig();
        loadAllianceRaidEffectConfig();
        loadChatKeywordConfig();
        loadAlliVsRewardConfig();
        loadAllianceSkillConfig();
        loadCrossKingdomWarXp();
        loadRandomReward();
        loadPetConfigs();
//        loadRemKillConfigs();
        loadNewRemKillConfigs();
        loadBadgeConfigs();
        loadSTWarConfigs();
        loadAlliMissionConfigs();
        loadQuestionSurveyConfigs();

        loadSummonMonsterRewardConfigs();
        loadSummonMonsterLevelConfigs();
        loadMonsterMinRewardConfigs();

        loadMonthCardShopConfigs();
        loadGoogleConfMap();
        loadCnAlipayConfMap();
        loadCnWxpayConfMap();
        loadPveConfigs();
        loadChatLimitConfigs();
        loadShopinConfigs();
        loadHeroConfigs();
        loadProsperConfig();
        loadWorldStageConfig();
        loadMapZoneConfig();
        loadWorldMissionConfig();
        loadStageTaskConfigs(0, "stage_task.xml");
        loadStageTaskConfigs(1, "stage_task1.xml");
        loadStagePlotConfigs();
        loadSameGidConfigs();
        loadAchieveConfigs();
        loadWeekCardVipConfigs();
        loadViceCityPackageConfMap();
        loadCityMemberConfigs();
        loadHighEnergeOreFarmConfigs();
        loadDiligenceConfigs();
        loadWorldBossConfigs();
        loadWarriorUpgradeConfigs();
        loadGameHelpConfigs();
        loadAllianceDailyBossConfigs();
        loadEffectOrderConfigs();
//        loadPacksGiftConfigs();
        loadAllianceStageTaskConfigs();
        loadCrossChallengerConfig();
        loadDiamondConf();
        loadTowerDefenceConf();
        loadReviewPopUrlConfMap();
        loadSysmailBlackList();
        loadEndlessShopConf();
        loadCityPvpBuffConf();
        loadZombiePetConf();
        //loadZombieTechConf();
        loadZombieGeneConf();
        loadInCityTDConf();
        loadInCityWarActivityConf();
        loadErrorTextConfigs();
        loadComebackGameRewardConfMap();
        loadAntiIndulgedConf();
        loadLegendWorldInfoConfig();
        loadLegendGoalConfigs();
        loadLegendRewardConfigs();
        loadLegendWarMapFixNodeConfig();

        //load地牢探索的道具配置
        loadDungeonExplorerBuffConfigs();
        loadDungeonExplorerItemConfigs();
        loadDungeonExplorerMapCreateConfigs();
        loadDungeonExplorerRankingRewardConfigs();
        loadDungeonExplorerMonsterConfigs();
        loadDungeonExplorerPlayerGrowConfigs();
        loadDungeonExplorerShopConfigs();
        loadDungeonExplorerTitanShopConfigs();
        loadDungeonNineteenthCellConfigs();


        loadExpedtionConfigs();
        loadExpeditionWarMapFixNodeConfig();
        loadExpedtionBuffConfigs();
        loadExpedtionScoreConfigs();
        loadExpeditionRewardConfigs();
        loadItemMojoConf();

        loadTitanConfigs();
        loadWarriorAddSkill();
        loadEnergyConfig();
        loadArmamentConfig();
        loadPowerAssessmentConfig();
        loadTeamRacingMapConfig();
        loadTransportConfig();

        loadGVGConfig();
        loadEmojiConf();

        loadSafeCodeConfigs();
        loadDecorateConf();
        loadDecoAccess();

        loadTKGVGConfig();

        loadMiniGameConfMap();
        loadNewMiniGameConfigs();
        loadAlliancePopularityConfig();

        // 吃鸡
        loadRoyalConfigs();
        loadFighterConfigs();
        loadSpyLimitConfigs();
        loadEmergencyTrainingConfigs();
        loadSurvivalWarConfig();
        loadUnrivaledMonthlyConfig();

        XpManager.instance.load();
    }

    private static void loadEmergencyTrainingConfigs() throws Exception {
        for (int i = 1; i <= GlobalConf.instance.getTrailMapCount(); i++) {
            Map map = ConfUtil.readETStageData(path + "trial_map/ET_Map_" + i + ".json");
            ETGraphConf graphConf = ETGraphConfManager.instance.getGraphConfMap().computeIfAbsent(i, k -> new ETGraphConf());
            List elements = (List) map.get("elementDataList");
            for (Object ele : elements) {
                Map em = (Map) ele;
                int id = (int) em.get("id");
                ETNodeConf node = graphConf.getGraphs().computeIfAbsent(id, k -> new ETNodeConf(id));
                node.init(em);
                if (em.containsKey("connections")) {
                    List cList = (List) em.get("connections");
                    for (Object idx : cList) {
                        ETNodeConf cNode = graphConf.getGraphs().computeIfAbsent((int) idx, k -> new ETNodeConf((int) idx));
                        node.addConnection(cNode);
                        cNode.addConnection(node);
                    }
                }
                if (node.isStart()) {
                    graphConf.setStart(node.getId());
                } else if (node.isEnd()) {
                    graphConf.setEnd(node.getId());
                }
            }
            for (ETNodeConf nodeConf : graphConf.getGraphs().values()) {
                if (nodeConf.hasChildren()) {
                    for (int cId : nodeConf.getChildren()) {
                        ETNodeConf child = graphConf.getGraphs().get(cId);
                        child.setParent(nodeConf.getId());
                    }
                }
            }
        }

        Sheet sheet = Sheet.readSheet(path + "trial_monster.xml");
        for (Row row : sheet.rows) {
            TrailMonsterConf conf = new TrailMonsterConf();
            conf.init(row);
            ConfigManager.getInstance().getTrailMonsterConfMap().put(conf.getId(), conf);
        }

        sheet = Sheet.readSheet(path + "trial_buff.xml");
        for (Row row : sheet.rows) {
            TrailBuffConf conf = new TrailBuffConf();
            conf.init(row);
            ConfigManager.getInstance().getTrailBuffConfMap().put(conf.getId(), conf);
        }

        sheet = Sheet.readSheet(path + "trial_soilder.xml");
        for (Row row : sheet.rows) {
            TrailSoldierConf conf = new TrailSoldierConf();
            conf.init(row);
            ConfigManager.getInstance().getTrailSoldierConfMap().put(conf.getId(), conf);
        }

        sheet = Sheet.readSheet(path + "trial_hospital.xml");
        for (Row row : sheet.rows) {
            TrailHospitalConf conf = new TrailHospitalConf();
            conf.init(row);
            ConfigManager.getInstance().getTrailHospitalConfMap().put(conf.getId(), conf);
        }

        sheet = Sheet.readSheet(path + "trial_titan.xml");
        for (Row row : sheet.rows) {
            TrailTitanConf conf = new TrailTitanConf();
            conf.init(row);
            ConfigManager.getInstance().getTrailTitanConfMap().computeIfAbsent(conf.getTypeId(), k -> new ArrayList<>()).add(conf);
        }
        for (List<TrailTitanConf> confs : ConfigManager.getInstance().getTrailTitanConfMap().values()) {
            confs.sort(Comparator.comparing(TrailTitanConf::getId));
        }

        sheet = Sheet.readSheet(path + "trial_warPlane.xml");
        for (Row row : sheet.rows) {
            TrailWarplaneConf conf = new TrailWarplaneConf();
            conf.init(row);
            ConfigManager.getInstance().getTrailWarplaneConfs().add(conf);
        }
        ConfigManager.getInstance().getTrailWarplaneConfs().sort(Comparator.comparing(TrailWarplaneConf::getId));

        sheet = Sheet.readSheet(path + "trial_randomGrow.xml");
        for (Row row : sheet.rows) {
            TrailRandomGrowConf conf = new TrailRandomGrowConf();
            conf.init(row);
            ConfigManager.getInstance().getTrailRandomGrowConfMap().put(conf.getId(), conf);
        }

        sheet = Sheet.readSheet(path + "trial_shop.xml");
        for (Row row : sheet.rows) {
            TrailShopConf conf = new TrailShopConf();
            conf.init(row);
            ConfigManager.getInstance().getTrailShopConfMap().put(conf.getId(), conf);
        }

        sheet = Sheet.readSheet(path + "trial_box.xml");
        for (Row row : sheet.rows) {
            TrailBoxConf conf = new TrailBoxConf();
            conf.init(row);
            ConfigManager.getInstance().getTrailBoxConfMap().put(conf.getId(), conf);
        }

        sheet = Sheet.readSheet(path + "trial_item.xml");
        Map<Integer, TrailItemConf> itemConfMap = ConfigManager.getInstance().getTrailItemConfMap();
        for (Row row : sheet.rows) {
            int gid = row.getCellByName("gid").getInt();
            TrailItemConf conf = itemConfMap.get(gid);
            if (conf == null) {
                conf = new TrailItemConf();
                conf.init(row);
                itemConfMap.put(conf.gid, conf);
            }
            conf.addLevelConf(row);
        }

        sheet = Sheet.readSheet(path + "trial_buffGroup.xml");
        for (Row row : sheet.rows) {
            TrailBuffGroupConf conf = new TrailBuffGroupConf();
            conf.init(row);
            ConfigManager.getInstance().getTrailBuffGroupConfMap().put(conf.getId(), conf);
        }

        for (TrailRandomGrowConf conf : ConfigManager.getInstance().getTrailRandomGrowConfMap().values()) {
            conf.checkValid();
        }

        sheet = Sheet.readSheet(path + "trial_randomEvent.xml");
        for (Row row : sheet.rows) {
            TrailRandomEventConf conf = new TrailRandomEventConf();
            conf.init(row);
            ConfigManager.getInstance().getTrailRandomEventConfMap().put(conf.getGroupId(), conf);
        }

        sheet = Sheet.readSheet(path + "trial_randomEventValue.xml");
        for (Row row : sheet.rows) {
            TrailRandomEventValueConf conf = new TrailRandomEventValueConf();
            conf.init(row);
            ConfigManager.getInstance().getTrailRandomEventValueConfMap().put(conf.getId(), conf);
        }
    }

    private static void loadDecoAccess() throws Exception {
        Sheet sheet = Sheet.readSheet(path + "deco_access.xml");
        Map<Integer, DecoAccessConf> confMap = ConfigManager.getInstance().getDecoAccessConfMap();
        for (Row row : sheet.rows) {
            DecoAccessConf conf = new DecoAccessConf();
            conf.init(row);
            confMap.put(conf.getGid(), conf);
        }
    }

    private static void loadTransportConfig() throws Exception {
        Sheet sheet = Sheet.readSheet(path + "transport_limit.xml");
        Map<Integer, TransportLimitConf> confMap = ConfigManager.getInstance().getTransportLimitConfMap();
        for (Row row : sheet.rows) {
            TransportLimitConf conf = new TransportLimitConf();
            conf.init(row);
            confMap.put(conf.getLevel(), conf);
        }
    }

    private static void loadDecorateConf() throws Exception {
        Map<Integer, DecorateConf> suitBases = Maps.newHashMap();
        Sheet sheet = Sheet.readSheet(path + "decorate.xml");
        for (Row row : sheet.rows) {
            DecorateConf conf = new DecorateConf();
            conf.init(row);
            if (conf.isSuit() && conf.isSuitBase()) {
                suitBases.put(conf.getSuitGid(), conf);
            }
            ConfigManager.getInstance().getDecoConfMap().put(conf.getGid(), conf);
        }
        for (DecorateConf conf : ConfigManager.getInstance().getDecoConfMap().values()) {
            if (conf.isSuit() && !conf.isSuitBase()) {
                DecorateConf base = suitBases.get(conf.getSuitGid());
                base.addUnit(conf.getGid());
                conf.setSuitBaseGid(base.getGid());
            }
        }

        sheet = Sheet.readSheet(path + "decorate_levelup.xml");
        for (Row row : sheet.rows) {
            DecorateLevelupConf conf = new DecorateLevelupConf();
            conf.init(row);
            DecorateConf dc = ConfigManager.getInstance().getDecoConfMap().get(conf.getGid());
            if (dc.canLevelup()) {
                dc.addLevelupConf(conf);
            }
        }

        sheet = Sheet.readSheet(path + "decorate_notbuild_position.xml");
        for (Row row : sheet.rows) {
            String position = row.getCellByName("position").getString().replace(";", ",");
            ConfigManager.getInstance().getDecoBlockConfList().addAll(GameUtility.convertStringToList(position, Integer.class));
        }

        sheet = Sheet.readSheet(path + "decorate_dock.xml");
        for (Row row : sheet.rows) {
            DecorateDockConf conf = new DecorateDockConf();
            conf.init(row);
            List<DecorateDockConf> list = ConfigManager.getInstance().getDecorateDockConf().get(conf.getGid());
            if (list == null) {
                list = Lists.newArrayList();
                ConfigManager.getInstance().getDecorateDockConf().put(conf.getGid(), list);
            }
            list.add(conf);
        }

        sheet = Sheet.readSheet(path + "decorate_patch.xml");
        for (Row row : sheet.rows) {
            DecoratePatchConf conf = new DecoratePatchConf();
            conf.init(row);
            ConfigManager.getInstance().getDecoratePatchConfMap().put(conf.getPiecesGid(), conf);
        }

        sheet = Sheet.readSheet(path + "decorate_suit.xml");
        for (Row row : sheet.rows) {
            DecorateSuitConf conf = new DecorateSuitConf();
            conf.init(row);
            for (DecorateConf dc : suitBases.values()) {
                if (dc.getSuitGid() == conf.getId()) {
                    dc.addSuit(conf);
                }
            }
        }

    }

    private static void loadEmojiConf() throws Exception {
        Sheet sheet = Sheet.readSheet(path + "user_stickers.xml");
        for (Row row : sheet.rows) {
            EmojiConf conf = new EmojiConf();
            conf.init(row);
            ConfigManager.getInstance().getEmojiConfList().add(conf);
        }
    }

//    public static void main(String[] args) {
//        File file = new File("teamracing.xlsx");
//        List<Integer> servers = Lists.newArrayList(356, 353, 343, 351, 535, 528, 509);
//        try {
//            List<Map<String, Object>> datas = ExcelUtil.readeExcelData(new FileInputStream(file), 0, 0, 1);
//            Map<Integer, List<Long>> result = Maps.newHashMap();
//            int i = 1;
//            for (Map<String, Object> data : datas) {
//                List<Map<String, Object>> memberData = JsonUtils.fromStringToList(data.get("member_data").toString());
//                if (!servers.contains(Integer.valueOf(memberData.get(0).get("serverId").toString()))) {
//                    Map<Long, Integer> member = Maps.newHashMap();
//                    for (Map<String, Object> map : memberData) {
//                        member.put(Long.valueOf(map.get("userId").toString()), Integer.valueOf(map.get("mvp").toString()));
//                    }
//                    List<Long> team = Lists.newArrayList();
//                    for (Long userId : member.keySet()) {
//                        if (member.get(userId) == 1) {
//                            team.add(userId);
//                        }
//                    }
//                    for (Long userId : member.keySet()) {
//                        if (member.get(userId) == 0) {
//                            team.add(userId);
//                        }
//                    }
//                    result.put(i, team);
//                }
//                i++;
//            }
//            for (int rank : result.keySet()) {
//                List<Long> team = result.get(rank);
//                String str = "" + rank + "," + Joiner.on(",").join(team);
//                System.out.println(str);
//            }
//        } catch (IOException e) {
//            throw new RuntimeException(e);
//        } catch (InvalidFormatException e) {
//            throw new RuntimeException(e);
//        }
//    }

    private static void loadTeamRacingLevelScoreConf() throws Exception {
        Sheet realmSheet = Sheet.readSheet(path + "race_car_level_score.xml");
        if (realmSheet == null)
            return;
        for (Row child : realmSheet.rows) {
            TeamRacingCarLvlScoreConf conf = new TeamRacingCarLvlScoreConf();
            conf.init(child);
            ConfigManager.getInstance().getCarLvlScoreParamMap().put(conf.getLvl(), conf);
        }
    }

    private static void loadSysmailBlackList() {
        try {
            File f = GameUtility.getFileFromClassPath(path + "playerlist.txt");
            BufferedReader br = new BufferedReader(new FileReader(f));
            Set<Long> ids = ConfigManager.getInstance().sysmailBlackList;
            for (String line = br.readLine(); line != null; line = br.readLine()) {
                try {
                    long userId = Long.parseLong(line.trim());
                    ids.add(userId);
                } catch (Exception ee) {

                }
            }
            br.close();
        } catch (Exception e) {

        }
        LoggerService.debug("load " + ConfigManager.getInstance().sysmailBlackList.size() + " sysmail blacklist!");
    }

    public static void loadWarriorUpgradeConfigs() throws Exception {
        Map<Integer, WarriorUpgradeConf> map = ConfigManager.getInstance().getWarriorUpgradeConfMap();
        Sheet sheet = Sheet.readSheet(path + "warrior_upgrade.xml");
        for (Row row : sheet.rows) {
            WarriorUpgradeConf conf = new WarriorUpgradeConf();
            conf.init(row);
            map.put(conf.getGid(), conf);
        }

        sheet = Sheet.readSheet(path + "zombie_upgrade.xml");
        for (Row row : sheet.rows) {
            WarriorUpgradeConf conf = new WarriorUpgradeConf();
            conf.init(row);
            map.put(conf.getGid(), conf);
        }
    }

    private static void loadHighEnergeOreFarmConfigs() throws Exception {
        List<HighEnergeOreFarmConf> confs = ConfigManager.getInstance().getHighEnergeOreFarmList();
        for (Row row : Sheet.readSheet(path + "supermine.xml").rows) {
            HighEnergeOreFarmConf conf = new HighEnergeOreFarmConf();
            conf.init(row);
            Assertion.isTrue(conf.getMineLevel() == confs.size(), "load high energe ore config error!level=%d, listsize=%d", conf.getMineLevel(), confs.size());
            confs.add(conf);
        }
    }

    private static void loadAllianceBossConf() throws Exception {
        List<AllianceBossWaveConf> waveList = ConfigManager.getInstance().getAllianceBossWaveList();
        Sheet sheet = Sheet.readSheet(path + "alliance_boss_wave.xml");
        for (Row row : sheet.rows) {
            AllianceBossWaveConf conf = new AllianceBossWaveConf();
            conf.init(row);
            waveList.add(conf);
        }

        Sheet ash = Sheet.readSheet(path + "alliance_boss_a_rank.xml");
        List<AllianceBossRankRewardConf> allianceRankList = ConfigManager.getInstance().getAllianceBossRankConfs();
        for (Row row : ash.rows) {
            AllianceBossRankRewardConf allianceRankConf = new AllianceBossRankRewardConf();
            allianceRankConf.init(row);
            allianceRankList.add(allianceRankConf);
        }

        Sheet ush = Sheet.readSheet(path + "alliance_boss_u_rank.xml");
        List<AllianceBossUserRankRewardConf> allianceUserRankList = ConfigManager.getInstance().getAllianceBossUserRankConfs();
        for (Row row : ush.rows) {
            AllianceBossUserRankRewardConf allianceRankConf = new AllianceBossUserRankRewardConf();
            allianceRankConf.init(row);
            allianceUserRankList.add(allianceRankConf);
        }

        Sheet hsh = Sheet.readSheet(path + "alliance_boss_hurt.xml");
        List<AllianceBossHurtConf> hConfList = ConfigManager.getInstance().getAllianceBossHurtConfs();
        for (Row row : hsh.rows) {
            AllianceBossHurtConf hurtConf = new AllianceBossHurtConf();
            hurtConf.init(row);
            hConfList.add(hurtConf);
        }

        Collections.sort(hConfList, new Comparator<AllianceBossHurtConf>() {
            @Override
            public int compare(AllianceBossHurtConf o1, AllianceBossHurtConf o2) {
                return Integer.compare(o1.getScore(), o2.getScore());
            }
        });

    }

    private static void loadEquipConf() throws Exception {
        Sheet sheet = Sheet.readSheet(path + "equip.xml");
        Map<Integer, EquipConf> map = ConfigManager.getInstance().getEquipConfMap();
        for (Row row : sheet.getRows()) {
            EquipConf conf = new EquipConf();
            conf.init(row);
            if (map.containsKey(conf.gid)) {
                map.get(conf.gid).addEquipLevelConf(row);
            } else {
                conf.addEquipLevelConf(row);
                map.put(conf.gid, conf);
            }
        }
    }

    private static void loadDiamondConf() throws Exception {
        Sheet sheet = Sheet.readSheet(path + "peripheral.xml");
        Map<Integer, DiamondConf> map = ConfigManager.getInstance().getDiamondConfMap();
        for (Row row : sheet.getRows()) {
            DiamondConf conf = new DiamondConf(row);
            map.put(conf.getGid(), conf);
        }
    }


    private static void loadEndlessShopConf() throws Exception {
        Sheet sheet = Sheet.readSheet(path + "td_endless_shop.xml");
        Map<Integer, EndlessShopConf> map = ConfigManager.getInstance().getEndlessShopConfMap();
        for (Row row : sheet.getRows()) {
            EndlessShopConf conf = new EndlessShopConf(row);
            map.put(conf.getId(), conf);
        }
    }

    private static void loadEquipSynthesisConf() throws Exception {
        Sheet sheet = Sheet.readSheet(path + "equip_synthesis.xml");
        Map<Integer, EquipSynthesisConf> list = ConfigManager.getInstance().getEquipSynthesisConfMap();
        for (Row row : sheet.getRows()) {
            EquipSynthesisConf conf = new EquipSynthesisConf();
            conf.init(row);
            list.put(conf.gid, conf);
        }
    }

    private static void loadUserLevelConf() throws Exception {
        Sheet sheet = Sheet.readSheet(path + "user_level.xml");
        Map<Integer, UserLevelConf> map = ConfigManager.getInstance().getUserLevelConfMap();
        for (Row row : sheet.getRows()) {
            UserLevelConf conf = new UserLevelConf();
            conf.init(row);

            if (map.containsKey(conf.getLvl()))
                throw new UnknownException();

            map.put(conf.getLvl(), conf);
        }
    }

    private static void loadNewFunctionConf() throws Exception {
        Sheet sheet = Sheet.readSheet(path + "new_function.xml");
        Map<Integer, NewFunctionConf> map = ConfigManager.getInstance().getNewFunctionConfMap();
        for (Row row : sheet.getRows()) {
            NewFunctionConf conf = new NewFunctionConf();
            conf.init(row);
            map.put(conf.getGid(), conf);
        }
    }


    private static void loadMaterialConf() throws Exception {
        Sheet sheet = Sheet.readSheet(path + "material.xml");
        Map<Integer, MaterialConf> map = ConfigManager.getInstance().getMaterialConfMap();
        for (Row row : sheet.getRows()) {
            MaterialConf conf = new MaterialConf();
            conf.init(row);
            if (map.containsKey(conf.getGid())) {
                map.get(conf.gid).addMaterialLevelConf(row);
            } else {
                conf.addMaterialLevelConf(row);
                map.put(conf.gid, conf);
            }
        }
    }

    private static void loadUserTechConf() throws Exception {
        Sheet sheet = Sheet.readSheet(path + "user_tech.xml");
        Map<Integer, UserTechConf> map = ConfigManager.getInstance().getUserTechConfMap();
        for (Row row : sheet.getRows()) {
            UserTechConf tech = new UserTechConf();
            tech.init(row);
            if (map.containsKey(tech.gid)) {
                map.get(tech.gid).addUserTechLvlConf(row);
            } else {
                tech.addUserTechLvlConf(row);
                map.put(tech.gid, tech);
            }
        }
    }

    private static void loadZombieTechConf() throws Exception {
        Sheet sheet = Sheet.readSheet(path + "zombie_tech.xml");
        Map<Integer, ZombieTechConf> map = ConfigManager.getInstance().getZombieTechConfMap();
        for (Row row : sheet.getRows()) {
            ZombieTechConf tech = new ZombieTechConf();
            tech.init(row);
            if (map.containsKey(tech.gid)) {
                map.get(tech.gid).addZombieTechLvlConf(row);
            } else {
                tech.addZombieTechLvlConf(row);
                map.put(tech.gid, tech);
            }
        }
    }

    private static void loadZombieGeneConf() throws Exception {
        Sheet sheet = Sheet.readSheet(path + "zombie_gene.xml");
        Map<Integer, ZombieGeneConf> map = ConfigManager.getInstance().getZombieGeneConfMap();
        for (Row row : sheet.getRows()) {
            ZombieGeneConf geneConf = new ZombieGeneConf();
            geneConf.init(row);
            map.put(geneConf.gid, geneConf);
        }
    }

    public static void loadItemConfig() throws Exception {
        Sheet sheet = Sheet.readSheet(path + "item.xml");
        Map<Integer, ItemConf> itemConfMap = ConfigManager.getInstance().getItemConfMap();
        itemConfMap.clear();
        for (Row row : sheet.getRows()) {
            int gid = row.getCellByName("gid").getInt();
            ItemConf conf = itemConfMap.get(gid);
            if (conf == null) {
                conf = new ItemConf();
                conf.init(row);
                itemConfMap.put(conf.gid, conf);
            }
            conf.addLevelConf(row);
        }
        applyOfficial13885ItemPatches(itemConfMap);
    }

    /**
     * Apply official 1.3.885 (items.json) runtime config patches in memory without mutating
     * the SHA-256 protected repo anchor item.xml (deploy/conf-overlay/manifest.json).
     */
    private static void applyOfficial13885ItemPatches(Map<Integer, ItemConf> itemConfMap) {
        // 1. HeroPieceBox 67240183 lv0: insert missing 4 official 1.3.885 hero fragments
        //    (67698804, 67698807, 67698811, 67698813; raw level=1, count=1, weight=15) into ev2 & s_ratio (39 -> 43 entries).
        ItemConf heroBox = itemConfMap.get(67240183);
        if (heroBox != null) {
            ItemConf.ItemLevelConf lv0 = findItemLevelConfQuiet(heroBox, 0);
            if (lv0 != null && lv0.getEffectValue2() != null && !lv0.getEffectValue2().contains("67698804,")) {
                final String missing4 = "67698804,1,1,15;67698807,1,1,15;67698811,1,1,15;67698813,1,1,15;";
                final String anchor = "67698798,1,1,15;";
                String baseEv2 = lv0.getEffectValue2();
                String patchedEv2 = baseEv2.contains(anchor)
                        ? baseEv2.replace(anchor, anchor + missing4)
                        : (baseEv2.endsWith(";") ? baseEv2 + missing4 : baseEv2 + ";" + missing4);
                lv0.patchOfficialEffectValue2AndShowRatio(patchedEv2, patchedEv2);
            }
        }

        // 2. Resource random box 67240139 lv0: restore missing s_ratio (14 entries matching official items.json & ev2).
        ItemConf box139 = itemConfMap.get(67240139);
        if (box139 != null) {
            ItemConf.ItemLevelConf lv0 = findItemLevelConfQuiet(box139, 0);
            if (lv0 != null && (lv0.getShowRatioList() == null || lv0.getShowRatioList().isEmpty())
                    && lv0.getEffectValue2() != null && !lv0.getEffectValue2().isEmpty()) {
                lv0.patchOfficialEffectValue2AndShowRatio(null, lv0.getEffectValue2());
            }
        }

        // 3. Official 1.3.885 newly added 16 GIDs with XML level=0 whose 0-based quality was decremented by 1.
        int[][] newItemQualityFixes = new int[][] {
                { 67240415, 3 }, { 67240416, 4 }, { 67240449, 4 }, { 67240450, 4 },
                { 67240451, 4 }, { 67240454, 4 }, { 67240455, 4 }, { 67240456, 3 },
                { 67240457, 3 }, { 67502357, 4 }, { 67502358, 4 }, { 67502359, 4 },
                { 67502361, 4 }, { 67502365, 4 }, { 67502366, 4 }, { 67502367, 4 }
        };
        for (int[] fix : newItemQualityFixes) {
            ItemConf ic = itemConfMap.get(fix[0]);
            if (ic != null) {
                ItemConf.ItemLevelConf lv0 = findItemLevelConfQuiet(ic, 0);
                if (lv0 != null) {
                    lv0.patchOfficialQuality(fix[1]);
                }
            }
        }

        // 4. Official 1.3.885 item 67502365: align top-level can_uip=true.
        ItemConf item67502365 = itemConfMap.get(67502365);
        if (item67502365 != null) {
            item67502365.setCanUseInPack(true);
        }
    }

    private static ItemConf.ItemLevelConf findItemLevelConfQuiet(ItemConf conf, int level) {
        if (conf == null || conf.getLevelConfs() == null) {
            return null;
        }
        for (ItemConf.ItemLevelConf lv : conf.getLevelConfs()) {
            if (lv.getLevel() == level) {
                return lv;
            }
        }
        return null;
    }

    private static void loadAllianceStoreConfig() throws Exception {
        Sheet sheet = Sheet.readSheet(path + "alliance_store.xml");
        Map<Integer, AllianceStoreConf> map = ConfigManager.getInstance().getAllianceStoreConfMap();
        for (Row row : sheet.getRows()) {
            int gid = row.getCellByName("gid").getInt();
            AllianceStoreConf conf = map.get(gid);
            if (conf == null) {
                conf = new AllianceStoreConf();
                conf.init(row);
                map.put(conf.gid, conf);
            }
            conf.addLevelConf(row);
        }
    }

    private static void loadMapFixNodeConfig() throws Exception {
        Sheet sheet = Sheet.readSheet(path + "map_fix_node.xml");
        Map<Integer, MapFixNodeConf> map = ConfigManager.getInstance().getMapFixNodeConfigs();
        for (Row row : sheet.getRows()) {
            int gid = row.getCellByName("gid").getInt();
            MapFixNodeConf conf = map.get(gid);
            if (conf == null) {
                conf = new MapFixNodeConf();
                conf.init(row);
                map.put(conf.gid, conf);
            }
            conf.addPos(row);
        }
    }

    private static void loadTutorialConfig() throws Exception {
        {
            Map<Integer, TutorialConf> map = ConfigManager.getInstance().getTutorialConfMap();
            for (Row row : Sheet.readSheet(path + "guide.xml").getRows()) {
                int id = row.getCellByName("id").getInt();
                TutorialConf conf = map.get(id);
                if (conf == null) {
                    conf = new TutorialConf();
                    conf.init(row);
                }
                map.put(conf.getId(), conf);
            }
        }

        {
            Map<Integer, TutorialConf> map = ConfigManager.getInstance().getTutorialConfMap1();
            for (Row row : Sheet.readSheet(path + "guide1.xml").getRows()) {
                int id = row.getCellByName("id").getInt();
                TutorialConf conf = map.get(id);
                if (conf == null) {
                    conf = new TutorialConf();
                    conf.init(row);
                }
                map.put(conf.getId(), conf);
            }
        }

        Sheet sheetTask = Sheet.readSheet(path + "guide_task.xml");
        Map<Integer, TutorialTaskConf> taskMap = ConfigManager.getInstance().getTutorialTaskConfMap();
        for (Row row : sheetTask.getRows()) {
            TutorialTaskConf conf = new TutorialTaskConf();
            conf.init(row);
            taskMap.put(conf.getTaskGid(), conf);
        }
    }

    public static void loadVipConfig() throws Exception {
        Sheet sheet = Sheet.readSheet(path + "vip_level.xml");
        Map<Integer, VipConf> map = ConfigManager.getInstance().getVipConfMap();
        for (Row row : sheet.getRows()) {
            int level = row.getCellByName("level").getInt();
            VipConf conf = map.get(level);
            if (conf == null) {
                conf = new VipConf();
                conf.init(row);
            }
            map.put(conf.getLevel(), conf);
        }

        Sheet effectSheet = Sheet.readSheet(path + "vip_effect.xml");
        for (VipConf vipConf : map.values()) {
            String vipEffect = "vip" + (vipConf.getLevel() + 1) + "Effect";
            String vipValue = "vip" + (vipConf.getLevel() + 1) + "Value";
            for (Row row : effectSheet.getRows()) {
                int effect = row.getCellByName(vipEffect).getInt(0);
                int value = row.getCellByName(vipValue).getInt(0);
                if (effect == 0 || value == 0)
                    continue;
                vipConf.addEffect(effect, value);
            }
        }
    }

    public static void loadVipXpConfig() throws Exception {
        Sheet sheet = Sheet.readSheet(path + "vip_xp.xml");
        Map<Integer, VipXpConf> map = ConfigManager.getInstance().getVipXpConfMap();
        for (Row row : sheet.getRows()) {
            int id = row.getCellByName("id").getInt();
            VipXpConf conf = map.get(id);
            if (conf == null) {
                conf = new VipXpConf();
                conf.init(row);
            }
            map.put(conf.getId(), conf);
        }
    }

    private static void loadTroopIntervalConfig() throws Exception {
        Sheet sheet = Sheet.readSheet(path + "troop_interval.xml");
        Map<Integer, IntervalConf> map = ConfigManager.getInstance().getTroopIntervalConfMap();
        for (Row row : sheet.getRows()) {
            int id = row.getCellByName("id").getInt();
            IntervalConf conf = map.get(id);
            if (conf == null) {
                conf = new IntervalConf();
                conf.init(row);
            }
            map.put(id, conf);
        }
    }

    private static void loadResourceIntervalConf() throws Exception {
        Sheet sheet = Sheet.readSheet(path + "resource_interval.xml");
        Map<Integer, IntervalConf> map = ConfigManager.getInstance().getResourceIntervalConfMap();
        for (Row row : sheet.getRows()) {
            int id = row.getCellByName("id").getInt();
            IntervalConf conf = map.get(id);
            if (conf == null) {
                conf = new IntervalConf();
                conf.init(row);
            }
            map.put(id, conf);
        }
    }

    private static void loadOnlineRewardConfMap() throws Exception {
        Sheet sheet = Sheet.readSheet(path + "online_reward.xml");
        Map<Integer, OnlineRewardConf> map = ConfigManager.getInstance().getOnlineRewardConfMap();
        for (Row row : sheet.getRows()) {
            int id = row.getCellByName("times").getInt();
            OnlineRewardConf conf = map.get(id);
            if (conf == null) {
                conf = new OnlineRewardConf();
                conf.init(row);
            }
            map.put(id, conf);
        }
    }

    private static void loadOfflineMsgConfMap() throws Exception {
        Sheet sheet = Sheet.readSheet(path + "offline_msg_category.xml");
        Map<Long, OfflineConf> offlineConfMap = ConfigManager.getInstance().getOfflineTextConfMap();
        for (Row row : sheet.getRows()) {
            OfflineConf conf = new OfflineConf();
            conf.init(row);

            offlineConfMap.put(conf.getId(), conf);
        }

        sheet = Sheet.readSheet(path + "offline_msg_title.xml");
        for (Row row : sheet.getRows()) {
            OfflineTextConf conf = new OfflineTextConf();
            conf.init(row);

            offlineConfMap.get(conf.getId()).addTitle(conf);
        }

        sheet = Sheet.readSheet(path + "offline_msg_content.xml");
        for (Row row : sheet.getRows()) {
            OfflineTextConf conf = new OfflineTextConf();
            conf.init(row);

            offlineConfMap.get(conf.getId()).addContent(conf);
        }

        sheet = Sheet.readSheet(path + "offline_msg_words.xml");
        Map<Long, OfflineTextConf> offlineWordConfMap = ConfigManager.getInstance().getOfflineWordConfMap();
        for (Row row : sheet.getRows()) {
            OfflineTextConf conf = new OfflineTextConf();
            conf.init(row);

            offlineWordConfMap.put(conf.getId(), conf);
        }
    }

    public static Sheet getMapRegionConfData() {
        try {
            return Sheet.readSheet(path + "map_zone.xml");
        } catch (DocumentException e) {
            throw new RuntimeException(e);
        }
    }

    public static Sheet getMapRandomNodeConfData() {
        try {
            return Sheet.readSheet(path + "map_random_node.xml");
        } catch (DocumentException e) {
            throw new RuntimeException(e);
        }
    }

    public static void loadBattleSceneConfig() throws Exception {
        Sheet sheet = Sheet.readSheet(path + "battle_scene.xml");
        Map<String, BattleSceneConf> map = ConfigManager.getInstance().getBattleSceneConfMap();
        for (Row row : sheet.getRows()) {
            BattleSceneConf conf = new BattleSceneConf();
            conf.init(row);
            map.put(conf.getGid() + "_" + conf.getCharacter().id() + "_" + conf.getBattleType(), conf);
        }
    }

    public static void loadTechAcademyConfig() throws Exception {
        Sheet sheet = Sheet.readSheet(path + "tech_academy.xml");
        Map<Integer, AcademyTechConf> map = ConfigManager.getInstance().getAcademyTechConfMap();
        for (Row row : sheet.getRows()) {
            AcademyTechConf tech = new AcademyTechConf();
            tech.init(row);
            if (map.containsKey(tech.gid)) {
                map.get(tech.gid).addAcademyTechLvConf(row);
            } else {
                tech.addAcademyTechLvConf(row);
                map.put(tech.gid, tech);
            }
        }
    }

    public static void loadEnergyConfig() throws Exception {
        List<EnergyConf> list = ConfigManager.getInstance().getEnergyConfList();
        Sheet sheet = Sheet.readSheet(path + "energy_unlock.xml");
        for (Row row : sheet.rows) {
            EnergyConf conf = new EnergyConf();
            conf.init(row);
            list.add(conf);
        }

        sheet = Sheet.readSheet(path + "energy.xml");
        for (Row row : sheet.rows) {
            EnergyLevelConf conf = new EnergyLevelConf(row);
            EnergyConf ec = list.get(conf.getId());
            ec.addLevelConf(conf);
        }
    }

    public static void loadAchieveConfigs() throws Exception {
        Map<Integer, AchieveConf> map = ConfigManager.getInstance().getAchieveConfMap();
        Sheet sheet = Sheet.readSheet(path + "achieve.xml");
        for (Row row : sheet.rows) {
            AchieveConf conf = new AchieveConf();
            conf.init(row);
            map.put(conf.getGid(), conf);
        }

        Map<Integer, AchieveIconConf> iconMap = ConfigManager.getInstance().getAchieveIconConfMap();
        sheet = Sheet.readSheet(path + "achieve_icon.xml");
        for (Row row : sheet.rows) {
            AchieveIconConf conf = new AchieveIconConf();
            conf.init(row);
            iconMap.put(conf.getGid(), conf);
        }
    }

    public static void loadTechVehicleConfig() throws Exception {
        Map<Integer, VehicleTechConf> map = ConfigManager.getInstance().getVehicleTechConfMap();
        for (Row row : Sheet.readSheet(path + "vehicle_factory.xml").getRows()) {
            VehicleTechConf tech = new VehicleTechConf();
            tech.init(row);
            if (map.containsKey(tech.gid)) {
                map.get(tech.gid).addLvConf(row);
            } else {
                tech.addLvConf(row);
                map.put(tech.gid, tech);
            }
        }
    }

    public static void loadWorldInfoConfig() throws Exception {
        Sheet farmPoint = Sheet.readSheet(path + "farm_point.xml");
        Map<Integer, FarmPointConf> fpMap = ConfigManager.getInstance().getFarmPointConfMap();
        for (Row row : farmPoint.getRows()) {
            FarmPointConf fConf = new FarmPointConf();
            fConf.init(row);
            if (fpMap.containsKey(fConf.gid)) {
                fpMap.get(fConf.gid).addLevelConf(row);
            } else {
                fConf.addLevelConf(row);
                fpMap.put(fConf.gid, fConf);
            }
        }

        List<MapBuildingConf> sortedList = new ArrayList<MapBuildingConf>();
        Sheet mapBuilding = Sheet.readSheet(path + "map_building.xml");
        Map<Integer, List<MapBuildingConf>> mbMap = ConfigManager.getInstance().getMapBuildingConfMap();
        for (Row row : mapBuilding.getRows()) {
            MapBuildingConf mpc = new MapBuildingConf();
            mpc.init(row);
            if (mbMap.containsKey(mpc.gid)) {
                mbMap.get(mpc.gid).add(mpc);
            } else {
                List<MapBuildingConf> list = new ArrayList<MapBuildingConf>();
                list.add(mpc);
                mbMap.put(mpc.gid, list);
            }
            sortedList.add(mpc);
        }

        Collections.sort(sortedList);
        ConfigManager.getInstance().setMapBuildingConfList(sortedList);

        Sheet bigMap = Sheet.readSheet(path + "world_map.xml");
        BigMapParamsConf bigMapParamsConf = ConfigManager.getInstance().getBigMapParamsConf();
        bigMapParamsConf.init(bigMap);
    }

    public static void loadProsperConfig() throws Exception {
        List<ProsperConf> confs = ConfigManager.getInstance().getProsperConfs();
        ProsperConf preConf = null;
        for (Row row : Sheet.readSheet(path + "prosper.xml").getRows()) {
            ProsperConf conf = new ProsperConf();
            conf.init(row);
            if (preConf != null) {
                Assertion.isTrue(conf.getRefugeeCount() > preConf.getRefugeeCount(),
                        "prosper conf refugee count error!level=%d, count=%d, preLevel=%d, preCount=%d", conf.getLevel(), conf.getRefugeeCount(),
                        preConf.getLevel(), preConf.getRefugeeCount());
            }
            confs.add(conf);
            preConf = conf;
        }
    }

    public static void loadWorldStageConfig() throws Exception {
        List<WorldStageConf> confs = ConfigManager.getInstance().getWorldStageConfs();
        for (Row row : Sheet.readSheet(path + "world_stage.xml").getRows()) {
            WorldStageConf conf = new WorldStageConf();
            conf.init(row);
            confs.add(conf);
        }
    }

    public static void loadMapZoneConfig() throws Exception {
        List<MapZoneConf> confs = ConfigManager.getInstance().getMapZoneConfs();
        for (Row row : Sheet.readSheet(path + "map_zone.xml").getRows()) {
            MapZoneConf conf = new MapZoneConf();
            conf.init(row);
            confs.add(conf);
        }
    }

    public static void loadWorldMissionConfig() throws Exception {
        Map<Integer, WorldMissionConf> worldMissionMap = ConfigManager.getInstance().getWorldMissionConfMap();
        for (Row row : Sheet.readSheet(path + "world_mission.xml").getRows()) {
            WorldMissionConf conf = new WorldMissionConf();
            conf.init(row);
            worldMissionMap.put(conf.getGid(), conf);
        }

        Map<Integer, List<WorldMissionRatioConf>> worldMissionRatioMap = ConfigManager.getInstance().getWorldMissionRatioConfMap();
        for (Row row : Sheet.readSheet(path + "world_mission_ratio.xml").getRows()) {
            WorldMissionRatioConf conf = new WorldMissionRatioConf();
            conf.init(row);
            Assertion.isTrue(conf.getMin() <= conf.getMax(), "world mission ratio config error!ratio config=" + conf);
            List<WorldMissionRatioConf> confList = worldMissionRatioMap.get(conf.getTaskStage());
            if (confList == null) {
                confList = new ArrayList<WorldMissionRatioConf>();
                worldMissionRatioMap.put(conf.getTaskStage(), confList);
            } else {
                WorldMissionRatioConf preConf = confList.get(confList.size() - 1);
                Assertion.isTrue(preConf.getMax() + 1 == conf.getMin(), "world mission ratio config gap! config=" + conf);
                Assertion.isTrue(preConf.getCityLevel() == conf.getCityLevel(), "world mission city level wrong!config=", conf.toString());
            }
            confList.add(conf);
        }
    }

    public static void loadBuildingConfig() throws Exception {
        Sheet sheet = Sheet.readSheet(path + "building.xml");
        Map<Integer, BuildingConf> buildingConfMap = ConfigManager.getInstance().getBuildingConfMap();
        for (Row row : sheet.getRows()) {
            int gid = row.getCellByName("gid").getInt();
            BuildingConf conf = buildingConfMap.get(gid);
            if (conf == null) {
                conf = new BuildingConf();
                conf.init(row);
                buildingConfMap.put(conf.gid, conf);
            }
            conf.addLevelConf(row);
        }

        Sheet renderSheet = Sheet.readSheet(path + "building_render.xml");
        for (Row row : renderSheet.getRows()) {
            int rGid = row.getCellByName("gid").getInt();
            String res = row.getCellByName("res").getString();
            Float scl = row.getCellByName("scale").getFloat(0);
            if (buildingConfMap.containsKey(rGid)) {
                BuildingConf bConf = buildingConfMap.get(rGid);
                if (res.length() > 0)
                    bConf.res = res;
                if (scl != 0)
                    bConf.scale = scl;
            }
        }

        Sheet openSheet = Sheet.readSheet(path + "building_open_check.xml");
        Map<Integer, BuildingOpenCheckConf> openMap = ConfigManager.getInstance().getBuildingOpenCheckConfMap();
        for (Row row : openSheet.getRows()) {
            BuildingOpenCheckConf oConf = new BuildingOpenCheckConf();
            oConf.init(row);
            openMap.put(oConf.level, oConf);
        }

        Map<Integer, LandBlockConf> blockMap = ConfigManager.getInstance().getLandBlockConfs();
        for (Row row : Sheet.readSheet(path + "blockPosition.xml").getRows()) {
            LandBlockConf conf = new LandBlockConf();
            conf.init(row);
            blockMap.put(conf.getGid(), conf);
        }

        Map<Integer, BlockCheckPointConf> checkPointMap = ConfigManager.getInstance().getBlockCheckPointConfs();
        for (Row row : Sheet.readSheet(path + "blockCheckPoint.xml").getRows()) {
            int gid = row.getCellByName("gid").getInt();
            BlockCheckPointConf conf = checkPointMap.get(gid);
            if (conf == null) {
                conf = new BlockCheckPointConf();
                conf.init(row);
                checkPointMap.put(gid, conf);
            }
            conf.addLevelConf(row);
        }
    }

    public static void loadDefenceTowerConfig() throws Exception {
        Map<Integer, DefenceTowerConf> defenceTowerConfMap = ConfigManager.getInstance().getDefenceTowerConfMap();
        for (Row row : Sheet.readSheet(path + "tower.xml").getRows()) {
            int gid = row.getCellByName("gid").getInt();
            DefenceTowerConf conf = defenceTowerConfMap.get(gid);
            if (conf == null) {
                conf = new DefenceTowerConf();
                conf.init(row);
                defenceTowerConfMap.put(conf.gid, conf);
            }
            conf.addLevelConf(row);
        }

        for (Row row : Sheet.readSheet(path + "tower_render.xml").getRows()) {
            int rGid = row.getCellByName("gid").getInt();
            String res = row.getCellByName("res").getString();
            Float scl = row.getCellByName("scale").getFloat(0);
            if (defenceTowerConfMap.containsKey(rGid)) {
                DefenceTowerConf conf = defenceTowerConfMap.get(rGid);
                if (!StringUtils.isEmpty(res)) {
                    conf.setRes(res);
                }
                conf.setScale(scl);
            }
        }

        Map<Integer, DefenceTowerSpellConf> defenceTowerSpellConfMap = ConfigManager.getInstance().getDefenceTowerSpellConfMap();
        for (Row row : Sheet.readSheet(path + "tower_skill.xml").getRows()) {
            int gid = row.getInt("gid");
            DefenceTowerSpellConf conf = defenceTowerSpellConfMap.get(gid);
            if (conf == null) {
                conf = new DefenceTowerSpellConf();
                conf.init(row);
                defenceTowerSpellConfMap.put(gid, conf);
            }
            conf.addLevelConf(row);
        }
    }

    public static void loadSpellConfig() throws Exception {
        for (Row row : Sheet.readSheet(path + "warrior_passive_skill.xml").getRows()) {
            PassiveSpellConf conf = new PassiveSpellConf();
            conf.init(row);
            ConfigManager.getInstance().getPassiveSpellConfMap().put(conf.getGid(), conf);
        }

        for (Row row : Sheet.readSheet(path + "warrior_active_skill.xml").getRows()) {
            ActiveSpellConf conf = new ActiveSpellConf();
            conf.init(row);
            ConfigManager.getInstance().getActiveSpellConfMap().put(conf.getGid(), conf);
        }

        for (Row row : Sheet.readSheet(path + "warrior_buff.xml").getRows()) {
            SpellBuffConf conf = new SpellBuffConf();
            conf.init(row);
            ConfigManager.getInstance().getSpellBuffConfMap().put(conf.getGid(), conf);
        }

        // AOZ 1.3.885: 确保泰坦天赋升星 4 个技能 Buff (234881142..234881145) 在配置中存在，
        // 避免客户端 GetTitanSkillStarDescriptionValues / TitanSpell_Plus 解析 nil 报错
        Map<Integer, SpellBuffConf> buffMap = ConfigManager.getInstance().getSpellBuffConfMap();
        if (!buffMap.containsKey(234881142)) {
            buffMap.put(234881142, SpellBuffConf.createDefault(
                    234881142, 50397378, java.util.Arrays.asList(0, 40, 80, 120, 160, 200), 3, 999f, 999f));
        }
        if (!buffMap.containsKey(234881143)) {
            buffMap.put(234881143, SpellBuffConf.createDefault(
                    234881143, 50397246, java.util.Arrays.asList(0, 30, 60, 90, 120, 150), 1, 5f, 5f));
        }
        if (!buffMap.containsKey(234881144)) {
            buffMap.put(234881144, SpellBuffConf.createDefault(
                    234881144, 50397384, java.util.Arrays.asList(0, 30, 60, 90, 120, 150), 1, 6f, 6f));
        }
        if (!buffMap.containsKey(234881145)) {
            buffMap.put(234881145, SpellBuffConf.createDefault(
                    234881145, 50397245, java.util.Arrays.asList(0, 30, 60, 90, 120, 150), 1, 5f, 5f));
        }

    }

    public static void loadWarriorConfig() throws Exception {
        Sheet sheet = Sheet.readSheet(path + "warrior.xml");
        Map<Integer, WarriorConf> warriorConfMap = ConfigManager.getInstance().getWarriorConfMap();
        for (Row row : sheet.getRows()) {
            int gid = row.getCellByName("gid").getInt();
            WarriorConf conf = new WarriorConf();
            conf.init(row);
            warriorConfMap.put(gid, conf);
        }

    }

    public static void loadWarriorAddSkill() throws Exception {
        Sheet sheet = Sheet.readSheet(path + "warrior_add_skill.xml");
        Map<Integer, WarriorAddSkillConf> warriorAddSkillConfMap = ConfigManager.getInstance().getWarriorAddSkillConfMap();
        for (Row row : sheet.getRows()) {
            int gid = row.getCellByName("gid").getInt();
            WarriorAddSkillConf conf = new WarriorAddSkillConf();
            conf.init(row);
            warriorAddSkillConfMap.put(gid, conf);
        }

    }

    public static void loadAllianceBuildingConfig() throws Exception {
        Sheet sheet = Sheet.readSheet(path + "alliance_building.xml");
        Map<Integer, AllianceBuildingConf> buildingConfMap = ConfigManager.getInstance().getAllianceBuildingConfMap();
        for (Row row : sheet.getRows()) {
            int gid = row.getCellByName("gid").getInt();
            AllianceBuildingConf conf = buildingConfMap.get(gid);
            if (conf == null) {
                conf = new AllianceBuildingConf();
            }
            conf.init(row);
            buildingConfMap.put(gid, conf);
        }

        for (Row row : Sheet.readSheet(path + "alliance_buildingLv.xml").getRows()) {
            AllianceBuildingLevelConf levelConf = new AllianceBuildingLevelConf();
            levelConf.init(row);
            AllianceBuildingConf conf = buildingConfMap.get(levelConf.getGid());
            Assertion.isTrue(conf != null, "alliance building level conf can not find gid!gid=%d", levelConf.getGid());
            conf.addLevelConf(levelConf);
            AllianceBuildingConfManager.getInstance().addEffectBuilding(levelConf.getGid());
        }

        for (Row row : Sheet.readSheet(path + "alliance_building_honour.xml").getRows()) {
            AllianceBuildingHonourConf honourConf = new AllianceBuildingHonourConf();
            honourConf.init(row);
            AllianceBuildingConf conf = buildingConfMap.get(honourConf.getGid());
            Assertion.isTrue(conf != null, "alliance building honour conf can not find gid!gid=%d", honourConf.getGid());
            conf.setHonourConf(honourConf);
            AllianceBuildingConfManager.getInstance().getHonourBuildingMap().put(honourConf.getGid(), honourConf.getSerie());
        }

        List<AllianceBuildingCarnivalConf> allianceBuildingCarnivalConfs = ConfigManager.getInstance().getAllianceBuildingCarnivalConfs();
        for (Row row : Sheet.readSheet(path + "alliance_building_killevent.xml").getRows()) {
            AllianceBuildingCarnivalConf carnivalBuildingConf = new AllianceBuildingCarnivalConf();
            carnivalBuildingConf.init(row);
            allianceBuildingCarnivalConfs.add(carnivalBuildingConf);
            AllianceBuildingConfManager.getInstance().getCarnivalBuildingConfs().add(carnivalBuildingConf);
        }

    }

    public static void loadUserTaskConfig() throws Exception {
        Sheet sheet = Sheet.readSheet(path + "user_task.xml");
        Map<Integer, UserTaskConf> map = ConfigManager.getInstance().getUserTaskConfMap();
        for (Row row : sheet.getRows()) {
            int taskId = row.getCellByName("taskId").getInt();
            UserTaskConf conf = map.get(taskId);
            if (conf == null) {
                conf = new UserTaskConf();
                conf.init(row);
            }
            map.put(taskId, conf);
        }

        UserTaskConfManager.instance.load();
    }

    public static void loadGlobal() throws Exception {
        Sheet globalSheet = Sheet.readSheet(path + "params.xml");
        GlobalConf.instance.init(globalSheet);
        CrossMineGlobalConf.instance.init(globalSheet);
    }

    private static void loadNpcConf() throws Exception {
        Sheet sheet = Sheet.readSheet(path + "npc.xml");
        Map<Integer, List<NpcConf>> map = ConfigManager.getInstance().getNpcConfigs();
        for (Row row : sheet.getRows()) {
            NpcConf conf = new NpcConf(row);
            if (map.containsKey(conf.gid)) {
                map.get(conf.gid).add(conf);
            } else {
                List<NpcConf> list = new ArrayList<NpcConf>();
                list.add(conf);
                map.put(conf.gid, list);
            }
        }
    }

    private static void loadAllianceTechConfig() throws Exception {
        Sheet sheet = Sheet.readSheet(path + "alliance_tech.xml");
        Map<Integer, AllianceTechConf> map = ConfigManager.getInstance().getAllianceTechConfMap();
        for (Row row : sheet.getRows()) {
            AllianceTechConf tech = new AllianceTechConf();
            tech.init(row);
            if (map.containsKey(tech.gid)) {
                map.get(tech.gid).addAllianceTechLvConf(row);
            } else {
                tech.addAllianceTechLvConf(row);
                map.put(tech.gid, tech);
            }
        }
    }

    private static void loadWarriorFormationConfig() throws Exception {
        Sheet sheet = Sheet.readSheet(path + "warrior_formation.xml");
        Map<Integer, WarriorFormationConf> map = ConfigManager.getInstance().getWarriorFormationConfMap();
        for (Row row : sheet.getRows()) {
            WarriorFormationConf conf = new WarriorFormationConf();
            conf.init(row);
            map.put(conf.getWtype(), conf);
        }
    }

    private static void loadTickerConfMap() throws Exception {
        Sheet sheet = Sheet.readSheet(path + "ticker_notice.xml");
        Map<Integer, TickerConf> offlineConfMap = ConfigManager.getInstance().getTickerConfMap();
        for (Row row : sheet.getRows()) {
            TickerConf conf = new TickerConf();
            conf.init(row);

            offlineConfMap.put(conf.getType(), conf);
        }
    }

    private static void loadDailyTaskConfMap() throws Exception {
        Sheet sheet = Sheet.readSheet(path + "daily_task.xml");
        Map<Integer, DailyTaskConf> dailyTaskConfMap = ConfigManager.getInstance().getDailyTaskConfMap();
        for (Row row : sheet.getRows()) {
            DailyTaskConf conf = new DailyTaskConf();
            conf.init(row);
            dailyTaskConfMap.put(conf.getId(), conf);
        }
    }

    private static void loadDailyTaskScoreConfMap() throws Exception {
        Sheet sheet = Sheet.readSheet(path + "daily_task_score.xml");
        Map<Integer, DailyTaskScoreConf> dailyTaskScoreConfMap = ConfigManager.getInstance().getDailyTaskScoreConfMap();
        for (Row row : sheet.getRows()) {
            DailyTaskScoreConf conf = new DailyTaskScoreConf();
            conf.init(row);
            dailyTaskScoreConfMap.put(conf.getId(), conf);
        }
    }

    private static void loadUserProtectConfMap() throws Exception {
        Sheet sheet = Sheet.readSheet(path + "user_protect.xml");
        Map<Integer, UserProtectConf> dailyTaskScoreConfMap = ConfigManager.getInstance().getUserProtectConfMap();
        for (Row row : sheet.getRows()) {
            UserProtectConf conf = new UserProtectConf();
            conf.init(row);
            dailyTaskScoreConfMap.put(conf.getId(), conf);
        }
    }

    private static void loadIOSApnConfMap() throws Exception {
        Sheet sheet = Sheet.readSheet(path + "ios_apn.xml");
        Map<String, IOSApnConfig> iosApnConfigMap = ConfigManager.getInstance().getIosApnConfMap();
        for (Row row : sheet.getRows()) {
            IOSApnConfig conf = new IOSApnConfig();
            conf.init(row);
            iosApnConfigMap.put(conf.getChannel(), conf);
        }

    }

    private static void loadReviewPopUrlConfMap() throws Exception {
        Sheet sheet = Sheet.readSheet(path + "review_pop_url.xml");
        Map<String, ReviewPopConfig> reviewPopConfigMap = ConfigManager.getInstance().getReviewPopConfMap();
        for (Row row : sheet.getRows()) {
            ReviewPopConfig conf = new ReviewPopConfig();
            conf.init(row);
            reviewPopConfigMap.put(conf.getChannel(), conf);
        }

    }

    private static void loadUserSkillConfMap() throws Exception {
        Sheet sheet = Sheet.readSheet(path + "user_skill.xml");
        Map<Integer, UserSkillConf> map = ConfigManager.getInstance().getUserSkillConfMap();
        for (Row row : sheet.getRows()) {
            UserSkillConf conf = new UserSkillConf();
            conf.init(row);
            map.put(conf.getGid(), conf);
        }
    }

    private static void loadWorshipUserConfMap() throws Exception {
        Sheet sheet = Sheet.readSheet(path + "worship_user.xml");
        Map<Integer, WorshipUserConf> map = ConfigManager.getInstance().getWorshipUserConfMap();
        for (Row row : sheet.getRows()) {
            WorshipUserConf conf = new WorshipUserConf();
            conf.init(row);
            map.put(conf.getId(), conf);
        }
    }

    private static void loadWorshipAllianceConfMap() throws Exception {
        Sheet sheet = Sheet.readSheet(path + "worship_alliance.xml");
        Map<Integer, WorshipAllianceConf> map = ConfigManager.getInstance().getWorshipAllianceConfMap();
        for (Row row : sheet.getRows()) {
            WorshipAllianceConf conf = new WorshipAllianceConf();
            conf.init(row);
            map.put(conf.getId(), conf);
        }
    }

    private static void loadKingdomMemberConfMap() throws Exception {
        Sheet sheet = Sheet.readSheet(path + "kingdom_member.xml");
        Map<Integer, KingdomMemberConf> map = ConfigManager.getInstance().getKingdomMemberConfMap();
        for (Row row : sheet.getRows()) {
            KingdomMemberConf conf = new KingdomMemberConf();
            conf.init(row);
            map.put(conf.getId(), conf);
        }
    }

    private static void loadKingdomPackageConfMap() throws Exception {
        Sheet sheet = Sheet.readSheet(path + "kingdom_package.xml");
        Map<Integer, KingdomPackageConf> map = ConfigManager.getInstance().getKingdomPackageConfMap();
        for (Row row : sheet.getRows()) {
            KingdomPackageConf conf = new KingdomPackageConf();
            conf.init(row);
            map.put(conf.getGid(), conf);
        }
    }

    private static void loadViceCityPackageConfMap() throws Exception {
        Sheet sheet = Sheet.readSheet(path + "citywar_package.xml");
        Map<Integer, ViceCityPackageConf> map = ConfigManager.getInstance().getViceCityPackageConfMap();
        for (Row row : sheet.getRows()) {
            ViceCityPackageConf conf = new ViceCityPackageConf();
            conf.init(row);
            map.put(conf.getGid(), conf);
        }
    }

    private static void loadCityMemberConfigs() throws Exception {
        Sheet sheet = Sheet.readSheet(path + "city_member.xml");
        Map<Integer, CityMemberConf> map = ConfigManager.getInstance().getCityMemberConfMap();
        for (Row row : sheet.getRows()) {
            CityMemberConf conf = new CityMemberConf();
            conf.init(row);
            map.put(conf.getGid(), conf);
        }
    }

    private static void loadInviteConfMap() throws Exception {
        Sheet sheet = Sheet.readSheet(path + "invite.xml");
        Map<Integer, InviteConf> map = ConfigManager.getInstance().getInviteConfMap();
        for (Row row : sheet.getRows()) {
            InviteConf conf = new InviteConf();
            conf.init(row);
            map.put(conf.getId(), conf);
        }
    }

    private static void loadReviewPopConfMap() throws Exception {
        Sheet sheet = Sheet.readSheet(path + "reviewpop_condition.xml");
        Map<Integer, ReviewPopConditionConf> conditionMap = ConfigManager.getInstance().getReviewPopConditionConfMap();
        for (Row row : sheet.getRows()) {
            ReviewPopConditionConf conf = new ReviewPopConditionConf();
            conf.init(row);
            conditionMap.put(conf.getId(), conf);
        }

        sheet = Sheet.readSheet(path + "reviewpop_point.xml");
        Map<Integer, ReviewPopPointConf> pointConfMap = ConfigManager.getInstance().getReviewPopPointConfMap();
        for (Row row : sheet.getRows()) {
            ReviewPopPointConf conf = new ReviewPopPointConf();
            conf.init(row);

            if (pointConfMap.containsKey(conf.getId())) {
                pointConfMap.get(conf.id).addReviewPopPointSubConf(row);
            } else {
                conf.addReviewPopPointSubConf(row);
                pointConfMap.put(conf.id, conf);
            }
        }

    }

    private static void loadSeaConf() throws Exception {
        Sheet sheet = Sheet.readSheet(path + "sea_buy.xml");
        Map<Integer, SeaBuyConf> conditionMap = ConfigManager.getInstance().getSeaBuyConfMap();
        for (Row row : sheet.getRows()) {
            SeaBuyConf conf = new SeaBuyConf();
            conf.init(row);
            conditionMap.put(conf.getId(), conf);
        }

        sheet = Sheet.readSheet(path + "sea_sell.xml");
        Map<Integer, SeaSellConf> map = ConfigManager.getInstance().getSeaSellConfMap();
        for (Row row : sheet.getRows()) {
            SeaSellConf conf = new SeaSellConf();
            conf.init(row);
            map.put(conf.getId(), conf);
        }

        sheet = Sheet.readSheet(path + "sea_group.xml");
        for (Row row : sheet.getRows()) {
            SeaGroupConf conf = new SeaGroupConf();
            conf.init(row);
            ConfigManager.getInstance().setSeaGroupConf(conf);
        }

        sheet = Sheet.readSheet(path + "sea_exchange.xml");
        Map<Integer, SeaExchangeConf> exchangeMap = ConfigManager.getInstance().getSeaExchangeConfMap();
        for (Row row : sheet.getRows()) {
            if (!StringUtils.isEmpty(row.getCellByName("id").getString())) {
                SeaExchangeConf conf = new SeaExchangeConf();
                conf.init(row);
                exchangeMap.put(conf.getId(), conf);
            }
        }
    }

    private static void loadSeaConf2() throws Exception {
        Sheet sheet = Sheet.readSheet(path + "exchangeshop_buy.xml");
        Map<Integer, SeaBuyConf2> conditionMap = ConfigManager.getInstance().getSeaBuyConfMap2();
        for (Row row : sheet.getRows()) {
            SeaBuyConf2 conf = new SeaBuyConf2();
            conf.init(row);
            conditionMap.put(conf.getId(), conf);
        }

        sheet = Sheet.readSheet(path + "exchangeshop_sell.xml");
        Map<Integer, SeaSellConf2> map = ConfigManager.getInstance().getSeaSellConfMap2();
        for (Row row : sheet.getRows()) {
            SeaSellConf2 conf = new SeaSellConf2();
            conf.init(row);
            map.put(conf.getId(), conf);
        }

        sheet = Sheet.readSheet(path + "exchangeshop_group.xml");
        for (Row row : sheet.getRows()) {
            SeaGroupConf2 conf = new SeaGroupConf2();
            conf.init(row);
            ConfigManager.getInstance().setSeaGroupConf2(conf);
        }
    }

    private static void loadDrawConf() throws Exception {
        Sheet sheet = Sheet.readSheet(path + "draw_lucky.xml");
        Map<Integer, DrawLuckyConf> drawLuckyConfMap = ConfigManager.getInstance().getDrawLuckyConfMap();
        for (Row row : sheet.getRows()) {
            DrawLuckyConf conf = new DrawLuckyConf();
            conf.init(row);
            drawLuckyConfMap.put(conf.getId(), conf);
        }

        sheet = Sheet.readSheet(path + "draw_divination.xml");
        Map<Integer, DrawLuckyConf> drawDivinationConfMap = ConfigManager.getInstance().getDrawDivineConfMap();
        for (Row row : sheet.getRows()) {
            DrawLuckyConf conf = new DrawLuckyConf();
            conf.init(row);
            drawDivinationConfMap.put(conf.getId(), conf);
        }

        sheet = Sheet.readSheet(path + "draw_group.xml");
        Map<Integer, DrawGroupConf> drawGroupConfMap = ConfigManager.getInstance().getDrawGroupConfMap();
        for (Row row : sheet.getRows()) {
            DrawGroupConf conf = new DrawGroupConf();
            conf.init(row);
            drawGroupConfMap.put(conf.getPool(), conf);
        }

        sheet = Sheet.readSheet(path + "draw_prob.xml");
        Map<Integer, DrawProbConf> drawProbConfMap = ConfigManager.getInstance().getDrawProbConfMap();
        for (Row row : sheet.getRows()) {
            int type = row.getCellByName("type").getInt();
            DrawProbConf conf = drawProbConfMap.get(type);
            if (conf == null) {
                conf = new DrawProbConf();
                conf.init(row);
                drawProbConfMap.put(type, conf);
            }
            conf.addDrawProbTimeConf(row);
        }
    }

    private static void loadAllianceRankConf() throws Exception {
        Sheet sheet = Sheet.readSheet(path + "alliance_rank.xml");
        Map<Integer, AllianceRankConf> map = ConfigManager.getInstance().getAllianceRankConfMap();
        for (Row row : sheet.getRows()) {
            AllianceRankConf conf = new AllianceRankConf();
            conf.init(row);
            map.put(conf.getLevel(), conf);
        }
    }

    private static void loadCrossIntervalConfig() throws Exception {
        Sheet sheet = Sheet.readSheet(path + "cross_interval.xml");
        Map<Integer, CrossIntervalConf> map = ConfigManager.getInstance().getCrossIntervalConfMap();
        for (Row row : sheet.getRows()) {
            CrossIntervalConf conf = new CrossIntervalConf();
            conf.init(row);
            map.put(conf.getId(), conf);
        }
    }

    private static void loadCrossMilitaryRankConfig() throws Exception {
        Sheet sheet = Sheet.readSheet(path + "cross_military_rank.xml");
        Map<Integer, CrossMilitaryRankConf> map = ConfigManager.getInstance().getCrossMilitaryRankConfMap();
        for (Row row : sheet.getRows()) {
            CrossMilitaryRankConf conf = new CrossMilitaryRankConf();
            conf.init(row);
            map.put(conf.getId(), conf);
        }
    }

    private static void loadAllianceRaidBaseConfig() throws Exception {
        Sheet sheet = Sheet.readSheet(path + "alliance_raid_base.xml");
        Map<Integer, AllianceRaidBaseConf> map = ConfigManager.getInstance().getAllianceRaidBaseConfMap();
        for (Row row : sheet.getRows()) {
            AllianceRaidBaseConf conf = new AllianceRaidBaseConf();
            conf.init(row);
            map.put(conf.getGroup(), conf);
        }
    }

    private static void loadAllianceRaidTroopConfig() throws Exception {
        Sheet sheet = Sheet.readSheet(path + "alliance_raid_troop.xml");
        Map<Integer, AllianceRaidTroopConf> map = ConfigManager.getInstance().getAllianceRaidTroopConfMap();
        for (Row row : sheet.getRows()) {
            AllianceRaidTroopConf conf = new AllianceRaidTroopConf();
            conf.init(row);
            map.put(conf.getId(), conf);
        }
    }

    private static void loadAllianceRaidEffectConfig() throws Exception {
        Sheet sheet = Sheet.readSheet(path + "alliance_raid_effect.xml");
        Map<Integer, AllianceRaidEffectConf> map = ConfigManager.getInstance().getAllianceRaidEffectConfMap();
        for (Row row : sheet.getRows()) {
            AllianceRaidEffectConf conf = new AllianceRaidEffectConf();
            conf.init(row);
            map.put(conf.getEffectId(), conf);
        }
    }

    private static void loadChatKeywordConfig() throws Exception {
        Sheet sheet = Sheet.readSheet(path + "chat_keyword.xml");
        Map<Integer, ChatKeywordConf> map = ConfigManager.getInstance().getChatKeywordConfMap();
        for (Row row : sheet.getRows()) {
            ChatKeywordConf conf = new ChatKeywordConf();
            conf.init(row);
            map.put(conf.getId(), conf);
        }
    }

    private static void loadAlliVsRewardConfig() throws Exception {
        Sheet sheet = Sheet.readSheet(path + "allivs_reward.xml");
        Map<Integer, AlliVsRewardConf> map = ConfigManager.getInstance().getAlliVsRewardConfMap();
        for (Row row : sheet.getRows()) {
            AlliVsRewardConf conf = new AlliVsRewardConf();
            conf.init(row);
            map.put(conf.getId(), conf);
        }
    }

    private static void loadAllianceSkillConfig() throws Exception {
        if (new File(path + "alliance_skill.xml").exists()) {
            Sheet sheet = Sheet.readSheet(path + "alliance_skill.xml");
            Map<Integer, AllianceSkillConf> map = ConfigManager.getInstance().getAllianceSkillConfMap();
            for (Row row : sheet.getRows()) {
                AllianceSkillConf skill = new AllianceSkillConf();
                skill.init(row);
                if (map.containsKey(skill.gid)) {
                    map.get(skill.gid).addAllianceSkillLevelConf(row);
                } else {
                    skill.addAllianceSkillLevelConf(row);
                    map.put(skill.gid, skill);
                }
            }
        }
    }

    private static void loadCrossKingdomWarXp() throws Exception {
        Sheet sheet = Sheet.readSheet(path + "cross_kingdom_war_xp.xml");
        Map<Integer, CrossKingdomWarXpConf> map = ConfigManager.getInstance().getCrossKingdomWarXpConfMap();
        for (Row row : sheet.getRows()) {
            CrossKingdomWarXpConf conf = new CrossKingdomWarXpConf();
            conf.init(row);
            map.put(conf.getId(), conf);
        }
    }

    private static void loadRandomReward() throws Exception {
        if (new File(path + "random_task.xml").exists()) {
            Sheet sheet = Sheet.readSheet(path + "random_task.xml");
            Map<Integer, RandomTaskConf> map = ConfigManager.getInstance().getRandomTaskMap();
            for (Row row : sheet.getRows()) {
                if (row.getCellByName("requireType").getInt(0) > 0) {
                    RandomTaskConf conf = new RandomTaskConf(row);
                    map.put(conf.getId(), conf);
                }
            }

            sheet = Sheet.readSheet(path + "random_task_ext_reward.xml");
            Map<Integer, RandomTaskExtReward> extMap = ConfigManager.getInstance().getRandomTaskExtRewardMap();
            for (Row row : sheet.getRows()) {
                if (row.getCellByName("RewardID").getInt(0) == 0) {
                    continue;
                }
                RandomTaskExtReward conf = new RandomTaskExtReward(row);
                extMap.put(conf.getId(), conf);
            }
        }

    }

    public static void loadPetConfigs() throws Exception {
        Sheet sheet = Sheet.readSheet(path + "pet_skill.xml");

        Map<Integer, List<PetPassiveSpellConf>> map = ConfigManager.getInstance().getShenshouSpellMap();

        for (Row row : sheet.getRows()) {
            PetPassiveSpellConf conf = new PetPassiveSpellConf();
            conf.init(row);

            List<PetPassiveSpellConf> list = map.get(conf.getGid());
            if (list == null) {
                list = Lists.newArrayList();
                map.put(conf.getGid(), list);
            }
            list.add(conf);
        }

        Map<Integer, List<PetConf>> petMap = ConfigManager.getInstance().getPetConfMap();
        sheet = Sheet.readSheet(path + "pet_level.xml");
        for (Row row : sheet.getRows()) {
            PetConf conf = new PetConf();
            conf.init(row);

            List<PetConf> list = petMap.get(conf.getWtype().id());
            if (list == null) {
                list = Lists.newArrayList();
                petMap.put(conf.getWtype().id(), list);
            }
            list.add(conf);
        }

        Map<Integer, List<PetAdvanceConf>> petAdvanceMap = ConfigManager.getInstance().getPetAdvancdConfMap();
        sheet = Sheet.readSheet(path + "pet_advance.xml");
        for (Row row : sheet.getRows()) {
            PetAdvanceConf conf = new PetAdvanceConf();
            conf.init(row);

            List<PetAdvanceConf> list = petAdvanceMap.get(conf.getWtype().id());
            if (list == null) {
                list = Lists.newArrayList();
                petAdvanceMap.put(conf.getWtype().id(), list);
            }
            list.add(conf);
        }
    }

    public static void loadRemKillConfigs() throws Exception {
        Sheet sheet = Sheet.readSheet(path + "rem_kill.xml");
        List<RemKillConf> list = ConfigManager.getInstance().getRemKillConfs();
        for (Row row : sheet.getRows()) {
            RemKillConf conf = new RemKillConf();
            conf.init(row);
            list.add(conf);
        }
    }

    public static void loadNewRemKillConfigs() throws Exception {
        Map<Integer, RemKillBaseConf> instanceConfMap = ConfigManager.getInstance().getRemKillBaseConfMap();
        for (Row row : Sheet.readSheet(path + "daily_counterpart.xml").getRows()) {
            RemKillBaseConf conf = new RemKillBaseConf();
            conf.init(row);
            instanceConfMap.put(conf.getGid(), conf);
        }

        for (Row row : Sheet.readSheet(path + "daily_stage.xml").getRows()) {
            RemKillLevelConf levelConf = new RemKillLevelConf();
            levelConf.init(row);
            RemKillBaseConf conf = instanceConfMap.get(levelConf.getRemId());
            Assertion.isTrue(conf != null, "can not find instance conf! instance id=%d", levelConf.getRemId());
            conf.addLevelConf(levelConf);
        }
    }

    public static void loadBadgeConfigs() throws Exception {
        Sheet sheet = Sheet.readSheet(path + "badge.xml");
        List<BadgeConf> map = ConfigManager.getInstance().getBadgeConfList();
        for (Row row : sheet.getRows()) {
            BadgeConf conf = new BadgeConf();
            conf.init(row);
            map.add(conf);
        }
    }

    public static void loadSTWarConfigs() throws Exception {
        Sheet sheet = Sheet.readSheet(path + "stwar_kill_score.xml");
        Map<Integer, Integer> stWarKillScore = ConfigManager.getInstance().getStWarKillScore();
        for (Row row : sheet.getRows()) {
            int level = ConfUtil.getDataLevel(row.getCellByName("level").getInt(0));
            int score = row.getCellByName("score").getInt(0);
            stWarKillScore.put(level, score);
        }

        sheet = Sheet.readSheet(path + "stwar_alliance_reward.xml");
        List<STWarRewardConf> stWarAlliReward = ConfigManager.getInstance().getStWarAlliReward();
        for (Row row : sheet.getRows()) {
            STWarRewardConf conf = new STWarRewardConf();
            conf.init(row);
            stWarAlliReward.add(conf);
        }

        sheet = Sheet.readSheet(path + "stwar_user_reward.xml");
        List<STWarRewardConf> stWarUserReward = ConfigManager.getInstance().getStWarUserReward();
        for (Row row : sheet.getRows()) {
            STWarRewardConf conf = new STWarRewardConf();
            conf.init(row);
            stWarUserReward.add(conf);
        }
    }

    public static void loadAlliMissionConfigs() throws Exception {
        Sheet sheet = Sheet.readSheet(path + "alli_mission.xml");
        Map<Integer, AllianceMissionConf> alliMissionConfList = ConfigManager.getInstance().getAllianceMissionConfMap();
        for (Row row : sheet.getRows()) {
            AllianceMissionConf conf = new AllianceMissionConf();
            conf.init(row);
            alliMissionConfList.put(conf.getGid(), conf);
        }

        sheet = Sheet.readSheet(path + "alli_mission_ratio.xml");
        List<AllianceMissionRatioConf> alliMissionRatioConfList = ConfigManager.getInstance().getAllianceMissionRatioConfList();
        for (Row row : sheet.getRows()) {
            AllianceMissionRatioConf conf = new AllianceMissionRatioConf();
            conf.init(row);
            alliMissionRatioConfList.add(conf);
        }
    }

    private static void loadQuestionSurveyConfigs() throws Exception {
        Sheet sheet = Sheet.readSheet(path + "survey.xml");
        List<Map<Integer, QuestionSurveyConf>> questionConfs = ConfigManager.getInstance().getQuestionSurveyConfs();
        for (Row row : sheet.rows) {
            int poolNum = row.getInt("poolNum");
            Map<Integer, QuestionSurveyConf> pool = null;
            if (questionConfs.size() < poolNum) {
                pool = new HashMap<Integer, QuestionSurveyConf>();
                questionConfs.add(pool);
            } else {
                pool = questionConfs.get(poolNum - 1);
            }
            int id = row.getInt("id");

            QuestionSurveyConf conf = pool.get(id);
            if (conf == null) {
                conf = new QuestionSurveyConf();
                conf.setId(id);
                pool.put(id, conf);
            }
            int type = row.getInt("type");
            if (type == 0) {
                conf.setQuestion(row);
            } else {
                conf.addAnswer(row);
            }
        }
    }

    private static void loadSummonMonsterRewardConfigs() throws Exception {
        Sheet sheet = Sheet.readSheet(path + "summon_monster_reward.xml");
        List<SummonMonsterRewardConf> list = ConfigManager.getInstance().getSummonMonsterRewardConfs();
        for (Row row : sheet.rows) {
            SummonMonsterRewardConf conf = new SummonMonsterRewardConf();
            conf.init(row);
            list.add(conf);
        }
    }

    private static void loadSummonMonsterLevelConfigs() throws Exception {
        Sheet sheet = Sheet.readSheet(path + "summon_monster_level.xml");
        Map<Integer, SummonMonsterLevelConf> map = ConfigManager.getInstance().getSummonMonsterLevelConfMap();
        for (Row row : sheet.rows) {
            SummonMonsterLevelConf conf = new SummonMonsterLevelConf();
            conf.init(row);
            map.put(conf.severDay, conf);
        }
        sheet = Sheet.readSheet(path + "summon_monster_damage_reward.xml");
        List<SummonMonsterDamageConf> list = ConfigManager.getInstance().getSummonMonsterDamageConfList();
        for (Row row : sheet.rows) {
            SummonMonsterDamageConf conf = new SummonMonsterDamageConf();
            conf.init(row);
            list.add(conf);
        }
        Collections.sort(list, new Comparator<SummonMonsterDamageConf>() {
            @Override
            public int compare(SummonMonsterDamageConf o1, SummonMonsterDamageConf o2) {
                if (o1.getGid() == o2.getGid()) {
                    if (o1.getLevel() == o2.getLevel()) {
                        return Integer.compare(o2.getMinDamage(), o1.getMinDamage());
                    }
                    return Integer.compare(o1.getLevel(), o2.getLevel());
                }
                return Integer.compare(o1.getGid(), o2.getGid());
            }
        });
    }

    private static void loadMonsterMinRewardConfigs() throws Exception {
        Sheet summonMonsterSheet = Sheet.readSheet(path + "summon_monster_min_reward.xml");
        List<MonsterMinRewardConf> summonMonsterList = ConfigManager.getInstance().getSummonMonsterMinRewardConfs();
        for (Row row : summonMonsterSheet.getRows()) {
            MonsterMinRewardConf conf = new MonsterMinRewardConf();
            conf.init(row);
            summonMonsterList.add(conf);
        }
    }

    private static void loadMonthCardShopConfigs() throws Exception {
        Sheet sheet = Sheet.readSheet(path + "monthcard_shop.xml");
        Map<Integer, MonthCardShopConf> map = ConfigManager.getInstance().getMonthCardShopConfMap();
        for (Row row : sheet.rows) {
            MonthCardShopConf conf = new MonthCardShopConf();
            conf.init(row);
            map.put(conf.getId(), conf);
        }
    }

    private static void loadPveConfigs() throws Exception {
        Sheet sheet = Sheet.readSheet(path + "pve_chapter.xml");
        Map<Integer, PveConf> map = ConfigManager.getInstance().getPveConfMap();
        for (Row row : sheet.rows) {
            int level = row.getCellByName("gid").getInt() / 100;
            PveConf conf = map.get(level);
            if (conf == null) {
                conf = new PveConf();
                conf.init(row);
                map.put(conf.getLevel(), conf);
            }
            conf.addLevelConf(row);
        }
    }

    private static void loadChatLimitConfigs() throws Exception {
        Sheet sheet = Sheet.readSheet(path + "chat_limit.xml");
        Map<Integer, ChatLimitConfig> map = ConfigManager.getInstance().getChatLimitConfMap();
        for (Row row : sheet.rows) {
            ChatLimitConfig conf = new ChatLimitConfig();
            conf.init(row);
            map.put(conf.getId(), conf);
        }
    }

    private static void loadShopinConfigs() throws Exception {
        Sheet sheet = Sheet.readSheet(path + "shopin_res.xml");
        Map<Integer, ShopinResConf> groupMap = ConfigManager.getInstance().getShopinResConfMap();
        for (Row row : sheet.rows) {
            ShopinResConf conf = new ShopinResConf();
            conf.init(row);
            groupMap.put(conf.getLevel(), conf);
        }
    }

    public static void loadHeroConfigs() throws Exception {
        Map<Integer, HeroConf> heroMap = ConfigManager.getInstance().getHeroConfMap();
        for (Row row : Sheet.readSheet(path + "hero.xml").rows) {
            HeroConf conf = new HeroConf();
            conf.init(row);
            heroMap.put(conf.getGid(), conf);
        }

        List<HeroLevelCostConf> levelCostConfs = ConfigManager.getInstance().getHeroLevelCostConfs();
        levelCostConfs.clear();
        for (Row row : Sheet.readSheet(path + "hero_exp.xml").rows) {
            HeroLevelCostConf conf = new HeroLevelCostConf();
            conf.init(row);
            levelCostConfs.add(conf);
        }

        List<HeroRecruitConf> heroRecruitConfs = ConfigManager.getInstance().getHeroRecruitConfs();
        for (Row row : Sheet.readSheet(path + "hero_recruit.xml").rows) {
            HeroRecruitConf conf = new HeroRecruitConf();
            conf.init(row);
            heroRecruitConfs.add(conf);
        }

        Map<Integer, HeroSkillConf> heroSkillMap = ConfigManager.getInstance().getHeroSkillConfMap();
        for (Row row : Sheet.readSheet(path + "hero_skill.xml").rows) {
            HeroSkillConf conf = new HeroSkillConf();
            conf.init(row);
            heroSkillMap.put(conf.getGid(), conf);
        }

        List<HeroSkillLevelCostConf> heroSkillLevelCostConfs = ConfigManager.getInstance().getHeroSkillLevelCostConfs();
        heroSkillLevelCostConfs.clear();
        for (Row row : Sheet.readSheet(path + "hero_skillExp.xml").rows) {
            HeroSkillLevelCostConf conf = new HeroSkillLevelCostConf();
            conf.init(row);
            heroSkillLevelCostConfs.add(conf);
        }

        Map<Integer, HeroActiveSkillConf> heroActiveSkillConfMap = ConfigManager.getInstance().getHeroActiveSkillConfMap();
        for (Row row : Sheet.readSheet(path + "hero_activeSkill.xml").rows) {
            HeroActiveSkillConf conf = new HeroActiveSkillConf();
            conf.init(row);
            heroActiveSkillConfMap.put(conf.getGid(), conf);
        }

        Map<Integer, HeroSuperAttributeConf> heroSuperAttributeConfMap = ConfigManager.getInstance().getHeroSuperAttributeConfMap();
        for (Row row : Sheet.readSheet(path + "hero_superQuality.xml").rows) {
            HeroSuperAttributeConf conf = new HeroSuperAttributeConf();
            conf.init(row);
            heroSuperAttributeConfMap.put(conf.getId(), conf);
        }

        List<HeroSuperAttributeExpConf> heroSuperAttributeExpConfs = ConfigManager.getInstance().getHeroSuperAttributeExpConfs();
        heroSuperAttributeExpConfs.clear();
        for (Row row : Sheet.readSheet(path + "hero_superQualityExp.xml").rows) {
            HeroSuperAttributeExpConf conf = new HeroSuperAttributeExpConf();
            conf.init(row);
            heroSuperAttributeExpConfs.add(conf);
        }

        Map<Integer, HeroSkinConf> heroSKinConfs = ConfigManager.getInstance().getHeroSkinConfs();
        for (Row row : Sheet.readSheet(path + "hero_skin.xml").rows) {
            int gid = row.getCellByName("gid").getInt();
            HeroSkinConf conf = heroSKinConfs.get(gid);
            if (conf == null) {
                conf = new HeroSkinConf();
                conf.init(row);
                heroSKinConfs.put(conf.getGid(), conf);
            }
            conf.addRankConf(row);
        }
    }

    public static void loadStageTaskConfigs(int index, String fileName) throws Exception {
        Map<Integer, StageTaskConf> map = ConfigManager.getInstance().getStageTaskConfMapForLoad(index);
        Map<Integer, List<StageTaskConf>> typeToMap = ConfigManager.getInstance().getStageTaskTypetoMapForLoad(index);
        map.clear();
        typeToMap.clear();
        Sheet sheet = Sheet.readSheet(path + fileName);
        for (Row row : sheet.rows) {
            StageTaskConf conf = new StageTaskConf();
            conf.init(row);
            map.put(conf.getTaskId(), conf);
            List<StageTaskConf> list = typeToMap.get(conf.getTaskType().id());
            if (list == null) {
                list = Lists.newArrayList();
                typeToMap.put(conf.getTaskType().id(), list);
            }
            list.add(conf);
        }
    }

    public static void loadStagePlotConfigs() throws Exception {
        Map<Integer, StagePlotConf> map = ConfigManager.getInstance().getStagePlotConfMap();
        Sheet sheet = Sheet.readSheet(path + "stage_plot.xml");
        for (Row row : sheet.rows) {
            StagePlotConf conf = new StagePlotConf();
            conf.init(row);
            map.put(conf.getId(), conf);
        }
    }

    public static void loadAllianceStageTaskConfigs() throws Exception {
        Map<Integer, AllianceStageTaskConf> map = ConfigManager.getInstance().getAllianceStageTaskConfMap();
        Sheet sheet = Sheet.readSheet(path + "ali_stagetask.xml");
        for (Row row : sheet.rows) {
            AllianceStageTaskConf conf = new AllianceStageTaskConf();
            conf.init(row);
            map.put(conf.getTaskId(), conf);
        }
    }

    public static void loadDiligenceConfigs() throws Exception {
        Map<Integer, DiligenceConf> map = ConfigManager.getInstance().getDiligenceConfMap();
        Sheet sheet = Sheet.readSheet(path + "god_rewards.xml");
        for (Row row : sheet.rows) {
            DiligenceConf conf = new DiligenceConf();
            conf.init(row);
            map.put(conf.getId(), conf);
        }
    }

    public static void loadPacksGiftConfigs() throws Exception {
        Map<String, PacksGiftConf> map = ConfigManager.getInstance().getPacksGiftConfMap();
        Sheet sheet = Sheet.readSheet(path + "packs_gift.xml");
        for (Row row : sheet.rows) {
            PacksGiftConf conf = new PacksGiftConf();
            conf.init(row);
            map.put(conf.getProductId(), conf);
        }
    }

    public static void loadEffectOrderConfigs() throws Exception {
        Map<Integer, EffectOrderConf> map = ConfigManager.getInstance().getEffectOrderConfMap();
        Sheet sheet = Sheet.readSheet(path + "effect_order.xml");
        for (Row row : sheet.rows) {
            EffectOrderConf conf = new EffectOrderConf();
            conf.init(row);
            map.put(conf.getEffect(), conf);
        }
    }

    public static void loadWorldBossConfigs() throws Exception {
        List<WorldBossLevelConf> worldBossLevelConfs = ConfigManager.getInstance().getWorldBossLevelConfs();
        for (Row row : Sheet.readSheet(path + "queen_level.xml").rows) {
            WorldBossLevelConf conf = new WorldBossLevelConf();
            conf.init(row);
            worldBossLevelConfs.add(conf);
        }

        List<WorldBossRankRewardConf> worldBossRankRewardConfs = ConfigManager.getInstance().getWorldBossRankRewardConfs();
        for (Row row : Sheet.readSheet(path + "queen_rank.xml").rows) {
            WorldBossRankRewardConf conf = new WorldBossRankRewardConf();
            conf.init(row);
            worldBossRankRewardConfs.add(conf);
        }

        List<WorldBossRankRewardConf> worldBossNewRankRewardConfs = ConfigManager.getInstance().getWorldBossNewRankRewardConfs();
        for (Row row : Sheet.readSheet(path + "iron_fist_rank.xml").rows) {
            WorldBossRankRewardConf conf = new WorldBossRankRewardConf();
            conf.init(row);
            worldBossNewRankRewardConfs.add(conf);
        }

    }

    public static void loadAllianceDailyBossConfigs() throws Exception {
        List<AllianceDailyBossIndexConf> confs = ConfigManager.getInstance().getAllianceDailyBossConfs();
        AllianceDailyBossIndexConf oldConf = null;
        for (Row row : Sheet.readSheet(path + "alliance_dailyboss_wave.xml").rows) {
            int index = row.getCellByName("index").getInt();
            AllianceDailyBossIndexConf currentConf;
            if (oldConf == null || oldConf.getIndex() != index) {
                currentConf = new AllianceDailyBossIndexConf();
                currentConf.init(row);
                oldConf = currentConf;
                confs.add(currentConf);
            } else {
                currentConf = oldConf;
            }
            AllianceDailyBossHpConf hpConf = new AllianceDailyBossHpConf();
            hpConf.init(row);
            currentConf.addHpConf(hpConf);
            Assertion.isTrue(index == confs.size(), "alliance daily boss conf error! index error!index=%d", index);
        }
        for (int index = 0; index < confs.size(); ++index) {
            AllianceDailyBossIndexConf conf = confs.get(index);
            conf.check();
            int nextIndex = (index < confs.size() - 1) ? confs.get(index + 1).getIndex() : conf.getIndex();
            conf.setNextIndex(nextIndex);
        }

        Sheet sheet = Sheet.readSheet(path + "alliance_dailybigboss_damage.xml");
        for (Row row : sheet.getRows()) {
            AllianceDailyBigBossDamageConf conf = new AllianceDailyBigBossDamageConf();
            conf.init(row);
            ConfigManager.getInstance().setAllianceDailyBigBossDamageConf(conf);
            break;
        }

        List<AllianceDailyBigBossRankConf> bigBossRank = ConfigManager.getInstance().getAllianceDailyBigBossRankConfList();
        sheet = Sheet.readSheet(path + "alliance_dailybigboss_rank.xml");
        for (Row row : sheet.getRows()) {
            AllianceDailyBigBossRankConf conf = new AllianceDailyBigBossRankConf();
            conf.init(row);
            bigBossRank.add(conf);
        }

        sheet = Sheet.readSheet(path + "alliance_dailybigboss_constant.xml");
        Map<String, Row> rowMap = new HashMap<String, Row>();
        for (Row row : sheet.getRows()) {
            rowMap.put(row.getCellByName("name").getString(), row);
        }
        AllianceDailyBigBossConstantConf constantConf = new AllianceDailyBigBossConstantConf();
        constantConf.init(rowMap);
        ConfigManager.getInstance().setAllianceDailyBigBossConstantConf(constantConf);
    }

    public static void loadSameGidConfigs() throws Exception {
        Map<Integer, SameGidConf> map = ConfigManager.getInstance().getSameGidConfMap();
        Sheet sheet = Sheet.readSheet(path + "SameGid.xml");
        for (Row row : sheet.rows) {
            SameGidConf conf = new SameGidConf();
            conf.init(row);
            map.put(conf.getGid(), conf);
        }
    }

    private static void loadWeekCardVipConfigs() throws Exception {
        Sheet sheet = Sheet.readSheet(path + "weekcard_vip.xml");
        Map<Integer, WeekCardVipConf> map = ConfigManager.getInstance().getWeekCardVipConfMap();
        for (Row row : sheet.getRows()) {
            WeekCardVipConf conf = new WeekCardVipConf();
            conf.init(row);
            map.put(conf.getLevel(), conf);
        }
        /* TODO: 周卡商店暂不移植，暂无weekcard_shop.xml配置
        sheet = Sheet.readSheet(path + "weekcard_shop.xml");
        Map<Integer, WeekCardShopConf> shopMap = ConfigManager.getInstance().getWeekCardShopConfMap();
        for (Row row : sheet.getRows()) {
            WeekCardShopConf conf = new WeekCardShopConf();
            conf.init(row);
            shopMap.put(conf.getId(), conf);
        }
        */
    }

    private static void loadSafeCodeConfigs() throws Exception {
        Sheet sheet = Sheet.readSheet(path + "safe_code.xml");
        Map<Integer, SafeCodeConf> map = ConfigManager.getInstance().getSafeCodeConfMap();
        for (Row row : sheet.getRows()) {
            SafeCodeConf conf = new SafeCodeConf();
            conf.init(row);
            map.put(conf.getId(), conf);
        }
    }

    public static void loadGameHelpConfigs() throws Exception {
        List<GameHelpConf> gameHelpConfs = ConfigManager.getInstance().getGameHelpConfs();
        for (Row row : Sheet.readSheet(path + "game_help.xml").getRows()) {
            GameHelpConf conf = new GameHelpConf();
            conf.init(row);
            gameHelpConfs.add(conf);
        }
    }

    private static void loadCrossChallengerConfig() throws Exception {
        Sheet sheet = Sheet.readSheet(path + "cross_challenger.xml");
        Map<Integer, CrossChallengerConf> map = ConfigManager.getInstance().getCrossChallengerConfMap();
        for (Row row : sheet.getRows()) {
            CrossChallengerConf conf = new CrossChallengerConf();
            conf.init(row);
            map.put(conf.getId(), conf);
        }
    }

    private static void loadTowerDefenceConf() throws Exception {
        Map<Integer, TowerDefenceLevelConf> towerDefenceLevelConfMap = ConfigManager.getInstance().getTowerDefenceLevelConfMap();
        for (Row row : Sheet.readSheet(path + "td_stage.xml").getRows()) {
            TowerDefenceLevelConf conf = new TowerDefenceLevelConf(row);
            towerDefenceLevelConfMap.put(conf.getLevel(), conf);
        }

        Map<Integer, TowerDefenceMonsterConf> monsterConfMap = ConfigManager.getInstance().getTowerDefenceMonsterConfMap();
        for (Row row : Sheet.readSheet(path + "td_monster.xml").getRows()) {
            TowerDefenceMonsterConf conf = new TowerDefenceMonsterConf(row);
            monsterConfMap.put(conf.getGid(), conf);
        }

        Map<Integer, List<TowerConf>> towerConfMap = ConfigManager.getInstance().getTowerConfMap();
        for (Row row : Sheet.readSheet(path + "td_tower.xml").getRows()) {
            TowerConf conf = new TowerConf(row);
            List<TowerConf> confList = towerConfMap.get(conf.getType());
            if (confList == null) {
                confList = Lists.newArrayList();
                towerConfMap.put(conf.getType(), confList);
            }
            if (conf.getLevel() - 1 != confList.size()) {
                throw new RuntimeException("td_tower conf error! type=" + conf.getType() + " level=" + conf.getLevel());
            }
            if (conf.getLevel() == 1) {
                conf.setTotalPrice(conf.getPrice());
            } else {
                int index = conf.getLevel() - 2;
                conf.setTotalPrice(confList.get(index).getTotalPrice() + conf.getPrice());
            }
            confList.add(conf);
        }

        List<TowerDefencePowerConf> powerConfList = ConfigManager.getInstance().getTowerDefencePowerConfs();
        for (Row row : Sheet.readSheet(path + "td_power.xml").getRows()) {
            powerConfList.add(new TowerDefencePowerConf(row));
        }

        Map<Integer, List<TowerDefenceItemConf>> itemConfMap = ConfigManager.getInstance().getTowerDefenceItemConfMap();
        for (Row row : Sheet.readSheet(path + "td_endless_loot.xml").getRows()) {
            TowerDefenceItemConf itemConf = new TowerDefenceItemConf(row);
            List<TowerDefenceItemConf> itemConfs = itemConfMap.get(itemConf.getGid());
            if (itemConfs == null) {
                itemConfs = Lists.newArrayList();
                itemConfMap.put(itemConf.getGid(), itemConfs);
            }
            Assertion.isTrue(itemConf.getLevel() == itemConfs.size(), "td item conf error!level not match! gid=%d, level=%d", itemConf.getGid(),
                    itemConf.getLevel());
            itemConfs.add(itemConf);
        }

        TowerDefenceConfManager.getInstance().initShopWeight();

        Map<Integer, List<TowerDefenceEndlessWaveConf>> waveConfMap = ConfigManager.getInstance().getTowerDefenceEndlessWaveConfMap();
        for (Row row : Sheet.readSheet(path + "td_endless_wave.xml").getRows()) {
            TowerDefenceEndlessWaveConf waveConf = new TowerDefenceEndlessWaveConf(row);
            List<TowerDefenceEndlessWaveConf> waveConfs = waveConfMap.get(waveConf.getWave());
            if (waveConfs == null) {
                waveConfs = Lists.newArrayList();
                waveConfMap.put(waveConf.getWave(), waveConfs);
            }
            waveConfs.add(waveConf);
        }
        Map<Integer, TowerDefenceEndlessRewardConf> rewardConfMap = ConfigManager.getInstance().getTowerDefenceEndlessRewardConfMap();
        for (Row row : Sheet.readSheet(path + "td_endless_random.xml").getRows()) {
            TowerDefenceEndlessRewardConf rewardConf = new TowerDefenceEndlessRewardConf(row);
            Assertion.isTrue(rewardConf.getWave() == rewardConfMap.size() + 1, "td endless reward error! wave not match! preWave = %d, currentWave=%d",
                    rewardConfMap.size(), rewardConf.getWave());
            rewardConfMap.put(rewardConf.getWave(), rewardConf);
        }

        List<TowerDefenceEndlessWarningConf> warningConfs = ConfigManager.getInstance().getTowerDefenceEndlessWarningConfs();
        TowerDefenceEndlessWarningConf preConf = null;
        for (Row row : Sheet.readSheet(path + "td_endless_warning.xml").getRows()) {
            TowerDefenceEndlessWarningConf warningConf = new TowerDefenceEndlessWarningConf(row);
            Assertion.isTrue(preConf == null || preConf.getPower() < warningConf.getPower(), "td_endless_warning error! poer=%d", warningConf.getPower());
            warningConfs.add(warningConf);
            preConf = warningConf;
        }

        List<TowerDefenceWeekRankConf> weekRankConfs = ConfigManager.getInstance().getTowerDefenceWeekRankConfs();
        for (Row row : Sheet.readSheet(path + "td_endless_rankRewards.xml").getRows()) {
            TowerDefenceWeekRankConf conf = new TowerDefenceWeekRankConf();
            conf.init(row);
            weekRankConfs.add(conf);
        }
    }

    private static void loadGoogleConfMap() throws Exception {
        Sheet sheet = Sheet.readSheet(path + "google_config.xml");
        for (Row row : sheet.getRows()) {
            GooglePayInfoConf.addnewConf(row);
        }
    }

    private static void loadCnAlipayConfMap() throws Exception {
        Sheet sheet = Sheet.readSheet(path + "cn_alipay_config.xml");
        for (Row row : sheet.getRows()) {
            CnAlipayInfoConf.addnewConf(row);
        }
    }

    private static void loadCnWxpayConfMap() throws Exception {
        Sheet sheet = Sheet.readSheet(path + "cn_wxpay_config.xml");
        for (Row row : sheet.getRows()) {
            CnWxPayConf conf = new CnWxPayConf();
            conf.init(row);
            ConfigManager.getInstance().getCnWxPayConfMap().put(conf.getVersion(), conf);
        }
    }

    private static void loadCityPvpBuffConf() throws Exception {
        Map<Integer, CityPvpBuffConf> cityPvpBuffMap = ConfigManager.getInstance().getCityPvpBuffConfMap();
        for (Row row : Sheet.readSheet(path + "city_pvp_buff.xml").getRows()) {
            CityPvpBuffConf conf = new CityPvpBuffConf();
            conf.init(row);
            cityPvpBuffMap.put(conf.getLevel(), conf);
        }
    }

    private static void loadZombiePetConf() throws Exception {
        Sheet sheet = Sheet.readSheet(path + "zombie_pet_health.xml");
        Map<Integer, ZombiePetConf> map = ConfigManager.getInstance().getZombiePetConfMap();
        for (Row row : sheet.getRows()) {
            ZombiePetConf conf = new ZombiePetConf();
            conf.init(row);
            if (map.containsKey(conf.gid)) {
                map.get(conf.gid).addHealthLevelConf(row);
            } else {
                conf.addHealthLevelConf(row);
                map.put(conf.gid, conf);
            }
        }

        Sheet sheet2 = Sheet.readSheet(path + "zombie_pet_intimacy.xml");
        for (Row row : sheet2.getRows()) {
            int gid = row.getCellByName("gid").getInt();
            map.get(gid).addIntimacyLevelConf(row);
        }

        Sheet sheet3 = Sheet.readSheet(path + "zombie_pet_touch.xml");
        for (Row row : sheet3.getRows()) {
            int gid = row.getCellByName("gid").getInt();
            map.get(gid).addTouchLevelConf(row);
        }

        Map<Integer, List<ZombiePetExploreRewardConf>> exploreConfMap = ConfigManager.getInstance().getZombiePetExploreConfMap();
        Sheet exploreSheet = Sheet.readSheet(path + "zombie_pet_search.xml");
        for (Row row : exploreSheet.getRows()) {
            ZombiePetExploreRewardConf conf = new ZombiePetExploreRewardConf();
            conf.init(row);
            int lv = conf.getHealthLevel();
            if (exploreConfMap.containsKey(lv)) {
                exploreConfMap.get(lv).add(conf);
            } else {
                List<ZombiePetExploreRewardConf> exploreRewadList = Lists.newArrayList();
                exploreRewadList.add(conf);
                exploreConfMap.put(conf.getHealthLevel(), exploreRewadList);
            }
        }

        List<ZombiePetPlayConf> playConfs = ConfigManager.getInstance().getZombiePetPlayConfs();
        Sheet playSheet = Sheet.readSheet(path + "zombie_pet_play.xml");
        for (Row row : playSheet.getRows()) {
            ZombiePetPlayConf conf = new ZombiePetPlayConf();
            conf.init(row);
            playConfs.add(conf);
        }

        List<ZombiePetPlotConf> ployConfs = ConfigManager.getInstance().getZombiePetPlotConfs();
        Sheet plotSheet = Sheet.readSheet(path + "zombie_pet_plot.xml");
        for (Row row : plotSheet.getRows()) {
            ZombiePetPlotConf conf = new ZombiePetPlotConf();
            conf.init(row);
            ployConfs.add(conf);
        }

        List<ZombieSoliderSkillConf> zombieSoliderSkillConfs = ConfigManager.getInstance().getZombieSoliderSkillConfs();
        Sheet skillSheet = Sheet.readSheet(path + "zombie_soilder_skill.xml");
        for (Row row : skillSheet.getRows()) {
            ZombieSoliderSkillConf conf = new ZombieSoliderSkillConf();
            conf.init(row);
            zombieSoliderSkillConfs.add(conf);
        }

        List<ZombiePetHiConf> hiConfs = ConfigManager.getInstance().getZombiePetHiConfs();
        Sheet hiSheet = Sheet.readSheet(path + "zombie_pet_hi.xml");
        for (Row row : hiSheet.getRows()) {
            ZombiePetHiConf conf = new ZombiePetHiConf();
            conf.init(row);
            hiConfs.add(conf);
        }

        List<ZombiePetQuestionConf> questionConfs = ConfigManager.getInstance().getZombiePetQuestionConfs();
        Sheet questionSheet = Sheet.readSheet(path + "zombie_pet_question.xml");
        for (Row row : questionSheet.getRows()) {
            ZombiePetQuestionConf conf = new ZombiePetQuestionConf();
            conf.init(row);
            questionConfs.add(conf);
        }


        Map<Integer, ZombiePetCollectConf> collectConfs = ConfigManager.getInstance().getZombiePetCollectConfs();
        Sheet collectSheet = Sheet.readSheet(path + "zombie_pet_collect.xml");
        for (Row row : collectSheet.getRows()) {
            ZombiePetCollectConf conf = new ZombiePetCollectConf();
            conf.init(row);
            collectConfs.put(conf.getGid(), conf);
            ZombiePetConf zombiePetConf = map.get(conf.getPetGid());
            HashMap<Integer, List<ZombiePetCollectConf>> collectGroupConfs = zombiePetConf.getCollectGroupConfs();
            if (collectGroupConfs.containsKey(conf.groupGid)) {
                List<ZombiePetCollectConf> confs = collectGroupConfs.get(conf.groupGid);
                confs.add(conf);
            } else {
                List<ZombiePetCollectConf> confs = Lists.newArrayList();
                confs.add(conf);
                collectGroupConfs.put(conf.groupGid, confs);
            }
        }

        List<ZombiePetGiftConf> zombiePetGiftConfs = ConfigManager.getInstance().getZombiePetGiftConfs();
        Sheet giftConfSheet = Sheet.readSheet(path + "zombie_pet_gif.xml");

        for (Row row : giftConfSheet.getRows()) {
            ZombiePetGiftConf conf = new ZombiePetGiftConf();
            conf.init(row);
            zombiePetGiftConfs.add(conf);
        }

        Map<Integer, List<ZombiePetSkillLevelConf>> skillConfMap = ConfigManager.getInstance().getZombiePetSkillConfMap();
        for (Row row : Sheet.readSheet(path + "zombie_pet_skill.xml").getRows()) {
            ZombiePetSkillLevelConf conf = new ZombiePetSkillLevelConf();
            conf.init(row);
            List<ZombiePetSkillLevelConf> levelConfList = skillConfMap.get(conf.getGid());
            if (levelConfList == null) {
                levelConfList = Lists.newArrayList();
                skillConfMap.put(conf.getGid(), levelConfList);
            }
            Assertion.isTrue(conf.getLevel() == levelConfList.size(), "init zombiePet skill level conf error! gid=%d, level=%d", conf.getGid(),
                    conf.getLevel());
            levelConfList.add(conf);
        }

        // AOZ 1.3.885: 确保 Saya 合并主动技能 50462958 (造物主: 生化材料 + 最高级生化士兵) 在配置中存在，
        // 避免客户端 DD_MB_PetProgressInfo / DD_MB_PetSkill / SayaSkillItem 查询时 nil 报错
        int creatorSkillGid = com.camelgames.doomsdayserver.GameEnums.ZombiePetSkillType.Creator.id();
        if (!skillConfMap.containsKey(creatorSkillGid)) {
            List<ZombiePetSkillLevelConf> creatorConfs = Lists.newArrayList();
            creatorConfs.add(ZombiePetSkillLevelConf.createCreatorSkillConf(0, 86400, 67174429, 0, 2000, 50));
            creatorConfs.add(ZombiePetSkillLevelConf.createCreatorSkillConf(1, 86400, 67174429, 0, 3000, 75));
            creatorConfs.add(ZombiePetSkillLevelConf.createCreatorSkillConf(2, 86400, 67174429, 0, 4000, 100));
            creatorConfs.add(ZombiePetSkillLevelConf.createCreatorSkillConf(3, 86400, 67174429, 0, 5000, 150));
            skillConfMap.put(creatorSkillGid, creatorConfs);
        }

    }

    private static void loadInCityTDConf() throws Exception {
        Map<Integer, InCityTDWaveConf> waveConfMap = ConfigManager.getInstance().getInCityTDWaveConfMap();
        for (Row row : Sheet.readSheet(path + "inCityTD_wave.xml").getRows()) {
            InCityTDWaveConf waveConf = new InCityTDWaveConf(row);
            waveConfMap.put(waveConf.getTime(), waveConf);
        }

        Map<Integer, InCityTDMonsterConf> monsterConfMap = ConfigManager.getInstance().getInCityTDMonsterConfMap();
        for (Row row : Sheet.readSheet(path + "inCityTD_monster.xml").getRows()) {
            InCityTDMonsterConf conf = new InCityTDMonsterConf(row);
            monsterConfMap.put(conf.getGid(), conf);
        }

        Map<Integer, InCityTDWeaponConf> weaponConfMap = ConfigManager.getInstance().getInCityTDWeaponConfMap();
        for (Row row : Sheet.readSheet(path + "inCityTD_weapon.xml").getRows()) {
            InCityTDWeaponConf conf = new InCityTDWeaponConf(row);
            weaponConfMap.put(conf.getType(), conf);
        }

        Map<Integer, InCityTDRewardsConf> rewardMap = ConfigManager.getInstance().getInCityTDRewardConfMap();
        Map<Integer, RangeMap<Integer, Integer>> rewardRangeMap = ConfigManager.getInstance().getInCityTDRewardConfRangeMap();
        for (Row row : Sheet.readSheet(path + "inCityTD_rewards.xml").getRows()) {
            InCityTDRewardsConf conf = new InCityTDRewardsConf();
            conf.init(row);
            rewardMap.put(conf.getId(), conf);
            int level = ConfUtil.getDataLevel(conf.getLevel());
            RangeMap<Integer, Integer> rangeMap = rewardRangeMap.get(level);
            if (rangeMap == null) {
                rangeMap = TreeRangeMap.create();
                rewardRangeMap.put(level, rangeMap);
            }
            rangeMap.put(Range.closed(conf.getMinPoints(), conf.getMaxPoints()), conf.getId());
        }

        Map<Integer, InCityTDStageConf> stageConfMap = ConfigManager.getInstance().getInCityTDStageConfMap();
        for (Row row : Sheet.readSheet(path + "inCityTD_stage.xml").getRows()) {
            InCityTDStageConf stageConf = new InCityTDStageConf(row);
            stageConfMap.put(stageConf.getLv(), stageConf);
        }
    }

    private static void loadInCityWarActivityConf() throws Exception {
        Map<Integer, InCityWarActivityStageConf> stageMap = ConfigManager.getInstance().getInCityWarActivityStageConfMap();
        for (Row row : Sheet.readSheet(path + "inCityNewTD_stage.xml").getRows()) {
            InCityWarActivityStageConf conf = new InCityWarActivityStageConf(row);
            stageMap.put(conf.getLv(), conf);
            if (conf.getNeedPoints() > 0) {
                ConfigManager.getInstance().getInCityWarActivityEtNeedPoints().add(conf.getNeedPoints());
            }
        }
        Map<Integer, List<InCityWarActivityWaveConf>> inCityWarActivityWaveConfMap = ConfigManager.getInstance().getInCityWarActivityWaveConfMap();
        for (Row row : Sheet.readSheet(path + "inCityNewTD_wave.xml").getRows()) {
            InCityWarActivityWaveConf conf = new InCityWarActivityWaveConf(row);
            List<InCityWarActivityWaveConf> list = inCityWarActivityWaveConfMap.get(conf.getLevel());
            if (list == null) {
                list = Lists.newArrayList();
                inCityWarActivityWaveConfMap.put(conf.getLevel(), list);
            }
            list.add(conf);
        }

        Map<Integer, InCityWarActivityMonsterConf> monsterConfMap = ConfigManager.getInstance().getInCityWarActivityMonsterConfMap();
        for (Row row : Sheet.readSheet(path + "inCityNewTD_monster.xml").getRows()) {
            InCityWarActivityMonsterConf conf = new InCityWarActivityMonsterConf(row);
            monsterConfMap.put(conf.getGid(), conf);
        }

        computeInCityWarActivityMonsterTotalPoints(monsterConfMap);

        List<InCityWarActivityWeaponConf> weaponList = ConfigManager.getInstance().getInCityWarActivityWeaponConfs();
        for (Row row : Sheet.readSheet(path + "inCityNewTD_weapon.xml").getRows()) {
            weaponList.add(new InCityWarActivityWeaponConf(row));
        }

        List<InCityWarActivityWeaponLevelConf> weaponLevelList = ConfigManager.getInstance().getInCityWarActivityWeaponLevelConfs();
        for (Row row : Sheet.readSheet(path + "inCityNewTD_weaponLevel.xml").getRows()) {
            weaponLevelList.add(new InCityWarActivityWeaponLevelConf(row));
        }

        List<InCityWarActivityWeaponSkillConf> weaponSkillList = ConfigManager.getInstance().getInCityWarActivityWeaponSkillConfs();
        for (Row row : Sheet.readSheet(path + "inCityNewTD_weaponSkill.xml").getRows()) {
            weaponSkillList.add(new InCityWarActivityWeaponSkillConf(row));
        }


        Map<Integer, InCityWarActivityCoreChipConf> inCityWarActivityCupLevelConfMap = ConfigManager.getInstance().getInCityWarActivityCupLevelConfMap();
        for (Row row : Sheet.readSheet(path + "inCityNewTD_cpuLevel.xml").getRows()) {
            InCityWarActivityCoreChipConf conf = new InCityWarActivityCoreChipConf(row);
            inCityWarActivityCupLevelConfMap.put(conf.getLevel(), conf);
        }

        Map<Integer, InCityWarActivityEnhanceChipConf> enhanceChipConfMap = ConfigManager.getInstance().getInCityWarActivityEnhanceChipMap();
        Map<Integer, InCityWarActivityEnhanceChipConf> needEnhanceChipConfMap = ConfigManager.getInstance().getInCityWarActivityNeedEnhanceChipMap();
        for (Row row : Sheet.readSheet(path + "inCityNewTD_enhanceChip.xml").getRows()) {
            InCityWarActivityEnhanceChipConf conf = new InCityWarActivityEnhanceChipConf(row);
            if (conf.getNeedGid() != 0) {
                needEnhanceChipConfMap.put(conf.getNeedGid(), conf);
            }
            enhanceChipConfMap.put(conf.getGid(), conf);
        }


    }

    /**
     * 计算每一个怪物包括召唤物能够产生的总积分
     *
     * @param confMap
     */
    private static void computeInCityWarActivityMonsterTotalPoints(Map<Integer, InCityWarActivityMonsterConf> confMap) {
        List<InCityWarActivityMonsterConf> unfinishList = new ArrayList<>(confMap.values());
        for (InCityWarActivityMonsterConf conf : unfinishList) {
            conf.setTotalPoints(-1);
        }
        while (unfinishList.size() > 0) {
            List<InCityWarActivityMonsterConf> removeList = Lists.newArrayList();
            for (InCityWarActivityMonsterConf conf : unfinishList) {
                int deathCallPoint = 0;
                boolean needRemove = true;
                List<Integer> totalDeathCallData = null;
                if (conf.getType() == 4) { //只有类型为4的怪物才会变出小虫子
                    List<Integer> deathCallData = conf.getDeathCallData();
                    totalDeathCallData = new ArrayList<>(deathCallData);
                    for (int i = 0; i < deathCallData.size(); i += 2) {
                        int gid = deathCallData.get(i);
                        int count = deathCallData.get(i + 1);
                        InCityWarActivityMonsterConf deathCallConf = confMap.get(gid);
                        if (deathCallConf == null) {
                            throw new RuntimeException("InCityWarActivityMonsterConf error! can not find deathCallConf!gid=" + gid);
                        }
                        if (deathCallConf.getTotalPoints() == -1) {
                            needRemove = false;
                            break;
                        }
                        deathCallPoint += deathCallConf.getTotalPoints() * count;
                        List<Integer> subMonsterDeathCallData = deathCallConf.getTotalDeathCallData(); //死亡召唤怪物被击杀以后再召唤出来的怪物
                        if (subMonsterDeathCallData != null) {
                            for (int j = 0; j < subMonsterDeathCallData.size(); j += 2) {
                                totalDeathCallData.add(subMonsterDeathCallData.get(j));
                                totalDeathCallData.add(subMonsterDeathCallData.get(j + 1) * count);
                            }
                        }
                    }
                }
                if (needRemove) {
                    conf.setTotalPoints(conf.getPoints() + deathCallPoint);
                    conf.setTotalDeathCallData(totalDeathCallData);
                    if (totalDeathCallData != null) {
                        LoggerService.debug("compute InCityWarActivityMonsterConf total death call! gid={}, totalDeathCall={}", conf.getGid(),
                                JsonUtils.toString(totalDeathCallData));
                    }
                    removeList.add(conf);
                }
            }
            if (removeList.size() == 0) {
                throw new RuntimeException("InCityWarActivityMonsterConf deathCallConf error!find loops!first gid=" + unfinishList.get(0).getGid());
            }
            unfinishList.removeAll(removeList);
        }
    }


    private static void loadComebackGameRewardConfMap() throws Exception {
        Sheet sheet = Sheet.readSheet(path + "comebackGame_reward.xml");
        Map<Integer, ComebackGameRewardConf> map = ConfigManager.getInstance().getComebackGameRewardConfMap();
        for (Row row : sheet.getRows()) {
            int cityLevel = ConfUtil.getDataLevel(row.getCellByName("citylevel").getInt());
            ComebackGameRewardConf conf = map.get(cityLevel);
            if (conf == null) {
                conf = new ComebackGameRewardConf();
                conf.init(row);
            }
            map.put(cityLevel, conf);
        }
    }

    private static void loadAntiIndulgedConf() throws Exception {
        Sheet sheet = Sheet.readSheet(path + "anti_indulged_holiday.xml");
        Map<Integer, AntiIndulgedHolidayConf> holidayMap = ConfigManager.getInstance().getAntiIndulgedHolidayConfMap();
        for (Row row : sheet.getRows()) {
            AntiIndulgedHolidayConf conf = new AntiIndulgedHolidayConf();
            conf.init(row);
            holidayMap.put(conf.getDateId(), conf);
        }

        Sheet chargeSheet = Sheet.readSheet(path + "anti_indulged_charge.xml");
        List<AntiIndulgedChargeConf> chargeList = ConfigManager.getInstance().getAntiIndulgedChargeConfs();
        for (Row row : chargeSheet.getRows()) {
            AntiIndulgedChargeConf conf = new AntiIndulgedChargeConf();
            conf.init(row);
            chargeList.add(conf);
        }

        Map<String, Row> rowMap = new HashMap<String, Row>();
        for (Row row : Sheet.readSheet(path + "anti_indulged_constant.xml").getRows()) {
            rowMap.put(row.getCellByName("name").getString(), row);
        }
        AntiIndulgedConstantConf conf = new AntiIndulgedConstantConf();
        conf.init(rowMap);
        ConfigManager.getInstance().setAntiIndulgedConstantConf(conf);
    }

    private static void loadErrorTextConfigs() throws Exception {
        Sheet sheet = Sheet.readSheet(path + "error_text.xml");
        Map<Integer, ErrorTextConf> map = ConfigManager.getInstance().getErrorTextConfMap();
        for (Row row : sheet.getRows()) {
            ErrorTextConf conf = new ErrorTextConf();
            conf.init(row);
            map.put(conf.getId(), conf);
        }

        sheet = Sheet.readSheet(path + "multi_lang.xml");
        Map<String, MultiLangTextConf> multiLangMap = ConfigManager.getInstance().getMultiLangTextConfMap();
        for (Row row : sheet.getRows()) {
            MultiLangTextConf conf = new MultiLangTextConf();
            conf.init(row);
            multiLangMap.put(conf.getId(), conf);
        }
    }

    public static Sheet getLegendMapRegionConfData() {
        try {
            return Sheet.readSheet(path + "legend_map_zone.xml");
        } catch (DocumentException e) {
            throw new RuntimeException(e);
        }
    }

    public static Sheet getLegendMapRandomNodeConfData() {
        try {
            return Sheet.readSheet(path + "legend_map_random_node.xml");
        } catch (DocumentException e) {
            throw new RuntimeException(e);
        }
    }

    public static void loadLegendWorldInfoConfig() throws Exception {
        Sheet bigMap = Sheet.readSheet(path + "legend_world_map.xml");
        LegendBigMapParamsConf bigMapParamsConf = ConfigManager.getInstance().getLegendBigMapParamsConf();
        bigMapParamsConf.init(bigMap);
    }


    public static void loadLegendGoalConfigs() throws Exception {
        List<LegendWarGoalRangeConf> list = ConfigManager.getInstance().getLegendWarGoalRangeConfigs();
        Sheet sheet = Sheet.readSheet(path + "legend_goal.xml");
        for (Row row : sheet.rows) {
            LegendWarGoalConf conf = new LegendWarGoalConf();
            conf.init(row);
            LegendWarGoalRangeConf rangeConf = LegendWarGoalConfManger.instance.getGoalConf(conf.getMinLevel(), conf.getMaxLevel());
            if (rangeConf == null) {
                rangeConf = new LegendWarGoalRangeConf(conf.getMinLevel(), conf.getMaxLevel());
                list.add(rangeConf);
            }
            rangeConf.addGoalConf(conf);
        }

        Map<Integer, LegendWarKillConf> killMap = ConfigManager.getInstance().getLegendWarKillConfMap();
        sheet = Sheet.readSheet(path + "legend_kill.xml");
        for (Row row : sheet.rows) {
            LegendWarKillConf conf = new LegendWarKillConf();
            conf.init(row);
            killMap.put(conf.getGid(), conf);
        }
    }

    public static void loadLegendRewardConfigs() throws Exception {
        List<STWarRewardConf> relamList = ConfigManager.getInstance().getLegendRelamReward();
        Sheet sheet = Sheet.readSheet(path + "legend_relam_reward.xml");
        for (Row row : sheet.rows) {
            STWarRewardConf conf = new STWarRewardConf();
            conf.init(row);
            relamList.add(conf);
        }

        List<STWarRewardConf> alliList = ConfigManager.getInstance().getLegendAlliReward();
        sheet = Sheet.readSheet(path + "legend_alli_reward.xml");
        for (Row row : sheet.rows) {
            STWarRewardConf conf = new STWarRewardConf();
            conf.init(row);
            alliList.add(conf);
        }

        List<STWarRewardConf> userList = ConfigManager.getInstance().getLegendUserReward();
        sheet = Sheet.readSheet(path + "legend_user_reward.xml");
        for (Row row : sheet.rows) {
            STWarRewardConf conf = new STWarRewardConf();
            conf.init(row);
            userList.add(conf);
        }

        Sheet constantSheet = Sheet.readSheet(path + "legend_constant.xml");
        Map<String, Row> rowMap = new HashMap<String, Row>();
        for (Row row : constantSheet.getRows()) {
            rowMap.put(row.getCellByName("name").getString(), row);
        }

        LegendWarConstantConf constantConf = new LegendWarConstantConf();
        constantConf.init(rowMap);
        ConfigManager.getInstance().setLegendWarConstantConf(constantConf);
    }

    private static void loadLegendWarMapFixNodeConfig() throws Exception {
        Sheet sheet = Sheet.readSheet(path + "legend_fix_node.xml");
        Map<Integer, MapFixNodeConf> map = ConfigManager.getInstance().getLegendWarMapFixNodeConfigs();
        for (Row row : sheet.getRows()) {
            int gid = row.getCellByName("gid").getInt();
            MapFixNodeConf conf = map.get(gid);
            if (conf == null) {
                conf = new MapFixNodeConf();
                conf.init(row);
                map.put(conf.gid, conf);
            }
            conf.addPos(row);
        }
    }

    public static void loadDungeonExplorerMapCreateConfigs() throws Exception {
        Sheet realmSheet = Sheet.readSheet(path + "dungeon_mapCreat.xml");
        Map<Integer, DungeonExplorerMapCreateConf> maoConfMap = ConfigManager.getInstance().getDungeonExplorerMapCreateConfMap();
        for (Row row : realmSheet.getRows()) {
            DungeonExplorerMapCreateConf conf = new DungeonExplorerMapCreateConf();
            conf.init(row);
            if (!conf.getRandomZombieMonsterNumFactory().isEmpty()) {
                ConfigManager.getInstance().setZomblieMonsterFloorNum(conf.getFloor());
            }
            maoConfMap.put(conf.getFloor(), conf);
        }
    }

    public static void loadDungeonExplorerBuffConfigs() throws Exception {
        Sheet realmSheet = Sheet.readSheet(path + "dungeon_buff.xml");
        Map<Long, DungeonExplorerBuffConf> realMap = ConfigManager.getInstance().getDungeonExplorerBuffConfMap();
        for (Row row : realmSheet.getRows()) {
            DungeonExplorerBuffConf conf = new DungeonExplorerBuffConf();
            conf.init(row);

            realMap.put(conf.getTransferGid(), conf);
        }
    }

    public static void loadDungeonExplorerItemConfigs() throws Exception {
        Sheet realmSheet = Sheet.readSheet(path + "dungeon_pickClass.xml");
        Map<Long, DungeonExplorerItemConf> realMap = ConfigManager.getInstance().getDungeonExplorerItemConfMap();
        for (Row row : realmSheet.getRows()) {
            DungeonExplorerItemConf conf = new DungeonExplorerItemConf();
            conf.init(row);
            realMap.put(conf.getTransferGid(), conf);
        }
    }

    public static void loadDungeonExplorerMonsterConfigs() throws Exception {
        Sheet realmSheet = Sheet.readSheet(path + "dungeon_monster.xml");
        Map<Long, DungeonExplorerMonsterConf> map = ConfigManager.getInstance().getDungeonExplorerMonsterConfMap();
        for (Row row : realmSheet.getRows()) {
            DungeonExplorerMonsterConf conf = new DungeonExplorerMonsterConf();
            conf.init(row);
            map.put(conf.getTransferGid(), conf);
        }
    }

    public static void loadDungeonExplorerPlayerGrowConfigs() throws Exception {
        Sheet realmSheet = Sheet.readSheet(path + "dungeon_playerGrow.xml");
        Map<Integer, DungeonExplorerPlayerGrowConf> map = ConfigManager.getInstance().getDungeonExplorerPlayerGrowConfMap();
        for (Row row : realmSheet.getRows()) {
            DungeonExplorerPlayerGrowConf conf = new DungeonExplorerPlayerGrowConf();
            conf.init(row);
            map.put(conf.getCityLevel(), conf);
        }
    }

    public static void loadDungeonExplorerRankingRewardConfigs() throws Exception {
        Sheet realmSheet = Sheet.readSheet(path + "dungeon_rankingReward.xml");
        List<DungeonExplorerRankingRewardConf> realmList = ConfigManager.getInstance().getDungeonExplorerRankingRewardConfList();
        for (Row row : realmSheet.getRows()) {
            DungeonExplorerRankingRewardConf conf = new DungeonExplorerRankingRewardConf();
            conf.init(row);
            realmList.add(conf);
        }
    }


    public static void loadDungeonExplorerShopConfigs() throws Exception {
        Sheet realmSheet = Sheet.readSheet(path + "dungeon_supplyShop.xml");
        Map<Long, DungeonExplorerShopConf> realMap = ConfigManager.getInstance().getDungeonExplorerShopConfMap();
        for (Row row : realmSheet.getRows()) {
            DungeonExplorerShopConf conf = new DungeonExplorerShopConf();
            conf.init(row);
            realMap.put(conf.getTransferGid(), conf);
        }
    }

    public static void loadDungeonExplorerTitanShopConfigs() throws Exception {
        Sheet realmSheet = Sheet.readSheet(path + "dungeon_titanShop.xml");
        Map<Long, DungeonExplorerShopConf> realMap = ConfigManager.getInstance().getDungeonExplorerTitanShopMap();
        for (Row row : realmSheet.getRows()) {
            DungeonExplorerShopConf conf = new DungeonExplorerShopConf();
            conf.init(row);
            realMap.put(conf.getTransferGid(), conf);
        }
    }

    public static void loadDungeonNineteenthCellConfigs() throws Exception {
        Sheet realmSheet = Sheet.readSheet(path + "dungeon_bossFloor.xml");
        List<DungeonNineteenthCellConf> plannerConfs = ConfigManager.getInstance().getNineteenthCellConfs();
        plannerConfs.clear();
        for (Row row : realmSheet.getRows()) {
            DungeonNineteenthCellConf conf = new DungeonNineteenthCellConf();
            conf.init(row);
            plannerConfs.add(conf);
        }
    }


    public static void loadExpedtionConfigs() throws Exception {
        Sheet bigMap = Sheet.readSheet(path + "expedition_map.xml");
        ExpeditionBigMapParamsConf bigMapParamsConf = ConfigManager.getInstance().getExpeditionBigMapParamsConf();
        bigMapParamsConf.init(bigMap);
    }

    public static Sheet getExpedtionMapRegionConfData() {
        try {
            return Sheet.readSheet(path + "expedition_map_zone.xml");
        } catch (DocumentException e) {
            throw new RuntimeException(e);
        }
    }

    public static Sheet getExpedtionMapRandomNodeConfData() {
        try {
            return Sheet.readSheet(path + "expedition_map_random_node.xml");
        } catch (DocumentException e) {
            throw new RuntimeException(e);
        }
    }

    private static void loadExpeditionWarMapFixNodeConfig() throws Exception {
        Sheet sheet = Sheet.readSheet(path + "expedition_map_fix_node.xml");
        Map<Integer, MapFixNodeConf> map = ConfigManager.getInstance().getExpeditionWarMapFixNodeConfigs();
        for (Row row : sheet.getRows()) {
            int gid = row.getCellByName("gid").getInt();
            MapFixNodeConf conf = map.get(gid);
            if (conf == null) {
                conf = new MapFixNodeConf();
                conf.init(row);
                map.put(conf.gid, conf);
            }
            conf.addPos(row);
        }
    }

    private static void loadExpedtionBuffConfigs() throws Exception {
        Sheet sheet = Sheet.readSheet(path + "expedition_buff.xml");
        Map<Integer, ExpeditionBuffConf> map = ConfigManager.getInstance().getExpeditionBuffConfMap();
        for (Row row : sheet.getRows()) {
            ExpeditionBuffConf conf = new ExpeditionBuffConf();
            conf.init(row);
            map.put(conf.getGid(), conf);
        }
    }

    private static void loadExpedtionScoreConfigs() throws Exception {
        Sheet sheet = Sheet.readSheet(path + "expedition_build_score.xml");
        Map<Integer, ExpeditionBuildScoreConf> map = ConfigManager.getInstance().getExpeditionBuildScoreConfMap();
        for (Row row : sheet.getRows()) {
            ExpeditionBuildScoreConf conf = new ExpeditionBuildScoreConf();
            conf.init(row);
            map.put(conf.getGid(), conf);
        }
        List<Integer> expeditionWarScoreConfs = Lists.newArrayList();
        for (ExpeditionBuildScoreConf conf : map.values()) {
            expeditionWarScoreConfs.add(conf.getGid());
            expeditionWarScoreConfs.add(conf.getRealmScore());
            expeditionWarScoreConfs.add(conf.getAllianceScore());
            expeditionWarScoreConfs.add(conf.getPlayerScore());
        }
        GlobalConf.instance.setExpeditionWarScoreConfs(expeditionWarScoreConfs);
    }

    private static void loadExpeditionRewardConfigs() throws Exception {
        Sheet realmSheet = Sheet.readSheet(path + "expedition_realm_loop_reward.xml");
        List<ExpeditionWarRewardConf> realmList = ConfigManager.getInstance().getExpeditionRealmLoopRewardConfList();
        for (Row row : realmSheet.getRows()) {
            ExpeditionWarRewardConf conf = new ExpeditionWarRewardConf();
            conf.init(row);
            realmList.add(conf);
        }

        Sheet userSheet = Sheet.readSheet(path + "expedition_user_battle_reward.xml");
        List<ExpeditionWarRewardConf> userList = ConfigManager.getInstance().getExpeditionUserBattleRewardConfList();
        for (Row row : userSheet.getRows()) {
            ExpeditionWarRewardConf conf = new ExpeditionWarRewardConf();
            conf.init(row);
            userList.add(conf);
        }

        Sheet alliSheet = Sheet.readSheet(path + "expedition_alli_loop_reward.xml");
        List<ExpeditionWarRewardConf> alliList = ConfigManager.getInstance().getExpeditionAlliLoopRewardConfList();
        for (Row row : alliSheet.getRows()) {
            ExpeditionWarRewardConf conf = new ExpeditionWarRewardConf();
            conf.init(row);
            alliList.add(conf);
        }

        Sheet realmScoreSheet = Sheet.readSheet(path + "expedition_realm_score.xml");
        Map<Integer, ExpeditionRealmScoreConf> realmScoreMap = ConfigManager.getInstance().getExpeditionRealmScoreConfMap();
        for (Row row : realmScoreSheet.getRows()) {
            ExpeditionRealmScoreConf conf = new ExpeditionRealmScoreConf();
            conf.init(row);
            realmScoreMap.put(conf.getRank(), conf);
        }

        Sheet userSeasonSheet = Sheet.readSheet(path + "expedition_season_user_reward.xml");
        List<ExpeditionWarRewardConf> userSeasonList = ConfigManager.getInstance().getExpeditionUserSeasonRewardConfList();
        for (Row row : userSeasonSheet.getRows()) {
            ExpeditionWarRewardConf conf = new ExpeditionWarRewardConf();
            conf.init(row);
            userSeasonList.add(conf);
        }

        Sheet realmSeasonSheet = Sheet.readSheet(path + "expedition_season_realm_reward.xml");
        List<ExpeditionWarRewardConf> realmSeasonList = ConfigManager.getInstance().getExpeditionRealmSeasonRewardConfList();
        for (Row row : realmSeasonSheet.getRows()) {
            ExpeditionWarRewardConf conf = new ExpeditionWarRewardConf();
            conf.init(row);
            realmSeasonList.add(conf);
        }

        Sheet suitSheet = Sheet.readSheet(path + "expedition_title_suit.xml");
        Map<Integer, ExpeditionSuitConf> suitList = ConfigManager.getInstance().getExpeditionSuitConfMap();
        for (Row row : suitSheet.getRows()) {
            ExpeditionSuitConf conf = new ExpeditionSuitConf();
            conf.init(row);
            suitList.put(conf.getGid(), conf);
        }
        
        Sheet itemSheet = Sheet.readSheet(path + "expedition_prepare_item.xml");
        Map<Integer, ExpeditionWarItemConf> itemList = ConfigManager.getInstance().getExpeditionItemConfMap();
        for (Row row : itemSheet.getRows()) {
        	ExpeditionWarItemConf conf = new ExpeditionWarItemConf();
            conf.init(row);
            itemList.put(conf.getGid(), conf);
        }
    }


    private static void loadItemMojoConf() throws Exception {
        List<ItemMojoConf> list = ConfigManager.getInstance().getItemMojoConfList();
        Sheet landSheet = Sheet.readSheet(path + "item_mojo.xml");
        for (Row row : landSheet.getRows()) {
            ItemMojoConf conf = new ItemMojoConf();
            conf.init(row);
            list.add(conf);
        }
    }


    public static void loadTitanConfigs() throws Exception {
        Sheet sheet = Sheet.readSheet(path + "titan_skill.xml");

        Map<Integer, List<TitanPassiveSpellConf>> map = ConfigManager.getInstance().getTitanSpellMap();

        for (Row row : sheet.getRows()) {
            TitanPassiveSpellConf conf = new TitanPassiveSpellConf();
            conf.init(row);

            List<TitanPassiveSpellConf> list = map.get(conf.getGid());
            if (list == null) {
                list = Lists.newArrayList();
                map.put(conf.getGid(), list);
            }
            list.add(conf);
        }

        Map<Integer, List<TitanConf>> titanMap = ConfigManager.getInstance().getTitanConfMap();
        sheet = Sheet.readSheet(path + "titan_level.xml");
        for (Row row : sheet.getRows()) {
            TitanConf conf = new TitanConf();
            conf.init(row);

            List<TitanConf> list = titanMap.get(conf.getWtype().id());
            if (list == null) {
                list = Lists.newArrayList();
                titanMap.put(conf.getWtype().id(), list);
            }
            list.add(conf);
        }

        Map<Integer, List<TitanAdvanceConf>> titanAdvanceMap = ConfigManager.getInstance().getTitanAdvancdConfMap();
        sheet = Sheet.readSheet(path + "titan_advance.xml");
        for (Row row : sheet.getRows()) {
            TitanAdvanceConf conf = new TitanAdvanceConf();
            conf.init(row);

            List<TitanAdvanceConf> list = titanAdvanceMap.get(conf.getWtype().id());
            if (list == null) {
                list = Lists.newArrayList();
                titanAdvanceMap.put(conf.getWtype().id(), list);
            }
            list.add(conf);
        }


        sheet = Sheet.readSheet(path + "titan_skin.xml");
        Map<Integer, TitanSkinConf> skinConfMap = ConfigManager.getInstance().getTitanSkinConfMap();
        for (Row row : sheet.getRows()) {
            TitanSkinConf conf = new TitanSkinConf();
            conf.init(row);
            if (skinConfMap.containsKey(conf.gid)) {
                skinConfMap.get(conf.gid).addLevelConf(row);
            } else {
                conf.addLevelConf(row);
                skinConfMap.put(conf.gid, conf);
            }
        }

        sheet = Sheet.readSheet(path + "titan_skin_star.xml");
        Map<Integer, TitanSkinStarConf> skinStarConfMap = ConfigManager.getInstance().getTitanSkinStarConfMap();
        for (Row row : sheet.getRows()) {
            TitanSkinStarConf conf = new TitanSkinStarConf();
            conf.init(row);
            if (skinStarConfMap.containsKey(conf.titanType)) {
                skinStarConfMap.get(conf.titanType).addLevelConf(row);
            } else {
                conf.addLevelConf(row);
                skinStarConfMap.put(conf.titanType, conf);
            }
        }


        sheet = Sheet.readSheet(path + "titan_equipment_parts.xml");
        Map<Integer, TitanEquipPartsConf> equipPartsConfMap = ConfigManager.getInstance().getTitanEquipPartsConfMap();
        for (Row row : sheet.getRows()) {
            TitanEquipPartsConf conf = new TitanEquipPartsConf();
            conf.init(row);
            if (equipPartsConfMap.containsKey(conf.gid)) {
                equipPartsConfMap.get(conf.gid).addLevelConf(row);
            } else {
                conf.addLevelConf(row);
                equipPartsConfMap.put(conf.gid, conf);
            }
        }

        sheet = Sheet.readSheet(path + "titan_equipment_skill.xml");
        Map<Integer, TitanEquipSkillsConf> equipSkillsConfMap = ConfigManager.getInstance().getTitanEquipSkillsConfMap();
        for (Row row : sheet.getRows()) {
            TitanEquipSkillsConf conf = new TitanEquipSkillsConf();
            conf.init(row);
            if (equipSkillsConfMap.containsKey(conf.gid)) {
                equipSkillsConfMap.get(conf.gid).addLevelConf(row);
            } else {
                conf.addLevelConf(row);
                equipSkillsConfMap.put(conf.gid, conf);
            }
        }

        // AOZ 1.3.885: 泰坦战斗天赋升星档位配置 (titan_skill_star_cs)
        Map<Integer, TitanSkillStarConf> skillStarConfMap = ConfigManager.getInstance().getTitanSkillStarConfMap();
        java.io.File skillStarFile = new java.io.File(path + "titan_skill_star.xml");
        if (skillStarFile.exists() && skillStarFile.length() > 64) {
            sheet = Sheet.readSheet(path + "titan_skill_star.xml");
            for (Row row : sheet.getRows()) {
                TitanSkillStarConf conf = new TitanSkillStarConf();
                conf.init(row);
                if (skillStarConfMap.containsKey(conf.getSkillGid())) {
                    skillStarConfMap.get(conf.getSkillGid()).addLevelConf(row);
                } else {
                    conf.addLevelConf(row);
                    skillStarConfMap.put(conf.getSkillGid(), conf);
                }
            }
        }
        if (skillStarConfMap.isEmpty()) {
            skillStarConfMap.putAll(TitanSkillStarConf.createDefaultConfs());
        }
    }


    public static void loadArmamentConfig() throws Exception {
        Sheet sheet = Sheet.readSheet(path + "armament_achievement.xml");

        Map<Integer, ArmamentAchievementConf> armamentAchievementConfs = ConfigManager.getInstance().getArmamentAchievementConfMap();

        for (Row row : sheet.getRows()) {
            ArmamentAchievementConf conf = new ArmamentAchievementConf();
            conf.init(row);
            armamentAchievementConfs.put(conf.getGid(), conf);
        }

        Map<Integer, ArmamentBoxConf> armamentBoxConfMap = ConfigManager.getInstance().getArmamentBoxConfMap();
        sheet = Sheet.readSheet(path + "armament_box.xml");
        for (Row row : sheet.getRows()) {
            ArmamentBoxConf conf = new ArmamentBoxConf();
            conf.init(row);

            armamentBoxConfMap.put(conf.getGid(), conf);
        }

        List<ArmamentBoxCertainConf> armamentBoxCertainConfList = ConfigManager.getInstance().getArmamentBoxCertainConfList();

        sheet = Sheet.readSheet(path + "armament_box_certain.xml");
        for (Row row : sheet.getRows()) {
            ArmamentBoxCertainConf conf = new ArmamentBoxCertainConf();
            conf.init(row);
            armamentBoxCertainConfList.add(conf);
        }

        Map<Integer, ArmamentDetailsConf> armamentDetailsConfMap = ConfigManager.getInstance().getArmamentDetailsConfMap();
        sheet = Sheet.readSheet(path + "armament_details.xml");
        for (Row row : sheet.getRows()) {
            ArmamentDetailsConf conf = new ArmamentDetailsConf();
            conf.init(row);
            armamentDetailsConfMap.put(conf.getGid(), conf);
        }

        sheet = Sheet.readSheet(path + "armament_skill.xml");
        Map<Integer, ArmamentSkillConf> armamentSkillConfMap = ConfigManager.getInstance().getArmamentSkillConfMap();
        for (Row row : sheet.getRows()) {
            ArmamentSkillConf conf = new ArmamentSkillConf();
            conf.init(row);
            armamentSkillConfMap.put(conf.getGid(), conf);
        }
    }

    public static void loadPowerAssessmentConfig() throws Exception {
        Sheet sheet = Sheet.readSheet(path + "power_level.xml");
        List<PowerLevelConf> levelConfs = ConfigManager.getInstance().getPowerLevelConfs();
        for (Row row : sheet.getRows()) {
            PowerLevelConf conf = new PowerLevelConf();
            conf.init(row);
            levelConfs.add(conf);
        }

        sheet = Sheet.readSheet(path + "power_target.xml");
        List<PowerTargetConf> targetConfs = ConfigManager.getInstance().getPowerTargetConfs();
        for (Row row : sheet.getRows()) {
            PowerTargetConf conf = new PowerTargetConf();
            conf.init(row);
            targetConfs.add(conf);
        }

        sheet = Sheet.readSheet(path + "power_building.xml");
        Map<Integer, List<Integer>> buildingConfMap = ConfigManager.getInstance().getPowerBuildingConfMap();
        List<PowerBuildingConf> confs = new ArrayList<>();
        for (Row row : sheet.getRows()) {
            PowerBuildingConf conf = new PowerBuildingConf();
            conf.init(row);
            confs.add(conf);
        }
        for (PowerBuildingConf conf : confs) {
            Map<Integer, Integer> scoreMap = conf.getBuildingScores();
            for (int gid : scoreMap.keySet()) {
                List<Integer> scores = buildingConfMap.containsKey(gid) ? buildingConfMap.get(gid) : new ArrayList<>();
                scores.add(scoreMap.get(gid));
                buildingConfMap.put(gid, scores);
            }
        }

        sheet = Sheet.readSheet(path + "power_equip.xml");
        List<PowerEquipConf> equipConfs = ConfigManager.getInstance().getPowerEquipConfs();
        for (Row row : sheet.getRows()) {
            PowerEquipConf conf = new PowerEquipConf();
            conf.init(row);
            equipConfs.add(conf);
        }

        sheet = Sheet.readSheet(path + "power_titan.xml");
        List<PowerTitanConf> titanConfs = ConfigManager.getInstance().getPowerTitanConfs();
        for (Row row : sheet.getRows()) {
            PowerTitanConf conf = new PowerTitanConf();
            conf.init(row);
            titanConfs.add(conf);
        }

        sheet = Sheet.readSheet(path + "power_zombie.xml");
        List<PowerZombieConf> zombieConfs = ConfigManager.getInstance().getPowerZombieConfs();
        for (Row row : sheet.getRows()) {
            PowerZombieConf conf = new PowerZombieConf();
            conf.init(row);
            zombieConfs.add(conf);
        }

        sheet = Sheet.readSheet(path + "power_hero.xml");
        List<PowerHeroConf> heroConfs = ConfigManager.getInstance().getPowerHeroConfs();
        for (Row row : sheet.getRows()) {
            PowerHeroConf conf = new PowerHeroConf();
            conf.init(row);
            heroConfs.add(conf);
        }

        sheet = Sheet.readSheet(path + "power_jump.xml");
        List<PowerJumpConf> jumpConfs = ConfigManager.getInstance().getPowerJumpConfs();
        for (Row row : sheet.getRows()) {
            PowerJumpConf conf = new PowerJumpConf();
            conf.init(row);
            jumpConfs.add(conf);
        }

        sheet = Sheet.readSheet(path + "power_divisor.xml");
        for (Row row : sheet.getRows()) {
            PowerDivisorConf conf = new PowerDivisorConf();
            conf.init(row);
            ConfigManager.getInstance().setPowerDivisorConf(conf);
        }

        sheet = Sheet.readSheet(path + "power_fighter.xml");
        List<PowerFighterConf> fighterConfs = ConfigManager.getInstance().getPowerFighterConfs();
        for (Row row : sheet.getRows()) {
            PowerFighterConf conf = new PowerFighterConf();
            conf.init(row);
            fighterConfs.add(conf);
        }
    }

    public static void loadTeamRacingMapConfig() throws Exception {
        Sheet sheet = Sheet.readSheet(path + "stampede/stp_level_data.xml");
        Map<Integer, TeamRacingMapConf> mapConfMap = ConfigManager.getInstance().getTeamRacingMapConfMap();
        for (Row row : sheet.getRows()) {
            TeamRacingMapConf conf = new TeamRacingMapConf();
            conf.init(row);
            mapConfMap.put(conf.getLvl(), conf);
        }
    }

    public static void loadGVGConfig() throws Exception {
        Sheet sheet = Sheet.readSheet(path + "GVG_Item.xml");
        Map<Integer, GvgItemConf> mapConfMap = ConfigManager.getInstance().getGvgItemConfMap();
        for (Row row : sheet.getRows()) {
            GvgItemConf conf = new GvgItemConf();
            conf.init(row);
            mapConfMap.put(conf.getGid(), conf);
        }

        sheet = Sheet.readSheet(path + "GVG_inspire.xml");
        Map<Integer, GvgInspireConf> inspireMap = ConfigManager.getInstance().getGvgInspireConfMap();
        for (Row row : sheet.getRows()) {
            GvgInspireConf conf = new GvgInspireConf(row);
            inspireMap.put(conf.getId(), conf);
        }

        sheet = Sheet.readSheet(path + "GVG_inspire_cost.xml");
        Map<Integer, GvgInspireCostConf> inspireCostMap = ConfigManager.getInstance().getGvgInspireCostConfMap();
        for (Row row : sheet.getRows()) {
            GvgInspireCostConf conf = new GvgInspireCostConf(row);
            inspireCostMap.put(conf.getTimes(), conf);
        }

        sheet = Sheet.readSheet(path + "GVG_kill_points.xml");
        Map<Integer, GvgKillPointsConf> killPointsMap = ConfigManager.getInstance().getGvgKillPointsConfMap();
        for (Row row : sheet.getRows()) {
            GvgKillPointsConf conf = new GvgKillPointsConf();
            conf.init(row);
            killPointsMap.put(conf.getLevel(), conf);
        }
    }

    public static void loadTKGVGConfig() throws Exception {
        Sheet sheet = Sheet.readSheet(path + "newgvg_inspire.xml");
        Map<Integer, TKGVGInspireConf> inspireMap = ConfigManager.getInstance().getTKGVGInspireConfMap();
        for (Row row : sheet.getRows()) {
            TKGVGInspireConf conf = new TKGVGInspireConf(row);
            inspireMap.put(conf.getId(), conf);
        }

        sheet = Sheet.readSheet(path + "newgvg_inspire_cost.xml");
        Map<Integer, TKGVGInspireCostConf> inspireCostMap = ConfigManager.getInstance().getTKGVGInspireCostConfMap();
        for (Row row : sheet.getRows()) {
            TKGVGInspireCostConf conf = new TKGVGInspireCostConf(row);
            inspireCostMap.put(conf.getTimes(), conf);
        }

        sheet = Sheet.readSheet(path + "newgvg_break.xml");
        Map<Integer, TKGVGBreakConf> breakMap = ConfigManager.getInstance().getTKGVGBreakConfMap();
        for (Row row : sheet.getRows()) {
            TKGVGBreakConf conf = new TKGVGBreakConf(row);
            breakMap.put(conf.getId(), conf);
        }

        sheet = Sheet.readSheet(path + "newgvg_Item.xml");
        Map<Integer, TKItemConf> mapConfMap = ConfigManager.getInstance().getTKItemConfMap();
        for (Row row : sheet.getRows()) {
            TKItemConf conf = new TKItemConf();
            conf.init(row);
            mapConfMap.put(conf.getGid(), conf);
        }

        sheet = Sheet.readSheet(path + "newgvg_kill_points.xml");
        Map<Integer, TKKillPointsConf> killPointsMap = ConfigManager.getInstance().getTKKillPointsConfMap();
        for (Row row : sheet.getRows()) {
            TKKillPointsConf conf = new TKKillPointsConf();
            conf.init(row);
            killPointsMap.put(conf.getLevel(), conf);
        }

        sheet = Sheet.readSheet(path + "newgvg_dice.xml");
        Map<Integer, TKDiceConf> diceConfMap = ConfigManager.getInstance().getTkDiceConfMap();
        for (Row row : sheet.getRows()) {
            TKDiceConf conf = new TKDiceConf();
            conf.init(row);
            diceConfMap.put(conf.getGid(), conf);
        }

        sheet = Sheet.readSheet(path + "newgvg_buff.xml");
        Map<Integer, TKDiceBuffConf> diceBuffConfMap = ConfigManager.getInstance().getTkDiceBuffConfMap();
        for (Row row : sheet.getRows()) {
            TKDiceBuffConf conf = new TKDiceBuffConf();
            conf.init(row);
            diceBuffConfMap.put(conf.getGid(), conf);
        }
    }

    private static void loadMiniGameConfMap() throws Exception {
        List<String> md5Files = Lists.newArrayList();

        Sheet sheet = Sheet.readSheet(path + "miniGame_chapter.xml");
        md5Files.add(path + "miniGame_chapter.xml");
        Map<Integer, MiniGameChapterConf> chapterMap = Maps.newConcurrentMap();
        for (Row row : sheet.getRows()) {
            int chapter = row.getCellByName("chapterId").getInt();
            MiniGameChapterConf conf = new MiniGameChapterConf();
            conf.init(row);
            chapterMap.put(chapter, conf);
        }

        Sheet levelSheet = Sheet.readSheet(path + "miniGame_level.xml");
        md5Files.add(path + "miniGame_level.xml");
        Map<Integer, MiniGameLevelConf> levelMap = Maps.newConcurrentMap();
        for (Row row : levelSheet.getRows()) {
            int level = row.getCellByName("levelId").getInt();
            MiniGameLevelConf conf = new MiniGameLevelConf();
            conf.init(row);
            levelMap.put(level, conf);
        }

        Sheet rewardSheet = Sheet.readSheet(path + "chapter_reward.xml");
        Map<Integer, MiniGameChapterRewardConf> rewardMap = Maps.newConcurrentMap();
        md5Files.add(path + "chapter_reward.xml");
        for (Row row : rewardSheet.getRows()) {
            int boxId = row.getCellByName("boxId").getInt();
            MiniGameChapterRewardConf conf = new MiniGameChapterRewardConf();
            conf.init(row);
            rewardMap.put(boxId, conf);
        }

        String md5 = getXmlFilesMd5(md5Files);
        LoggerService.debug("mini_game_conf md5={}", md5);
        MiniGameConf miniGameConf = new MiniGameConf();
        miniGameConf.init(md5, chapterMap, levelMap, rewardMap);
        ConfigManager.getInstance().setMiniGameConf(miniGameConf);

        sheet = Sheet.readSheet(path + "play_video.xml");
        List<PlayVideoConf> pvList = ConfigManager.getInstance().getPlayVideoConfs();
        for (Row row : sheet.getRows()) {
            PlayVideoConf conf = new PlayVideoConf();
            conf.init(row);
            pvList.add(conf);
        }

    }

    private static void loadNewMiniGameConfigs() throws Exception {
        Sheet sheet = Sheet.readSheet(path + "newminigame/levelUnlock.xml");
        List<NewMiniGameConf> conf = ConfigManager.getInstance().getNewMiniGameConf();

        for (Row row : sheet.getRows()) {
            NewMiniGameConf newMiniGameConf = new NewMiniGameConf();
            newMiniGameConf.init(row);
            conf.add(newMiniGameConf);
        }

        sheet = Sheet.readSheet(path + "minigame_genius.xml");
        for (Row row : sheet.getRows()) {
            int id = row.getInt("id");
            int group = row.getInt("group");
            Map<Integer, UnrivaledGameTalentConf> groupConfs = ConfigManager.getInstance().getUnrivaledGameTalentConfs().computeIfAbsent(group, k -> new HashMap<>());
            UnrivaledGameTalentConf talentConf = groupConfs.get(id);
            if (talentConf == null) {
                talentConf = new UnrivaledGameTalentConf();
                talentConf.init(row);
                groupConfs.put(id, talentConf);
            }
            UnrivaledGameTalentLevelConf levelConf = new UnrivaledGameTalentLevelConf();
            levelConf.init(row);
            talentConf.addLevelConf(levelConf);
        }

        sheet = Sheet.readSheet(path + "newminigame/levelUnlockChallenge.xml");
        for (Row row : sheet.getRows()) {
            UnrivaledGameChallengeConf challengeConf = new UnrivaledGameChallengeConf();
            challengeConf.init(row);
            ConfigManager.getInstance().getUnrivaledGameChallengeConfMap().put(challengeConf.getLevelId(), challengeConf);
        }

        sheet = Sheet.readSheet(path + "newminigame/challengeGroup.xml");
        for (Row row : sheet.getRows()) {
            UnrivaledGameChallengeGroupConf challengeConf = new UnrivaledGameChallengeGroupConf();
            challengeConf.init(row);
            ConfigManager.getInstance().getUnrivaledGameChallengeGroupConfMap().put(challengeConf.getId(), challengeConf);
        }

        sheet = Sheet.readSheet(path + "newminigame/emergencyReward.xml");
        for (Row row : sheet.rows) {
            UnrivaledEmergencyEventAccumulateConf accumulateConf = new UnrivaledEmergencyEventAccumulateConf();
            accumulateConf.init(row);
            ConfigManager.getInstance().getUnrivaledEmergencyEventAccumulateConfMap().put(accumulateConf.getNum(), accumulateConf);
        }

        sheet = Sheet.readSheet("minigame_monsterDrop.xml");
        for (Row row : sheet.getRows()) {
            UnrivaledGameMonster monster = new UnrivaledGameMonster();
            monster.init(row);
            ConfigManager.getInstance().getUnrivaledGameMonsterConfMap().put(monster.getId(), monster);
        }

        sheet = Sheet.readSheet("minigame_drop.xml");
        for (Row row : sheet.getRows()) {
            UnrivaledGameDrop drop = new UnrivaledGameDrop();
            drop.init(row);
            ConfigManager.getInstance().getUnrivaledGameDropConfMap().put(drop.getId(), drop);
        }

        sheet = Sheet.readSheet("minigame_drop1.xml");
        for (Row row : sheet.getRows()) {
            UnrivaledGameDropChallenge drop = new UnrivaledGameDropChallenge();
            drop.init(row);
            ConfigManager.getInstance().getUnrivaledGameDropChallengeConfMap().put(drop.getId(), drop);
        }

        sheet = Sheet.readSheet("minigame_hero.xml");
        for (Row row : sheet.getRows()) {
            UnrivaledGameHero hero = new UnrivaledGameHero();
            hero.init(row);
            ConfigManager.getInstance().getUnrivaledGameHeroConfMap().put(hero.getId(), hero);
        }

        sheet = Sheet.readSheet("minigame_skill.xml");
        for (Row row : sheet.getRows()) {
            UnrivaledGameSkill skill = new UnrivaledGameSkill();
            skill.init(row);
            ConfigManager.getInstance().getUnrivaledGameSkillConfMap().put(skill.getId(), skill);
        }

        sheet = Sheet.readSheet("minigame_skillValue.xml");
        for (Row row : sheet.getRows()) {
            String id = row.getString("id", "");
            if (Strings.isNullOrEmpty(id)) {
                continue;
            }
            UnrivaledGameSkill skill = ConfigManager.getInstance().getUnrivaledGameSkillConfMap().get(Integer.valueOf(id));
            if (skill == null) {
                throw new RuntimeException("error skill id " + id);
            }
            skill.addLevel(row);
        }

        sheet = Sheet.readSheet(path + "newminigame/global.xml");
        UnrivaledGlobalConf globalConf = new UnrivaledGlobalConf();
        globalConf.init(sheet);
        ConfigManager.getInstance().setUnrivaledGlobalConf(globalConf);
    }

    private static void loadAlliancePopularityConfig() throws Exception {
        Sheet sheet = Sheet.readSheet(path + "alli_renown_level.xml");
        Map<Integer, AlliancePopularityLevelConf> confMap = ConfigManager.getInstance().getAlliancePopularityLevelConfMap();
        for (Row row : sheet.rows) {
            AlliancePopularityLevelConf conf = new AlliancePopularityLevelConf();
            conf.init(row);
            confMap.put(conf.getLevel(), conf);
        }

        sheet = Sheet.readSheet(path + "alli_renown_reward.xml");
        List<AlliancePopularityRewardConf> rewardConfs = ConfigManager.getInstance().getAlliancePopularityRewardConfs();
        for (Row row : sheet.rows) {
            AlliancePopularityRewardConf conf = new AlliancePopularityRewardConf();
            conf.init(row);
            rewardConfs.add(conf);
        }

        sheet = Sheet.readSheet(path + "alli_renown_effect.xml");
        Map<Integer, AlliancePopularityEffectConf> effectConfMap = ConfigManager.getInstance().getAlliancePopularityEffectConfMap();
        for (Row row : sheet.rows) {
            AlliancePopularityEffectConf conf = new AlliancePopularityEffectConf();
            conf.init(row);
            effectConfMap.put(conf.getGid(), conf);
        }
    }

    private static String getXmlFilesMd5(List<String> xmlFiles) throws IOException {
        StringBuilder md5Str = new StringBuilder();
        for (String path : xmlFiles) {
            List<String> lines = Files.readAllLines(Paths.get(path), Charset.defaultCharset());
            for (String line : lines) {
                md5Str.append(line);
            }
        }
        return MD5Util.md5Hex(md5Str.toString());
    }

    private static void loadRoyalConfigs() throws Exception {
        Sheet sheet = Sheet.readSheet(path + "pubg_constant.xml");
        Map<String, Row> rowMap = new HashMap<String, Row>();
        for (Row row : sheet.getRows()) {
            rowMap.put(row.getCellByName("name").getString(), row);
        }

        RoyalWarConstantConf constantConf = new RoyalWarConstantConf();
        constantConf.init(rowMap);
        ConfigManager.getInstance().setRoyalWarConstantConf(constantConf);

        sheet = Sheet.readSheet(path + "pubg_stage.xml");
        List<RoyalWarStageConf> stageConfs = ConfigManager.getInstance().getRoyalWarStageConfs();
        for (Row row : sheet.getRows()) {
            RoyalWarStageConf stageConf = new RoyalWarStageConf();
            stageConf.init(row);
            stageConfs.add(stageConf);
        }

        sheet = Sheet.readSheet(path + "pubg_map.xml");
        RoyalBigMapParamsConf bigMapParamsConf = new RoyalBigMapParamsConf();
        bigMapParamsConf.init(sheet);
        ConfigManager.getInstance().setRoyalBigMapParamsConf(bigMapParamsConf);

        List<RoyalWarKillConf> killList = ConfigManager.getInstance().getRoyalWarKillConfList();
        sheet = Sheet.readSheet(path + "pubg_kill_points.xml");
        for (Row row : sheet.rows) {
            RoyalWarKillConf conf = new RoyalWarKillConf();
            conf.init(row);
            killList.add(conf);
        }

        sheet = Sheet.readSheet(path + "pubg_inspire_cost.xml");
        List<RoyalWarInspireCostConf> inspireCostConfs = ConfigManager.getInstance().getRoyalWarInspireCostConfList();
        for (Row row : sheet.getRows()) {
            RoyalWarInspireCostConf conf = new RoyalWarInspireCostConf();
            conf.init(row);
            inspireCostConfs.add(conf);
        }

        sheet = Sheet.readSheet(path + "pubg_inspire.xml");
        Map<Integer, RoyalWarInspireConf> inspireConfs = ConfigManager.getInstance().getRoyalWarInspireConfs();
        for (Row row : sheet.getRows()) {
            RoyalWarInspireConf conf = new RoyalWarInspireConf();
            conf.init(row);
            inspireConfs.put(conf.getId(), conf);
        }

        sheet = Sheet.readSheet(path + "pubg_Item.xml");
        Map<Integer, RoyalWarItemConf> itemConfs = ConfigManager.getInstance().getRoyalWarItemConfs();
        for (Row row : sheet.getRows()) {
            RoyalWarItemConf conf = new RoyalWarItemConf();
            conf.init(row);
            itemConfs.put(conf.getGid(), conf);
        }

        sheet = Sheet.readSheet(path + "pubg_airdrop.xml");
        Map<Integer, List<RoyalWarAirdropConf>> airDropConfMap = ConfigManager.getInstance().getRoyalWarAirdropConfMap();
        for (Row row : sheet.getRows()) {
            RoyalWarAirdropConf conf = new RoyalWarAirdropConf();
            conf.init(row);
            List<RoyalWarAirdropConf> confList = airDropConfMap.get(conf.getStage());
            if (confList == null) {
                confList = Lists.newArrayList();
                airDropConfMap.put(conf.getStage(), confList);
            }
            confList.add(conf);
        }
//        sheet = Sheet.readSheet(path + "pubg_map_buildings.xml");
//        Map<Integer, RoyalWarMapBuildingConf> mapBuildingConfs = ConfigManager.getInstance().getRoyalWarMapBuildingConfs();
//        for (Row row : sheet.getRows()) {
//            RoyalWarMapBuildingConf conf = new RoyalWarMapBuildingConf();
//            conf.init(row);
//            mapBuildingConfs.put(conf.getGid(), conf);
//        }
    }

    private static void loadFighterConfigs() throws Exception {
        Sheet sheet = Sheet.readSheet(path + "fighter_level.xml");
        List<FighterLevelConf> fighterLevelConfs = ConfigManager.getInstance().getFighterLevelConfs();
        for (Row row : sheet.rows) {
            FighterLevelConf conf = new FighterLevelConf();
            conf.init(row);
            fighterLevelConfs.add(conf);
        }

        sheet = Sheet.readSheet(path + "fighter_advance.xml");
        List<FighterAdvanceConf> fighterAdvanceConfs = ConfigManager.getInstance().getFighterAdvanceConfs();
        for (Row row : sheet.rows) {
            FighterAdvanceConf conf = new FighterAdvanceConf();
            conf.init(row);
            fighterAdvanceConfs.add(conf);
        }

        sheet = Sheet.readSheet(path + "fighter_skill.xml");
        Map<Integer, FighterSkillConf> fighterSkillConfs = ConfigManager.getInstance().getFighterSkillConfs();
        for (Row row : sheet.rows) {
            FighterSkillConf conf = new FighterSkillConf();
            conf.init(row);
            if (fighterSkillConfs.containsKey(conf.getGid())) {
                fighterSkillConfs.get(conf.getGid()).addSkillLevelConf(row);
            } else {
                conf.addSkillLevelConf(row);
                fighterSkillConfs.put(conf.getGid(), conf);
            }
        }

        sheet = Sheet.readSheet(path + "fighter_skin.xml");
        Map<Integer, FighterSkinConf> fighterSkinConfs = ConfigManager.getInstance().getFighterSkinConfs();
        for (Row row : sheet.rows) {
            FighterSkinConf conf = new FighterSkinConf();
            conf.init(row);
            if (fighterSkinConfs.containsKey(conf.getGid())) {
                fighterSkinConfs.get(conf.getGid()).addSkinLevelConf(row);
            } else {
                conf.addSkinLevelConf(row);
                fighterSkinConfs.put(conf.getGid(), conf);
            }
        }
    }

    private static void loadSpyLimitConfigs() throws Exception {
        Sheet sheet = Sheet.readSheet(path + "spy_limit.xml");
        List<SpyLimitConf> spyLimitConfs = ConfigManager.getInstance().getSpyLimitConfs();
        for (Row row : sheet.rows) {
            SpyLimitConf conf = new SpyLimitConf();
            conf.init(row);
            spyLimitConfs.add(conf);
        }
    }

    private static void loadSurvivalWarConfig() throws Exception {

        Sheet sheet = Sheet.readSheet(path + "civilization_constant.xml");
        Map<String, Row> rowMap = Maps.newHashMap();
        for (Row row : sheet.getRows()) {
            rowMap.put(row.getCellByName("name").getString(), row);
        }
        SurvivalWarConstantConf constantConf = new SurvivalWarConstantConf();
        constantConf.init(rowMap);
        ConfigManager.getInstance().setSurvivalWarConstantConf(constantConf);

        sheet = Sheet.readSheet(path + "civilization_map.xml");
        for (Row row : sheet.rows) {
            SurvivalWarNodeLevelConfig conf = new SurvivalWarNodeLevelConfig();
            conf.init(row);
            ConfigManager.getInstance().getSurvivalWarNodeLevelConfigMap().put(conf.getLevel(), conf);
        }

        sheet = Sheet.readSheet(path + "civilization_stage.xml");
        for (Row row : sheet.rows) {
            SurvivalWarStageConfig conf = new SurvivalWarStageConfig();
            conf.init(row);
            ConfigManager.getInstance().getSurvivalWarStageConfigMap().put(conf.getStage(), conf);
        }

        sheet = Sheet.readSheet(path + "civilization_Item.xml");
        Map<Integer, SurvivalWarItemConf> survivalWarItemConfMap = ConfigManager.getInstance().getSurvivalWarItemConfMap();
        for (Row row : sheet.getRows()) {
            SurvivalWarItemConf conf = new SurvivalWarItemConf();
            conf.init(row);
            survivalWarItemConfMap.put(conf.getGid(), conf);
        }

        sheet = Sheet.readSheet(path + "civilization_inspire.xml");
        Map<Integer, SurvivalWarInspireConf> inspireMap = ConfigManager.getInstance().getSurvivalWarInspireConfMap();
        for (Row row : sheet.getRows()) {
            SurvivalWarInspireConf conf = new SurvivalWarInspireConf();
            conf.init(row);
            inspireMap.put(conf.getId(), conf);
        }

        sheet = Sheet.readSheet(path + "civilization_inspire_cost.xml");
        Map<Integer, SurvivalWarInspireCostConf> inspireCostMap = ConfigManager.getInstance().getSurvivalWarInspireCostConfMap();
        for (Row row : sheet.getRows()) {
            SurvivalWarInspireCostConf conf = new SurvivalWarInspireCostConf();
            conf.init(row);
            inspireCostMap.put(conf.getTimes(), conf);
        }
        
        sheet = Sheet.readSheet(path + "civilization_round.xml");
        Map<Integer, SurvivalWarMatchRoundConf> matchRoundMap = ConfigManager.getInstance().getSurvivalWarMatchRoundConfMap();
        for (Row row : sheet.getRows()) {
        	SurvivalWarMatchRoundConf conf = new SurvivalWarMatchRoundConf();
            conf.init(row);
            matchRoundMap.put(conf.getRound(), conf);
        }

        sheet = Sheet.readSheet(path + "civilization_kill_points.xml");
        Map<Integer, SurvivalWarKillConf> killMap = ConfigManager.getInstance().getSurvivalWarKillConfMap();
        for (Row row : sheet.getRows()) {
            SurvivalWarKillConf conf = new SurvivalWarKillConf();
            conf.init(row);
            killMap.put(conf.getLevel(), conf);
        }

        sheet = Sheet.readSheet(path + "civilization_airdrop.xml");
        Map<Integer, List<SurvivalWarAirdropConf>> airDropConfMap = ConfigManager.getInstance().getSurvivalWarAirdropConfMap();
        for (Row row : sheet.getRows()) {
            SurvivalWarAirdropConf conf = new SurvivalWarAirdropConf();
            conf.init(row);
            List<SurvivalWarAirdropConf> confList = airDropConfMap.computeIfAbsent(conf.getWave(), k -> Lists.newArrayList());
            confList.add(conf);
        }

        sheet = Sheet.readSheet(path + "civilization_neutral.xml");
        for (Row row : sheet.rows) {
            SurvivalWarMonsterConfig conf = new SurvivalWarMonsterConfig();
            conf.init(row);
            ConfigManager.getInstance().getSurvivalWarMonsterConfigMap().put(conf.getId(), conf);
        }

        sheet = Sheet.readSheet(path + "civilization_rewards1.xml");
        for (Row row : sheet.rows) {
            SurvivalWarPayStageRewardConf conf = new SurvivalWarPayStageRewardConf();
            conf.init(row);
            ConfigManager.getInstance().getSurvivalWarPayStageRewardConfMap().put(conf.getIndex(), conf);
        }

        sheet = Sheet.readSheet(path + "civilization_rewards2.xml");
        for (Row row : sheet.rows) {
            SurvivalWarStageRewardConf conf = new SurvivalWarStageRewardConf();
            conf.init(row);
            List<SurvivalWarStageRewardConf> stageRewardConfs = ConfigManager.getInstance().getSurvivalWarStageRewardConfMap().get(conf.getScore());
            if(stageRewardConfs == null) {
            	stageRewardConfs = new ArrayList<>();
            }
            stageRewardConfs.add(conf);
            ConfigManager.getInstance().getSurvivalWarStageRewardConfMap().put(conf.getScore(), stageRewardConfs);
        }

        sheet = Sheet.readSheet(path + "civilization_rewards3.xml");
        Map<Integer, SurvivalWarAlliRewardConf> alliRewardConfMap = ConfigManager.getInstance().getSurvivalWarAlliRewardConfMap();
        for (Row row : sheet.getRows()) {
            SurvivalWarAlliRewardConf conf = new SurvivalWarAlliRewardConf();
            conf.init(row);
            alliRewardConfMap.put(conf.getRank(), conf);
        }

        sheet = Sheet.readSheet(path + "civilization_rewards4.xml");
        List<SurvivalWarUserRewardConf> userRewardList = ConfigManager.getInstance().getSurvivalWarUserRewardConfs();
        for (Row row : sheet.getRows()) {
            SurvivalWarUserRewardConf conf = new SurvivalWarUserRewardConf();
            conf.init(row);
            userRewardList.add(conf);
        }

        sheet = Sheet.readSheet(path + "civilization_alliance_settlement.xml");
        Map<Integer, SurvivalWarAlliLadderScoreConf> alliLadderScoreMap = ConfigManager.getInstance().getSurvivalWarAlliLadderScoreConfMap();
        for (Row row : sheet.getRows()) {
            SurvivalWarAlliLadderScoreConf conf = new SurvivalWarAlliLadderScoreConf();
            conf.init(row);
            alliLadderScoreMap.put(conf.getRank(), conf);
        }

        sheet = Sheet.readSheet(path + "civilization_player_settlement.xml");
        List<SurvivalWarUserLadderScoreConf> userLadderScoreConfs = ConfigManager.getInstance().getSurvivalWarUserLadderScoreConfs();
        for (Row row : sheet.getRows()) {
            SurvivalWarUserLadderScoreConf conf = new SurvivalWarUserLadderScoreConf();
            conf.init(row);
            userLadderScoreConfs.add(conf);
        }

        sheet = Sheet.readSheet(path + "civilization_map_zone.xml");
        for (Row row : sheet.rows) {
            SurvivalWarZoneConfig conf = new SurvivalWarZoneConfig();
            conf.init(row);
            ConfigManager.getInstance().getSurvivalWarZoneConfigIdMap().put(conf.getId(), conf);
            ConfigManager.getInstance().getSurvivalWarZoneConfigCoordinateMap().put(conf.getCoordinate(), conf);
        }

        sheet = Sheet.readSheet(path + "civilization_map_coordinate.xml");
        for (Row row : sheet.rows) {
            SurvivalWarNodeConfig conf = new SurvivalWarNodeConfig();
            conf.init(row);
            ConfigManager.getInstance().getSurvivalWarNodeConfigIdMap().put(conf.getId(), conf);
            ConfigManager.getInstance().getSurvivalWarNodeConfigCoordinateMap().put(conf.getCoordinate(), conf);
            for (int zoneId : conf.getZoneIds()) {
                SurvivalWarZoneConfig zoneConfig = ConfigManager.getInstance().getSurvivalWarZoneConfigIdMap().get(zoneId);
                zoneConfig.addNodeId(conf.getId());
            }
        }
        
        sheet = Sheet.readSheet(path + "civilization_map_domain.xml");
        for (Row row : sheet.rows) {
            SurvivalWarDomainNodeConfig conf = new SurvivalWarDomainNodeConfig();
            conf.init(row);
            ConfigManager.getInstance().getSurvivalWarDomainNodeConfigMap().put(conf.getBaseid(), conf);
        }
    }

    private static void loadUnrivaledMonthlyConfig() throws Exception {
        Map<Integer, UnrivaledMonthlyEnhanceLevelConf> levelConfMap = ConfigManager.getInstance().getUnrivaledMonthlyEnhanceLevelConfMap();
        Sheet sheet = Sheet.readSheet(path + "newminigame/actBossEnhanceLevel.xml");
        for (Row row : sheet.getRows()) {
            UnrivaledMonthlyEnhanceLevelConf levelConf = new UnrivaledMonthlyEnhanceLevelConf();
            levelConf.init(row);
            levelConfMap.put(levelConf.getLevel(), levelConf);
        }

        List<UnrivaledMonthlyEnhanceConf> enhanceConfList = ConfigManager.getInstance().getUnrivaledMonthlyEnhanceConfList();
        sheet = Sheet.readSheet(path + "newminigame/actBossEnhanceSkill.xml");
        for (Row row : sheet.getRows()) {
            UnrivaledMonthlyEnhanceConf conf = new UnrivaledMonthlyEnhanceConf();
            conf.init(row);
            enhanceConfList.add(conf);
        }

        Map<Integer, UnrivaledMonthlyItemConf> itemConfMap = ConfigManager.getInstance().getUnrivaledMonthlyItemConf();
        sheet = Sheet.readSheet(path + "newminigame/item.xml");
        for (Row row : sheet.getRows()) {
            int belongType = row.getInt("belongType", 0);
            if (belongType == 1) {
                UnrivaledMonthlyItemConf conf = new UnrivaledMonthlyItemConf();
                conf.init(row);
                itemConfMap.put(conf.getId(), conf);
            }
        }
    }

}
