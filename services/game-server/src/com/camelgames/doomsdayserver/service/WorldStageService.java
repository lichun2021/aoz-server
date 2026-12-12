package com.camelgames.doomsdayserver.service;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.ResultSetExtractor;

import com.camelgames.Assertion;
import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.Bootstrap;
import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.ServerEnums.WorldMissionType;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.StageInfo;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserInfoExt;
import com.camelgames.doomsdayserver.bean.UserWorldMission;
import com.camelgames.doomsdayserver.bean.WorldMissionInfo;
import com.camelgames.doomsdayserver.bean.mail.BroadcastMail;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.WorldMissionConf;
import com.camelgames.doomsdayserver.configs.WorldMissionRatioConf;
import com.camelgames.doomsdayserver.configs.WorldStageConf;
import com.camelgames.doomsdayserver.messagepack.messages.TypeCount;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCWorldStageChanged;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewWorldMission;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.schedule.ChangeAllianceTerritoryEvent;
import com.camelgames.doomsdayserver.schedule.FinishWorldMissionOfflineMsgEvent;
import com.camelgames.doomsdayserver.schedule.FinishWorldStageOfflineMsgEvent;
import com.camelgames.doomsdayserver.schedule.InitCityLevelWorldMissionEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.schedule.WorldMissionChangeProgressEvent;
import com.camelgames.doomsdayserver.schedule.WorldMissionFinishedEvent;
import com.camelgames.doomsdayserver.schedule.WorldStageBeginFinishEvent;
import com.camelgames.doomsdayserver.schedule.WorldStageForceFinishEvent;
import com.camelgames.doomsdayserver.schedule.WorldStageInitEvent;
import com.camelgames.doomsdayserver.service.activity.ActivityConfManager;
import com.camelgames.doomsdayserver.service.path.BigMapManager;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.doomsdayserver.world.WorldMessageManager;
import com.camelgames.doomsdayserver.world.WorldMission;
import com.camelgames.doomsdayserver.world.WorldMissionManager;
import com.camelgames.doomsdayserver.world.WorldStage;
import com.camelgames.doomsdayserver.world.WorldStageManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

public class WorldStageService {

    public static WorldStageService instance;

    protected GameStorageManager storageManager;

    public WorldStageService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void create(StageInfo stage) {
        this.storageManager.create(stage);
    }

    public void update(StageInfo stage) {
        this.storageManager.update(stage);
    }

    public StageInfo findStage(long id) {
        return this.storageManager.getCross(StageInfo.class, id);
    }

    public void create(WorldMissionInfo mission) {
        this.storageManager.create(mission);
    }

    public void update(WorldMissionInfo mission) {
        this.storageManager.update(mission);
    }

    public void create(UserWorldMission uwm) {
        this.storageManager.create(uwm);
    }
    
    public void update(UserWorldMission uwm) {
        this.storageManager.update(uwm);
    }
    
    public WorldMissionInfo findWorldMission(long id) {
        return this.storageManager.getCross(WorldMissionInfo.class, id);
    }
    
    public Map<Long, UserWorldMission> findOrCreateUserWorldMissions(long userId, int createTime, List<WorldMission> missionList) {
        Map<Long, UserWorldMission> allMissions = syncWorldMissionRewardedInfo(userId, createTime);
        Map<Long, UserWorldMission> result = new HashMap<>();
        for (WorldMission mission : missionList) {
            Assertion.isTrue(allMissions.containsKey(mission.getId()), RPCErrorType.ErrorDataError, "all missions don't contain missionId="+mission.getId());
            result.put(mission.getId(), allMissions.get(mission.getId()));
        }
        return result;
    }
    
    public UserWorldMission findOrCreateUserWorldMissionForTest(long userId, int gid) {
        List<UserWorldMission> entries =  this.storageManager.query(UserWorldMission.class, userId);
        for (UserWorldMission entry : entries) {
            if (entry.getMissionGid() == gid) {
                return entry;
            }
        }
        UserWorldMission userEntry = new UserWorldMission();
        userEntry.setUserId(userId);
        userEntry.setMissionGid(gid);
        userEntry.setTarget1Rewarded(false);
        userEntry.setTarget2Rewarded(false);
        userEntry.setTarget3Rewarded(false);
        userEntry.setTarget4Rewarded(false);
        userEntry.setTarget5Rewarded(false);
        create(userEntry);
        return userEntry;
    }
    
    public int getRewardStatus(long userId, int finishTime, int requredCityLevel, boolean userRewarded) {
        int userCityLevel = CityService.instance.getCityLevel(userId);
        if (finishTime == 0 || userCityLevel < requredCityLevel) {
            return GameEnums.RewardStatus.locked.id();
        }
        return userRewarded ? GameEnums.RewardStatus.received.id() : GameEnums.RewardStatus.notReceived.id();
    }
    
    private StageInfo createStage(int startTime, int stage) {
        StageInfo worldStage = new StageInfo();
        worldStage.setStageLevel(stage);
        worldStage.setStartTime(startTime);
        WorldStageConf conf = ConfigManager.getInstance().getWorldStageConf(stage);
        if (conf.getStageTimeNormal() >= 0) {
            worldStage.setBeginFinishTime(worldStage.getStartTime() + conf.getStageTimeNormal());
            worldStage.setForceFinishTime(worldStage.getStartTime() + conf.getStageTimeMax());
        } else {
            worldStage.setBeginFinishTime(0);
            worldStage.setForceFinishTime(0);
        }
        worldStage.setFinished(false);
        return worldStage;
    }

    public StageInfo createFirstStage(int serverOpenTime) {
        StageInfo stage = createStage(serverOpenTime, 0);
        this.storageManager.create(stage);
        return stage;
    }
    
    public StageInfo getStageInfoByStageLevel(int level){
        JdbcDBTool dbTool = GameStorageManager.getInstance().getDbTool();
        Integer stageId = (Integer) dbTool.getJdbcTemplate().query("select id from world_stage where stage_level=?", new Object[] { level }, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                if (rs.next()) {
                    return rs.getInt("id");
                } else {
                    return null;
                }
            }
        });
        
        if(stageId != null){
            return getStageInfo(stageId);
        }else {
            return null;
        }
    }
    
    public StageInfo getStageInfo(Integer stageId) {
        JdbcDBTool dbTool = GameStorageManager.getInstance().getDbTool();
        return dbTool.get(StageInfo.class, stageId);
    }

    public void onBootstrap() {
        JdbcDBTool dbTool = GameStorageManager.getInstance().getDbTool();
        List<StageInfo> stageList = dbTool.getList("select * from world_stage where finished = 0 order by id desc limit 0, 1", new Object[] {},
                StageInfo.class);
        StageInfo stage = null;
        if (stageList.size() > 0) {
            stage = stageList.get(0);
        } else {
            int serverOpenTime = ActivityConfManager.instance.getServerLoopOpenTime();
            if (serverOpenTime == 0) {
                ScheduleEventManager.instance.submit(new WorldStageInitEvent(1000));
            } else {
                stage = createFirstStage(serverOpenTime);
            }
        }
        if (stage != null) {
            WorldStageConf conf = ConfigManager.getInstance().getWorldStageConf(stage.getStageLevel());
            if (conf != null) {
                syncStageInfo(stage, conf);
            }
            WorldStage worldStage = WorldStageManager.getInstance().getStageWrite();
            WorldStageManager.getInstance().fillData(worldStage, stage);
            worldStage.update();
            this.onStageChange(worldStage, false);
        }
        //如果stage==null,正常流程下serverOpenTime没有设置，这个时候应该认为是服务器还没有正式开服，世界任务不需要设置
    }

    private void syncStageInfo(StageInfo stage, WorldStageConf conf) {
        boolean change = false;
        if (stage.getBeginFinishTime() == 0 && conf.getStageTimeNormal() > 0) {
            int timeNow = Time.nowInt();
            stage.setBeginFinishTime(timeNow + conf.getStageTimeNormal());
            stage.setForceFinishTime(timeNow + conf.getStageTimeMax());
            change = true;
        } else if (stage.getBeginFinishTime() > 0 && conf.getStageTimeNormal() < 0) {
            stage.setBeginFinishTime(0);
            stage.setForceFinishTime(0);
            change = true;
        }
        if (change) {
            this.update(stage);
        }
    }

    private WorldMissionRatioConf findWorldMissionRatio(int stage) {
        List<WorldMissionRatioConf> confList = ConfigManager.getInstance().getWorldMissionRatioConfMap().get(stage);
        if (confList == null || confList.size() == 0) {
            return null;
        }
        int cityLevel = confList.get(0).getCityLevel();
        int count = this.getStorageManager().getDbTool().getJdbcTemplate()
                .queryForInt("select count(*) from user_building b where b.gid=? and b.level>=?",
                        new Object[] { GlobalType.cityMajorCity.id(), cityLevel });
        if (count < confList.get(0).getMin()) {
            return confList.get(0);
        } else {
            for (WorldMissionRatioConf conf : confList) {
                if (count >= conf.getMin() && count <= conf.getMax()) {
                    return conf;
                }
            }
            return confList.get(confList.size() - 1);
        }

    }

    private void syncWorldMission(WorldStage worldStage, boolean resetMission) {
        List<WorldMissionConf> confs = new ArrayList<WorldMissionConf>();
        for (WorldMissionConf conf : ConfigManager.getInstance().getWorldMissionConfMap().values()) {
            if (conf.getTaskStage() == worldStage.getStageLevel()) {
                confs.add(conf);
            }
        }
        WorldMissionRatioConf ratioConf = null;
        for (WorldMissionConf conf : confs) {
            WorldMissionInfo missionInfo = this.findWorldMission(conf.getGid());
            if (missionInfo == null) {
                if (ratioConf == null) {
                    ratioConf = findWorldMissionRatio(worldStage.getStageLevel());
                }
                if (ratioConf == null) {
                    LoggerService.error("can not find world mission ratio info!stage=%d", worldStage.getStageLevel());
                    return;
                }

                missionInfo = new WorldMissionInfo();
                missionInfo.setGid(conf.getGid());
                missionInfo.setCurrentNum(0);
                missionInfo.setTarget1FinishTime(0);
                missionInfo.setTarget2FinishTime(0);
                missionInfo.setTarget3FinishTime(0);
                missionInfo.setTarget4FinishTime(0);
                missionInfo.setTarget5FinishTime(0);

                missionInfo.setTarget1((long) Math.ceil(ratioConf.getRatio() * conf.getTarget1()));
                missionInfo.setTarget2((long) Math.ceil(ratioConf.getRatio() * conf.getTarget2()));
                missionInfo.setTarget3((long) Math.ceil(ratioConf.getRatio() * conf.getTarget3()));
                missionInfo.setTarget4((long) Math.ceil(ratioConf.getRatio() * conf.getTarget4()));
                missionInfo.setTarget5((long) Math.ceil(ratioConf.getRatio() * conf.getTarget5()));
                missionInfo.setRewardRatio(ratioConf.getReward());
                this.create(missionInfo);
            } else if (resetMission) {
                if (ratioConf == null) {
                    ratioConf = findWorldMissionRatio(worldStage.getStageLevel());
                }
                if (ratioConf == null) {
                    LoggerService.error("can not find world mission ratio info!stage=%d", worldStage.getStageLevel());
                    return;
                }

                missionInfo.resetProgress(0);
                missionInfo.setTarget1((long) Math.ceil(ratioConf.getRatio() * conf.getTarget1()));
                missionInfo.setTarget2((long) Math.ceil(ratioConf.getRatio() * conf.getTarget2()));
                missionInfo.setTarget3((long) Math.ceil(ratioConf.getRatio() * conf.getTarget3()));
                missionInfo.setTarget4((long) Math.ceil(ratioConf.getRatio() * conf.getTarget4()));
                missionInfo.setTarget5((long) Math.ceil(ratioConf.getRatio() * conf.getTarget5()));
                missionInfo.setRewardRatio(ratioConf.getReward());
                this.update(missionInfo);
            }
            if(missionInfo.getTarget4() == 0){
                if (ratioConf == null) {
                    ratioConf = findWorldMissionRatio(worldStage.getStageLevel());
                }
                if (ratioConf == null) {
                    LoggerService.error("can not find world mission ratio info!stage=%d", worldStage.getStageLevel());
                    return;
                }

                missionInfo.setTarget4((long) Math.ceil(ratioConf.getRatio() * conf.getTarget4()));
                missionInfo.setTarget5((long) Math.ceil(ratioConf.getRatio() * conf.getTarget5()));
                missionInfo.setTarget4FinishTime(0);
                missionInfo.setTarget5FinishTime(0);

                int timeNow = Time.nowInt();
                if(missionInfo.getTarget1FinishTime() == 0){
                    missionInfo.setTarget1((long) Math.ceil(ratioConf.getRatio() * conf.getTarget1()));
                    if(missionInfo.getCurrentNum() >= missionInfo.getTarget1()){
                        missionInfo.setTarget1FinishTime(timeNow);
                    }
                }
                
                if(missionInfo.getTarget2FinishTime() == 0){
                    missionInfo.setTarget2((long) Math.ceil(ratioConf.getRatio() * conf.getTarget2()));
                    if(missionInfo.getCurrentNum() >= missionInfo.getTarget2()){
                        missionInfo.setTarget2FinishTime(timeNow);
                    }
                }
                
                if(missionInfo.getTarget3FinishTime() == 0){
                    missionInfo.setTarget3((long) Math.ceil(ratioConf.getRatio() * conf.getTarget3()));
                    if(missionInfo.getCurrentNum() >= missionInfo.getTarget3()){
                        missionInfo.setTarget3FinishTime(timeNow);
                    }
                }
                
                if(missionInfo.getTarget4FinishTime() == 0){
                    missionInfo.setTarget4((long) Math.ceil(ratioConf.getRatio() * conf.getTarget4()));
                    if(missionInfo.getCurrentNum() >= missionInfo.getTarget4()){
                        missionInfo.setTarget4FinishTime(timeNow);
                    }
                }
                
                if(missionInfo.getTarget5FinishTime() == 0){
                    missionInfo.setTarget5((long) Math.ceil(ratioConf.getRatio() * conf.getTarget5()));
                    if(missionInfo.getCurrentNum() >= missionInfo.getTarget5()){
                        missionInfo.setTarget5FinishTime(timeNow);
                    }
                }
                
                update(missionInfo);
                
            }
            if (!missionInfo.isFinished()) {
                WorldMissionType missionType = IdEnum.get(WorldMissionType.class, conf.getTaskType());
                if (missionType == WorldMissionType.cityLevel10Count || missionType == WorldMissionType.cityLevel13Count
                        || missionType == WorldMissionType.cityLevel16Count || missionType == WorldMissionType.cityLevel18Count) {
                    ScheduleEventManager.instance.submit(new InitCityLevelWorldMissionEvent(conf.getGid(), missionType));
                } else if (missionType == WorldMissionType.allianceTerritory) {
                    ScheduleEventManager.instance.submit(new ChangeAllianceTerritoryEvent(missionInfo.getId()));
                }

            }

            WorldMission mission = WorldMissionManager.getInstance().getWorldMissionWrite(missionInfo.getId());
            mission.fillData(missionInfo);
            mission.update();

        }
    }

    public void onStageChange(WorldStage worldStage, boolean resetMission) {
        if (worldStage.getBeginFinishTime() > 0) {
            ScheduleEventManager.instance.submit(new WorldStageBeginFinishEvent(worldStage.getStageLevel(), worldStage.getBeginFinishTime()));
        }
        if (worldStage.getForceFinishTime() > 0) {
            ScheduleEventManager.instance.submit(new WorldStageForceFinishEvent(worldStage.getStageLevel(), worldStage.getForceFinishTime()));
        }
        List<Long> userIds = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
        for (long userId : userIds) {
            if (!WorldUserManager.getInstance().isLocalUser(userId)) {
                continue;
            }
            ViewService.instance.fillWorldStageInfo(CommonResponse.getUpdate(userId), worldStage);
            WorldStageService.instance.checkWorldMissionCanReward(userId);
            CityService.instance.refreshUserEffects(AccountService.instance.getUserInfo(userId));
        }
        syncWorldMission(worldStage, resetMission);
        if (Bootstrap.isStarted()) {
            BigMapManager.instance.refreshMap();
        }
        
        if(worldStage.getStageLevel() > 0 && resetMission){
            sendStageChangeNotification(worldStage);
            List<Long> users = AccountService.instance.findActiveUserInSvrNew(ConstantConfig.server_id);
            ScheduleEventManager.instance.submit(new FinishWorldStageOfflineMsgEvent(0, users, worldStage.getStageLevel() + 1));
            sendFinishMail(worldStage);
        }
    }

    private void sendStageChangeNotification(WorldStage worldStage) {
        RPCWorldStageChanged.Response changeNotification = new RPCWorldStageChanged.Response();
        changeNotification.newStage = worldStage.getStageLevel();
        changeNotification.success = true;
        List<Long> localOnlineUserIds = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
        WorldMessageManager.instance.send(localOnlineUserIds, changeNotification);
        for (long userId : WorldUserManager.getInstance().getAllOnlineLocalUserIdList()) {
            UserInfoExt ext = AccountExtService.instance.findUserInfoExt(userId);
            if (ext != null) {
                ext.setLastWorldStage(worldStage.getStageLevel());
                AccountExtService.instance.update(ext);
            }
        }
    }

    public Map<Integer, Integer> getWorldStageEffect() {
        WorldStage worldStage = WorldStageManager.getInstance().getStageRead();
        WorldStageConf conf = ConfigManager.getInstance().getWorldStageConf(worldStage.getStageLevel());
        if (conf != null) {
            return conf.getEffectMap();
        } else {
            return new HashMap<Integer, Integer>();
        }
    }

    public void clearOldStageTask(int stageLevel) {
        //TODO: 需要实现
    }

    public void openNewStageTask(int stageLevel) {
        //TODO: 需要实现
    }

    private boolean hasNextStage(WorldStage worldStage) {
        int nextStage = worldStage.getStageLevel() + 1;
        WorldStageConf nextconf = ConfigManager.getInstance().getWorldStageConf(nextStage);
        return nextconf != null;
    }
    
    private void finishAndOpenNextStage(WorldStage worldStage) {
        int nextStage = worldStage.getStageLevel() + 1;
        if (hasNextStage(worldStage)) {
            int nowTime = Time.nowInt();
            StageInfo oldStage = this.findStage(worldStage.getStageId());
            oldStage.setActualFinishTime(nowTime);
            oldStage.setFinished(true);
            sendMissionRewardWhenStageFinished(worldStage);
            this.update(oldStage);
            StageInfo newStage = createStage(nowTime, nextStage);
            this.storageManager.create(newStage);
            WorldStageManager.getInstance().fillData(worldStage, newStage);
            worldStage.update();
        } else {
            LoggerService.error("can not find next stage conf! nextstage level={}", nextStage);
        }
    }

    public void forceFinishStage(int stageLevel, int forceFinishTime) {
        WorldStage worldStage = WorldStageManager.getInstance().getStageWrite();
        if (worldStage.getStageLevel() != stageLevel || worldStage.getForceFinishTime() > forceFinishTime || worldStage.getForceFinishTime() == 0) {
            LoggerService.debug("wrong force finish stage data! current stage={} input stage={}", worldStage.getStageId(), stageLevel);
            return;
        }
        if (hasNextStage(worldStage)) {
            finishAndOpenNextStage(worldStage);
            onStageChange(worldStage, true);
//            sendForceFinishMail(worldStage);
        }
    }

    public void beginFinishStage(int stageLevel, int beginFinishTime) {
        WorldStage worldStage = WorldStageManager.getInstance().getStageWrite();
        if (worldStage.getStageLevel() != stageLevel || worldStage.getBeginFinishTime() > beginFinishTime || worldStage.getBeginFinishTime() == 0) {
            LoggerService.debug("wrong begin finish stage data! current stage={} input stage={} "
                    + " worldStage.getBeginFinishTime() = {} beginFinishTime = {}", worldStage.getStageId(), stageLevel,worldStage.getBeginFinishTime(),beginFinishTime);
            return;
        }
        if (hasNextStage(worldStage)) {
            List<WorldMission> missions = this.getUnfinishWorldMissions(worldStage);
            if (missions.size() == 0) {
                finishAndOpenNextStage(worldStage);
                onStageChange(worldStage, true);
//                sendFinishMail(worldStage);
            } else {
                //更新一下数据，强制到下一个阶段的倒计时
                List<Long> userIds = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
                for (long userId : userIds) {
                    ViewService.instance.fillWorldStageInfo(CommonResponse.getUpdate(userId), worldStage);
                }
            }
        }
    }

    /**
     * 
     * @param worldStage
     * @param onlyUnfinished：是否只返回未完成的任务
     * @return
     */
    private List<WorldMission> getWorldMissions(WorldStage worldStage, boolean onlyUnfinished) {
        List<WorldMissionConf> confs = new ArrayList<WorldMissionConf>();
        for (WorldMissionConf conf : ConfigManager.getInstance().getWorldMissionConfMap().values()) {
            if (conf.getTaskStage() == worldStage.getStageLevel()) {
                confs.add(conf);
            }
        }
        List<WorldMission> missions = new ArrayList<WorldMission>();
        for (WorldMissionConf conf : confs) {
            WorldMission mission = WorldMissionManager.getInstance().getWorldMissionRead(conf.getGid());
            if (mission != null) {
                if (!onlyUnfinished || !mission.isFinished()) {
                    missions.add(mission);
                }
            }
        }
        return missions;
    }

    public List<WorldMission> getAllWorldMissions(WorldStage worldStage) {
        return getWorldMissions(worldStage, false);
    }

    public Map<Long, WorldMission> getAllWorldMissionsMap(WorldStage worldStage) {
        Map<Long, WorldMission> result = new HashMap<>();
        List<WorldMission> worldMissions = getAllWorldMissions(worldStage);
        for (WorldMission worldMission : worldMissions) {
            result.put(worldMission.getId(), worldMission);
        }
        return result;
    }
    
    public List<WorldMission> getUnfinishWorldMissions(WorldStage worldStage) {
        return getWorldMissions(worldStage, true);
    }
    
    public List<WorldMission> getUnfinishTerritoryMissions() {
        WorldStage stage = WorldStageManager.getInstance().getStageRead();
        List<WorldMission> result = new ArrayList<WorldMission>();
        for (WorldMission mission : getUnfinishWorldMissions(stage)) {
            if (mission.getMissionType() == WorldMissionType.allianceTerritory.id()) {
                result.add(mission);
            }
        }
        return result;
    }

    private void recordCityLevelChange(WorldMissionType type, int oldLevel, int newLevel) {
        int addValue = 0;
        if (oldLevel < type.getLevel() && newLevel >= type.getLevel()) {
            addValue = 1;
        } else if (oldLevel >= type.getLevel() && newLevel < type.getLevel()) {
            addValue = -1; //这个只能在测试api情况下才会出现
        }
        if (addValue != 0) {
            for (WorldMission mission : getUnfinishWorldMissions(WorldStageManager.getInstance().getStageRead())) {
                if (mission.getMissionType() == type.id()) {
                    recordMissionAddValue(mission, addValue);
                }
            }
        }
    }
    
    /**
     * 记录全服杀僵尸数量
     * @param type
     * @param oldValue
     * @param newValue
     */
    public void recordZombieKillChange(WorldMissionType type,int level, int addValue){
        if (addValue != 0) {
            for (WorldMission mission : getUnfinishWorldMissions(WorldStageManager.getInstance().getStageRead())) {
                if (mission.getMissionType() == type.id() && level + 1 >= type.getLevel()) {
                    recordMissionAddValue(mission, addValue);
                }
            }
        }
    }
    
    /**
     * 记录全服采集资源
     * @param type
     * @param oldValue
     * @param newValue
     */
    public void recordFarmResource(WorldMissionType type,int addValue){
        if (addValue != 0) {
            for (WorldMission mission : getUnfinishWorldMissions(WorldStageManager.getInstance().getStageRead())) {
                if (mission.getMissionType() == type.id()) {
                    recordMissionAddValue(mission, addValue);
                }
            }
        }
    }
    
    /**
     * 记录全服完成阶段任务玩家数
     * @param type
     * @param oldValue
     * @param newValue
     */
    public void recordCompleteStageTask(WorldMissionType type, int addValue){
        if (addValue != 0) {
            for (WorldMission mission : getUnfinishWorldMissions(WorldStageManager.getInstance().getStageRead())) {
                if (mission.getMissionType() == type.id()) {
                    recordMissionAddValue(mission, addValue);
                }
            }
        }
    }
    
    /**
     * 记录全服营救难民数量
     * @param type
     * @param oldValue
     * @param newValue
     */
    public void recordRefugeeRescueChange(WorldMissionType type, int addValue){
        if (addValue != 0) {
            for (WorldMission mission : getUnfinishWorldMissions(WorldStageManager.getInstance().getStageRead())) {
                if (mission.getMissionType() == type.id()) {
                    recordMissionAddValue(mission, addValue);
                }
            }
        }
    }
    
    
    /**
     * 记录招募士兵数量
     * @param type
     * @param oldValue
     * @param newValue
     */
    public void recordRecruitSoliderChange(WorldMissionType type, int addValue){
        if (addValue != 0) {
            for (WorldMission mission : getUnfinishWorldMissions(WorldStageManager.getInstance().getStageRead())) {
                if (mission.getMissionType() == type.id()) {
                    recordMissionAddValue(mission, addValue);
                }
            }
        }
    }
    

    public void recordCityLevelChange(int oldLevel, int newLevel) {
        recordCityLevelChange(WorldMissionType.cityLevel10Count, oldLevel, newLevel);
        recordCityLevelChange(WorldMissionType.cityLevel13Count, oldLevel, newLevel);
        recordCityLevelChange(WorldMissionType.cityLevel16Count, oldLevel, newLevel);
        recordCityLevelChange(WorldMissionType.cityLevel18Count, oldLevel, newLevel);
    }

    public void recordMissionAddValue(WorldMission mission, long addValue) {
        ScheduleEventManager.instance.submit(new WorldMissionChangeProgressEvent(mission.getId(), addValue, true));
    }

    public void changeWorldMission(long id, long value, boolean addValue) {
        WorldMission mission = WorldMissionManager.getInstance().getWorldMissionWrite(id);
        if (mission == null) {
            LoggerService.error("can not find world mission ! id=" + id);
            return;
        }
        WorldMissionInfo info = WorldStageService.instance.findWorldMission(id);
        if (info == null) {
            LoggerService.error("can not find world mission ! id=" + id);
        } else {
            LoggerService.debug("changeWorldMission before change, world mission id={}, old value={}", id, info.getCurrentNum());
            if (addValue) {
                info.setCurrentNum(info.getCurrentNum() + value);
            } else {
                info.setCurrentNum(value);
            }
            int timeNow = Time.nowInt();
            if (info.getCurrentNum() >= info.getTarget1() && info.getTarget1FinishTime() == 0) {
                info.setTarget1FinishTime(timeNow);
                List<Long> users = AccountService.instance.findActiveUserInSvrNew(ConstantConfig.server_id);
                ScheduleEventManager.instance.submit(new FinishWorldMissionOfflineMsgEvent(0, users, info.getGid(), 1));
                for (long userId : WorldUserManager.getInstance().getAllOnlineLocalUserIdList()) {
                    WorldStageService.instance.checkWorldMissionCanReward(userId);
                }
            }

            if (info.getCurrentNum() >= info.getTarget2() && info.getTarget2FinishTime() == 0) {
                info.setTarget2FinishTime(timeNow);
                List<Long> users = AccountService.instance.findActiveUserInSvrNew(ConstantConfig.server_id);
                ScheduleEventManager.instance.submit(new FinishWorldMissionOfflineMsgEvent(0, users, info.getGid(), 2));
                for (long userId : WorldUserManager.getInstance().getAllOnlineLocalUserIdList()) {
                    WorldStageService.instance.checkWorldMissionCanReward(userId);
                }
            }

            if (info.getCurrentNum() >= info.getTarget3() && info.getTarget3FinishTime() == 0) {
                info.setTarget3FinishTime(timeNow);
                List<Long> users = AccountService.instance.findActiveUserInSvrNew(ConstantConfig.server_id);
                ScheduleEventManager.instance.submit(new FinishWorldMissionOfflineMsgEvent(0, users, info.getGid(), 3));
                for (long userId : WorldUserManager.getInstance().getAllOnlineLocalUserIdList()) {
                    WorldStageService.instance.checkWorldMissionCanReward(userId);
                }
            }
            
            if (info.getCurrentNum() >= info.getTarget4() && info.getTarget4FinishTime() == 0) {
                info.setTarget4FinishTime(timeNow);
                List<Long> users = AccountService.instance.findActiveUserInSvrNew(ConstantConfig.server_id);
                ScheduleEventManager.instance.submit(new FinishWorldMissionOfflineMsgEvent(0, users, info.getGid(), 4));
                for (long userId : WorldUserManager.getInstance().getAllOnlineLocalUserIdList()) {
                    WorldStageService.instance.checkWorldMissionCanReward(userId);
                }
            }
            
            if (info.getCurrentNum() >= info.getTarget5() && info.getTarget5FinishTime() == 0) {
                info.setTarget5FinishTime(timeNow);
                WorldStageService.instance.update(info);
                mission.fillData(info);
                mission.update();
                WorldStage worldStage = WorldStageManager.getInstance().getStageRead();
                List<WorldMission> unfinished = getUnfinishWorldMissions(worldStage);
                if (unfinished.isEmpty()) {
                    ScheduleEventManager.instance.submit(new WorldStageBeginFinishEvent(worldStage.getStageLevel(), timeNow));
                    return;
                }
                List<Long> users = AccountService.instance.findActiveUserInSvrNew(ConstantConfig.server_id);
                ScheduleEventManager.instance.submit(new FinishWorldMissionOfflineMsgEvent(0, users, info.getGid(), 5));
                for (long userId : WorldUserManager.getInstance().getAllOnlineLocalUserIdList()) {
                    WorldStageService.instance.checkWorldMissionCanReward(userId);
                }
            }

            WorldStageService.instance.update(info);
            mission.fillData(info);
            mission.update();
            LoggerService.debug("changeWorldMission after change, world mission id={}, old value={}", id, info.getCurrentNum());
        }
    }
    
    public void sendMissionRewardWhenStageFinished(WorldStage oldStage) {
        List<WorldMission> allMissions = getAllWorldMissions(oldStage);
        for (WorldMission mission : allMissions) {
            WorldMissionInfo info = WorldStageService.instance.findWorldMission(mission.getId());
            if (info == null) {
                LoggerService.error("sendMissionRewardWhenStageFinished mission gid="+mission.getId()+" info == null");
                return;
            }
            ScheduleEventManager.instance.submit(new WorldMissionFinishedEvent(mission.getId(), info.getRewardRatio()));
        }
    }

    public void sendWorldMissionReward(int gid, int index, float rewardRatio) {
        WorldMissionConf conf = ConfigManager.getInstance().getWorldMissionConfMap().get(gid);
        if (conf == null) {
            LoggerService.error("send world mission reward error! can not find mission conf! gid={}", gid);
            return;
        }
        double target;
        List<Reward> rewards;
        switch (index) {
        case 1:
            target = conf.getTarget1();
            rewards = RewardUtil.multiRewards(conf.getReward1(), rewardRatio);
            break;
        case 2:
            target = conf.getTarget2();
            rewards = RewardUtil.multiRewards(conf.getReward2(), rewardRatio);
            break;
        case 3:
            target = conf.getTarget3();
            rewards = RewardUtil.multiRewards(conf.getReward3(), rewardRatio);
            break;
        case 4:
            target = conf.getTarget4();
            rewards = RewardUtil.multiRewards(conf.getReward4(), rewardRatio);
            break;
        case 5:
            target = conf.getTarget5();
            rewards = RewardUtil.multiRewards(conf.getReward5(), rewardRatio);
            break;
        default:
            LoggerService.error("send world mission reward error! index error! index={}", index);
            return;
        }

        List<TypeCount> rewardConditions = conf.getRewardConditions();
        TypeCount typeCount= rewardConditions.get(index -1);
        Assertion.isTrue(typeCount.type == 1, "only support reward user type 1!");

        int rewardCityLevel = typeCount.count - 1;
        
        createWorldMissionBroadcastMail(gid, index, rewardCityLevel, target, rewards);
        LoggerService.debug("create world mission reward broadcast mail!gid={} index={} rewardRatio={} reward={}", gid, index, rewardRatio,
                RewardUtil.convertListToStr(rewards));
    }
    
    private void createWorldMissionBroadcastMail(int gid, int index, int cityLevel, double target, List<Reward> rewards) {
        BroadcastMail broadcast = new BroadcastMail();
        broadcast.setSendTime(Time.nowInt());
        broadcast.setStart(Time.nowInt());
        broadcast.setEnd(Time.nowInt() + 7 * 24 * 3600);
        broadcast.setMailType(MailType.WorldMissionFinishedWithReward);
        Map<String, String> extData = new HashMap<String, String>();
        extData.put("gid", new Integer(gid).toString());
        extData.put("index", new Integer(index).toString());
        extData.put("city_level", new Integer(cityLevel).toString());
        extData.put("target", new Double(target).toString());
        extData.put("rewards", RewardUtil.convertListToStr(rewards));
        broadcast.setExtData(extData);
        MailService.instance.create(broadcast);
    }
    
    public void processWorldMissionBroadcastMail(UserInfo user, Map<String, String> extData) {
        int gid = Integer.parseInt(extData.get("gid"));
        int index = Integer.parseInt(extData.get("index"));
        int cityLevel = Integer.parseInt(extData.get("city_level"));
        double target = extData.containsKey("target") ? Double.parseDouble(extData.get("target")) : 0;
        List<Reward> rewards = RewardUtil.from(extData.get("rewards"));
        int userCityLevel = CityService.instance.getCityLevel(user.getId());
        Map<Long, UserWorldMission> entries = WorldStageService.instance.syncWorldMissionRewardedInfo(user.getId(), user.getCreateTime());
        Assertion.isTrue(entries.containsKey((long)gid), RPCErrorType.ErrorDataError, "world missions do not contain gid="+gid);
        UserWorldMission userEntry = entries.get((long)gid);
        if (userCityLevel >= cityLevel) {
            switch (index) {
            case 1:
                if (!userEntry.getTarget1Rewarded()) {
                    Mails.sendWorldMissionMailWithReward(user.getId(), gid, index, target, rewards);
                    userEntry.setTarget1Rewarded(true);
                    update(userEntry);
                }
                break;
            case 2:
                if (!userEntry.getTarget2Rewarded()) {
                    Mails.sendWorldMissionMailWithReward(user.getId(), gid, index, target, rewards);
                    userEntry.setTarget2Rewarded(true);
                    update(userEntry);
                }
                break;
            case 3:
                if (!userEntry.getTarget3Rewarded()) {
                    Mails.sendWorldMissionMailWithReward(user.getId(), gid, index, target, rewards);
                    userEntry.setTarget3Rewarded(true);
                    update(userEntry);
                }
                break;
            case 4:
                if (!userEntry.getTarget4Rewarded()) {
                    Mails.sendWorldMissionMailWithReward(user.getId(), gid, index, target, rewards);
                    userEntry.setTarget4Rewarded(true);
                    update(userEntry);
                }
                break;
            case 5:
                if (!userEntry.getTarget5Rewarded()) {
                    Mails.sendWorldMissionMailWithReward(user.getId(), gid, index, target, rewards);
                    userEntry.setTarget5Rewarded(true);
                    update(userEntry);
                }
                break;
            default:
                LoggerService.error("can not find world mission gid {} index {}", gid, index);
                break;
            }
        } else {
            Mails.sendWorldMissionMailWithoutReward(user.getId(), gid, index, target);
            switch (index) {
            case 1:
                if (!userEntry.getTarget1Rewarded()) {
                    userEntry.setTarget1Rewarded(true);
                    update(userEntry);
                }
                break;
            case 2:
                if (!userEntry.getTarget2Rewarded()) {
                    userEntry.setTarget2Rewarded(true);
                    update(userEntry);
                }
                break;
            case 3:
                if (!userEntry.getTarget3Rewarded()) {
                    userEntry.setTarget3Rewarded(true);
                    update(userEntry);
                }
                break;
            case 4:
                if (!userEntry.getTarget4Rewarded()) {
                    userEntry.setTarget4Rewarded(true);
                    update(userEntry);
                }
                break;
            case 5:
                if (!userEntry.getTarget5Rewarded()) {
                    userEntry.setTarget5Rewarded(true);
                    update(userEntry);
                }
                break;
            default:
                LoggerService.error("can not find world mission gid {} index {}", gid, index);
                break;
            }
        }
    }

    private void sendFinishMail(WorldStage worldStage) {
        BroadcastMail broadcast = new BroadcastMail();
        broadcast.setSendTime(Time.nowInt());
        broadcast.setStart(Time.nowInt());
        broadcast.setEnd(Time.nowInt() + 7 * 24 * 3600);
        broadcast.setMailType(MailType.WorldStageFinish);
        Map<String, String> extData = new HashMap<String, String>();
        extData.put("stage_level", new Integer(worldStage.getStageLevel()).toString());
        broadcast.setExtData(extData);
        MailService.instance.create(broadcast);
    }

    public void processWorldStageFinishBroadcastMail(UserInfo user, Map<String, String> extData) {
        int stageLevel = Integer.parseInt(extData.get("stage_level"));
        Mails.sendWorldStageFinish(user.getId(), stageLevel);
    }


    //    private void sendForceFinishMail(WorldStage worldStage) {
    //        List<Long> userIds = AccountService.instance.findActiveUserInSvrNew(ConstantConfig.server_id);
    //        for (long userId : userIds) {
    //            Mails.sendWorldStageForceFinish(userId, worldStage.getStageLevel());
    //        }
    //    }

    
 // 2021.11.11新增功能 ，每个玩家可以主动领取世界任务的各阶段奖励
    public Map<Long, UserWorldMission> syncWorldMissionRewardedInfo(long userId, int createTime) {
        List<UserWorldMission> entries =  this.storageManager.query(UserWorldMission.class, userId);
        Map<Long, UserWorldMission> gidMap = new HashMap<>();
        for (UserWorldMission entry : entries) {
            gidMap.put(entry.getMissionGid(), entry);
        }
        for (WorldMissionConf conf : ConfigManager.getInstance().getWorldMissionConfMap().values()) {
            if (!gidMap.containsKey((long)conf.getGid())) {
                WorldMissionInfo missionInfo = findWorldMission(conf.getGid());
                if (missionInfo == null) {
                    continue;
                }
                int newLogicTime = SystemConfigService.instance.getWorldMissionNewLogicTimestamp();
                UserWorldMission userEntry = new UserWorldMission();
                userEntry.setUserId(userId);
                userEntry.setMissionGid(conf.getGid());
                userEntry.setTarget1Rewarded(initIsRewarded(missionInfo.getTarget1FinishTime(), newLogicTime, createTime));
                userEntry.setTarget2Rewarded(initIsRewarded(missionInfo.getTarget2FinishTime(), newLogicTime, createTime));
                userEntry.setTarget3Rewarded(initIsRewarded(missionInfo.getTarget3FinishTime(), newLogicTime, createTime));
                userEntry.setTarget4Rewarded(initIsRewarded(missionInfo.getTarget4FinishTime(), newLogicTime, createTime));
                userEntry.setTarget5Rewarded(initIsRewarded(missionInfo.getTarget5FinishTime(), newLogicTime, createTime));
                create(userEntry);
                gidMap.put((long)conf.getGid(), userEntry);
            }
        }
        return gidMap;
    }
    
    public List<UserWorldMission> getUserWorldMissionInfos(long userId) {
        List<UserWorldMission> entries =  this.storageManager.query(UserWorldMission.class, userId);
        return entries;
    }
    
    private boolean initIsRewarded(int missionFinishTime, int newLogicTime, int userCreateTime) {
        if (missionFinishTime == 0)
            return false;
        if (userCreateTime < newLogicTime)
            return true;
        return false; // 允许新建的号，领当前阶段已完成的任务奖励
    }
    
    public void checkWorldMissionCanReward(long userId) {
        WorldStage worldStage = WorldStageManager.getInstance().getStageRead();
        WorldUser worldUser = WorldUserManager.getInstance().getUserRead(userId);
        if(worldUser == null) {
        	LoggerService.debug("checkWorldMissionCanReward user is null userId:{}",userId);
        	return;
        }
        List<ViewWorldMission> missionViews = getWorldMissionView(worldUser, worldStage);
        for (ViewWorldMission missionView : missionViews) {
            if (missionView.status1 == GameEnums.RewardStatus.notReceived.id() ||
                missionView.status2 == GameEnums.RewardStatus.notReceived.id() ||
                missionView.status3 == GameEnums.RewardStatus.notReceived.id() ||
                missionView.status4 == GameEnums.RewardStatus.notReceived.id() ||
                missionView.status5 == GameEnums.RewardStatus.notReceived.id() ) {
                CommonResponse.getUpdate(worldUser.getId()).worldMissionCanReward = true;
                return;
            }
        }
        CommonResponse.getUpdate(worldUser.getId()).worldMissionCanReward = false;
    }
    
    public List<ViewWorldMission> getWorldMissionView(WorldUser worldUser, WorldStage worldStage) {
        List<ViewWorldMission> list = Lists.newArrayList();
        List<WorldMission> missionList = WorldStageService.instance.getAllWorldMissions(worldStage);
        Map<Long, UserWorldMission> userWorldMissions = WorldStageService.instance.findOrCreateUserWorldMissions(worldUser.getId(), worldUser.getCreateTime(), missionList);
        
        for (WorldMission mission : missionList) {
            ViewWorldMission view = new ViewWorldMission();
            view.gid = (int) mission.getId();
            view.currentNum = mission.getCurrentNum();
            UserWorldMission userWorldMission = userWorldMissions.get(mission.getId());
            Assertion.notNull(userWorldMission, RPCErrorType.ErrorDataError, "user {} world mission gid {} return null", worldUser.getId(), mission.getId());
            WorldMissionConf missionConf = ConfigManager.getInstance().getWorldMissionConfMap().get(view.gid);
            List<TypeCount> rewardConditions = missionConf.getRewardConditions();
            
            TypeCount typeCount1 = rewardConditions.get(0);
            Assertion.isTrue(typeCount1.type == 1, "only support reward user type 1!");
            int rewardCityLevel1 = typeCount1.count - 1;
            view.target1 = mission.getTarget1();
            view.status1 = WorldStageService.instance.getRewardStatus(worldUser.getId(), mission.getTarget1FinishTime(), rewardCityLevel1, userWorldMission.getTarget1Rewarded());
            view.reward1 = RewardUtil.multiRewards(missionConf.getReward1(), mission.getRewardRatio());

            TypeCount typeCount2 = rewardConditions.get(1);
            Assertion.isTrue(typeCount2.type == 1, "only support reward user type 1!");
            int rewardCityLevel2 = typeCount2.count - 1;
            view.target2 = mission.getTarget2();
            view.status2 = WorldStageService.instance.getRewardStatus(worldUser.getId(), mission.getTarget2FinishTime(), rewardCityLevel2, userWorldMission.getTarget2Rewarded());
            view.reward2 = RewardUtil.multiRewards(missionConf.getReward2(), mission.getRewardRatio());

            TypeCount typeCount3 = rewardConditions.get(2);
            Assertion.isTrue(typeCount3.type == 1, "only support reward user type 1!");
            int rewardCityLevel3 = typeCount3.count - 1;
            view.target3 = mission.getTarget3();
            view.status3 = WorldStageService.instance.getRewardStatus(worldUser.getId(), mission.getTarget3FinishTime(), rewardCityLevel3, userWorldMission.getTarget3Rewarded());
            view.reward3 = RewardUtil.multiRewards(missionConf.getReward3(), mission.getRewardRatio());
            
            TypeCount typeCount4 = rewardConditions.get(3);
            Assertion.isTrue(typeCount4.type == 1, "only support reward user type 1!");
            int rewardCityLevel4 = typeCount4.count - 1;
            view.target4 = mission.getTarget4();
            view.status4 = WorldStageService.instance.getRewardStatus(worldUser.getId(), mission.getTarget4FinishTime(), rewardCityLevel4, userWorldMission.getTarget4Rewarded());
            view.reward4 = RewardUtil.multiRewards(missionConf.getReward4(), mission.getRewardRatio());
            
            TypeCount typeCount5 = rewardConditions.get(4);
            Assertion.isTrue(typeCount5.type == 1, "only support reward user type 1!");
            int rewardCityLevel5 = typeCount5.count - 1;
            view.target5 = mission.getTarget5();
            view.status5 = WorldStageService.instance.getRewardStatus(worldUser.getId(), mission.getTarget5FinishTime(), rewardCityLevel5, userWorldMission.getTarget5Rewarded());
            view.reward5 = RewardUtil.multiRewards(missionConf.getReward5(), mission.getRewardRatio());

            list.add(view);
        }
        return list;
    }
    
    public void processLogin(UserInfo user) {
        WorldStage worldStage = WorldStageManager.getInstance().getStageRead();
        UserInfoExt ext = AccountExtService.instance.findUserInfoExt(user.getId());
        syncWorldMissionRewardedInfo(user.getId(), user.getCreateTime());
        checkWorldMissionCanReward(user.getId());
        if (ext.getLastWorldStage() != worldStage.getStageLevel()) {
            RPCWorldStageChanged.Response changeNotification = new RPCWorldStageChanged.Response();
            changeNotification.newStage = worldStage.getStageLevel();
            changeNotification.success = true;
            WorldMessageManager.instance.send(user.getId(), changeNotification);
            ext.setLastWorldStage(worldStage.getStageLevel());
            AccountExtService.instance.update(ext);
        }
    }
}