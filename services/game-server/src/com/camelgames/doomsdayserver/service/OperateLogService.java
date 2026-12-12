package com.camelgames.doomsdayserver.service;

import com.camelgames.doomsdayserver.GameEnums.MarchType;
import com.camelgames.doomsdayserver.GameEnums.OperateBattleType;
import com.camelgames.doomsdayserver.GameEnums.OperateMailType;
import com.camelgames.doomsdayserver.GameEnums.RankInfoType;
import com.camelgames.doomsdayserver.GameEnums.SurvivalWarLog;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserPowerStatistic;
import com.camelgames.doomsdayserver.bean.UserSwitch;
import com.camelgames.doomsdayserver.bean.items.ItemInfo;
import com.camelgames.doomsdayserver.bean.mail.MailBasic;
import com.camelgames.doomsdayserver.bean.oplog.OperateAllianceRank;
import com.camelgames.doomsdayserver.bean.oplog.OperateBattleExtLog;
import com.camelgames.doomsdayserver.bean.oplog.OperateBattleLog;
import com.camelgames.doomsdayserver.bean.oplog.OperateBubbleBuffLog;
import com.camelgames.doomsdayserver.bean.oplog.OperateBuildSpeedUpLog;
import com.camelgames.doomsdayserver.bean.oplog.OperateChatLog;
import com.camelgames.doomsdayserver.bean.oplog.OperateCureSpeedUpLog;
import com.camelgames.doomsdayserver.bean.oplog.OperateDeviceLog;
import com.camelgames.doomsdayserver.bean.oplog.OperateEtActivityLog;
import com.camelgames.doomsdayserver.bean.oplog.OperateEtMapLog;
import com.camelgames.doomsdayserver.bean.oplog.OperateEtTaskLog;
import com.camelgames.doomsdayserver.bean.oplog.OperateFarmBuffLog;
import com.camelgames.doomsdayserver.bean.oplog.OperateFarmHighEnergeLog;
import com.camelgames.doomsdayserver.bean.oplog.OperateFarmLog;
import com.camelgames.doomsdayserver.bean.oplog.OperateGeneralSpeedUpLog;
import com.camelgames.doomsdayserver.bean.oplog.OperateIconLog;
import com.camelgames.doomsdayserver.bean.oplog.OperateLog;
import com.camelgames.doomsdayserver.bean.oplog.OperateMailLog;
import com.camelgames.doomsdayserver.bean.oplog.OperateMarchSpeedUpLog;
import com.camelgames.doomsdayserver.bean.oplog.OperatePowerLog;
import com.camelgames.doomsdayserver.bean.oplog.OperateRPCLog;
import com.camelgames.doomsdayserver.bean.oplog.OperateRecruitSoldierLog;
import com.camelgames.doomsdayserver.bean.oplog.OperateRecruitSpeedUpLog;
import com.camelgames.doomsdayserver.bean.oplog.OperateResLog;
import com.camelgames.doomsdayserver.bean.oplog.OperateResearchSpeedUpLog;
import com.camelgames.doomsdayserver.bean.oplog.OperateSurvivalWarLog;
import com.camelgames.doomsdayserver.bean.oplog.OperateTkWarLog;
import com.camelgames.doomsdayserver.bean.oplog.OperateTroopLog;
import com.camelgames.doomsdayserver.bean.oplog.OperateUpgradeLog;
import com.camelgames.doomsdayserver.bean.oplog.OperateValleyWarLog;
import com.camelgames.doomsdayserver.bean.oplog.OperateVipBuffLog;
import com.camelgames.doomsdayserver.bean.oplog.OperateWarBuffLog;
import com.camelgames.doomsdayserver.bean.oplog.OperateZombieLog;
import com.camelgames.doomsdayserver.bean.oplog.OperationChaterMonitor;
import com.camelgames.doomsdayserver.bean.oplog.OperationDailyTaskLog;
import com.camelgames.doomsdayserver.bean.oplog.OperationDailyTaskRewardLog;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.EmergencyTrainingActivityConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.ItemConf.ItemLevelConf;
import com.camelgames.doomsdayserver.configs.ItemConfManager;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.activity.common.EmergencyTrainingActivityManager;
import com.camelgames.doomsdayserver.service.items.ItemService;
import com.camelgames.doomsdayserver.service.rank.RankUnit;
import com.camelgames.doomsdayserver.service.rank.Ranking;
import com.camelgames.doomsdayserver.survivalwar.SurvivalWarDataManager;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalAct;
import com.camelgames.doomsdayserver.threekingdom.ThreeKingdomDataManager;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomAct;
import com.camelgames.doomsdayserver.valleywar.ValleyWarDataManager;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyAct;
import com.camelgames.doomsdayserver.world.MapNode;
import com.camelgames.doomsdayserver.world.RankingManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.ServerUtility;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import org.apache.commons.lang.StringUtils;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

public class OperateLogService {

    public static OperateLogService instance;

    private GameStorageManager storageManager;

    public OperateLogService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public <T extends OperateLog> void createLog(T log) {
        this.storageManager.create(log);
    }

    public <T extends OperateLog> void updateLog(T log) {
        this.storageManager.update(log);
    }

    public <T extends OperateLog> T findLog(Class<T> clazz, long userId, int dateId) {
        List<T> list = this.storageManager.query(clazz, userId);
        for (T l : list) {
            if (l.getDateId() == dateId)
                return l;
        }
        return null;
    }

    public int getDateId(long time) {
        return Integer.parseInt(new SimpleDateFormat("yyyyMMdd").format(new Date(time)).replace("-", ""));
    }

    public void onBootstrap() {
        ScheduleEventManager.instance.submitatFixedRate(new ScheduleEvent() {
            @Override
            public void exec() {
                JdbcDBTool dbTool = OperateLogService.instance.getStorageManager().getDbTool();
                int dateId = OperateLogService.instance.getDateId(Time.nowLong() - Time.Day);
                List<String> tableNames = Lists.newArrayList(OperateResLog.EntryTableName, OperateBuildSpeedUpLog.EntryTableName, OperateCureSpeedUpLog.EntryTableName,
                        OperateGeneralSpeedUpLog.EntryTableName, OperateMarchSpeedUpLog.EntryTableName, OperateRecruitSpeedUpLog.EntryTableName, OperateResearchSpeedUpLog.EntryTableName,
                        OperateBattleLog.EntryTableName, OperateWarBuffLog.EntryTableName, OperateFarmBuffLog.EntryTableName,
                        OperateBubbleBuffLog.EntryTableName, OperateVipBuffLog.EntryTableName, OperateTroopLog.EntryTableName, OperateDeviceLog.EntryTableName,
                        OperationChaterMonitor.EntryTableName, OperateRecruitSoldierLog.EntryTableName, OperateFarmHighEnergeLog.EntryTableName, 
                        OperatePowerLog.EntryTableName, OperationDailyTaskLog.EntryTableName, OperationDailyTaskRewardLog.EntryTableName,
                        OperateZombieLog.EntryTableName, OperateBattleExtLog.EntryTableName, OperateAllianceRank.EntryTableName, OperateValleyWarLog.EntryTableName,
                        OperateEtActivityLog.EntryTableName, OperateEtMapLog.EntryTableName, OperateEtTaskLog.EntryTableName, OperateSurvivalWarLog.EntryTableName);
                for (String tableName : tableNames) {
                    List<Long> ids = dbTool.getJdbcTemplate()
                            .queryForList("select id from " + tableName + " where date_id<" + dateId + " and user_id>0 limit 10000", Long.class);
                    if (ids.size() > 0) {
                        dbTool.getJdbcTemplate().execute("update " + tableName + " set user_id=0 where id in (" + GameUtility.convertListToString(ids) + ")");
                    }
                }

                List<String> expireTableNames = Lists.newArrayList(OperateChatLog.EntryTableName);
                int dateId2 = OperateLogService.instance.getDateId(Time.nowLong() - Time.Week);
                for (String tableName : expireTableNames) {
                    dbTool.getJdbcTemplate().execute("delete from " + tableName + " where date_id<" + dateId2 + " and id>0");
                }
            }

            @Override
            public String getId() {
                return OperateLogService.class.getSimpleName();
            }
        }, Time.Minute * 10, Time.Minute * 10);
    }

    public void processLogin(UserInfo user) {
        int dateId = this.getDateId(Time.nowLong());
        int cityLevel = CityService.instance.getCityLevel(user.getId());
        {
            OperateResLog log = this.findLog(OperateResLog.class, user.getId(), dateId);
            if (log == null) {
                log = new OperateResLog();
                log.create(user.getId(), dateId, cityLevel);
                log.setMojo(this.getCurrentNum(user, GlobalType.freeMojo, 0));
                log.setFood(this.getCurrentNum(user, GlobalType.food, 0));
                log.setOil(this.getCurrentNum(user, GlobalType.oil, 0));
                log.setRareEarth(this.getCurrentNum(user, GlobalType.rareEarth, 0));
                log.setIron(this.getCurrentNum(user, GlobalType.iron, 0));
                log.setHighEnergeOre(this.getCurrentNum(user, GlobalType.highEnergeOre, 0));
                this.createLog(log);
            }
        }
        {
            OperateBuildSpeedUpLog log = this.findLog(OperateBuildSpeedUpLog.class, user.getId(), dateId);
            if (log == null) {
                log = new OperateBuildSpeedUpLog();
                log.create(user.getId(), dateId, cityLevel);
                for (int level = 0; level <= 4; level++) {
                    log.init(level, this.getCurrentNum(user, GlobalType.itemBuildingSpeedup, level));
                }
                this.createLog(log);
            }
        }
        {
            OperateCureSpeedUpLog log = this.findLog(OperateCureSpeedUpLog.class, user.getId(), dateId);
            if (log == null) {
                log = new OperateCureSpeedUpLog();
                log.create(user.getId(), dateId, cityLevel);
                for (int level = 0; level <= 4; level++) {
                    log.init(level, this.getCurrentNum(user, GlobalType.itemCureSpeedUp, level));
                }
                this.createLog(log);
            }
        }
        {
            OperateGeneralSpeedUpLog log = this.findLog(OperateGeneralSpeedUpLog.class, user.getId(), dateId);
            if (log == null) {
                log = new OperateGeneralSpeedUpLog();
                log.create(user.getId(), dateId, cityLevel);
                for (int level = 0; level <= 4; level++) {
                    log.init(level, this.getCurrentNum(user, GlobalType.itemSpeedUp, level));
                }
                this.createLog(log);
            }
        }
        {
            OperateMarchSpeedUpLog log = this.findLog(OperateMarchSpeedUpLog.class, user.getId(), dateId);
            if (log == null) {
                log = new OperateMarchSpeedUpLog();
                log.create(user.getId(), dateId, cityLevel);
                for (int level = 0; level <= 4; level++) {
                    log.init(level, this.getCurrentNum(user, GlobalType.itemMarchSpeepUp, level));
                }
                this.createLog(log);
            }
        }
        {
            OperateRecruitSpeedUpLog log = this.findLog(OperateRecruitSpeedUpLog.class, user.getId(), dateId);
            if (log == null) {
                log = new OperateRecruitSpeedUpLog();
                log.create(user.getId(), dateId, cityLevel);
                for (int level = 0; level <= 4; level++) {
                    log.init(level, this.getCurrentNum(user, GlobalType.itemRecruitSpeedup, level));
                }
                this.createLog(log);
            }
        }
        {
            OperateResearchSpeedUpLog log = this.findLog(OperateResearchSpeedUpLog.class, user.getId(), dateId);
            if (log == null) {
                log = new OperateResearchSpeedUpLog();
                log.create(user.getId(), dateId, cityLevel);
                for (int level = 0; level <= 4; level++) {
                    log.init(level, this.getCurrentNum(user, GlobalType.itemResearchSpeedup, level));
                }
                this.createLog(log);
            }
        }
        tryCreateOperateBattleLog(user.getId(), dateId);
        {
            OperateWarBuffLog log = this.findLog(OperateWarBuffLog.class, user.getId(), dateId);
            if (log == null) {
                log = new OperateWarBuffLog();
                for (ItemLevelConf conf : ConfigManager.getInstance().getItemConfMap().get(GlobalType.itemAttackPlus.id()).getLevelConfs()) {
                    log.init(conf.getGid(), conf.getLevel(), this.getCurrentNum(user, GlobalType.itemAttackPlus, conf.getLevel()));
                }
                log.init(GlobalType.itemAttackPlus2.id(), 0, this.getCurrentNum(user, GlobalType.itemAttackPlus2, 0));
                for (ItemLevelConf conf : ConfigManager.getInstance().getItemConfMap().get(GlobalType.itemHpPlus.id()).getLevelConfs()) {
                    log.init(conf.getGid(), conf.getLevel(), this.getCurrentNum(user, GlobalType.itemHpPlus, conf.getLevel()));
                }
                log.init(GlobalType.itemHpPlus2.id(), 0, this.getCurrentNum(user, GlobalType.itemHpPlus2, 0));
                for (ItemLevelConf conf : ConfigManager.getInstance().getItemConfMap().get(GlobalType.itemExpansionTeam.id()).getLevelConfs()) {
                    log.init(conf.getGid(), conf.getLevel(), this.getCurrentNum(user, GlobalType.itemExpansionTeam, conf.getLevel()));
                }
                log.init(GlobalType.itemExpansionTeam2.id(), 0, this.getCurrentNum(user, GlobalType.itemExpansionTeam2, 0));
                log.create(user.getId(), dateId, cityLevel);
                this.createLog(log);
            }
        }
        {
            OperateBubbleBuffLog log = this.findLog(OperateBubbleBuffLog.class, user.getId(), dateId);
            if (log == null) {
                log = new OperateBubbleBuffLog();
                log.create(user.getId(), dateId, cityLevel);
                List<ItemLevelConf> shieldConfs = ConfigManager.getInstance().getItemConfMap().get(GlobalType.itemProtect.id()).getLevelConfs();
                for (ItemLevelConf conf : shieldConfs) {
                    log.init(conf.getGid(), conf.getLevel(), this.getCurrentNum(user, GlobalType.itemProtect, conf.getLevel()));
                }
                List<ItemLevelConf> fogConfs = ConfigManager.getInstance().getItemConfMap().get(GlobalType.itemFog.id()).getLevelConfs();
                for (ItemLevelConf conf : fogConfs) {
                    log.init(conf.getGid(), conf.getLevel(), this.getCurrentNum(user, GlobalType.itemFog, conf.getLevel()));
                }
                this.createLog(log);
            }
        }

        {
            OperateVipBuffLog log = this.findLog(OperateVipBuffLog.class, user.getId(), dateId);
            if (log == null) {
                log = new OperateVipBuffLog();
                log.create(user.getId(), dateId, cityLevel);
                for (int level = 0; level <= 4; level++) {
                    log.init(level, this.getCurrentNum(user, GlobalType.itemVipActive, level));
                }
                this.createLog(log);
            }
        }
        {
            OperateFarmBuffLog log = this.findLog(OperateFarmBuffLog.class, user.getId(), dateId);
            if (log == null) {
                log = new OperateFarmBuffLog();
                log.init(GlobalType.itemFoodProductionAdd.id(), 0, this.getCurrentNum(user, GlobalType.itemFoodProductionAdd, 0));
                log.init(GlobalType.itemOilProductionAdd.id(), 0, this.getCurrentNum(user, GlobalType.itemOilProductionAdd, 0));
                log.init(GlobalType.itemIronProductionAdd.id(), 0, this.getCurrentNum(user, GlobalType.itemIronProductionAdd, 0));
                log.init(GlobalType.itemRareEarthProductionAdd.id(), 0, this.getCurrentNum(user, GlobalType.itemRareEarthProductionAdd, 0));
                List<ItemLevelConf> farmConfs = ConfigManager.getInstance().getItemConfMap().get(GlobalType.itemFarmSpeed.id()).getLevelConfs();
                for (ItemLevelConf conf : farmConfs) {
                    log.init(conf.getGid(), conf.getLevel(), this.getCurrentNum(user, GlobalType.itemFarmSpeed, conf.getLevel()));
                }
                log.create(user.getId(), dateId, cityLevel);
                this.createLog(log);
            }
        }

        tryCreateTroopLog(user.getId());
        tryCreateFarmHighEnergeLog(user.getId());
        tryCreateZombieLog(user.getId());
        addAllianceRankLog(user);
    }
    
    private long getCurrentNum(UserInfo user, GlobalType gt, int level) {
        long total = 0;
        switch (gt) {
        case mojo:
        case freeMojo:
        case itemMojoGiftPackage:
            total += getRes(user.getId(), GlobalType.itemMojoGiftPackage);
            total += user.getMojoAndFreeMojo();
            break;
        case food:
        case itemFoodPack:
            total += getRes(user.getId(), GlobalType.itemFoodPack);
            total += user.getTotalRes(GlobalType.food);
            break;
        case oil:
        case itemOilPack:
            total += getRes(user.getId(), GlobalType.itemOilPack);
            total += user.getTotalRes(GlobalType.oil);
            break;
        case rareEarth:
        case itemRareEarthPack:
            total += getRes(user.getId(), GlobalType.itemRareEarthPack);
            total += user.getTotalRes(GlobalType.rareEarth);
            break;
        case iron:
        case itemIronPack:
            total += getRes(user.getId(), GlobalType.itemIronPack);
            total += user.getTotalRes(GlobalType.iron);
            break;
        case highEnergeOre:
        case itemHighEnergeOrePack:
            total += getRes(user.getId(), GlobalType.itemHighEnergeOrePack);
            total += user.getHighEnergeOre();
            break;
        case itemMagicCrystal:
//            total += getRes(user.getId(), GlobalType.itemRareEarthPack);
            total += user.getMagicCrystal();
            break;
        case itemBuildingSpeedup:
        case itemCureSpeedUp:
        case itemSpeedUp:
        case itemMarchSpeepUp:
        case itemRecruitSpeedup:
        case itemResearchSpeedup:
        case itemFastNpc:
        case itemRecall:
        case itemRallyRecall:
        case itemWithdrawalCard:
        case itemMoveCityAdvance:
        case itemMoveCityRandom:
        case itemMoveCityInTerritory:
        case itemBuildQueue:
        case itemResetUserTech:
        case itemPetStaminaWater:
        case itemProtect:
        case itemFog:
        case itemFoodProductionAdd:
        case itemRareEarthProductionAdd:
        case itemIronProductionAdd:
        case itemOilProductionAdd:
        case itemFarmSpeed:
        case itemVipActive:
        case itemAttackPlus:
        case itemAttackPlus2:
        case itemHpPlus:
        case itemHpPlus2:
        case itemExpansionTeam:
        case itemExpansionTeam2:
        case itemStaminaWater:
        case itemRegPackage:
            ItemInfo item = ItemService.instance.getItem(user.getId(), gt.id(), level);
            total += item == null ? 0 : item.getCount();
            break;
        default:
            break;
        }
        return total;
    }

    private long getRes(long userId, GlobalType itemType) {
        long res = 0;
        List<ItemInfo> items = ItemService.instance.getItems(userId, itemType.id());
        for (ItemInfo item : items) {
            ItemLevelConf conf = ItemConfManager.getInstance().getItemLevelConf(item.getGid(), item.getLevel());
            if (conf != null) {
                String effs = conf.getEffectValue2().replace(";", ",");
                Map<Integer, Integer> rewards = GameUtility.convertListStringToMap(effs);
                for (Entry<Integer, Integer> ent : rewards.entrySet()) {
                    res += item.getCount() * ((long) ent.getValue());
                }
            }
        }
        return res;
    }

    /**
     * 这个方法必须存在,不然每当使用资源礼包,钻石礼包的时候, xxxAdd,xxxUse都会增加数值
     */
    public void logUserResPack(long userId, GlobalType g, Map<Integer, Integer> rewards) {
        int dateId = OperateLogService.instance.getDateId(Time.nowLong());
        int cityLevel = CityService.instance.getCityLevel(userId);
        OperateResLog res = this.findLog(OperateResLog.class, userId, dateId);
        if (res != null) {
            res.logUseResPack(g, rewards, cityLevel);
            this.updateLog(res);
        }
    }

    public void logRes(long userId, int gid) {
        GlobalType g = GlobalType.tryGet(gid);
        if (g == null) {
            return;
        }
        UserInfo user = AccountService.instance.getUserInfo(userId);
        int dateId = OperateLogService.instance.getDateId(Time.nowLong());
        int cityLevel = CityService.instance.getCityLevel(userId);
        switch (g) {
        case mojo:
        case freeMojo:
        case food:
        case oil:
        case rareEarth:
        case iron:
        case itemMagicCrystal:
        case itemMojoGiftPackage:
        case itemFoodPack:
        case itemOilPack:
        case itemRareEarthPack:
        case itemIronPack:
        case highEnergeOre: {
            OperateResLog res = this.findLog(OperateResLog.class, userId, dateId);
            if (res != null) {
                res.change(g.id(), this.getCurrentNum(user, g, 0), cityLevel);
                this.updateLog(res);
            }
        }
            break;
        case itemBuildingSpeedup: {
            OperateBuildSpeedUpLog build = this.findLog(OperateBuildSpeedUpLog.class, userId, dateId);
            if (build != null) {
                for (int level = 0; level <= 4; level++) {
                    build.change(level, this.getCurrentNum(user, g, level), cityLevel);
                }
                this.updateLog(build);
            }
        }
            break;
        case itemCureSpeedUp: {
            OperateCureSpeedUpLog cure = this.findLog(OperateCureSpeedUpLog.class, userId, dateId);
            if (cure != null) {
                for (int level = 0; level <= 4; level++) {
                    cure.change(level, this.getCurrentNum(user, g, level), cityLevel);
                }
                this.updateLog(cure);
            }
        }
            break;
        case itemSpeedUp: {
            OperateGeneralSpeedUpLog general = this.findLog(OperateGeneralSpeedUpLog.class, userId, dateId);
            if (general != null) {
                for (int level = 0; level <= 4; level++) {
                    general.change(level, this.getCurrentNum(user, g, level), cityLevel);
                }
                this.updateLog(general);
            }
        }
            break;
        case itemMarchSpeepUp: {
            OperateMarchSpeedUpLog march = this.findLog(OperateMarchSpeedUpLog.class, userId, dateId);
            if (march != null) {
                for (int level = 0; level <= 4; level++) {
                    march.change(level, this.getCurrentNum(user, g, level), cityLevel);
                }
                this.updateLog(march);
            }
        }
            break;
        case itemRecruitSpeedup: {
            OperateRecruitSpeedUpLog recruit = this.findLog(OperateRecruitSpeedUpLog.class, userId, dateId);
            if (recruit != null) {
                for (int level = 0; level <= 4; level++) {
                    recruit.change(level, this.getCurrentNum(user, g, level), cityLevel);
                }
                this.updateLog(recruit);
            }
        }
            break;
        case itemResearchSpeedup: {
            OperateResearchSpeedUpLog research = this.findLog(OperateResearchSpeedUpLog.class, userId, dateId);
            if (research != null) {
                for (int level = 0; level <= 4; level++) {
                    research.change(level, this.getCurrentNum(user, g, level), cityLevel);
                }
                this.updateLog(research);
            }
        }
            break;
        case itemAttackPlus:
        case itemAttackPlus2:
        case itemHpPlus:
        case itemHpPlus2:
        case itemExpansionTeam:
        case itemExpansionTeam2: {
            OperateWarBuffLog log = this.findLog(OperateWarBuffLog.class, user.getId(), dateId);
            if (log != null) {
                for (ItemLevelConf conf : ConfigManager.getInstance().getItemConfMap().get(g.id()).getLevelConfs()) {
                    log.change(g.id(), conf.getLevel(), this.getCurrentNum(user, g, conf.getLevel()), cityLevel);
                }
                this.updateLog(log);
            }
        }
            break;
        case itemProtect:
        case itemFog: {
            OperateBubbleBuffLog log = this.findLog(OperateBubbleBuffLog.class, user.getId(), dateId);
            if (log != null) {
                for (ItemLevelConf conf : ConfigManager.getInstance().getItemConfMap().get(g.id()).getLevelConfs()) {
                    log.change(g.id(), conf.getLevel(), this.getCurrentNum(user, g, conf.getLevel()), cityLevel);
                }
                this.updateLog(log);
            }
        }
            break;
        case itemVipActive: {
            OperateVipBuffLog log = this.findLog(OperateVipBuffLog.class, user.getId(), dateId);
            if (log != null) {
                for (int level = 0; level <= 4; level++) {
                    log.change(level, this.getCurrentNum(user, g, level), cityLevel);
                }
                this.updateLog(log);
            }
        }
            break;
        case itemFoodProductionAdd:
        case itemRareEarthProductionAdd:
        case itemIronProductionAdd:
        case itemOilProductionAdd:
        case itemFarmSpeed: {
            OperateFarmBuffLog log = this.findLog(OperateFarmBuffLog.class, user.getId(), dateId);
            if (log != null) {
                for (ItemLevelConf conf : ConfigManager.getInstance().getItemConfMap().get(g.id()).getLevelConfs()) {
                    log.change(g.id(), conf.getLevel(), this.getCurrentNum(user, g, conf.getLevel()), cityLevel);
                }
                this.updateLog(log);
            }
        }
            break;

        default:
            break;
        }
    }

    public void logBattleFarmMarch(long userId, int mapNodeGid) {
        if (mapNodeGid == GlobalType.mapAdvanceFoodMine.id() || mapNodeGid == GlobalType.mapFoodMine.id()) {
            this.logBattle(userId, OperateBattleType.GatherFood);
        } else if (mapNodeGid == GlobalType.mapAdvanceOilMine.id() || mapNodeGid == GlobalType.mapOilMine.id()) {
            this.logBattle(userId, OperateBattleType.GatherOil);
        } else if (mapNodeGid == GlobalType.mapAdvanceRareEarthMine.id() || mapNodeGid == GlobalType.mapRareEarthMine.id()) {
            this.logBattle(userId, OperateBattleType.GatherRareEarth);
        } else if (mapNodeGid == GlobalType.mapAdvanceIronMine.id() || mapNodeGid == GlobalType.mapIronMine.id()) {
            this.logBattle(userId, OperateBattleType.GatherIron);
        } else if (mapNodeGid == GlobalType.mapAdvanceMojoMine.id() || mapNodeGid == GlobalType.mapMojoMine.id()) {
            this.logBattle(userId, OperateBattleType.GatherMojo);
        } else if (mapNodeGid == GlobalType.mapHighEnergeOreMine.id()) {
            this.logBattle(userId, OperateBattleType.GatherHighEnergeOre);
        }
    }

    public void logBattle(long userId, OperateBattleType type) {
        int dateId = OperateLogService.instance.getDateId(Time.nowLong());
        tryCreateOperateBattleLog(userId, dateId);
        OperateBattleLog log = this.findLog(OperateBattleLog.class, userId, dateId);
        if (log != null) {
            int cityLevel = CityService.instance.getCityLevel(userId);
            log.change(type.id(), 0, cityLevel);
            this.updateLog(log);
        }
        OperateBattleExtLog extLog = this.findLog(OperateBattleExtLog.class, userId, dateId);
        if (extLog != null) {
            int cityLevel = CityService.instance.getCityLevel(userId);
            extLog.change(type.id(), 0, cityLevel);
            this.updateLog(extLog);
        }
    }

    public void logBattleTroop(MapNode mapNode, long userId, Map<Integer, Integer> deathMap, Map<Integer, Integer> woundMap) {
        boolean needLog = mapNode.isResourceNode() || mapNode.isCity() || mapNode.isKingdomNode() || mapNode.isKingdomTower()
                || (mapNode.isAllianceNode() && !mapNode.isAllianceFlagInBossWar()) || mapNode.isViceCityNode();
        if (needLog) {
            OperateTroopLog log = tryCreateTroopLog(userId);
            if (log != null) {
                UserInfo user = AccountService.instance.getUserInfo(userId);
                log.logBattleTroop(deathMap, woundMap, user.getAllianceId());
                this.updateLog(log);
            }
        }
    }

    public void logAddTroop(long userId, Map<Integer, Integer> addMap) {
        OperateTroopLog log = tryCreateTroopLog(userId);
        if (log != null) {
            UserInfo user = AccountService.instance.getUserInfo(userId);
            log.logAddTroop(addMap, user.getAllianceId());
            this.updateLog(log);
        }
    }

    private OperateTroopLog tryCreateTroopLog(long userId) {
        int dateId = OperateLogService.instance.getDateId(Time.nowLong());
        int cityLevel = CityService.instance.getCityLevel(userId);
        OperateTroopLog log = this.findLog(OperateTroopLog.class, userId, dateId);
        if (log == null) {
            log = new OperateTroopLog();
            log.create(userId, dateId, cityLevel);
            this.createLog(log);
        }
        return log;
    }
    
    private OperateZombieLog tryCreateZombieLog(long userId) {
        int dateId = OperateLogService.instance.getDateId(Time.nowLong());
        int cityLevel = CityService.instance.getCityLevel(userId);
        OperateZombieLog log = this.findLog(OperateZombieLog.class, userId, dateId);
        if (log == null) {
            log = new OperateZombieLog();
            log.create(userId, dateId, cityLevel);
            log.setHealth(ZombiePetService.instance.getZombiePetTotalHealthExp(userId));
            log.setIntimacy(ZombiePetService.instance.getZombiePetTotalInitmacyExp(userId));
            this.createLog(log);
        }
        return log;
    }
    
    public OperateValleyWarLog tryCreateValleyWarLog(long userId) {
        WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
        if (!user.isLocalUser() || !user.hasAlliance()) {
            return null;
        }
        ValleyAct act = ValleyWarDataManager.instance.getCurAct();
        if (act == null) {
            return null;
        }
        int dateId = OperateLogService.instance.getDateId(Time.nowLong());
        int cityLevel = CityService.instance.getCityLevel(userId);
        OperateValleyWarLog log = this.findLog(OperateValleyWarLog.class, userId, dateId);
        if (log == null) {
            log = new OperateValleyWarLog();
            log.create(userId, dateId, cityLevel);
            log.setAllianceId(user.getAllianceId());
            log.setActivityId(act.getActId());
            log.setActStatus(act.getActStatus().id());
            this.createLog(log);
        }
        return log;
    }

    public OperateTkWarLog tryCreateTkWarLog(long userId) {
        WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
        if (!user.isLocalUser() || !user.hasAlliance()) {
            return null;
        }
        ThreeKingdomAct act = ThreeKingdomDataManager.instance.getCurAct();
        if (act == null) {
            return null;
        }
        int dateId = OperateLogService.instance.getDateId(Time.nowLong());
        int cityLevel = CityService.instance.getCityLevel(userId);
        OperateTkWarLog log = this.findLog(OperateTkWarLog.class, userId, dateId);
        if (log == null) {
            log = new OperateTkWarLog();
            log.create(userId, dateId, cityLevel);
            log.setAllianceId(user.getAllianceId());
            log.setActivityId(act.getActId());
            log.setActStatus(act.getActStatus().id());
            this.createLog(log);
        }
        return log;
    }
    
    public void logZombie(long userId) {
        OperateZombieLog log = tryCreateZombieLog(userId);
        if (log != null) {
            log.setHealth(ZombiePetService.instance.getZombiePetTotalHealthExp(userId));
            log.setIntimacy(ZombiePetService.instance.getZombiePetTotalInitmacyExp(userId));
            this.updateLog(log);
        }
    }

    private OperateFarmHighEnergeLog tryCreateFarmHighEnergeLog(long userId) {
        int dateId = OperateLogService.instance.getDateId(Time.nowLong());
        int cityLevel = CityService.instance.getCityLevel(userId);
        OperateFarmHighEnergeLog log = this.findLog(OperateFarmHighEnergeLog.class, userId, dateId);
        if (log == null) {
            log = new OperateFarmHighEnergeLog();
            log.create(userId, dateId, cityLevel);
            this.createLog(log);
        }
        return log;
    }

    /**
     * logType=1 GMTool重置头像ID v1:老头像ID
     * 
     * logType=2 GMTool审核头像成功 v1:新头像ID
     * 
     * logType=3 GMTool审核头像失败 v1:失败头像ID
     * 
     * logType=4 玩家上传头像需要审核 v1:待审核头像ID
     * 
     * logType=5 玩家上传头像无需审核 v1:新头像ID
     * 
     * logType=6 玩家设置默认头像 v1:老的自定义头像ID
     * 
     * logType=7 玩家头像被举报 v1:被举报的头像ID v2:举报人 v3:举报人联盟
     * 
     * logType=8 玩家头像被举报后加入黑名单 v1:被举报的头像ID
     * 
     * logType=9 GMTool把头像加入黑名单(这个接口不知道有没有用过) v1:头像ID, 注意userId永远为-1, 不知道是谁的头像ID
     * 
     * logType=10 GMTool把头像移除黑名单(这个接口不知道有没有用过) v1:头像ID, 注意userId永远为-1,
     * 不知道是谁的头像ID
     */
    public void recordIconLog(long userId, int logType, long v1, long v2, long v3) {
        OperateIconLog log = new OperateIconLog();
        log.setUserId(userId);
        log.setLogType(logType);
        log.setV1(v1);
        log.setV2(v2);
        log.setV3(v3);
        this.storageManager.create(log);
    }

    public void logOperateChatLog(UserInfo senderUser, UserInfo atUser, long topicId, String defText) {
        OperateChatLog log = new OperateChatLog();
        log.setUserId(senderUser.getId());
        log.setAlliId(senderUser.getAllianceId());
        log.setServerId(senderUser.getServerId());
        log.setTopicId(topicId);
        if (atUser != null) {
            log.setAtUserId(atUser.getId());
            log.setAtAlliId(atUser.getAllianceId());
            log.setAtServerId(atUser.getServerId());
        }
        log.setDefLan(senderUser.getLanguage().id());
        log.setDefText(defText);
        log.setDateId(this.getDateId(Time.nowLong()));
        this.storageManager.create(log);
    }

    public OperateDeviceLog findDeviceLog(long userId, int dateId, String deviceId, String deviceModel) {
        List<OperateDeviceLog> list = this.storageManager.query(OperateDeviceLog.class, userId);
        for (OperateDeviceLog l : list) {
            if (l.getDateId() == dateId && l.isSameDevice(deviceId, deviceModel)) {
                return l;
            }
        }
        return null;
    }

    public void logDevice(long userId, String deviceId, String deviceModel) {
        int dateId = OperateLogService.instance.getDateId(Time.nowLong());
        OperateDeviceLog log = this.findDeviceLog(userId, dateId, deviceId, deviceModel);
        if (log == null) {
            log = new OperateDeviceLog();
            log.setUserId(userId);
            log.setUid(userId);
            log.setDateId(dateId);
            log.setDeviceId(deviceId);
            log.setDeviceModel(deviceModel);
            log.addLoginCount();
            this.storageManager.create(log);
        } else {
            log.addLoginCount();
            this.storageManager.update(log);
        }
    }
    
    
    public void createMonitor(OperationChaterMonitor monitor) {
        this.storageManager.create(monitor);
    }

    public void updateMonitor(OperationChaterMonitor monitor) {
        this.storageManager.update(monitor);
    }
    
    public OperationChaterMonitor findMonitor(long userId, int dateId) {
        List<OperationChaterMonitor> list = this.storageManager.query(OperationChaterMonitor.class, userId);
        for (OperationChaterMonitor l : list) {
            if (l.getDateId() == dateId) {
                return l;
            }
        }
        return null;
    }
    
    public void logChatNum(long userId) {
        int dateId = OperateLogService.instance.getDateId(Time.nowLong());
        OperationChaterMonitor log = this.findMonitor(userId, dateId);
        if (log == null) {
            log = new OperationChaterMonitor();
            log.setUserId(userId);
            log.setUid(userId);
            log.setDateId(dateId);
            log.addChatNum();
            this.createMonitor(log);
        } else {
            log.addChatNum();
            this.updateMonitor(log);
        }
    }
    
    public void logDayOnlineTimeAsyc(long userId, int dayOnlineTime) {
        if (WorldUserManager.getInstance().isLocalUser(userId)) {
            if (SystemConfigService.instance.getLogOnlineTimeUserId() == userId) {
                LoggerService.debug("logDayOnlineTimeAsyc {} user={} add={}", RequestContext.getCurrentContextName(), userId, dayOnlineTime);
            }
            UserOnlineTimeManager.instance.logUserOnlineTime(userId, dayOnlineTime);
        }
    }

    public void logDayOnlineTime(Map<Long, Integer> map, int limitCount) {
        int count = 0;
        List<Long> removedList = Lists.newArrayList();
        for (Entry<Long, Integer> entry : map.entrySet()) {
            removedList.add(entry.getKey());
            count++;
            logDayOnlineTime(entry.getKey(), entry.getValue());
            if (count >= limitCount) {
                break;
            }
        }
        if (count < limitCount) {
            map.clear();
        } else {
            for (long userId: removedList) {
                map.remove(userId);
            }
        }
    }

    public void logDayOnlineTime(long userId, int dayOnlineTime) {
        if (WorldUserManager.getInstance().isLocalUser(userId)) {
            if (SystemConfigService.instance.getLogOnlineTimeUserId() == userId) {
                LoggerService.debug("OperateLogService logDayOnlineTime userId={} dayOnlineTime={}", userId, dayOnlineTime);
            }
            int dateId = OperateLogService.instance.getDateId(Time.nowLong());
            OperationChaterMonitor log = this.findMonitor(userId, dateId);
            if (log == null) {
                log = new OperationChaterMonitor();
                log.setUserId(userId);
                log.setUid(userId);
                log.setDateId(dateId);
                log.setChatNum(0);
                log.addOnlineTime(dayOnlineTime);
                this.createMonitor(log);
            } else {
                log.addOnlineTime(dayOnlineTime);
                this.updateMonitor(log);
            }
        }
    }

    public void logRemKillLevel(long userId, int remId, int remLevel) {
        int dateId = OperateLogService.instance.getDateId(Time.nowLong());
        OperateBattleLog log = this.findLog(OperateBattleLog.class, userId, dateId);
        if (log != null) {
            log.addRemKill(remId, remLevel);
            this.updateLog(log);
        }
    }

    public void logFarmHighEnerge(long userId, int level) {
        OperateFarmHighEnergeLog log = this.tryCreateFarmHighEnergeLog(userId);
        log.logFarm(level);
        this.updateLog(log);
    }
    

    public void logFarmVertifyInfo(UserInfo user, MarchType marchType, int x, int y, Long v2) {
        if (marchType != MarchType.farm) {
            return;
        }
        UserSwitch swi = UserSwitchService.instance.findByUserId(user.getId());
        if (swi == null) {
            return;
        }
        if (ServerUtility.compare(user.getClientVersion(), "1.1.1") >= 0) {
            if (v2 == null || v2 - swi.getFarmVertifyCode() != 0) {
                OperateFarmLog log = new OperateFarmLog();
                log.setUserId(user.getId());
                log.setDateId(this.getDateId(Time.nowLong()));
                log.setX(x);
                log.setY(y);
                this.storageManager.create(log);
            }
        }
    }

    public void logUpgradeVertifyInfo(UserInfo user, long buildId, int gid, Long v2) {
        UserSwitch swi = UserSwitchService.instance.findByUserId(user.getId());
        if (swi == null) {
            return;
        }
        if (ServerUtility.compare(user.getClientVersion(), "1.1.1") >= 0) {
            if (v2 == null || v2 - swi.getBuildVertifyCode() != 0) {
                OperateUpgradeLog log = new OperateUpgradeLog();
                log.setUserId(user.getId());
                log.setDateId(this.getDateId(Time.nowLong()));
                log.setBuildId(buildId);
                this.storageManager.create(log);
            }
        }
    }
    
    public void tryCreateOperateBattleLog(long userId, int dateId) {
        int cityLevel = CityService.instance.getCityLevel(userId);

        OperateBattleLog log = this.findLog(OperateBattleLog.class, userId, dateId);
        if (log == null) {
            log = new OperateBattleLog();
            log.create(userId, dateId, cityLevel);
            this.createLog(log);
        }
        OperateBattleExtLog extLog = this.findLog(OperateBattleExtLog.class, userId, dateId);
        if (extLog == null) {
            extLog = new OperateBattleExtLog();
            extLog.create(userId, dateId, cityLevel);
            this.createLog(extLog);
        }
    }

    public void logRpc(UserInfo user, String rpcName) {
        if (user == null) {
            return;
        }
        long now = Time.nowLong();
        OperateRPCLog log = new OperateRPCLog();
        log.setUserId(user.getId());
        log.setDateId(this.getDateId(now));
        log.setCreateTime(now);
        log.setRpcName(rpcName);
        if (!StringUtils.isNotEmpty(user.getDeviceModel())) {
            log.setDeviceModel(user.getDeviceModel());
        }
        log.setDeviceId(AccountExtService.instance.getCurrentDeviceId(user.getId()));
        if (StringUtils.isNotEmpty(user.getLoginChannel())) {
            log.setLoginChannel(user.getLoginChannel());
        }
        this.storageManager.create(log);
    }


    public void logMail(MailBasic mail, OperateMailType cate, long warId) {
        if (mail.getReward().size() == 0)
            return;
        OperateMailLog log = new OperateMailLog();
        log.setUserId(mail.getUserId());
        log.setCate(cate);
        log.setWarId(warId);
        log.setMailId(mail.getId());
        log.setMailType(mail.getMailType());
        log.setReward(mail.getReward());
        this.storageManager.create(log);
    }
    
    public void addPowerLog(UserInfo user) {
        if (!user.isLocalUser()) {
            return;
        }
        UserPowerStatistic ups = UserStatisticService.instance.getPowerStatByUid(user.getId());
        if (ups == null) {
            return;
        }
        int dateId = this.getDateId(Time.nowLong());
        int cityLevel = CityService.instance.getCityLevel(user.getId());

        OperatePowerLog log = this.findLog(OperatePowerLog.class, user.getId(), dateId);
        if (log == null) {
            log = new OperatePowerLog();
            log.create(user.getId(), dateId, cityLevel);
            this.createLog(log);
        }
        log.setTroop(ups.getTroop());
        log.setBuilding(ups.getBuilding());
        log.setAcademyTech(ups.getAcademyTech());
        log.setDefence(ups.getDefence());
        log.setEquip(ups.getEquip());
        log.setPure(ups.getPure());
        log.setPet(ups.getPet());
        log.setBadge(ups.getBadge());
        log.setHero(ups.getHero());
        log.setZombieGene(ups.getZombieGenePower());
        log.setDecorate(ups.getDecorate());
        log.setFighter(ups.getFighter());
        this.updateLog(log);
    }
    
    public void addAllianceRankLog(UserInfo user) {
        OperateAllianceRank log = tryCreateAllianceRankLog(user.getId());
        long allianceId = user.getAllianceId();
        Ranking ranking = RankingManager.instance.get(RankInfoType.AlliancePower);
        RankUnit ru = ranking.findById(allianceId);
        log.setAllianceId(allianceId);
        log.setAllianceRank(ru.getIndex()+1);
        this.updateLog(log);
    }
    
    private OperateAllianceRank tryCreateAllianceRankLog(long userId) {
        int dateId = OperateLogService.instance.getDateId(Time.nowLong());
        OperateAllianceRank log = this.findLog(OperateAllianceRank.class, userId, dateId);
        if (log == null) {
            log = new OperateAllianceRank();
            int cityLevel = CityService.instance.getCityLevel(userId);
            log.create(userId, dateId, cityLevel);
            this.createLog(log);
        }
        return log;
    }
    
    public OperateEtActivityLog tryCreateEtActivityLog(long userId) {
        OperateEtActivityLog log = null;
        WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
        if(!user.isLocalUser()) {
            return log;
        }
        EmergencyTrainingActivityConf activityConf = EmergencyTrainingActivityManager.instance.getCurrentConf();
        if(activityConf == null) {
            return log;
        }
        int dateId = OperateLogService.instance.getDateId(Time.nowLong());
        log = this.findLog(OperateEtActivityLog.class, userId, dateId);
        if(log == null) {
            log = new OperateEtActivityLog();
            log.create(userId, dateId, user.getCityLevel());
            log.setActivityId(activityConf.id());
            this.createLog(log);
        }
        return log;
    }
    
    public OperateEtMapLog tryCreateEtMapLog(long userId, int mapId) {
        OperateEtMapLog log = null;
        WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
        if (!user.isLocalUser()) {
            return log;
        }
        EmergencyTrainingActivityConf activityConf = EmergencyTrainingActivityManager.instance.getCurrentConf();
        if (activityConf == null) {
            return log;
        }
        int dateId = OperateLogService.instance.getDateId(Time.nowLong());
        List<OperateEtMapLog> logs = this.storageManager.query(OperateEtMapLog.class, userId);
        for (OperateEtMapLog l : logs) {
            if (l.getDateId() == dateId && l.getActivityId() == activityConf.id() && l.getMapId() == mapId) {
                log = l;
                break;
            }
        }
        if (log == null) {
            log = new OperateEtMapLog();
            log.create(userId, dateId, user.getCityLevel());
            log.setActivityId(activityConf.id());
            log.setMapId(mapId);
            this.createLog(log);
        }
        return log;
    }
    
    public OperateEtTaskLog tryCreateEtTaskLog(long userId, int taskId) {
        OperateEtTaskLog log = null;
        WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
        if (!user.isLocalUser()) {
            return log;
        }
        EmergencyTrainingActivityConf activityConf = EmergencyTrainingActivityManager.instance.getCurrentConf();
        if (activityConf == null) {
            return log;
        }
        int dateId = OperateLogService.instance.getDateId(Time.nowLong());
        List<OperateEtTaskLog> logs = this.storageManager.query(OperateEtTaskLog.class, userId);
        for (OperateEtTaskLog l : logs) {
            if (l.getDateId() == dateId && l.getActivityId() == activityConf.id() && l.getTaskId() == taskId) {
                log = l;
                break;
            }
        }
        if (log == null) {
            log = new OperateEtTaskLog();
            log.create(userId, dateId, user.getCityLevel());
            log.setActivityId(activityConf.id());
            log.setTaskId(taskId);
            log.setStar(activityConf.getTaskConf(taskId).getStar());
            log.setType(activityConf.getTaskConf(taskId).getTypeId());
            this.createLog(log);
        }
        return log;
    }

    // public OperateSurvivalAlliLog tryCreateSwAlliLog(long activityId, int roundId, int matchId, long warId, long userId) {
    //     OperateSurvivalAlliLog alliLog = null;
    //     WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
    //     if (!user.isLocalUser()) {
    //         return alliLog;
    //     }
    //     SurvivalAct survivalAct = SurvivalWarDataManager.instance.getActById(activityId);
    //     if (survivalAct == null) {
    //         return alliLog;
    //     }
    //     int dateId = OperateLogService.instance.getDateId(Time.nowLong());
    //     List<OperateSurvivalAlliLog> logs = this.storageManager.query(OperateSurvivalAlliLog.class, userId);
    //     alliLog = logs.stream().filter(log -> log.isKey(dateId, activityId, roundId, matchId, warId)).findFirst().orElse(null);
    //     if (alliLog == null) {
    //         alliLog = new OperateSurvivalAlliLog();
    //         alliLog.setKey(userId, dateId, activityId, roundId, matchId, warId);
    //         alliLog.setCityLevel(user.getCityLevel());
    //         createLog(alliLog);
    //     }
    //     return alliLog;
    // }
    //
    // public OperateSurvivalUserLog tryCreateSwUserLog(long activityId, int roundId, int matchId, long warId, long userId) {
    //     OperateSurvivalUserLog userLog = null;
    //     WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
    //     if (!user.isLocalUser()) {
    //         return userLog;
    //     }
    //     SurvivalAct survivalAct = SurvivalWarDataManager.instance.getActById(activityId);
    //     if (survivalAct == null) {
    //         return userLog;
    //     }
    //     int dateId = OperateLogService.instance.getDateId(Time.nowLong());
    //     List<OperateSurvivalUserLog> logs = this.storageManager.query(OperateSurvivalUserLog.class, userId);
    //     userLog = logs.stream().filter(log -> log.isKey(dateId, activityId, roundId, matchId, warId)).findFirst().orElse(null);
    //     if (userLog == null) {
    //         userLog = new OperateSurvivalUserLog();
    //         userLog.setKey(userId, dateId, activityId, roundId, matchId, warId);
    //         userLog.setCityLevel(user.getCityLevel());
    //         createLog(userLog);
    //     }
    //     return userLog;
    // }

    public OperateSurvivalWarLog tryCreateSwLog(SurvivalWarLog type, long activityId, int roundId, int matchId, long warId, long userId, int gid, int level) {
        OperateSurvivalWarLog itemLog = null;
        WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
        if (!user.isLocalUser()) {
            return itemLog;
        }
        SurvivalAct survivalAct = SurvivalWarDataManager.instance.getActById(activityId);
        if (survivalAct == null) {
            return itemLog;
        }
        int dateId = OperateLogService.instance.getDateId(Time.nowLong());
        List<OperateSurvivalWarLog> logs = this.storageManager.query(OperateSurvivalWarLog.class, userId);
        itemLog = logs.stream().filter(log -> log.isKey(type, dateId, activityId, roundId, gid, level, warId, matchId)).findFirst().orElse(null);
        if (itemLog == null) {
            itemLog = new OperateSurvivalWarLog();
            itemLog.setKey(type, userId, dateId, activityId, roundId, gid, level, warId, matchId);
            itemLog.setCityLevel(user.getCityLevel());
            createLog(itemLog);
        }
        return itemLog;
    }
}
