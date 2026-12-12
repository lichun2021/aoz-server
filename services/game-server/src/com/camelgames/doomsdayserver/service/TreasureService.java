package com.camelgames.doomsdayserver.service;

import java.util.List;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameEnums.MarchType;
import com.camelgames.doomsdayserver.ServerEnums.MarchTimeType;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.TreasureNodeInfo;
import com.camelgames.doomsdayserver.bean.TroopInfo;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.FarmPointConfManager;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.FarmPointConf.FarmPointLevelConf;
import com.camelgames.doomsdayserver.schedule.RefreshTreasureNodeEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.service.battle.BattleService;
import com.camelgames.doomsdayserver.world.AllianceBattleManager;
import com.camelgames.doomsdayserver.world.MapNode;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.doomsdayserver.world.TreasureNode;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

public class TreasureService {

    public static TreasureService instance;
    protected GameStorageManager storageManager;

    public TreasureService() {
        instance = this;
    }

    public void create(TreasureNodeInfo info) {
        storageManager.create(info);
    }

    public void delete(TreasureNodeInfo info) {
        storageManager.delete(info);
    }

    public void update(TreasureNodeInfo info) {
        storageManager.update(info);
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public TreasureNodeInfo findByInfoId(long infoId) {
        return this.storageManager.get(TreasureNodeInfo.class, infoId);
    }

    public TreasureNodeInfo findByNodeId(long nodeId) {
        List<TreasureNodeInfo> list = storageManager.query(TreasureNodeInfo.class, nodeId);
        if (list.size() == 0) {
            return null;
        } else {
            return list.get(0);
        }
    }

    public List<Long> findAllNodes() {
        return this.storageManager.getMysqlStorageProvider().getDbTool().getJdbcTemplate().queryForList("select node_id from " + TreasureNodeInfo.EntryTableName, Long.class);
    }

    public List<Long> findAllNodesByAllianceId(long allianceId) {
        return this.storageManager.getMysqlStorageProvider().getDbTool().getJdbcTemplate().queryForList("select node_id from " + TreasureNodeInfo.EntryTableName + " where alliance_id=" + allianceId,
                Long.class);
    }

    public TreasureNodeInfo createTreasuerNode(long nodeId, int gid, int level, long summonUserId, long summonAllianceId, int farmedResource) {
        TreasureNodeInfo info = new TreasureNodeInfo();
        info.setAllianceId(summonAllianceId);
        info.setSummonUser(summonUserId);
        info.setGid(gid);
        info.setFarmedResource(farmedResource);
        info.setLevel(level);
        info.setNodeId(nodeId);
        this.create(info);
        return info;
    }

    public void updateTreasureNode(TreasureNode node, int farmedResource) {
        TreasureNodeInfo info = this.findByInfoId(node.getInfoId());
        if (info == null) {
            info = createTreasuerNode(node.getId(), node.getGid(), node.getLevel(), node.getSummonUser(), node.getAllianceId(), farmedResource);
        } else {
            info.setFarmedResource(farmedResource);
            this.update(info);
        }
        node = (TreasureNode) MapNodeManager.getInstance().getMapNodeWrite(node.getId());
        node.isNeedSync();
        node.update();
    }

    public void deleteTreasureNode(long nodeId) {
        MapNode treasureNode = MapNodeManager.getInstance().getMapNodeWrite(nodeId);
        if (treasureNode.isTreasureNode()) {
            TreasureNode node = (TreasureNode) treasureNode;
            TreasureNodeInfo info = this.findByInfoId(node.getInfoId());
            if (info != null) {
                this.delete(info);
            }
            node.needSync();
            node.delete();
            for (TroopInfo troop : TroopService.instance.getMarchingTroopList(node.getId())) {
                LoggerService.debug("remove AllianceBattleManager troop:{},userId:{}", troop.getId(), troop.getUserId());
                AllianceBattleManager.getInstance().refreshOnRemoveAttackingTroop(troop);
            }
            for (TroopInfo troopInfo : TroopService.instance.getDefendTroopList(node.getId())) {
                finishFarm(troopInfo, MarchTimeType.Calc);
            }
        }
    }

    public void checkJoinAlliTimeLimit(long userId) {
        Assertion.isTrue(AllianceService.instance.getJoinAllianceTime(userId) + GlobalConf.instance.getTreasureMineJoinAlliTime() <= Time.nowInt(), RPCErrorType.ErrorAlliTreasureLimit3,
                "user %d join alliance time limit", userId);
    }

    public void checkTreasureNodeCount(long allianceId) {
        AllianceInfo alliance = AllianceService.instance.getAllianceInfo(allianceId);
        Assertion.notNull(alliance, RPCErrorType.ErrorDataError, "alliance %d is null", allianceId);
        if (Time.isSameDay(Time.nowLong(), alliance.getTreasureUseTime() * Time.Second)) {
            Assertion.isTrue(alliance.getTreasureUseCount() < GlobalConf.instance.getTreasureMineTimesPerDay(), RPCErrorType.ErrorAlliTreasureDailyCountLimit, "alliance %d max summon times",
                    allianceId);
        } else {
            alliance.setTreasureUseCount(0);
        }
        alliance.setTreasureUseCount(alliance.getTreasureUseCount() + 1);
        alliance.setTreasureUseTime(Time.nowInt());
        AllianceService.instance.update(alliance);
    }

    public void startFarm(TroopInfo troopInfo) {
        TreasureNode node = (TreasureNode) MapNodeManager.getInstance().getMapNodeRead(troopInfo.getToNodeId());
        Assertion.isFalse(BattleService.instance.isEnemy(troopInfo, node), RPCErrorType.ErrorDataError, "user %d treasure node %d is enemy", troopInfo.getUserId(), troopInfo.getToNodeId());
        UserInfo user = AccountService.instance.getUserInfo(troopInfo.getUserId());
        Assertion.isTrue(node.getAllianceId() == user.getAllianceId(), RPCErrorType.ErrorDataError, "user %d alliance %d treasure node %d is enemy, cannot farm", user.getId(), user.getAllianceId(),
                node.getId());
        if (!node.getDefendTroops().containsKey(troopInfo.getId())) {
            checkTreasureNode(user, node, troopInfo);
        }
        TreasureNodeInfo nodeInfo = this.findByInfoId(node.getInfoId());
        troopInfo.setResourceload(TroopService.instance.getTroopLoad(troopInfo));
        if (troopInfo.getRefreshFarmTime() > 0) {// 己经开始采集了
            addFarmedResource(troopInfo, node);
        }

        float speed = getFarmSpeed(node);
        troopInfo.setRefreshFarmTime(Time.nowLong());
        troopInfo.setFarmSpeed(speed);
        int load = FarmPointConfManager.getInstance().getResourceLoad(node.getResourceType().id(), getLeftResource(node));
        int resLoad = Math.min(load, troopInfo.getResourceLoadLeft()) / FarmPointConfManager.getInstance().getResourceLoadRate(nodeInfo.getResourceType());
        int needTime = (int) ((Math.ceil((resLoad + 1) / speed) + 5) * Time.Second);
        troopInfo.setMarchType(MarchType.treasure);
        troopInfo.setEndFarmTime(troopInfo.getRefreshFarmTime() + needTime);
        TroopService.instance.update(troopInfo);
        TroopService.instance.addDefencingTroopInNode(troopInfo);
        refresh(node.getId());
    }

    public void addFarmedResource(TroopInfo troopInfo, TreasureNode node) {
        int farmRes = (int) (troopInfo.getFarmSpeed() * ((Time.nowLong() - troopInfo.getRefreshFarmTime()) / 1000f));
        if (farmRes > 0) {
            int loadRate = FarmPointConfManager.getInstance().getResourceLoadRate(node.getResourceType().id());
            int load = loadRate * farmRes;
            farmRes = Math.max(0, Math.min(troopInfo.getResourceLoadLeft(), load)) / loadRate;
            TreasureNodeInfo nodeInfo = this.findByInfoId(node.getInfoId());
            farmRes = nodeInfo.farmResource(farmRes);
            this.update(nodeInfo);
            int resourceGid = node.getResourceType().getId();
            int resourceCount = troopInfo.getResource(resourceGid);
            troopInfo.setRefreshFarmTime(Time.nowLong());
            troopInfo.setResource(resourceGid, resourceCount + farmRes);
            TroopService.instance.update(troopInfo);
        }
    }

    public int getLeftResource(TreasureNode node) {
        int farmed = 0;
        for (TroopInfo troopInfo : TroopService.instance.getDefendTroopList(node.getId())) {
            farmed += getFarmedResource(troopInfo, node);
        }
        TreasureNodeInfo nodeInfo = this.findByInfoId(node.getInfoId());
        Assertion.notNull(nodeInfo, RPCErrorType.ErrorDataError, "node info %d is null", node.getId());
        return Math.max(0, nodeInfo.getLeftResource() - farmed);
    }

    public int getFarmedResource(TroopInfo troopInfo, TreasureNode node) {
        int farmRes = (int) (troopInfo.getFarmSpeed() * ((Time.nowLong() - troopInfo.getRefreshFarmTime()) / 1000f));
        int loadRate = FarmPointConfManager.getInstance().getResourceLoadRate(node.getResourceType().id());
        int load = loadRate * farmRes;
        farmRes = Math.min(troopInfo.getResourceLoadLeft(), load) / loadRate;
        TreasureNodeInfo nodeInfo = this.findByInfoId(node.getInfoId());
        int leftResource = nodeInfo.getLeftResource();
        farmRes = Math.max(0, Math.min(leftResource, farmRes));
        return farmRes;
    }

    public void finishFarm(TroopInfo troopInfo, MarchTimeType marchTimeType) {
        MapNodeManager.getInstance().lockUser(troopInfo.getUserId());
        TreasureNode node = (TreasureNode) MapNodeManager.getInstance().getMapNodeRead(troopInfo.getToNodeId());
        addFarmedResource(troopInfo, node);

        int resourceGid = node.getResourceType().getId();
        int totalRes = troopInfo.getResource(resourceGid);

        troopInfo.setResource(resourceGid, totalRes);
        TroopService.instance.update(troopInfo);

        List<Reward> rewards = Lists.newArrayList();
        rewards.add(new Reward(resourceGid, 0, totalRes));

        Mails.sendFarmResrouceMail(node, troopInfo, null, rewards);
        TroopService.instance.withdraw(troopInfo, marchTimeType);
    }

    public float getFarmSpeed(TreasureNode node) {
        return ((float) FarmPointConfManager.getInstance().getResourceNodeFarmSpeed(node.getGid(), node.getLevel())) / ConstantConfig.collection_time_scale;
    }

    public void refresh(long nodeId) {
        MapNode mapNode = MapNodeManager.getInstance().getMapNodeRead(nodeId);
        if (!mapNode.isTreasureNode()) {
            return;
        }
        TreasureNode node = (TreasureNode) mapNode;
        if (node.isInBattle()) {
            return;
        }
        for (TroopInfo troopInfo : TroopService.instance.getDefendTroopList(node.getId())) {
            if (troopInfo.getTimeLeft() == 0 || getLeftResource(node) == 0 || node.getLeftTime() == 0) {
                finishFarm(troopInfo, MarchTimeType.Calc);
            }
        }

        if (node.getLeftTime() == 0 || getLeftResource(node) == 0) {
            deleteTreasureNode(nodeId);
        }
    }

    public void checkTreasureNode(UserInfo user, TreasureNode treasureNode, TroopInfo arrivedTroop) {
        FarmPointLevelConf conf = FarmPointConfManager.getInstance().getFarmPointLvConfByGid(treasureNode.getGid(), treasureNode.getLevel());
        Assertion.isTrue(treasureNode.getDefendTroops().size() < conf.getLimitUser(), RPCErrorType.ErrorDataError, "treasure mine is over limit user");
        int cityLvl = CityService.instance.getCityLevel(user.getId());
        Assertion.isTrue(cityLvl >= GlobalConf.instance.getTreasureMineCityLevel(), RPCErrorType.ErrorDataError, "treasure mine user %d city level limit", user.getId());

        List<TroopInfo> troopInfoList = TroopService.instance.getTroopInfoList(user.getId());
        for (TroopInfo troopInfo : troopInfoList) {
            if (arrivedTroop != null && arrivedTroop.getId() == troopInfo.getId()) {
                continue;
            }
            MapNode node = MapNodeManager.getInstance().getMapNodeRead(troopInfo.getToNodeId());
            if (node.getId() == treasureNode.getId()) {
                throw RPCExceptions.error(RPCErrorType.ErrorExistTroopInSuperFarm);
            }
        }
    }

    public void recoverFarm(TroopInfo troopInfo) {
        TroopService.instance.addDefencingTroopInNode(troopInfo);
        ScheduleEventManager.instance.submit(new RefreshTreasureNodeEvent(troopInfo.getToNodeId()));
    }

}
