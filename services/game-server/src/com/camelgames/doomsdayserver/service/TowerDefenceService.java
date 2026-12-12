package com.camelgames.doomsdayserver.service;

import com.alibaba.fastjson.JSON;
import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums.RankInfoType;
import com.camelgames.doomsdayserver.GameEnums.StageTaskType;
import com.camelgames.doomsdayserver.GameEnums.TowerDefenceEffectType;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.ServerEnums.BattlePassTaskType;
import com.camelgames.doomsdayserver.bean.EndlessDamageBuffOfClient;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.TdEndlessWeekRank;
import com.camelgames.doomsdayserver.bean.UserEndlessOrdnanceShop;
import com.camelgames.doomsdayserver.bean.UserEndlessShop;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserPowerStatistic;
import com.camelgames.doomsdayserver.bean.UserTDEndless;
import com.camelgames.doomsdayserver.bean.UserTdEndlessLog;
import com.camelgames.doomsdayserver.bean.UserTdEndlessScore;
import com.camelgames.doomsdayserver.bean.UserTowerDefence;
import com.camelgames.doomsdayserver.bean.UserTowerDefenceLevel;
import com.camelgames.doomsdayserver.bean.UserTowerDefenceLog;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.EndlessShopConf;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.TowerConf;
import com.camelgames.doomsdayserver.configs.TowerDefenceEndlessRewardConf;
import com.camelgames.doomsdayserver.configs.TowerDefenceEndlessWarningConf;
import com.camelgames.doomsdayserver.configs.TowerDefenceEndlessWaveConf;
import com.camelgames.doomsdayserver.configs.TowerDefenceItemConf;
import com.camelgames.doomsdayserver.configs.TowerDefenceLevelConf;
import com.camelgames.doomsdayserver.configs.TowerDefenceMonsterConf;
import com.camelgames.doomsdayserver.configs.TowerDefencePowerConf;
import com.camelgames.doomsdayserver.configs.TowerDefenceWeekRankConf;
import com.camelgames.doomsdayserver.log.RewardLog;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCInfTDSkipFight;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCInfTDWaveFinished;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCInfTDWeekReward;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewInfTDGame;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewInfTDWave;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTowerDefenceLevel;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.schedule.CheckTdEndlessWeekRankEvent;
import com.camelgames.doomsdayserver.schedule.RefreshEndlessShopEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.rank.RankUnit;
import com.camelgames.doomsdayserver.service.rank.Ranking;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.doomsdayserver.utils.StringUtil;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.storage.EntryObject;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.hash.Hashing;
import org.jboss.netty.util.internal.ConcurrentHashMap;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Random;
import java.util.Set;
import java.util.UUID;

public class TowerDefenceService {

    public static TowerDefenceService instance;

    protected GameStorageManager storageManager;

    private final static int BASE_SELECT_COUNT = 3;
    public final static int ENDLESS_LEVEL = 1000;
    
    public final static int DISPLAY_RANK_COUNT = 20; //用来查看的历史排行榜的显示数量

    /**
     * key: 每一周周一0点的时间，单位是秒
     * 
     * value: 对应周的积分排名
     */
    protected Map<Integer, Ranking> rankMap = new ConcurrentHashMap<Integer, Ranking>();

    public void processLogin(UserInfo user){
        UserEndlessShop shop = findUserEndlessShop(user.getId());
        if(shop == null){
            shop = new UserEndlessShop();
            List<Integer> shopItemGids = Lists.newArrayList();
            List<Integer> shopItemBuyCounts = Lists.newArrayList();
            Map<Integer, EndlessShopConf> confs = ConfigManager.getInstance().getEndlessShopConfMap();
            for(Entry<Integer, EndlessShopConf> entry : confs.entrySet()){
                shopItemGids.add(entry.getKey());
                shopItemBuyCounts.add(0);
            }
            shop.setUserId(user.getId());
            shop.setShopItemGids(shopItemGids);
            shop.setShopItemBuyCounts(shopItemBuyCounts);
            shop.setLastResetTime(Time.startOfDay(Time.nowLong()));
            createEndlessShop(shop);
        }
        if(shop.needRefresh()){
            shop.refresh();
            updateEndlessShop(shop);
        }
        UserEndlessOrdnanceShop ordnanceShop = findEndlessOrdnanceShop(user.getId());
        if(ordnanceShop == null){
            ordnanceShop = new UserEndlessOrdnanceShop();
            ordnanceShop.setUserId(user.getId());
            ordnanceShop.setRefreshIndex(0);
            ordnanceShop.setLastResetTime(Time.startOfDay(Time.nowLong()));
            ordnanceShop.refresh(0);
            List<Reward> rewards = GlobalConf.instance.getEndlessInitItem();
            if(rewards != null && !rewards.isEmpty()){
                for(Reward r:rewards){
                    TowerDefenceItemConf conf = getItemConf(r.getId(), r.getLevel());
                    if(conf != null){
                        ordnanceShop.getUserBuyItems().put(conf.getId(), r.getCount());
                    }
                }
            }
            createEndlessOrdnanceShop(ordnanceShop);
        }
        if(ordnanceShop.needRefresh()){
            ordnanceShop.refresh(0);
            ordnanceShop.setRefreshIndex(0);
            ordnanceShop.setLastResetTime(Time.startOfDay(Time.nowLong()));
            updateEndlessOrdnanceShop(ordnanceShop);
        }
        
        ScheduleEventManager.instance.submit(new RefreshEndlessShopEvent(user.getId(), shop.getLastResetTime() + GlobalConf.instance.getEndlessShopRefreshInterval() ));
    }

    public TowerDefenceService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }
    
    public void createLog(EntryObject entryObject) {
        this.storageManager.create(entryObject);
    }
    
    public void createEndlessOrdnanceShop(UserEndlessOrdnanceShop ordnanceShop){
        this.storageManager.create(ordnanceShop);
    }
    
    public void updateEndlessOrdnanceShop(UserEndlessOrdnanceShop ordnanceShop) {
        this.storageManager.update(ordnanceShop);
    }
    
    public UserEndlessOrdnanceShop findEndlessOrdnanceShop(long userId){
        return this.storageManager.getCross(UserEndlessOrdnanceShop.class, userId);
    }
    
    public void createEndlessShop(UserEndlessShop shop){
        this.storageManager.create(shop);
    }
    
    public void updateEndlessShop(UserEndlessShop shop) {
        this.storageManager.update(shop);
    }
    
    public UserEndlessShop findUserEndlessShop(long userId){
        return this.storageManager.getCross(UserEndlessShop.class, userId);
    }

    public void create(UserTowerDefence towerDefence) {
        this.storageManager.create(towerDefence);
    }

    public void update(UserTowerDefence towerDefence) {
        this.storageManager.update(towerDefence);
    }

    public void create(UserTowerDefenceLevel towerDefenceLevel) {
        this.storageManager.create(towerDefenceLevel);
    }

    public void update(UserTowerDefenceLevel towerDefenceLevel) {
        this.storageManager.update(towerDefenceLevel);
    }

    public List<UserTowerDefenceLevel> findTowerDefenceLevels(long userId) {
        return this.storageManager.query(UserTowerDefenceLevel.class, userId);
    }

    public UserTowerDefenceLevel findTowerDefenceLevel(long userId, int level) {
        List<UserTowerDefenceLevel> levels = findTowerDefenceLevels(userId);
        for (UserTowerDefenceLevel userLevel : levels) {
            if (userLevel.getLevel() == level) {
                return userLevel;
            }
        }
        return null;
    }

    public UserTowerDefence findTowerDefence(long userId) {
        return this.storageManager.getCross(UserTowerDefence.class, userId);
    }

    public UserTowerDefence findOrCreateTowerDefence(long userId) {
        UserTowerDefence towerDefence = findTowerDefence(userId);
        if (towerDefence == null) {
            towerDefence = new UserTowerDefence();
            towerDefence.setUserId(userId);
            towerDefence.setKey(null);
            towerDefence.setLastFightTime(0);
            towerDefence.setLastLevel(0);
            this.create(towerDefence);
        }
        return towerDefence;
    }

    public UserTDEndless findOrCreateTDEndless(long userId) {
        UserTDEndless tdEndless = storageManager.getCross(UserTDEndless.class, userId);
        if (tdEndless == null) {
            tdEndless = new UserTDEndless();
            tdEndless.setUserId(userId);
            tdEndless.setKey(null);
            tdEndless.setFightCount(0);
            tdEndless.setRefreshTime(Time.nowInt());
            setEndlessPowers(userId, tdEndless);
            this.storageManager.create(tdEndless);
        } else if (!GameUtility.isIntTimeSameDate(tdEndless.getRefreshTime(), Time.nowInt())) {
            tdEndless.setFightCount(0);
            tdEndless.setRefreshTime(Time.nowInt());
            setEndlessPowers(userId, tdEndless);
            this.update(tdEndless);
        } else if (tdEndless.getPowers().size() == 0) {
            setEndlessPowers(userId, tdEndless);
            this.update(tdEndless);
        }
        return tdEndless;
    }

    private void setEndlessPowers(long userId, UserTDEndless tdEndless) {
        UserPowerStatistic userPower = UserStatisticService.instance.getPowerStatByUid(userId);
        tdEndless.getPowers().clear();
        tdEndless.getPowers().add(userPower.getBuilding());
        tdEndless.getPowers().add(userPower.getHero());
        tdEndless.getPowers().add(userPower.getAcademyTech() + userPower.getPure());
        tdEndless.getPowers().add(userPower.getEquip());
    }

    public UserTdEndlessScore findTdEndlessScore(long userId, int weekStartTime) {
        List<UserTdEndlessScore> scores = storageManager.query(UserTdEndlessScore.class, userId);
        for (UserTdEndlessScore s : scores) {
            if (s.getWeekStartTime() == weekStartTime) {
                return s;
            }
        }
        return null;
    }

    public TdEndlessWeekRank findTdEndlessWeekRankStatus(int weekStartTime) {
        List<TdEndlessWeekRank> status = storageManager.query(TdEndlessWeekRank.class, weekStartTime);
        if (status.size() == 0) {
            TdEndlessWeekRank rankStatus = new TdEndlessWeekRank();
            rankStatus.setWeekStartTime(weekStartTime);
            this.storageManager.create(rankStatus);
            return rankStatus;
        } else {
            return status.get(0);
        }
    }

    public void update(UserTDEndless tdEndless) {
        this.storageManager.update(tdEndless);
    }

    public ViewTowerDefenceLevel createLevelView(UserTowerDefenceLevel userTowerDefenceLevel) {
        ViewTowerDefenceLevel view = new ViewTowerDefenceLevel();
        view.level = userTowerDefenceLevel.getLevel();
        view.star = userTowerDefenceLevel.getStar();
        view.rewardStar = userTowerDefenceLevel.getRewardStar();
        return view;
    }

    public String createFightKey(UserInfo user, int level) {
        UserTowerDefence towerDefence = this.findOrCreateTowerDefence(user.getId());
        towerDefence.setLastLevel(level);
        towerDefence.setLastFightTime(Time.nowInt());
        String key = UUID.randomUUID().toString().replaceAll("-", "");
        towerDefence.setKey(key);
        this.update(towerDefence);
        return key;
    }

    public ViewTowerDefenceLevel finishTowerDefenceFight(UserInfo user, int level, String summary, String key, String checksum, boolean win) {
        String myCheckSum = Hashing.sha256().hashString(summary, StandardCharsets.UTF_8).toString();
        Assertion.isTrue(myCheckSum.equals(checksum), "checksum error! summary=%s, mychecksum=%s, inputchecksum=%s", summary, myCheckSum, checksum);
        UserTowerDefence towerDefence = this.findOrCreateTowerDefence(user.getId());
        Assertion.isTrue(towerDefence.getKey().equals(key), "key not match! requiredkey=%s, inputkey=%s", towerDefence.getKey(), key);
        Assertion.isTrue(towerDefence.getLastLevel() == level, "level error!requiredLevel=%d, inputLevel=%d", towerDefence.getLastLevel(), level);
        
        Map m = JsonUtils.fromStringToMap(summary);
        Assertion.isTrue(m != null, "summary invalid!summary=%s", summary);

        int levelInSummary = Integer.parseInt(m.get("level").toString());
        int starInSummary = Integer.parseInt(m.get("star").toString());
        float timeInSummary = Float.parseFloat(m.get("t").toString());
        if (m.containsKey("tot")) {
            timeInSummary = Float.parseFloat(m.get("tot").toString());
        }
        List<Integer> addTechs = (List<Integer>) m.get("addTech");
        int clientAddTech = 0;
        if (addTechs != null) {
            for (int addTech : addTechs) {
                clientAddTech += addTech;
            }
        }

        int serverAddTech = checkTech(user, level, clientAddTech, null, summary);

        int wave = m.containsKey("wave") ? Integer.parseInt(m.get("wave").toString()) : 0;
        String keyInSummary = m.get("key").toString();



        Assertion.isTrue(levelInSummary == level, "level not match!requiredLevel=%d, summaryLevel=%d", level, levelInSummary);
        Assertion.isTrue(key.equals(keyInSummary), "key not match! requiredkey=%s, summarykey=%s", key, keyInSummary);

        UserTowerDefenceLevel userLevel = this.findTowerDefenceLevel(user.getId(), level);
        if (userLevel == null) {
            userLevel = new UserTowerDefenceLevel();
            userLevel.setUserId(user.getId());
            userLevel.setLevel(level);
            this.create(userLevel);
        }
        if (win) {
            Assertion.isTrue(starInSummary >= 1 && starInSummary <= 3, "star value error! star=%d", starInSummary);

            if (userLevel.getStar() < starInSummary) {
                int oldStar = userLevel.getStar();
                userLevel.setStar(starInSummary);
                if (oldStar == 0) {
                    userLevel.setPassCityLevel(CityService.instance.getCityLevel(user.getId()));
                    userLevel.setPassFightCount(userLevel.getPassFightCount() + 1);
                    userLevel.setPassAddTechTotal(clientAddTech);
                }
                if (starInSummary == 3) {
                    userLevel.setPass3StarFightCount(userLevel.getPass3StarFightCount() + 1);
                }
                this.update(userLevel);
                if (starInSummary == UserTowerDefenceLevel.MAX_STAR) {
                    this.checkRemindStatus(user.getId());
                }
            } else if (userLevel.getStar() < 3) {
                userLevel.setPass3StarFightCount(userLevel.getPass3StarFightCount() + 1);
                this.update(userLevel);
            }
            if (userLevel.getLevel() < 100) {
                UserStageTaskService.instance.recordStageTask(user.getId(), StageTaskType.DefenceTower, userLevel.getLevel());
            }
            
        } else {
            boolean needUpdate = false;
            if (userLevel.getStar() == 0) {
                needUpdate = true;
                userLevel.setPassFightCount(userLevel.getPassFightCount() + 1);
            }
            if (userLevel.getStar() < 3) {
                needUpdate = true;
                userLevel.setPass3StarFightCount(userLevel.getPass3StarFightCount() + 1);
            }
            if (needUpdate) {
                this.update(userLevel);
            }
        }

        addTowerDefenceLog(user.getId(), level, starInSummary, timeInSummary, win, wave, clientAddTech, serverAddTech, summary,
                this.findTowerDefenceLevels(user.getId()));
        return win ? createLevelView(userLevel) : null;
    }

    private int checkTech(UserInfo user, int level, int clientAddTech, UserTDEndless userTDEndless, String summary) {

        List<TowerDefencePowerConf> confs = ConfigManager.getInstance().getTowerDefencePowerConfs();
        int buildAdd = 0;
        int techAdd = 0;
        int heroAdd = 0;
        int equipAdd = 0;
        int endLessGunAdd = 0;
        int endLessRocketAdd = 0;
        int endLessTeslaAdd = 0;
        int endLessLaserAdd = 0;

        int buildingPower = 0;
        int techPower = 0;
        int heroPower = 0;
        int equipPower = 0;
        if (userTDEndless != null && userTDEndless.getPowers().size() == 4) {
            buildingPower = userTDEndless.getPowers().get(0);
            heroPower = userTDEndless.getPowers().get(1);
            techPower = userTDEndless.getPowers().get(2);
            equipPower = userTDEndless.getPowers().get(3);
        } else {
            UserPowerStatistic userPower = UserStatisticService.instance.getPowerStatByUid(user.getId());
            buildingPower = userPower.getBuilding();
            techPower = userPower.getAcademyTech() + userPower.getPure();
            heroPower = userPower.getHero();
            equipPower = userPower.getEquip();
        }


        TowerDefenceLevelConf levelConf = ConfigManager.getInstance().getTowerDefenceLevelConfMap().get(level);
        for (TowerDefencePowerConf conf : confs) {
            if (conf.getBuildingPower() > buildingPower) {
                break;
            } else {
                buildAdd = conf.getRate();
                if (buildAdd > levelConf.getAttackAddMax()) {
                    buildAdd = levelConf.getAttackAddMax();
                    break;
                }
            }
        }

        for (TowerDefencePowerConf conf : confs) {
            if (conf.getTechPower() > techPower ) {
                break;
            } else {
                techAdd = conf.getRate();
                if (techAdd > levelConf.getAttackAddMax()) {
                    techAdd = levelConf.getAttackAddMax();
                    break;
                }
            }
        }

        for (TowerDefencePowerConf conf : confs) {
            if (conf.getHeroPower() > heroPower) {
                break;
            } else {
                heroAdd = conf.getRate();
                if (heroAdd > levelConf.getAttackAddMax()) {
                    heroAdd = levelConf.getAttackAddMax();
                    break;
                }
            }
        }

        for (TowerDefencePowerConf conf : confs) {
            if (conf.getDevicePower() > equipPower) {
                break;
            } else {
                equipAdd = conf.getRate();
                if (equipAdd > levelConf.getAttackAddMax()) {
                    equipAdd = levelConf.getAttackAddMax();
                    break;
                }
            }
        }

        int serverAddTech = buildAdd + techAdd + heroAdd + equipAdd;
        LoggerService.debug("Tower add server add before items : buildAdd = {}, techAdd = {}, heroAdd ={}, equipAdd ={} ",buildAdd, techAdd, heroAdd, equipAdd);
        if (levelConf.isEndless()) {
            serverAddTech *= 3;
        }
        //mantis [AOZ 0078229]: 有个10级堡无尽塔防打了48329分，有作弊嫌疑,-- 增加校验，增加无尽塔防加成算法 2020.09.16 ChenYongcun
        List<Reward> itemsPrint = null;
        List<Reward> bornItemsPrint = null;
        if (userTDEndless != null) {
            List<Reward> items = RewardUtil.fromList(userTDEndless.getItemData());
            List<Reward> bornItems = RewardUtil.fromList(userTDEndless.getBornItemData());

            itemsPrint = items;
            bornItemsPrint = bornItems;
            List<Reward> allRewardItem = RewardUtil.combine(items, bornItems);
            Map<Integer, List<TowerDefenceItemConf>> confMap = ConfigManager.getInstance().getTowerDefenceItemConfMap();
            for (Reward item : allRewardItem) {
                if (item.getId() == 270467077) {
                    endLessGunAdd += getEndLessAdd( confMap, item);
                    LoggerService.debug("Tower add 270467077 = {}",endLessGunAdd);
                } else if (item.getId() == 270467078) {
                    endLessRocketAdd += getEndLessAdd( confMap, item);
                    LoggerService.debug("Tower add 270467078 = {}",endLessRocketAdd);
                } else if (item.getId() == 270467079) {
                    endLessTeslaAdd += getEndLessAdd( confMap, item);
                    LoggerService.debug("Tower add 270467079 = {}",endLessTeslaAdd);
                } else if (item.getId() == 270467080) {
                    endLessLaserAdd += getEndLessAdd( confMap, item);
                    LoggerService.debug("Tower add 270467080 = {}",endLessLaserAdd);
                }else if(item.getId() == 270467081){
                    int addValue = getEndLessAdd( confMap, item);
                    LoggerService.debug("Tower add 270467081 = {}",addValue);

                    endLessGunAdd += addValue;
                    endLessRocketAdd += addValue;
                    endLessTeslaAdd += addValue;
                    endLessLaserAdd += addValue;
                    LoggerService.debug("Tower add 270467081 ,final endLessGunAdd = {}, endLessRocketAdd={}, endLessTeslaAdd={}, endLessLaserAdd={}",
                            endLessGunAdd, endLessRocketAdd, endLessTeslaAdd,endLessLaserAdd);
                }/*else{
                    int addValue = getEndLessAdd( confMap, item, 1);
                    LoggerService.debug("Tower add ,server unadd id = {}, value= {}",item.getId(), addValue);
                }*/
            }
        }
        serverAddTech = serverAddTech + endLessGunAdd + endLessRocketAdd + endLessTeslaAdd + endLessLaserAdd;

        if (clientAddTech != serverAddTech) {
            LoggerService.debug(
                    "tower defence tech not match clientAddTech={} serverAddTech={}! " +
                            "Tower add: user={}  buildAdd={} techAdd={}  heroAdd={}  equipAdd={} " +
                            "endLessGunAdd={} endLessRocketAdd = {} endLessTeslaAdd = {} endLessLaserAdd ={} ,clientAddTech - serverAddTech={} ",
                    clientAddTech, serverAddTech,
                    user.getId(), buildAdd, techAdd, heroAdd, equipAdd,
                    endLessGunAdd, endLessRocketAdd, endLessTeslaAdd, endLessLaserAdd,clientAddTech - serverAddTech);
            LoggerService.debug("tower defence tech not match ，uid:{}, items ：{}， bronItems：{}", user.getId(), itemsPrint, bornItemsPrint);
            LoggerService.debug("Tower add: tower defence client summary = {}", summary);
            LoggerService.debug("Tower add: tower defence attackAddMax={}, buildPower={}, buildAdd={}, techPower={} ,techAdd={} , heroPower={},heroAdd={}, equipPower={}, equipAdd={}",
                    levelConf.getAttackAddMax(), buildingPower,buildAdd,  techPower, techAdd, heroPower,heroAdd, equipPower, equipAdd);
            if (ConstantConfig.is_allow_test_api) {
                throw new RuntimeException(
                        "tower defence tech not match!user=" + user.getId() + " serverAddPower=" + serverAddTech + " clientAddPower=" + clientAddTech);
            } else if (SystemConfigService.instance.isEndLessTechCheckOnOFF() && clientAddTech - serverAddTech > SystemConfigService.instance.clientLArgeServerIntervalValue()) {
                LoggerService.debug(
                        "Kickout : online server tower defence tech not match! user={} clientAddTech={} serverAddTech={} attackAddMax={} buildAdd={} " +
                                "buildPower={} " +
                                "techAdd={} techPower={} heroAdd={} heroPower={} equipAdd={} equipPower={} summary={}",
                        user.getId(), clientAddTech, serverAddTech, levelConf.getAttackAddMax(), buildAdd, buildingPower, techAdd,
                        techPower, heroAdd, heroPower, equipAdd, equipPower, summary);
                throw new RuntimeException("online server tower defence tech not match!user=" + user.getId() + " serverAddPower=" + serverAddTech +
                        "clientAddPower=" + clientAddTech);
            }
        }
        return serverAddTech;
    }

    private void checkTechPowers(UserInfo user, List<Integer> clientTechPowers, UserTDEndless userTDEndless){
        if(clientTechPowers==null||userTDEndless.getPowers()==null||clientTechPowers.size()!=userTDEndless.getPowers().size()){
            LoggerService.debug("10.31 TowerDefenceService check unequals, data error,uid:{}, clientData:{}, svr data:{}", user.getId(), clientTechPowers, userTDEndless.getPowers());
            return;
        }
        for(int i =0;i< clientTechPowers.size() ; i++){
            if( clientTechPowers.get(i).intValue() > userTDEndless.getPowers().get(i).intValue()){
                if(SystemConfigService.instance.isOpenTDTeacPowerDetect()){
                    Assertion.isTrue(true, RPCErrorType.ErrorTDDataError, "10.31 TowerDefenceService check unequals OPENED, uid : %d, client val:%d, svr val:%d, idx:%d", user.getId(), clientTechPowers.get(i), userTDEndless.getPowers().get(i), i);
                }else {
                    LoggerService.debug("10.31 TowerDefenceService check unequals , uid : {}, client val:{}, svr val:{}, idx:{}", user.getId(), clientTechPowers.get(i), userTDEndless.getPowers().get(i), i);
                }
            }

        }
    }

    private int getEndLessAdd(Map<Integer, List<TowerDefenceItemConf>> confMap, Reward item) {
        int endLessAdd =0;
        for (List<TowerDefenceItemConf> itemConfList : confMap.values()) {
            for (TowerDefenceItemConf itemConf : itemConfList) {
                if (item.getId() == itemConf.getGid() && item.getLevel() == itemConf.getLevel()) {
                    endLessAdd += itemConf.getEffectValueInt() * item.getCount();
                    break;
                }
            }
        }
        return endLessAdd;
    }

    private void addTowerDefenceLog(long userId, int level, int star, float fightTime, boolean win, int wave, int clientAddTech, int serverAddTech,
            String summary, List<UserTowerDefenceLevel> levels) {
        UserTowerDefenceLog log = new UserTowerDefenceLog();
        log.setUserId(userId);
        log.setLevel(level);
        log.setStar(star);
        log.setFightTime(fightTime);
        log.setWin(win);
        log.setSummary(summary);
        log.setClientAddTech(clientAddTech);
        log.setServerAddTech(serverAddTech);
        log.setWave(wave);
        log.setCreateTime(Time.nowInt());
        int maxNormalLevel = 0;
        int maxDiffLevel = 0;
        int normalLevelStar = 0;
        int diffLevelStar = 0;
        for (UserTowerDefenceLevel userLevel: levels) {
            if (userLevel.getStar() > 0) {
                if (userLevel.getLevel() < 100) {
                    normalLevelStar += userLevel.getStar();
                    maxNormalLevel = Math.max(maxNormalLevel, userLevel.getLevel());
                } else {
                    diffLevelStar += userLevel.getStar();
                    maxDiffLevel = Math.max(maxDiffLevel, userLevel.getLevel());
                }
            }
        }
        log.setMaxNormalLevel(maxNormalLevel);
        log.setMaxDiffLevel(maxDiffLevel);
        log.setNormalLevelStar(normalLevelStar);
        log.setDiffLevelStar(diffLevelStar);
        this.storageManager.create(log);
    }

    public List<Reward> getRewards(UserInfo user, int level) {
        UserTowerDefenceLevel userTowerDefenceLevel = this.findTowerDefenceLevel(user.getId(), level);
        Assertion.isTrue(userTowerDefenceLevel != null, "can not find level info!user=%d, level=%d", user.getId(), level);
        List<Reward> rewards = Lists.newArrayList();
        if (userTowerDefenceLevel.getRewardStar() < userTowerDefenceLevel.getStar()) {
            TowerDefenceLevelConf conf = ConfigManager.getInstance().getTowerDefenceLevelConfMap().get(level);
            for (int star = Math.max(1, userTowerDefenceLevel.getRewardStar() + 1); star <= userTowerDefenceLevel.getStar(); star++) {
                rewards.addAll(conf.getStarRewards(star));
            }
            userTowerDefenceLevel.setRewardStar(userTowerDefenceLevel.getStar());
            this.update(userTowerDefenceLevel);
            RewardService.getInstance().giveRewards(user, rewards);
        }
        return rewards;
    }

    public void checkRemindStatus(long userId) {
        UserTowerDefence userTowerDefence = this.findOrCreateTowerDefence(userId);
        userTowerDefence.setNeedRemind(computeRemindStatus(userId));
        this.update(userTowerDefence);
    }

    public boolean computeRemindStatus(long userId) {
        List<UserTowerDefenceLevel> levels = this.findTowerDefenceLevels(userId);
        Set<Integer> fightedLevels = new HashSet<Integer>();
        for (UserTowerDefenceLevel level : levels) {
            if (level.getStar() < UserTowerDefenceLevel.MAX_STAR) {
                return true;
            } else {
                fightedLevels.add(level.getLevel());
            }
        }
        int cityLevel = CityService.instance.getCityLevel(userId);
        for (TowerDefenceLevelConf levelConf : ConfigManager.getInstance().getTowerDefenceLevelConfMap().values()) {
            if (!levelConf.isEndless() && levelConf.getCityLevel() <= cityLevel && !fightedLevels.contains(levelConf.getLevel())) {
                return true;
            }
        }
        return false;
    }

    public boolean getRemindStatus(long userId) {
        UserTowerDefence userTowerDefence = this.findOrCreateTowerDefence(userId);
        if (!GameUtility.isSameDate(userTowerDefence.getLastViewTime() * 1000L, System.currentTimeMillis())) {
            int cityLevel = CityService.instance.getCityLevel(userId);
            if (cityLevel >= 10) {
                checkRemindStatus(userId);
                if (!userTowerDefence.isNeedRemind()) {
                    userTowerDefence.setLastViewTime(Time.nowInt());
                    this.update(userTowerDefence);
                }
            }
            return userTowerDefence.isNeedRemind();
        } else {
            return false;
        }
    }

    public boolean getEndlessRemindStatus(long userId) {
        TowerDefenceLevelConf levelConf = ConfigManager.getInstance().getTowerDefenceLevelConfMap().get(TowerDefenceService.ENDLESS_LEVEL);
        if (levelConf == null) {
            return false;
        }

        UserInfo user = AccountService.instance.getUserInfo(userId);
        if (levelConf.isNeedAlliance() && !user.hasAlliance()) {
            return false;
        }

        int cityLevel = CityService.instance.getCityLevel(user.getId());
        if (cityLevel < levelConf.getCityLevel()) {
            return false;
        }
        UserTDEndless tdEndless = this.findOrCreateTDEndless(userId);
        return tdEndless.getRemainCount() > 0;
    }

    public UserTDEndless startEndlessTDWave(long userId, Boolean continueGame,List<Integer> bornItemData) {
        UserTDEndless tdEndless = this.findOrCreateTDEndless(userId);
        if (continueGame != null && continueGame.booleanValue() && tdEndless.getLastWave() > 0) {
            return tdEndless;
        } else {
            Assertion.isTrue(tdEndless.getRemainCount() > 0, RPCErrorType.ErrorFrequentOperation, "no play count today!user=%d, fightCount=%d", userId,
                    tdEndless.getFightCount());
            Assertion.isTrue(SystemConfigService.instance.isTDEndlessOpen(), "td endless not open!");
            //            if (tdEndless.getLastWave() > 0) {
            //                addTDEndlessLog(tdEndless, false, tdEndless.getCurrentScore(), tdEndless.getLastWave(), tdEndless.getBattleTime());
            //            }
            resetTDEndless(tdEndless, bornItemData);
            //            tdEndless.setFightCount(tdEndless.getFightCount() + 1);
            initEndlessWaveData(tdEndless);
            this.update(tdEndless);
            return tdEndless;
        }
    }

    private void resetTDEndless(UserTDEndless tdEndless,List<Integer> bornItemData) {
        tdEndless.setLastWave(0);
        tdEndless.setHp(0);
        tdEndless.setMoney(0);
        tdEndless.setCurrentScore(0);
        tdEndless.setTowerData(new ArrayList<Integer>());
        tdEndless.setItemData(new ArrayList<Integer>());
        tdEndless.setSelectedItemData(new ArrayList<Integer>());
        tdEndless.setRewards(new ArrayList<Integer>());
        tdEndless.setRefreshRewards(new ArrayList<Integer>());
        tdEndless.setRefreshCount(0);
        tdEndless.setWaveMonsters(new ArrayList<Integer>());
        tdEndless.setWaveEntrance(new ArrayList<Integer>());
        tdEndless.setBattleTime(0f);
        tdEndless.setStartFightTime(0);
        tdEndless.setLastFightTime(0);
        tdEndless.setBornItemData(bornItemData);
        tdEndless.setSelectedBornItemData(new ArrayList<Integer>());
        //装载当前状态下的玩家战力值
        UserPowerStatistic userPower = UserStatisticService.instance.getPowerStatByUid(tdEndless.getUserId());
        if(userPower!=null){
            tdEndless.getPowers().clear();
            tdEndless.getPowers().add(userPower.getBuilding());
            tdEndless.getPowers().add(userPower.getHero());
            tdEndless.getPowers().add(userPower.getAcademyTech() + userPower.getPure());
            tdEndless.getPowers().add(userPower.getEquip());
        }else{
            tdEndless.getPowers().clear();
            tdEndless.getPowers().add(0);
            tdEndless.getPowers().add(0);
            tdEndless.getPowers().add(0);
            tdEndless.getPowers().add(0);
        }
    }

    @SuppressWarnings("unchecked")
    private static List<List<Integer>> entryList = Arrays.asList(Arrays.asList(1, 2, 3, 4, 5, 6), Arrays.asList(1, 2, 6, 4, 5, 3),
            Arrays.asList(4, 5, 6, 1, 2, 3), Arrays.asList(4, 5, 3, 1, 2, 6));
    private static Random random = new Random();

    private void initEndlessWaveData(UserTDEndless tdEndless) {
        int oldWave = tdEndless.getLastWave();
        int newWave = oldWave + 1;
        List<TowerDefenceEndlessWaveConf> waveConfs = ConfigManager.getInstance().getTowerDefenceEndlessWaveConfMap().get(newWave);
        Assertion.isTrue(waveConfs != null, "can not find endless config!user=%d, newWave=%d", tdEndless.getUserId(), newWave);
        tdEndless.setLastWave(newWave);
        tdEndless.setKey(UUID.randomUUID().toString().replaceAll("-", ""));
        if (newWave == 1) {
            tdEndless.setWaveEntrance(entryList.get(random.nextInt(entryList.size())));
            tdEndless.setStartFightTime(Time.nowInt());
            TowerDefenceLevelConf levelConf = ConfigManager.getInstance().getTowerDefenceLevelConfMap().get(ENDLESS_LEVEL);
            tdEndless.setHp(levelConf.getHp());
            tdEndless.setMoney(levelConf.getStartMoney());
            if(tdEndless.getBornItemData().size() > 0){
                List<Reward> items = RewardUtil.fromList(tdEndless.getBornItemData());
                List<Reward> useItems = new ArrayList<Reward>();
                for(Reward r:items){
                    TowerDefenceItemConf conf = this.getItemConf(r.getId(), r.getLevel());
                    if(conf == null){
                        continue;
                    }
                    if(conf.getEffectType() == TowerDefenceEffectType.Resource){
                        tdEndless.setMoney(tdEndless.getMoney() + conf.getEffectValueInt() * r.getCount());
                        useItems.add(r);
                    }
                    if(conf.getEffectType() == TowerDefenceEffectType.BaseHp){
                        tdEndless.setHp(tdEndless.getHp() + conf.getEffectValueInt() * r.getCount());
                        useItems.add(r);
                    }
                }
                if(useItems.size() > 0){
                    useEndlessBornItems(tdEndless, RewardUtil.toList(useItems));
                }
            }
        }
        List<Integer> monsterIndex = Lists.newArrayList();
        for (TowerDefenceEndlessWaveConf conf : waveConfs) {
            monsterIndex.add(random.nextInt(conf.getMonsterGroupCount()));
        }
        tdEndless.setWaveMonsters(monsterIndex);
        
        TowerDefenceEndlessRewardConf rewardConf = ConfigManager.getInstance().getTowerDefenceEndlessRewardConfMap().get(newWave);
        List<Integer> rewardsData = Lists.newArrayList();
        List<Integer> refreshRewardsData = Lists.newArrayList();
        List<Integer> selectedItems = new ArrayList<Integer>();
        selectedItems.addAll(tdEndless.getSelectedItemData());
        selectedItems.addAll(tdEndless.getBornItemData());
        selectedItems.addAll(tdEndless.getSelectedBornItemData());
        initRewardsData(rewardConf, rewardsData, refreshRewardsData, tdEndless.getItemData(), selectedItems, tdEndless.getBornItemData());
        tdEndless.setRewards(rewardsData);
        tdEndless.setRefreshRewards(refreshRewardsData);
    }

    public TowerDefenceItemConf getItemConf(int gid, int level) {
        List<TowerDefenceItemConf> confs = ConfigManager.getInstance().getTowerDefenceItemConfMap().get(gid);
        if (confs != null && level < confs.size()) {
            return confs.get(level);
        }
        return null;
    }

    /**
     * @param rewardConf
     * @param rewardsData
     * @param refreshRewardsData
     * @param itemData:玩家生效的道具
     * @param selectedItemData：玩家曾经选择过的道具
     */
    public void initRewardsData(TowerDefenceEndlessRewardConf rewardConf, List<Integer> rewardsData, List<Integer> refreshRewardsData, List<Integer> itemData,
            List<Integer> selectedItemData, List<Integer> bormItemData) {
        int addSelectCount = 0;
        int addWave = 0;
        for (int i = 0; i < itemData.size(); i+= 3) {
            int gid = itemData.get(i);
            int level = itemData.get(i + 1);
            int count = itemData.get(i + 2);
            TowerDefenceItemConf conf = getItemConf(gid, level);
            switch (conf.getEffectType()) {
            case SelectCountAdd:
                addSelectCount += conf.getEffectValueInt() * count;
                break;
            case LevelAdd:
                addWave += conf.getEffectValueInt() * count;
                break;
            default:
                break;
            }
        }
        
        for (int i = 0; i < bormItemData.size(); i+= 3) {
            int gid = bormItemData.get(i);
            int level = bormItemData.get(i + 1);
            int count = bormItemData.get(i + 2);
            TowerDefenceItemConf conf = getItemConf(gid, level);
            switch (conf.getEffectType()) {
            case SelectCountAdd:
                addSelectCount += conf.getEffectValueInt() * count;
                break;
            case LevelAdd:
                addWave += conf.getEffectValueInt() * count;
                break;
            default:
                break;
            }
        }
        
        List<Reward> candidates = Lists.newArrayList();
        List<Integer> prob = Lists.newArrayList();

        TowerDefenceEndlessRewardConf realRewardConf = rewardConf;
        int originalWave = rewardConf.getWave();
        for (int wave = originalWave + addWave; wave > originalWave; wave --) {
            TowerDefenceEndlessRewardConf conf = ConfigManager.getInstance().getTowerDefenceEndlessRewardConfMap().get(wave);
            if (conf != null) {
                realRewardConf = conf;
                break;
            }
        }
        for (int i = 0; i < realRewardConf.getCount(); ++i) {
            Reward r = findValidReward(realRewardConf.getReward(i), selectedItemData);
            if (r != null) {
                candidates.add(r);
                prob.add(realRewardConf.getProb(i));
            }
        }
        rewardsData.clear();
        refreshRewardsData.clear();
        if (BASE_SELECT_COUNT + addSelectCount >= candidates.size()) { //相当于可以选择的比候选的多，不需要随机了
            toList(candidates, rewardsData);
        } else {
            int count = BASE_SELECT_COUNT + addSelectCount;
            List<Reward> baseRewards = createRandomRewards(candidates, prob, count);
            List<Reward> refreshRewards = null;
            for (int i = 0; i < 50; ++i) {
                refreshRewards = createRandomRewards(candidates, prob, count);
                if (!isSameRewards(baseRewards, refreshRewards)) {
                    break;
                } else {
                    refreshRewards = null;
                }
            }
            toList(baseRewards, rewardsData);
            if (refreshRewards == null) {
                LoggerService.error("something wrong! random 50 but can not get different result!");
            } else {
                toList(refreshRewards, refreshRewardsData);
            }
        }
    }

    /**
     * 按照概率从指定奖励里面抽取count个，返回结果按照Reward做了排序处理，方便后面的排重检查
     * 
     * @param originalRewards
     * @param originaProb
     * @param count
     * @return
     */
    private List<Reward> createRandomRewards(List<Reward> originalRewards, List<Integer> originaProb, int count) {
        Assertion.isTrue(count < originalRewards.size(), "internal error! count=%d, rewardsCount=%d", count, originalRewards.size());
        List<Reward> result = Lists.newArrayList();

        List<Reward> rewards = new ArrayList<Reward>(originalRewards);
        List<Integer> probs = new ArrayList<Integer>(originaProb);
        int total = 0;
        for (Integer p : probs) {
            total += p;
        }
        for (int i = 0; i < count; ++i) {
            int p = random.nextInt(total);
            int index = 0;
            for (index = 0; index < rewards.size() - 1; ++index) {
                if (p < probs.get(index)) {
                    break;
                } else {
                    p -= probs.get(index);
                }
            }
            result.add(rewards.get(index));
            total -= probs.get(index);
            rewards.remove(index);
            probs.remove(index);
        }
        Collections.sort(result, new Comparator<Reward>() {
            @Override
            public int compare(Reward o1, Reward o2) {
                if (o1.getId() < o2.getId()) {
                    return -1;
                } else if (o1.getId() > o2.getId()) {
                    return 1;
                }
                if (o1.getLevel() < o2.getLevel()) {
                    return -1;
                } else if (o1.getLevel() > o2.getLevel()) {
                    return 1;
                }
                return o1.getCount() - o2.getCount();
            }
        });
        return result;
    }

    private boolean isSameRewards(List<Reward> list1, List<Reward> list2) {
        if (list1.size() != list2.size()) {
            return false;
        }
        for (int i = 0; i < list1.size(); ++i) {
            Reward r1 = list1.get(i);
            Reward r2 = list2.get(i);
            if (r1.getId() != r2.getId() || r1.getLevel() != r2.getLevel() || r1.getCount() != r2.getCount()) {
                return false;
            }
        }

        return true;
    }

    private void toList(List<Reward> rewards, List<Integer> rewardsData) {
        for (Reward r : rewards) {
            rewardsData.add(r.getId());
            rewardsData.add(r.getLevel());
            rewardsData.add(r.getCount());
        }
    }

    /**
     * 找到合法的奖励
     * @param reward：基础奖励
     * @param selectedItemData：已经领取的奖励
     * @return
     */
    private Reward findValidReward(Reward reward, List<Integer> selectedItemData) {
        TowerDefenceItemConf conf = getItemConf(reward.getId(), reward.getLevel());
        if (conf != null) {
            if (checkItemCount(conf, reward.getCount(), selectedItemData)) {
                return reward;
            }
        }
        return null;
    }

    private boolean checkItemCount(TowerDefenceItemConf conf, int count, List<Integer> selectedItemData) {
        if (conf.getLimit() == 0) {
            return true;
        }
        int allSelectedCount = 0;
        for (int i = 0; i < selectedItemData.size(); i += 3) {
            int gid = selectedItemData.get(i);
            int level = selectedItemData.get(i + 1);
            int selectedCount = selectedItemData.get(i + 2);
            if (gid == conf.getGid() && level == conf.getLevel()) {
                allSelectedCount += selectedCount;
            }
        }
        return allSelectedCount + count <= conf.getLimit();
    }

    private int getRefreshCost(int count) {
        return GlobalConf.instance.getEndlessRefreshCostBase() + count * GlobalConf.instance.getEndlessRefreshCostAdd();
    }

    public ViewInfTDGame createEndlessView(UserTDEndless tdEndless) {
        ViewInfTDGame view = new ViewInfTDGame();
        view.wave = tdEndless.getLastWave();

        List<TowerDefenceEndlessWaveConf> waveConfs = ConfigManager.getInstance().getTowerDefenceEndlessWaveConfMap().get(tdEndless.getLastWave());
        List<Integer> monsterIndex = tdEndless.getWaveMonsters();
        view.waveDatas = Lists.newArrayList();

        if (waveConfs.size() != monsterIndex.size()) {
            LoggerService.error("find invalid waveConf & waveMonsters!user={}, wave={}, waveConfSize={}, waveMonsterSize={}", tdEndless.getUserId(),
                    tdEndless.getLastWave(), waveConfs.size(), monsterIndex.size());
        }

        for (int i = 0; i < Math.min(waveConfs.size(), monsterIndex.size()); ++i) {
            TowerDefenceEndlessWaveConf conf = waveConfs.get(i);
            ViewInfTDWave waveView = new ViewInfTDWave();
            waveView.bloodAdd = conf.getBloodAdd();
            waveView.monsters = conf.getMonsterInfo(monsterIndex.get(i));
            waveView.time = conf.getTime();
            waveView.group = conf.getGroup();
            view.waveDatas.add(waveView);
        }

        view.entranceIndex = tdEndless.getWaveEntrance();

        view.items = RewardUtil.fromList(tdEndless.getItemData());
        view.towerData = tdEndless.getTowerData();
        view.money = tdEndless.getMoney();
        view.hp = tdEndless.getHp();
        view.score = tdEndless.getCurrentScore();
        view.rewards = RewardUtil.fromList(tdEndless.getRewards());
        view.refreshRewards = RewardUtil.fromList(tdEndless.getRefreshRewards());
        if (view.refreshRewards.size() > 0) {
            view.refreshRewardCost = getRefreshCost(tdEndless.getRefreshCount());
        }
        view.bornItems = RewardUtil.fromList(tdEndless.getBornItemData());
        view.powers = tdEndless.getPowers();
        return view;
    }

    public RPCInfTDWaveFinished.Response finishEndlessTDWave(UserInfo user, String summary, String key, String checksum, boolean win, boolean hasRefresh) {
        String myCheckSum = Hashing.sha256().hashString(summary, StandardCharsets.UTF_8).toString();
        Assertion.isTrue(myCheckSum.equals(checksum), RPCErrorType.ErrorTDDataError, "checksum error! summary=%s, mychecksum=%s, inputchecksum=%s", summary, myCheckSum, checksum);

        UserTDEndless tdEndless = this.findOrCreateTDEndless(user.getId());
        Assertion.isTrue(tdEndless.getKey().equals(key), RPCErrorType.ErrorTDDataError, "key not match! requiredkey=%s, inputkey=%s", tdEndless.getKey(), key);
        Map m = JsonUtils.fromStringToMap(summary);
        Assertion.isTrue(m != null, RPCErrorType.ErrorTDDataError, "summary invalid!summary=%s", summary);

        float timeInSummary = 0f;
        if (m.containsKey("tot")) {
            timeInSummary = Float.parseFloat(m.get("tot").toString());
        } else if (m.containsKey("t")) {
            timeInSummary = Float.parseFloat(m.get("t").toString());            
        }

        List<Integer> addTechs = (List<Integer>) m.get("addTech");
        int clientAddTech = 0;
        if (addTechs != null) {
            for (int addTech : addTechs) {
                clientAddTech += addTech;
            }
        }
        checkTech(user, ENDLESS_LEVEL, clientAddTech,  tdEndless, summary);

        List<Integer> clientTechPowers = (List<Integer>) m.get("techPowers");


        checkTechPowers(user, clientTechPowers, tdEndless );



        tdEndless.setBattleTime(tdEndless.getBattleTime() + timeInSummary);
        int wave = m.containsKey("wave") ? Integer.parseInt(m.get("wave").toString()) : 0;
        Assertion.isTrue(wave == tdEndless.getLastWave(), RPCErrorType.ErrorTDDataError, "wave not match!requiredWave=%d, summaryWave=%d", tdEndless.getLastWave(), wave);
        String keyInSummary = m.get("key").toString();
        Assertion.isTrue(key.equals(keyInSummary), RPCErrorType.ErrorTDDataError, "key not match! requiredkey=%s, summarykey=%s", key, keyInSummary);

        List<Map> towersCheck = (List<Map>) m.get("towersCheck");
        TDCheaterDetectService.instance.addInfTDRecordWithTowerCheck(user.getId(), wave, towersCheck);
        checkAttackData(towersCheck);
        if (win) {
            checkTowerCount(towersCheck, wave);
        }
        int hp = (Integer) m.get("hp");
        int money = (Integer) m.get("money");
        List<Integer> towerData = (List<Integer>) m.get("t_d");
        List<Integer> killData = (List<Integer>) m.get("k_d");
        TDCheaterDetectService.instance.addInfTDRecordWithKillData(user.getId(), wave, killData, tdEndless.getWaveMonsters());
        TDCheaterDetectService.instance.addInfTDRecordWithMoney(user.getId(), wave, tdEndless.getMoney(), tdEndless.getTowerData(), tdEndless.getItemData(), tdEndless.getBornItemData(), money, towerData, killData);
        List<Number> bornHP = (List<Number>) m.get("b_h");

        checkKillData(tdEndless.getLastWave(), killData, tdEndless.getWaveMonsters());
        checkMoney(tdEndless.getMoney(), tdEndless.getTowerData(), tdEndless.getItemData(), tdEndless.getBornItemData(), money, killData, towerData);
        if (win) {
            TDCheaterDetectService.instance.addInfTDRecordWithHP(user.getId(), wave, bornHP, tdEndless.getWaveMonsters());
            checkMonsterHp(wave, bornHP, tdEndless.getWaveMonsters());
        }
        Assertion.isTrue(hp <= tdEndless.getHp(), RPCErrorType.ErrorTDDataError, "user %d endless data error! old hp %d, new hp %d", user.getId(), tdEndless.getHp(), hp);
//        List<Integer> damages = (List<Integer>) m.get("dmgs");
        List<List> deleteTower = (List<List>) m.get("deleteTowerOpt");
        if (m.containsKey("hd")) {
            double hd = ((Number) m.get("hd")).doubleValue();
            checkDamages(towersCheck, deleteTower, addTechs, hd);
        }
        try {
            if (m.containsKey("towersCheck")) {
                String clientDamageBuffStr = String.valueOf(m.get("towersCheck"));
                if (!StringUtil.isNullOrTrimEmpty(clientDamageBuffStr)) {
                    //LoggerService.debug("uid={}, clientDamageBuffStr ={}", tdEndless.getUserId(), clientDamageBuffStr);
                    List<EndlessDamageBuffOfClient> endlessDamageBuffOfClientList = JSON.parseArray(clientDamageBuffStr, EndlessDamageBuffOfClient.class);
                    checkDamgeBuff(tdEndless.getUserId(), endlessDamageBuffOfClientList);
                }
            } else {
                LoggerService.debug("client didn't contains towersCheck");
            }
        } catch (Exception e) {
            LoggerService.debug("check buff error:", e);
        }

        int score = tdEndless.getCurrentScore() + computeScore(killData);
        tdEndless.setCurrentScore(score);
        tdEndless.setLastFightTime(Time.nowInt());

        int rewardIndex = m.containsKey("r_i") ? (Integer) m.get("r_i") : 0;
        List<Integer> usedItems = m.containsKey("item") ? ((List<Integer>) m.get("item")) : new ArrayList<Integer>();
        List<Integer> usedBornItems = m.containsKey("born_item") ? ((List<Integer>) m.get("born_item")) : new ArrayList<Integer>();
        boolean isLastConfigWave = isLastConfigWave(tdEndless.getLastWave());
        int addCoin = 0;
        if (win) {
            LoggerService.debug("user pass td endless!user={}, wave={}, data={}", tdEndless.getUserId(), tdEndless.getLastWave(), tdEndless.toDebugData());
        }
        if (win && !isLastConfigWave) {
            Assertion.isTrue(hp > 0, RPCErrorType.ErrorTDDataError, "something wrong !hp <= 0 and win=true");
            useEndlessItems(tdEndless, usedItems);
            useEndlessBornItems(tdEndless, usedBornItems);
            tdEndless.setHp(hp);
            tdEndless.setMoney(money);
            tdEndless.setTowerData(towerData);

            List<Integer> rewardData;
            if (hasRefresh && tdEndless.hasRefreshReward()) {
                rewardData = tdEndless.getRefreshRewards();
                int refreshMojo = this.getRefreshCost(tdEndless.getRefreshCount());
                RewardService.getInstance().pay(user, GlobalType.mojo.id(), refreshMojo);
                tdEndless.setRefreshCount(tdEndless.getRefreshCount() + 1);
            } else {
                rewardData = tdEndless.getRewards();
            }
            Reward r = RewardUtil.fromList(rewardData).get(rewardIndex);
            selectLoot(tdEndless, r);
            initEndlessWaveData(tdEndless);
        } else {
            useEndlessBornItems(tdEndless, usedBornItems);
            if(tdEndless.getSelectedBornItemData().size() > 0){
                UserEndlessOrdnanceShop ordnanceShop = TowerDefenceService.instance.findEndlessOrdnanceShop(user.getId());
                Assertion.notNull(ordnanceShop, RPCErrorType.ErrorTDDataError, "UserEndlessShop is null userId :%d", user.getId());
                List<Reward> items = RewardUtil.fromList(tdEndless.getSelectedBornItemData());
                for(Reward r:items){
                    TowerDefenceItemConf conf = this.getItemConf(r.getId(), r.getLevel());
                    if(conf == null){
                        continue;
                    }
                    int oldUserNum = 0;
                    if(ordnanceShop.getUserBuyItems().containsKey(conf.getId())){
                        oldUserNum = ordnanceShop.getUserBuyItems().get(conf.getId());
                    }
                    ordnanceShop.getUserBuyItems().put(conf.getId(), oldUserNum<=0?0:oldUserNum-1);
                }
                TowerDefenceService.instance.updateEndlessOrdnanceShop(ordnanceShop);
                
            }
            addCoin = computeCoin(score);
            addTDEndlessLog(tdEndless, win, score, tdEndless.getLastWave(), tdEndless.getBattleTime());
            this.resetTDEndless(tdEndless,new ArrayList<Integer>());
            tdEndless.setFightCount(tdEndless.getFightCount() + 1);
            RewardService.getInstance().giveReward(user, GlobalType.endlessCoin.id(), addCoin);

            CommonResponse.getUpdate(user.getId()).tdEndlessRemind = tdEndless.getRemainCount() > 0;
            BattlePassService.instance.asynRecord(user, BattlePassTaskType.TDEndless, 1);
            UserStageTaskService.instance.recordStageTask(user.getId(), StageTaskType.TDEndless, 1);
        }
        this.update(tdEndless);
        RPCInfTDWaveFinished.Response response = new RPCInfTDWaveFinished.Response();
        response.finished = !win || isLastConfigWave;
        if (response.finished) {
            response.coin = addCoin;
            response.finalScore = score;
        } else {
            response.key = tdEndless.getKey();
            response.gameData = this.createEndlessView(tdEndless);
        }
        return response;
    }

    private void checkMonsterHp(int wave, List<Number> bornHP, List<Integer> monsterData) {
        List<TowerDefenceEndlessWaveConf> waveConfs = ConfigManager.getInstance().getTowerDefenceEndlessWaveConfMap().get(wave);
        TowerDefenceLevelConf levelConf = ConfigManager.getInstance().getTowerDefenceLevelConfMap().get(wave);
        float hpBuff = levelConf.getBloodAdd() + 1;
        Map<Integer, Long> monsterHps = Maps.newHashMap();

        for (int i = 0; i < monsterData.size(); ++i) {
            if (i >= waveConfs.size()) {//有时候配置会发生更改，导致原来保存的出问题
                LoggerService.error("find invalid conf & data, maybe update! wave={}, monsterData={}", wave, JsonUtils.toString(monsterData));
                return;
            }
            TowerDefenceEndlessWaveConf conf = waveConfs.get(i);
            List<Integer> list = conf.getMonsterInfo(monsterData.get(i)); //三元组， gid, count, entry
            float bloodAdd = conf.getBloodAdd();
            for (int j = 0; j < list.size(); j += 3) {
                int gid = list.get(j);
                int count = list.get(j + 1);
                TowerDefenceMonsterConf monsterConf = ConfigManager.getInstance().getTowerDefenceMonsterConfMap().get(gid);
                long configHP = Math.round(monsterConf.getHp() * (bloodAdd + hpBuff)) * count;
                monsterHps.put(gid, monsterHps.getOrDefault(gid, 0l) + configHP);
                List<Integer> deathCallData = monsterConf.getDeathCallData();
                for (int k = 0; k < deathCallData.size(); k += 2) {
                    int dcGid = deathCallData.get(k);
                    int dcCount = deathCallData.get(k + 1) * count;
                    TowerDefenceMonsterConf dcMonsterConf = ConfigManager.getInstance().getTowerDefenceMonsterConfMap().get(dcGid);
                    long dcConfigHP = Math.round(dcMonsterConf.getHp() * (bloodAdd + hpBuff)) * dcCount;
                    monsterHps.put(dcGid, monsterHps.getOrDefault(dcGid, 0l) + dcConfigHP);
                }
            }
        }
        for (int i = 0; i < bornHP.size(); i += 3) {
            int gid = bornHP.get(i).intValue();
            long totalHP = bornHP.get(i + 2).longValue();
            long configHP = monsterHps.getOrDefault(gid, 0l);
            Assertion.isTrue(Math.abs(totalHP - configHP) / (double) totalHP < 0.01, RPCErrorType.ErrorTDDataError,
                    "wave monster hp error! wave %d, gid %d, totalHP %d, configHP %d", wave, gid, totalHP, configHP);
        }
    }

    private void checkMoney(int oldMoney, List<Integer> oldTowerData, List<Integer> itemData, List<Integer> bornItemData, int newMoney, List<Integer> killData,
                            List<Integer> newTowerData) {
        Assertion.isTrue(newMoney >= 0, RPCErrorType.ErrorTDDataError, "money error! left money = %d", newMoney);
        int oldTowerMoney = computeTowerMoney(oldTowerData);
        int newTowerMoney = computeTowerMoney(newTowerData);

        int killMoney = computeKillDataMoney(itemData, bornItemData, killData);
        int tolerance = ConstantConfig.is_allow_test_api ? 10 : 100; //防止精度计算误差的容忍度
        Assertion.isTrue(oldTowerMoney + oldMoney + tolerance + killMoney > newMoney + newTowerMoney, RPCErrorType.ErrorTDDataError,
                "money error! oldMoney=%d, oldTowerMoney=%d, killMoney=%d, newMoney=%d, newTowerMoney=%d, tolerance=%d", oldMoney, oldTowerMoney, killMoney,
                newMoney, newTowerMoney, tolerance);
    }

    private void checkDamgeBuff(long userId, List<EndlessDamageBuffOfClient> damageBuffOfClients) {
        LoggerService.debug("Client upload userId:{}", userId);

        for (EndlessDamageBuffOfClient damage : damageBuffOfClients) {
            //Assertion.isFalse(damage.isCheckDamageBuff(), "client check user %d maybe illegal  .", userId);
            LoggerService.debug("---------------------------");

            for (Float fValue : damage.getDamageBuff()) {
                LoggerService.debug("damageBuffValue:", fValue);
            }
            LoggerService.debug("=============================");
            List<TowerConf> confs = ConfigManager.getInstance().getTowerConfMap().get(damage.getType());
            TowerConf conf = confs.get(ConfUtil.getDataLevel(damage.getLevel()));
            int size = conf.getAttackData().size();
            for (int i = 0; i < size; i++) {
                /*Assertion.isTrue(conf.getAttackData().get(i).floatValue() == damage.getAttackData().get(i).floatValue(), "user %d damage data illegal",
                        userId);*/
                if (Math.abs(conf.getAttackData().get(i).floatValue() - damage.getAttackData().get(i).floatValue()) > 0.01f) {
                    LoggerService.debug("clientDamageBuffStr error:user {} damage data illegal,confValue = {}, value is {}", userId,
                            conf.getAttackData().get(i).floatValue(), damage.getAttackData().get(i).floatValue());

                }
            }
        }
    }

    public int computeKillDataMoney(List<Integer> itemData, List<Integer> bornItemData, List<Integer> killData) {
        int total = 0;
        for (int i = 0; i < killData.size(); i += 2) {
            int gid = killData.get(i);
            int count = killData.get(i + 1);
            TowerDefenceMonsterConf conf = ConfigManager.getInstance().getTowerDefenceMonsterConfMap().get(gid);
            if (conf != null) {
                total += count * conf.getReward();
            }
        }

        int addRate = 0;
        for (int i = 0; i < itemData.size(); i += 3) {
            int gid = itemData.get(i);
            int level = itemData.get(i + 1);
            int count = itemData.get(i + 2);
            TowerDefenceItemConf conf = this.getItemConf(gid, level);
            if (conf.getEffectType() == TowerDefenceEffectType.ResourceRate) {
                addRate += conf.getEffectValueInt() * count;
            }
        }

        for (int i = 0; i < bornItemData.size(); i += 3) {
            int gid = bornItemData.get(i);
            int level = bornItemData.get(i + 1);
            int count = bornItemData.get(i + 2);
            TowerDefenceItemConf conf = this.getItemConf(gid, level);
            if (conf.getEffectType() == TowerDefenceEffectType.ResourceRate) {
                addRate += conf.getEffectValueInt() * count;
            }
        }
        
        total = (int) (total * (1 + addRate / 1000f)) + 1;
        return total;
    }

    public int computeTowerMoney(List<Integer> towerData) {
        int total = 0;
        for (int i = 0; i < towerData.size(); i += 3) {
            int type = towerData.get(i);
            int level = towerData.get(i + 1);
            List<TowerConf> confs = ConfigManager.getInstance().getTowerConfMap().get(type);
            TowerConf conf = confs.get(ConfUtil.getDataLevel(level));
            if (conf != null) {
                total += conf.getPrice();
            }
        }
        return total;
    }

    private void addTDEndlessLog(UserTDEndless tdEndless, boolean win, int score, int lastWave, float battleTime) {
        if (score > tdEndless.getMaxScore()) {
            tdEndless.setMaxScore(score);
        }
        if (lastWave > tdEndless.getMaxWave()) {
            tdEndless.setMaxWave(lastWave);
        }
        tdEndless.setTotalBattleTime(tdEndless.getTotalBattleTime() + battleTime);
        tdEndless.setTotalFightCount(tdEndless.getTotalFightCount() + 1);
        int refreshCost = 0;
        for (int c = 0; c < tdEndless.getRefreshCount(); c++) {
            refreshCost += getRefreshCost(c);
        }
        tdEndless.setTotalRefreshCost(tdEndless.getTotalRefreshCost() + refreshCost);
        int weekStartTime = (int) (Time.fridayOfCurrentWeek(Time.nowLong()) / 1000);
        updateWeekScoreRecord(tdEndless.getUserId(), weekStartTime, score);

        UserTdEndlessLog log = new UserTdEndlessLog();
        log.setUserId(tdEndless.getUserId());
        log.setLevel(WorldUserManager.getInstance().getUserRead(tdEndless.getUserId()).getCityLevel());
        log.setWave(tdEndless.getLastWave());
        log.setMaxWave(tdEndless.getMaxWave());
        log.setWin(win);
        log.setScore(score);
        log.setMaxScore(tdEndless.getMaxScore());
        log.setBattleTime(battleTime);
        log.setTotalBattleTime(tdEndless.getTotalBattleTime());
        log.setTotalFightCount(tdEndless.getTotalFightCount());
        log.setRefreshCost(refreshCost);
        log.setTotalRefreshCost(tdEndless.getTotalRefreshCost());
        log.setStartFightTime(tdEndless.getStartFightTime());
        log.setFinishFightTime(tdEndless.getLastFightTime());
        UserPowerStatistic userPower = UserStatisticService.instance.getPowerStatByUid(tdEndless.getUserId());
        int validPower = userPower.getPower() - userPower.getTroop();
        log.setPower(validPower);
        log.setCheater(isTDEndlessCheater(validPower, score));
        log.setSkipFight(false);
        storageManager.create(log);
    }

    private void addTDEndlessSkipFightLog(UserTDEndless tdEndless, int score) {
        tdEndless.setTotalFightCount(tdEndless.getTotalFightCount() + 1);
        UserTdEndlessLog log = new UserTdEndlessLog();
        log.setUserId(tdEndless.getUserId());
        log.setLevel(WorldUserManager.getInstance().getUserRead(tdEndless.getUserId()).getCityLevel());
        log.setWave(0);
        log.setMaxWave(tdEndless.getMaxWave());
        log.setWin(false);
        log.setScore(score);
        log.setMaxScore(tdEndless.getMaxScore());
        log.setBattleTime(0);
        log.setTotalBattleTime(tdEndless.getTotalBattleTime());
        log.setTotalFightCount(tdEndless.getTotalFightCount());
        log.setRefreshCost(0);
        log.setTotalRefreshCost(tdEndless.getTotalRefreshCost());
        int now = Time.nowInt();
        log.setStartFightTime(now);
        log.setFinishFightTime(now);
        UserPowerStatistic userPower = UserStatisticService.instance.getPowerStatByUid(tdEndless.getUserId());
        int validPower = userPower.getPower() - userPower.getTroop();
        log.setPower(validPower);
        log.setCheater(false);
        log.setSkipFight(true);
        storageManager.create(log);
    }

    private void updateWeekScoreRecord(long userId, int weekStartTime, int score) {
        UserTdEndlessScore endlessScore = this.findTdEndlessScore(userId, weekStartTime);
        if (endlessScore == null) {
            endlessScore = new UserTdEndlessScore();
            endlessScore.setUserId(userId);
            endlessScore.setWeekStartTime(weekStartTime);
            endlessScore.setMaxScore(score);
            endlessScore.setMaxScoreTime(Time.nowInt());
            this.storageManager.create(endlessScore);
        } else if (endlessScore.getMaxScore() < score) {
            endlessScore.setMaxScore(score);
            endlessScore.setMaxScoreTime(Time.nowInt());
            this.storageManager.update(endlessScore);
        } else {
            return;
        }
        Ranking rank = getWeekRanking(weekStartTime);
        rank.recordRanking(userId, score, -endlessScore.getMaxScoreTime());
    }

    public boolean hasRanking(int weekStartTime) {
        return rankMap.containsKey(weekStartTime);
    }

    public synchronized Ranking getWeekRanking(int weekStartTime) {
        Ranking rank = this.rankMap.get(weekStartTime);
        if (rank == null) {
            rank = new Ranking(RankInfoType.EndlessTDWeekRank);
            rankMap.put(weekStartTime, rank);
        }
        return rank;
    }

    private boolean isTDEndlessCheater(int power, int score) {
        int warningScore = 0;
        for (TowerDefenceEndlessWarningConf conf : ConfigManager.getInstance().getTowerDefenceEndlessWarningConfs()) {
            if (power <= conf.getPower()) {
                warningScore = conf.getScore();
                break;
            }
        }
        return warningScore > 0 && score > warningScore;
    }

    public int computeCoin(int score) {
        float[] params = score <= GlobalConf.instance.getEndlessCoinThreshold() ? GlobalConf.instance.getEndlessCoinFun1()
                : GlobalConf.instance.getEndlessCoinFun2();
        return (int) (Math.pow(score, params[0]) * params[1]);
    }

    private void useEndlessItems(UserTDEndless tdEndless, List<Integer> usedItems) {
        if (usedItems != null && usedItems.size() > 0) {
            List<Integer> itemData = tdEndless.getItemData();
            for (int i = 0; i < usedItems.size(); i += 3) {
                int count = usedItems.get(i + 2);
                Assertion.isTrue(count >= 0, "used count must above zero!!!");
                addToList(itemData, usedItems.get(i), usedItems.get(i + 1), -usedItems.get(i + 2));
            }
        }
    }

    private void useEndlessBornItems(UserTDEndless tdEndless, List<Integer> usedBornItems) {
        if (usedBornItems != null && usedBornItems.size() > 0) {
            List<Integer> bornItemData = tdEndless.getBornItemData();
            for (int i = 0; i < usedBornItems.size(); i += 3) {
                int count = usedBornItems.get(i + 2);
                Assertion.isTrue(count >= 0, "used count must above zero!!!");
                addToList(bornItemData, usedBornItems.get(i), usedBornItems.get(i + 1), -usedBornItems.get(i + 2));
                addToList(tdEndless.getSelectedBornItemData(), usedBornItems.get(i), usedBornItems.get(i + 1), usedBornItems.get(i + 2));
            }
        }
        
    }
    
    public void selectLoot(UserTDEndless tdEndless, Reward r) {
        addToList(tdEndless.getSelectedItemData(), r.getId(), r.getLevel(), r.getCount());
        TowerDefenceItemConf itemConf = this.getItemConf(r.getId(), r.getLevel());
        switch (itemConf.getEffectType()) {
        case Resource:
            tdEndless.setMoney(tdEndless.getMoney() + itemConf.getEffectValueInt() * r.getCount());
            break;
        case BaseHp:
            tdEndless.setHp(tdEndless.getHp() + itemConf.getEffectValueInt() * r.getCount());
            break;
        default:
            addToList(tdEndless.getItemData(), r.getId(), r.getLevel(), r.getCount());
            break;
        }
    }

    private void addToList(List<Integer> itemData, int gid, int level, int count) {
        for (int index = 0; index < itemData.size(); index += 3) {
            if (itemData.get(index) == gid && itemData.get(index + 1) == level) {
                int newCount = count + itemData.get(index + 2);
                Assertion.isTrue(newCount >= 0, "used item error!item=%d, level=%d , oldCount=%d, usedCount=%d", gid, level, itemData.get(index + 2), count);
                if (newCount == 0) {
                    itemData.remove(index);
                    itemData.remove(index);
                    itemData.remove(index);
                } else {
                    itemData.set(index + 2, newCount);
                }
                return;
            }
        }
        Assertion.isTrue(count >= 0, "used item error!item=%d, level=%d , oldCount=%d, usedCount=%d", gid, level, 0, count);
        if (count > 0) {
            itemData.add(gid);
            itemData.add(level);
            itemData.add(count);
        }
    }

    private boolean isLastConfigWave(int lastWave) {
        int nextWave = lastWave + 1;
        return !ConfigManager.getInstance().getTowerDefenceEndlessWaveConfMap().containsKey(nextWave);
    }

    private int computeScore(List<Integer> killData) {
        int score = 0;
        for (int i = 0; i < killData.size(); i += 2) {
            int gid = killData.get(i);
            int count = killData.get(i + 1);
            TowerDefenceMonsterConf conf = ConfigManager.getInstance().getTowerDefenceMonsterConfMap().get(gid);
            if (conf != null) {
                score += conf.getPoint() * count;
            } else {
                LoggerService.error("can not find endless td kill gid! gid={}, data={}", gid, JsonUtils.toString(killData));
            }
        }
        return score;
    }

    private void checkAttackData(List<Map> towersCheck) {
        for (Map m : towersCheck) {
            int level = (int) m.get("level");
            int type = (int) m.get("type");
            List<TowerConf> confs = ConfigManager.getInstance().getTowerConfMap().get(type);
            TowerConf conf = confs.get(ConfUtil.getDataLevel(level));
            int size = conf.getAttackData().size();
            List attackData = (List) m.get("attackData");
            for (int i = 0; i < size; i++) {
                double cd = conf.getAttackData().get(i).doubleValue();
                double d = ((Number) attackData.get(i)).doubleValue();
                Assertion.isTrue(Math.abs(cd - d) < 0.01f, RPCErrorType.ErrorTDDataError,
                        "check tower attack data error! type " + type + ", level " + level + ", config " + cd + ", input " + d);
            }
        }
    }

    private void checkTowerCount(List<Map> towersCheck, int wave) {
        TowerDefenceEndlessRewardConf conf = ConfigManager.getInstance().getTowerDefenceEndlessRewardConfMap().get(wave);
        Assertion.isTrue(towersCheck.size() >= conf.getMinTower(), RPCErrorType.ErrorTDDataError, "check tower min count error! wave %d conf %d count %d", wave,
                conf.getMinTower(), towersCheck.size());
    }

    private void checkDamages(List<Map> towerCheck, List<List> deleteTower, List<Integer> addTech, double highestDamage) {
        Map<Integer, Integer> maxTowerLevel = new HashMap<>();
        for (Map m : towerCheck) {
            int level = (int) m.get("level");
            int type = (int) m.get("type");
            maxTowerLevel.put(type, Math.max(maxTowerLevel.getOrDefault(type, 0), level));
        }
        for (int i = 0; i < deleteTower.size(); i++) {
            int type = i + 1;
            List l = deleteTower.get(i);
            if (l != null) {
                for (int j = 0; j < l.size(); j += 2) {
                    int level = (int) l.get(j);
                    maxTowerLevel.put(type, Math.max(maxTowerLevel.getOrDefault(type, 0), level));
                }
            }
        }
        boolean pass = false;
        int FPS = 20;
        for (int type : maxTowerLevel.keySet()) {
            int level = maxTowerLevel.get(type);
            List<TowerConf> confs = ConfigManager.getInstance().getTowerConfMap().get(type);
            TowerConf conf = confs.get(ConfUtil.getDataLevel(level));
            List<Float> attackData = conf.getAttackData();
            double dmg = 0d;
            if (type == 1) {
                dmg = attackData.get(2) * (1 + addTech.get(0) / 1000d);
            } else if (type == 2) {
                dmg = attackData.get(2) * (1 + addTech.get(1) / 1000d);
            } else if (type == 3) {
                dmg = attackData.get(1) * (1 + addTech.get(2) / 1000d) / FPS;
            } else if (type == 4) {
                dmg = attackData.get(1) * (1 + addTech.get(3) / 1000d) / FPS;
            }
            dmg *= 1.05; // 阈值提升5%
            if (dmg >= highestDamage) {
                pass = true;
            }
        }
        Assertion.isTrue(pass, RPCErrorType.ErrorTDDataError, "check tower damage error!");
    }

    /**
     * 检查击杀数和关卡配置是否能够对应
     * 
     * @param lastWave
     * @param killData
     *            //击杀的怪物数据
     * @param monsterData
     *            //关卡配置的怪物数据
     */
    private void checkKillData(int lastWave, List<Integer> killData, List<Integer> monsterData) {
        List<TowerDefenceEndlessWaveConf> waveConfs = ConfigManager.getInstance().getTowerDefenceEndlessWaveConfMap().get(lastWave);
        Map<Integer, Integer> maxMonsterCount = new HashMap<Integer, Integer>();

        for (int i = 0; i < monsterData.size(); ++i) {
            if (i >= waveConfs.size()) {//有时候配置会发生更改，导致原来保存的出问题
                LoggerService.error("find invalid conf & data, maybe update! wave={}, monsterData={}", lastWave, JsonUtils.toString(monsterData));
                return;
            }
            TowerDefenceEndlessWaveConf conf = waveConfs.get(i);
            List<Integer> list = conf.getMonsterInfo(monsterData.get(i)); //三元组， gid, count, entry
            for (int j = 0; j < list.size(); j += 3) {
                int gid = list.get(j);
                int count = list.get(j + 1);
                addCount(maxMonsterCount, gid, count);
                TowerDefenceMonsterConf monsterConf = ConfigManager.getInstance().getTowerDefenceMonsterConfMap().get(gid);
                List<Integer> deathCallData = monsterConf.getDeathCallData();
                for (int k = 0; k < deathCallData.size(); k += 2) {
                    this.addCount(maxMonsterCount, deathCallData.get(k), deathCallData.get(k + 1) * count);
                }
            }
        }
        
        for (int i = 0; i < killData.size(); i += 2) {
            int gid = killData.get(i);
            int count = killData.get(i + 1);
            int maxCount = maxMonsterCount.containsKey(gid) ? maxMonsterCount.get(gid):0;
            Assertion.isTrue(maxCount >= count, RPCErrorType.ErrorTDDataError, "kill data error!wave=%d, gid= %d, maxCount=%d, realCount=%d", lastWave, gid, maxCount, count);
        }
    }

    private void addCount(Map<Integer, Integer> map, int gid, int count) {
        if (map.containsKey(gid)) {
            map.put(gid, map.get(gid) + count);
        } else {
            map.put(gid, count);
        }
    }

    public RPCInfTDSkipFight.Response skipEndlessTDFight(UserInfo user) {
        MapNodeManager.getInstance().lockUser(user.getId());
        int weekStartTime = (int) (Time.fridayOfCurrentWeek(Time.nowLong()) / 1000);
        UserTdEndlessScore weekScore = TowerDefenceService.instance.findTdEndlessScore(user.getId(), weekStartTime);
        RPCInfTDSkipFight.Response response = new RPCInfTDSkipFight.Response();
        if (weekScore == null) {
            response.skipSucess = false;
        } else {
            response.skipSucess = true;
            int score = (int) (weekScore.getMaxScore() * GlobalConf.instance.getEndlessAutoRate());
            int addCoin = computeCoin(score);

            response.skipFightCoin = addCoin;
            response.skipFightScore = score;

            UserTDEndless tdEndless = this.findOrCreateTDEndless(user.getId());
            Assertion.isTrue(tdEndless.getRemainCount() > 0, RPCErrorType.ErrorFrequentOperation, "no play count today!user=%d, fightCount=%d", user.getId(),
                    tdEndless.getFightCount());
            this.addTDEndlessSkipFightLog(tdEndless, score);
            tdEndless.setFightCount(tdEndless.getFightCount() + 1);
            this.update(tdEndless);
            CommonResponse.getUpdate(user.getId()).tdEndlessRemind = tdEndless.getRemainCount() > 0;
            RewardService.getInstance().giveReward(user, GlobalType.endlessCoin.id(), addCoin);
            BattlePassService.instance.asynRecord(user, BattlePassTaskType.TDEndless, 1);
            UserStageTaskService.instance.recordStageTask(user.getId(), StageTaskType.TDEndless, 1);
        }
        return response;
    }

    public void onBootStrap() {
        int weekStartFirdayTime = (int) (Time.fridayOfCurrentWeek(Time.nowLong()) / 1000);
        this.rankMap.put(weekStartFirdayTime, loadWeekScoreRanking(weekStartFirdayTime, -1));
        for (int i = 0; i < 3; ++i) {
            weekStartFirdayTime -= 7 * 24 * 3600;
            rankMap.put(weekStartFirdayTime, loadWeekScoreRanking(weekStartFirdayTime, -1));
        }

        long currentTime = Time.nowLong();
        long fixedRate = 30 * Time.Minute;
        long delay = fixedRate - currentTime % fixedRate + 2 * Time.Minute;

        //这个操作相当于把检查周奖励的event固定到每半小时偏移2分钟的时间点执行
        ScheduleEventManager.instance.submitatFixedRate(new CheckTdEndlessWeekRankEvent(), delay,
                fixedRate);
    }

    private List<UserTdEndlessScore> loadTopWeekScoreList(int weekStartTime, int count) {
        String sql = "select * from " + new UserTdEndlessScore().getEntryTableName()
                + " where week_start_time=? and max_score > 0 order by max_score desc, max_score_time ";
        if (count > 0) {
            sql += " limit " + count;
        }
        List<UserTdEndlessScore> scoreList = this.storageManager.getDbTool().getList(sql, new Object[] { weekStartTime }, UserTdEndlessScore.class);
        return scoreList;
    }

    private Ranking loadWeekScoreRanking(int weekStartTime, int count) {
        List<UserTdEndlessScore> scoreList = loadTopWeekScoreList(weekStartTime, count);
        Ranking rank = new Ranking(RankInfoType.EndlessTDWeekRank);
        for (UserTdEndlessScore score : scoreList) {
            rank.recordRanking(score.getUserId(), score.getMaxScore(), -score.getMaxScoreTime());
        }
        return rank;
    }

    public int getCurrentWeekRank(long userId) {
        int weekStartTime = (int) (Time.fridayOfCurrentWeek(Time.nowLong()) / 1000);
        Ranking rank = this.getWeekRanking(weekStartTime);
        if (rank.hasRanking(userId)) {
            return rank.findById(userId).getIndex() + 1;
        } else {
            return 0;
        }
    }

    public RankUnit getLastWeekRankUnit(long userId) {
        UserTDEndless tdEndless = this.findOrCreateTDEndless(userId);
        if (tdEndless.isWeekRankReward()) {
            int weekStartTime = (int) (Time.fridayOfCurrentWeek(Time.nowLong()) / 1000);
            weekStartTime -= 7 * 24 * 3600;
            Ranking rank = this.getWeekRanking(weekStartTime);
            if (rank.hasRanking(userId)) {
                return rank.findById(userId);
            }
        }
        return null;
    }


    public void checkWeekRank() {

        //当前的周五0点
        int weekStartTime = (int) (Time.fridayOfCurrentWeek(Time.nowLong()) / 1000);
        //获取上周五的0点
        weekStartTime -= 7 * 24 * 3600;

        //根据上周五的0点时刻查询排行状态
        TdEndlessWeekRank rankStatus = this.findTdEndlessWeekRankStatus(weekStartTime);
        if (rankStatus.isRankFinish()) {
            LoggerService.info("check tower defence endless week rank, already created!");
            return;
        }
        int rewardRankCount = computeRewardRankCount();
        if (rewardRankCount == 0) {
            LoggerService.info("check tower defence endless week rank, config error! rankcount=0!");
            return;
        }
        List<UserTdEndlessScore> scoreList = loadTopWeekScoreList(weekStartTime, rewardRankCount);

        for (UserTdEndlessScore score : scoreList) {
            if (score.getRank() > 0) {
                LoggerService.info("check tower defence endless week rank, user {} already has rank {}, something wrong!", score.getUserId(), score.getRank());
                return;
            }
        }


        for (int i = 0; i < scoreList.size(); ++i) {
            UserTdEndlessScore score = scoreList.get(i);
            int rank = i + 1;
            if (WorldUserManager.getInstance().isLocalUser(score.getUserId())) {
                UserTdEndlessScore scoreObject = this.findTdEndlessScore(score.getUserId(), score.getWeekStartTime());
                scoreObject.setRank(rank);
                this.storageManager.update(scoreObject);
                UserTDEndless tdEndless = this.findOrCreateTDEndless(score.getUserId());
                tdEndless.setWeekRankReward(true);
                this.update(tdEndless);
                CommonResponse.getUpdate(score.getUserId()).tdEndlessRewardRemind = true;
            } else {
                LoggerService.error("tower defence endless week rank, find not local user!user {}, rank {}", score.getUserId(), score.getRank());
            }
        }
        rankStatus.setRankFinish(true);
        rankStatus.setRankTime(Time.nowInt());
        LoggerService.debug("rankStatus weekStartTime:{}, send finish time :{}", rankStatus.getWeekStartTime(), rankStatus.getRankTime());
        this.storageManager.update(rankStatus);
    }

    private int computeRewardRankCount() {
        List<TowerDefenceWeekRankConf> confs = ConfigManager.getInstance().getTowerDefenceWeekRankConfs();
        if (confs.size() == 0) {
            return 0;
        } else {
            return confs.get(confs.size() - 1).getMaxRank();
        }
    }

    public boolean getEndlessRewardRemindStatus(long userId) {
        return this.findOrCreateTDEndless(userId).isWeekRankReward();
    }

    public RPCInfTDWeekReward.Response getEndlessTDWeekReward(UserInfo user) {
        UserTDEndless tdEndless = this.findOrCreateTDEndless(user.getId());
        RPCInfTDWeekReward.Response response = new RPCInfTDWeekReward.Response();
        response.hasReward = false;

        if (tdEndless.isWeekRankReward()) {
            int weekStartTime = (int) (Time.fridayOfCurrentWeek(Time.nowLong()) / 1000);
            weekStartTime -= 7 * 24 * 3600;
            UserTdEndlessScore score = this.findTdEndlessScore(user.getId(), weekStartTime);
            if (score != null && score.getRank() > 0) {
                List<Reward> rewards = getWeekRankRewards(score.getRank());
                if (rewards != null) {
                    response.hasReward = true;
                    response.rewards = rewards;
                    response.rank = score.getRank();
                    response.score = score.getMaxScore();
                    if (!score.isGetReward()) {
                        RewardService.getInstance().giveRewards(user, rewards);
                        LoggerService.debug("tdendless rank reward user={}, rank={}, rewards={}", user.getId(), score.getRank(), JsonUtils.toString(rewards));
                        score.setGetReward(true);
                        this.storageManager.update(score);
                    }
                }
            }
            tdEndless.setWeekRankReward(false);
            this.update(tdEndless);
        }
        CommonResponse.getUpdate(user.getId()).tdEndlessRewardRemind = false;
        return response;
    }

    private List<Reward> getWeekRankRewards(int rank) {
        List<TowerDefenceWeekRankConf> confs = ConfigManager.getInstance().getTowerDefenceWeekRankConfs();
        for (TowerDefenceWeekRankConf conf : confs) {
            if (conf.inRank(rank)) {
                return conf.getRewards();
            }
        }
        return null;
    }

    public void addEndlessShopLog(long userId, int gid, int level, int count) {
        try {
            RewardLog rewardlog = new RewardLog(gid, level, count);
            rewardlog.setLogName("endless_shop_buy");
            RequestContext.addRewardLog(userId, rewardlog);
        } catch (Exception e) {
            LoggerService.error("add endless_shop error");
        }
    }

    public void clearUserScore(List<Long> userIds){
        userIds.forEach(uid->{
            UserTDEndless userTDEndless = findOrCreateTDEndless(uid);
            if(userTDEndless!=null){
                userTDEndless.setMaxScore(1);
                this.storageManager.update(userTDEndless);
            }

            //当前的周五0点
            int weekStartTime = (int) (Time.fridayOfCurrentWeek(Time.nowLong()) / 1000);
            LoggerService.debug("Endless data get key:{}", weekStartTime);
            UserTdEndlessScore userTdEndlessScore = findTdEndlessScore(uid, weekStartTime);
            if(userTdEndlessScore!=null) {
                userTdEndlessScore.setMaxScore(1);
                userTdEndlessScore.setMaxScoreTime(Time.nowInt());
                this.storageManager.update(userTdEndlessScore);
                Ranking ranking = this.rankMap.get(weekStartTime);
                ranking.recordRanking(uid, userTdEndlessScore.getMaxScore(), -userTdEndlessScore.getMaxScoreTime());
            }else{
                LoggerService.debug("user Endless score data get not exists-uid:{}", uid);
            }

        });
    }



}
