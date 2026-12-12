package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import org.apache.commons.lang.StringUtils;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.MarchType;
import com.camelgames.doomsdayserver.GameEnums.TroopStatus;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.FarmPointConfManager;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.WarriorConf;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.world.CityNode;
import com.camelgames.doomsdayserver.world.MapNode;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "ti")
public class TroopInfo extends EntryObject implements SqlObject, Cloneable {

    private static final long serialVersionUID = 5505153828489831285L;
    public static final long NPC_TROOP_ID = 0;

    long id;
    long userId;
    long fromNodeId;
    long toNodeId;
    long rallyNodeId;
    MarchType marchType = MarchType.attack;
    TroopStatus troopStatus = TroopStatus.marching;
    HashMap<Integer, Integer> resource = new HashMap<Integer, Integer>();
    long startMarchTime;
    int marchTime;
    long endMarchTime;
    long refreshFarmTime = 0;
    long endFarmTime;
    long endBattleTime;
    long startRallyTime;
    float farmSpeed;
    int resourceLoad;
    HashMap<Integer, Integer> soldiers = new LinkedHashMap<Integer, Integer>();
    long fighterId;
    Object[] oldColumnValue;
    float startPosition = 0;
    long leaderRallyTroopId = NO_TROOP;
    long leaderRallyUserId = UserInfo.NO_USER;
    LinkedHashMap<Long, Long> joinedRallyTroops;
    int usedStamina = 0;
    int tempUsedStamina = 0;//临时记的体力 用于勤政积分
    long allianceBossId;
    public final static int NO_TROOP = -1;
    public static final String EntryName = "troop_info";
    int serverId;
    int remKillGid;
    int remKillLevel;
    int petStamina;
    private List<Integer> pathNodes;
    int nodeSize;
    int count;
    int blackLand;
    int safeRemoveServerId; // 创建这条数据库记录的serverId,只有在创建的服才允许进行safeRemove操作
    int automaticKillMonsterIndex; // 自动打怪队列id
    private long crossCarnivalId;
    int usedUraniumMonsterItem = 0;//使用的铀矿怪道具 
    private boolean transportSucc = false;
    // 打之前 兵的战斗力
    private long preSoldierPower;
    
	public TroopInfo() {
        serverId = ConstantConfig.server_id;
    }

    public TroopInfo(Map<Integer, Integer> soldiers) {
        this();
        setSoldiers(soldiers);
    }

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        id = rs.getLong("id");
        userId = rs.getLong("user_id");
        fromNodeId = rs.getLong("from_node");
        toNodeId = rs.getLong("to_node");
        marchType = IdEnum.get(MarchType.class, rs.getInt("march_type"));
        troopStatus = IdEnum.get(TroopStatus.class, rs.getInt("march_status"));
        resource = GameUtility.parseTypeCountStringToMap(rs.getString("resource"));
        startMarchTime = rs.getLong("start_march_time");
        endMarchTime = rs.getLong("end_march_time");
        farmSpeed = rs.getFloat("farm_speed");
        resourceLoad = rs.getInt("res_load");
        refreshFarmTime = rs.getLong("refresh_farm_time");
        endFarmTime = rs.getLong("end_farm_time");
        soldiers = GameUtility.parseTypeCountStringToMap(rs.getString("soldiers"));
        fighterId = rs.getInt("fighter_id");
        startRallyTime = rs.getLong("start_rally_time");
        startPosition = rs.getFloat("position");
        leaderRallyTroopId = rs.getLong("rally_leader");
        leaderRallyUserId = rs.getLong("rally_leader_user");
        joinedRallyTroops = parseTroopMap(rs.getString("rally_partners"));
        marchTime = rs.getInt("march_time");
        usedStamina = rs.getInt("used_stamina");
        tempUsedStamina = rs.getInt("temp_used_stamina");
        rallyNodeId = rs.getLong("rally_node");
        allianceBossId = rs.getLong("alliance_boss_id");
        endBattleTime = rs.getLong("end_battle_time");
        serverId = rs.getInt("server_id");
        if (serverId == 0) {
            serverId = ConstantConfig.server_id;
        }
        remKillGid = rs.getInt("rem_kill_gid");
        remKillLevel = rs.getInt("rem_kill_level");
        petStamina = rs.getInt("pet_stamina");
        pathNodes = GameUtility.splitAsIntegerList(rs.getString("path_nodes"), ",");
        nodeSize = rs.getInt("node_size");
        count = rs.getInt("count");
        this.blackLand = rs.getInt("black_land");
        safeRemoveServerId = rs.getInt("safe_remove_server_id");
        automaticKillMonsterIndex = rs.getInt("automatic_kill_monster_index");
        crossCarnivalId = rs.getLong("cross_carnival_id");
        usedUraniumMonsterItem = rs.getInt("used_uranium_monster_item");
        transportSucc = rs.getBoolean("transport_succ");
        this.preSoldierPower = rs.getLong("pre_soldier_power");
    }

    private LinkedHashMap<Long, Long> parseTroopMap(String string) {
        LinkedHashMap<String, Long> data = JsonUtils.fromStringToOrderedMap(string);
        if (data == null) {
            return null;
        }
        LinkedHashMap<Long, Long> ret = new LinkedHashMap<Long, Long>();
        for (Entry<String, Long> entry : data.entrySet()) {
            long troopId = Long.parseLong(entry.getKey());
            long userId = Long.parseLong(String.valueOf(entry.getValue()));
            ret.put(troopId, userId);
        }
        return ret;
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "from_node", "to_node", "march_type", "march_status", "resource", "start_march_time", "end_march_time", "soldiers", "fighter_id", "farm_speed", "res_load",
                "refresh_farm_time", "end_farm_time", "start_rally_time", "position", "rally_leader_user", "rally_leader", "rally_partners", "march_time", "used_stamina","temp_used_stamina", "rally_node",
                "alliance_boss_id", "end_battle_time", "server_id", "rem_kill_gid", "rem_kill_level", "pet_stamina", "path_nodes", "node_size", "count",
                "black_land", "safe_remove_server_id", "automatic_kill_monster_index", "cross_carnival_id" , "used_uranium_monster_item", "transport_succ", "pre_soldier_power"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, userId, fromNodeId, toNodeId, marchType.id(), troopStatus.id(), GameUtility.parseTypeCountMapToString(resource), startMarchTime, endMarchTime,
                GameUtility.parseTypeCountMapToString(soldiers), fighterId, farmSpeed, resourceLoad, refreshFarmTime, endFarmTime, startRallyTime, startPosition, leaderRallyUserId, leaderRallyTroopId,
                JsonUtils.toString(joinedRallyTroops), marchTime, usedStamina,tempUsedStamina, rallyNodeId, allianceBossId, endBattleTime, serverId, remKillGid, remKillLevel,
                petStamina, StringUtils.join(pathNodes, ","), nodeSize, count, blackLand, safeRemoveServerId, automaticKillMonsterIndex, crossCarnivalId ,usedUraniumMonsterItem,
                transportSucc, preSoldierPower};
    }

    @Override
    public Object[] getOldColumnValue() {
        return oldColumnValue;
    }

    @Override
    public void setOldColumnValue(Object[] oldColumnValue) {
        this.oldColumnValue = oldColumnValue;
    }

    @Override
    public String[] getSqlOwnerFields() {
        return new String[] { "user_id" };
    }

    @Override
    public String[] getIncrementColunmNames() {
        return null;
    }

    @Override
    public boolean isArrayElement() {
        return true;
    }

    @Override
    public long[] getOwners() {
        return new long[] { userId };
    }

    @Override
    public void setEntryObjectId(long id) {
        this.id = id;
    }

    @Override
    public long getEntryObjectId() {
        return id;
    }

    @Override
    public String getEntryTableName() {
        return EntryName;
    }

    public Map<Integer, Integer> getSoldiers() {
        return Collections.unmodifiableMap(soldiers);
    }

    public void setResource(int gid, int count) {
        if (count == 0) {
            resource.remove(gid);
        } else {
            resource.put(gid, count);
        }
    }

    public int getResource(int gid) {
        Integer count = resource.get(gid);
        return count == null ? 0 : count;
    }

    public void clearResource() {
        resource = new HashMap<Integer, Integer>();
    }

    public int getAllResource() {
        int result = 0;
        for (int x : resource.values()) {
            result += x;
        }
        return result;
    }

    public long getId() {
        return id * 10000 + serverId;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
        this.serverId = AccountService.instance.getUserInfo(userId).getFromServerId();
    }

    public long getFromNodeId() {
        return fromNodeId;
    }

    public void setFromNodeId(long fromNodeId) {
        this.fromNodeId = fromNodeId;
    }

    public long getToNodeId() {
        return toNodeId;
    }

    public void setToNodeId(long toNodeId) {
        this.toNodeId = toNodeId;
    }

    public MarchType getMarchType() {
        return marchType;
    }

    public void setMarchType(MarchType marchType) {
        this.marchType = marchType;
    }

    public long getStartMarchTime() {
        return startMarchTime;
    }

    public void setStartMarchTime(long startMarchTime) {
        this.startMarchTime = startMarchTime;
    }

    public long getEndMarchTime() {
        return endMarchTime;
    }

    public void setEndMarchTime(long endMarchTime) {
        this.endMarchTime = endMarchTime;
    }

    public int getTimeLeft() {
        switch (troopStatus) {
        case marching:
            return (int) (endMarchTime - Time.nowLong());
        case battle:
        case stay:
            if (marchType == MarchType.farm || marchType == MarchType.farmHighEnergeOre) {
                return Math.max(0, (int) (endFarmTime - Time.nowLong()));
            } else if (marchType == MarchType.treasure) {
                return Math.max(0, (int) (endFarmTime - Time.nowLong()));
            } else {
                return 0;
            }
        case rallying:
            return (int) (startMarchTime - Time.nowLong());
        default:
            return 0;
        }
    }

    /**
     * 是否需要恢复已经到期的采矿事件
     * 需要设置超时时间（例如60秒），否则容易和正在进行的事件造成冲突
     * @return
     */
    public boolean needRestoreFarmEvent() {
        if (troopStatus == TroopStatus.stay && (marchType == MarchType.farm || marchType == MarchType.farmHighEnergeOre)) {
            return Time.nowLong() - endFarmTime > 60 * Time.Second;
        } else {
            return false;
        }
    }

    public int getTotalTime() {
        switch (troopStatus) {
        case marching:
            return (int) (endMarchTime - startMarchTime);
        case battle:
        case stay:
            if (marchType == MarchType.farm || marchType == MarchType.farmHighEnergeOre) {
                return Math.max(0, (int) (endFarmTime - endMarchTime));
            } else if (marchType == MarchType.treasure) {
                return Math.max(0, (int) (endFarmTime - Time.nowLong()));
            } else {
                return 0;
            }
        case rallying:
            return (int) (startMarchTime - startRallyTime);
        default:
            return 0;
        }
    }

    public void setResources(Map<Integer, Integer> resource) {
        if (resource == null) {
            resource = new HashMap<Integer, Integer>();
        }
        this.resource = new HashMap<Integer, Integer>(resource);
    }

    public Map<Integer, Integer> getResources() {
        return Collections.unmodifiableMap(resource);
    }

    public void setSoldiers(Map<Integer, Integer> soldiers) {
        this.soldiers = new HashMap<Integer, Integer>();
        if (soldiers != null) {
            for (Entry<Integer, Integer> entry : soldiers.entrySet()) {
                addSoldier(entry.getKey(), entry.getValue());
            }
        }
    }

    private void addSoldier(int gid, int count) {
        if (count < 0) {
            throw RPCExceptions.unknow();
        }
        int newCount = count;
        if (soldiers.containsKey(gid)) {
            newCount = soldiers.get(gid) + count;
        }
        if (newCount == 0) {
            soldiers.remove(gid);
        } else {
            soldiers.put(gid, newCount);
        }
    }

    public TroopStatus getStatus() {
        return troopStatus;
    }

    public void setStatus(TroopStatus status) {
        this.troopStatus = status;
    }

    public int getTotalSoldierCount() {
        int total = 0;
        for (int count : soldiers.values()) {
            total += count;
        }
        return total;
    }

    public int getTotalSoldierPop() {
        return WarriorConfManager.getInstance().getWarriorPopulation(this.soldiers);
    }

    public boolean isCityDefenceTroop() {
        return fromNodeId == toNodeId;
    }

    public int getMarchTime() {
        return marchTime;
    }

    public float getFarmSpeed() {
        return farmSpeed;
    }

    public void setFarmSpeed(float farmSpeed) {
        this.farmSpeed = farmSpeed;
    }

    public int getResourceload() {
        return resourceLoad;
    }

    public void setResourceload(int resourceLoad) {
        this.resourceLoad = resourceLoad;
    }

    public int getResourceLoadLeft() {
        return this.resourceLoad - FarmPointConfManager.getInstance().getResourceLoad(resource);
    }

    public long getRefreshFarmTime() {
        return refreshFarmTime;
    }

    public void setRefreshFarmTime(long refreshFarmTime) {
        this.refreshFarmTime = refreshFarmTime;
    }

    public long getEndFarmTime() {
        return endFarmTime;
    }

    public void setEndFarmTime(long endFarmTime) {
        this.endFarmTime = endFarmTime;
    }

    public long getStartRallyTime() {
        return startRallyTime;
    }

    public void setStartRallyTime(long startRallyTime) {
        this.startRallyTime = startRallyTime;
    }

    public List<Integer> getFormationData() {
        boolean showFormation = false;
        switch (this.getMarchType()) {
        case allianceNpc:
            for (Entry<Integer, Integer> entry : soldiers.entrySet()) {
                WarriorConf wConf = WarriorConfManager.getInstance().getWarriorConf(entry.getKey());
                return Lists.newArrayList(wConf.getModelType(), 1);
            }
            return Lists.newArrayList();
        case attack:
        case defence:
        case reinforce:
        case attackAllianceNpc:
            showFormation = true;
            break;
        case rally:
        case joinRally:
            MapNode toNode = MapNodeManager.getInstance().getMapNodeRead(this.toNodeId);
            MapNode fromNode = MapNodeManager.getInstance().getMapNodeWrite(this.toNodeId);
            if (toNode.isNpc4() || fromNode.isNpc4()) { //废墟集结都不显示部队
                showFormation = false;
            } else if (toNode.isCity() && fromNode.isCity()) {
                long toNodeUserId = ((CityNode) toNode).getUserId();
                long fromNodeUserId = ((CityNode) fromNode).getUserId();
                WorldUser toNodeUser = WorldUserManager.getInstance().getUserRead(toNodeUserId);
                WorldUser fromNodeUser = WorldUserManager.getInstance().getUserRead(fromNodeUserId);
                WorldUser selfUser = WorldUserManager.getInstance().getUserRead(this.userId);
                if (toNodeUser != null && fromNodeUser != null && selfUser != null && selfUser.getAllianceId() == toNodeUser.getAllianceId()
                        && selfUser.getAllianceId() == fromNodeUser.getAllianceId()) {
                    showFormation = false; //如果是集结参与者和发起者之间的行军，那么不显示部队
                } else {
                    showFormation = true;
                }
            } else {
                showFormation = true;
            }
            break;
        default:
            showFormation = false;
            break;
        }

        List<Integer> ret = new ArrayList<Integer>();
        if (showFormation) {
            Map<Integer, Integer> typeCountMap = new HashMap<Integer, Integer>();
            for (Entry<Integer, Integer> entry : soldiers.entrySet()) {
                WarriorConf conf = WarriorConfManager.getInstance().getWarriorConf(entry.getKey());
                int modelType = conf.getModelType();
                int count = entry.getValue();
                int pop = WarriorConfManager.getInstance().getWarriorPopulation(entry.getKey()) * count;
                GameUtility.add(typeCountMap, modelType, pop);
            }
            List<Integer> formationConf = GlobalConf.instance.getRankingOrderMarchingArms();
            int maxCountInRow = GlobalConf.instance.getMarchesNumberDisplayLimit();
            int maxCountInRow2 = GlobalConf.instance.getMarchesNumberDisplayLimit2();
            for (int i = 0; i < formationConf.size(); i += 2) {
                int typeId = formationConf.get(i);
                Integer count = typeCountMap.get(typeId);
                if (count != null) {
                    if(count.intValue() >= maxCountInRow2){
                        ret.add(typeId);
                    }
                    if (count.intValue() >= maxCountInRow) {
                        ret.add(typeId);
                    }
                }
            }
        }
        return ret;
    }

    public float getStartPosition() {
        return startPosition;
    }

    public float getCurrentPosition() {
        if (this.troopStatus == TroopStatus.marching) {
            if (this.getStartMarchTime() == 0) {
                return startPosition;
            } else {
                return startPosition + (1 - startPosition) * Math.min(1, Math.max(0, ((float) (Time.nowLong() - this.startMarchTime)) / (this.endMarchTime - this.startMarchTime)));
            }
        } else {
            return 1;
        }
    }

    public void setStartPosition(float position) {
        this.startPosition = position;
    }

    public long getLeaderRallyTroopId() {
        return leaderRallyTroopId;
    }

    public void setLeaderRallyTroopId(long leaderRallyTroopId) {
        this.leaderRallyTroopId = leaderRallyTroopId;
    }

    public void addRallyPartner(long troopId, long userId) {
        if (joinedRallyTroops == null) {
            joinedRallyTroops = new LinkedHashMap<Long, Long>();
        }
        if (joinedRallyTroops.containsKey(troopId)) {
            throw RPCExceptions.unknow();
        }
        joinedRallyTroops.put(troopId, userId);
    }

    public void removeRallyPartner(long troopId) {
        joinedRallyTroops.remove(troopId);
    }

    public Map<Long, Long> getRallyPartners() {
        if (joinedRallyTroops == null) {
            return Collections.unmodifiableMap(new LinkedHashMap<Long, Long>());
        } else {
            return Collections.unmodifiableMap(joinedRallyTroops);
        }
    }

    public boolean isRallyLeader() {
        return marchType == MarchType.rally;
    }

    public boolean isCrownMarch() {
        return marchType == MarchType.crownMarch;
    }

    public boolean isRallyPartner() {
        return marchType == MarchType.joinRally;
    }

    public boolean isRallyPartnerInRallyMarching() {
        return isRallyPartner() && isInRallyMarching();
    }

    public boolean isInRallyMarching() {
        return this.toNodeId == this.rallyNodeId && this.troopStatus == TroopStatus.marching;
    }

    public boolean isRallyPartnerInWaiting() {
        return isRallyPartner() && this.troopStatus == TroopStatus.rallying;
    }

    public boolean isRallyPartnerInBattle() {
        return isRallyPartner() && this.troopStatus == TroopStatus.battle;
    }

    public boolean isRallyTroop() {
        return isRallyLeader() || isRallyPartner();
    }

    public void setMarchTime(int marchTime) {
        this.marchTime = marchTime;
    }

    public int getSoldierPop() {
        return WarriorConfManager.getInstance().getWarriorPopulation(soldiers);
        //        int count = 0;
        //        if (this.soldiers != null) {
        //            for (int temp : this.soldiers.values())
        //                count += temp;
        //        }
        //        return count;
    }
    
    public int getSoliderCount() {
        int count = 0;
        if (this.soldiers != null) {
            for (int temp : this.soldiers.values())
                count += temp;
        }
        return count;
    }

    public int getUsedStamina() {
        return usedStamina;
    }

    public void setUsedStamina(int usedStamina) {
        this.usedStamina = usedStamina;
    }
    
    public int getTempUsedStamina() {
        return tempUsedStamina;
    }

    public void setTempUsedStamina(int tempUsedStamina) {
        this.tempUsedStamina = tempUsedStamina;
    }

    public long getRallyNodeId() {
        return rallyNodeId;
    }

    public void setRallyNodeId(long rallyNodeId) {
        this.rallyNodeId = rallyNodeId;
    }

    public boolean canJoinPVPBattle() {
        return !Lists.newArrayList(MarchType.spy, MarchType.joinRally, MarchType.npc, MarchType.transport, MarchType.visitNpc).contains(marchType);
    }

    public boolean isNpc() {
        return Lists.newArrayList(MarchType.npc, MarchType.attackActMonster, MarchType.attackSummonMonster, MarchType.attackNpc6, MarchType.attackWaterMonster,
                MarchType.attackWorldBoss, MarchType.attackWorldBossNew, MarchType.challengeNpc4, MarchType.UraniumMonster, MarchType.remKill).contains(marchType);
    }

    public TroopInfo clone() {
        TroopInfo o = null;
        try {
            o = (TroopInfo) super.clone();
            o.id = 0;
        } catch (CloneNotSupportedException e) {
            LoggerService.debug(e.getMessage());
        }
        return o;
    }

    public long getAllianceBossId() {
        return allianceBossId;
    }

    public void setAllianceBossId(long allianceBossId) {
        this.allianceBossId = allianceBossId;
    }

    public boolean inAllianceBoss() {
        return allianceBossId > 0;
    }

    public long getEndBattleTime() {
        return endBattleTime;
    }

    public void setEndBattleTime(long endBattleTime) {
        this.endBattleTime = endBattleTime;
    }

    public long getLeaderRallyUserId() {
        return leaderRallyUserId;
    }

    public void setLeaderRallyUserId(long leaderRallyUserId) {
        this.leaderRallyUserId = leaderRallyUserId;
    }

    public int getServerId() {
        return serverId;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    public static long getTroopDBId(long troopId) {
        return troopId / 10000;
    }

    public int getRemKillGid() {
        return remKillGid;
    }

    public void setRemKillGid(int remKillGid) {
        this.remKillGid = remKillGid;
    }

    public void addSoldiers(Map<Integer, Integer> addSolidersMap) {
        if (addSolidersMap != null) {
            for (Entry<Integer, Integer> entry : addSolidersMap.entrySet()) {
                addSoldier(entry.getKey(), entry.getValue());
            }
        }
    }

    public int getPetStamina() {
        return petStamina;
    }

    public void setPetStamina(int petStamina) {
        this.petStamina = petStamina;
    }

    public List<Integer> getPathNodes() {
        return pathNodes;
    }

    public void setPathNodes(List<Integer> pathNodes) {
        this.pathNodes = pathNodes;
    }

    public int getRemKillLevel() {
        return remKillLevel;
    }

    public void setRemKillLevel(int remKillLevel) {
        this.remKillLevel = remKillLevel;
    }

    public int getHighEnergeOreLevel() {
        return remKillLevel;
    }

    public void setHighEnergeOreLevel(int highEnergeOreLevel) {
        this.remKillLevel = highEnergeOreLevel;
    }

    public long getLastPathNode() {
        //按照客户端的要求改一下
        return this.fromNodeId;
        //        
        //        if (this.pathNodes.size() > 0) {
        //            return pathNodes.get(pathNodes.size() - 1);
        //        } else {
        //            return this.fromNodeId;
        //        }
    }

    public int getNodeSize() {
        return nodeSize;
    }

    public void setNodeSize(int nodeSize) {
        this.nodeSize = nodeSize;
    }

    public void setNodeSize(int fromWidth, int toWidth) {
        this.nodeSize = fromWidth * 100 + toWidth;
    }

    public void reverseNodeSize() {
        int fromWidth = this.nodeSize / 100;
        int toWidth = this.nodeSize % 100;
        setNodeSize(toWidth, fromWidth);
    }

    public int getCount() {
        return count > 0 ? count : 1; //默认至少有1次
    }

    public void setCount(int count) {
        this.count = count;
    }

    public int getBlackLand() {
        return blackLand;
    }

    public void setBlackLand(int blackLand) {
        this.blackLand = blackLand;
    }

    public int getSafeRemoveServerId() {
        return safeRemoveServerId;
    }

    public void setSafeRemoveServerId(int safeRemoveServerId) {
        this.safeRemoveServerId = safeRemoveServerId;
    }

    public int getAutomaticKillMonsterIndex() {
        return automaticKillMonsterIndex;
    }

    public void setAutomaticKillMonsterIndex(int automaticKillMonsterIndex) {
        this.automaticKillMonsterIndex = automaticKillMonsterIndex;
    }

    public long getCrossCarnivalId() {
        return crossCarnivalId;
    }

    public void setCrossCarnivalId(long crossCarnivalId) {
        this.crossCarnivalId = crossCarnivalId;
    }
    
    public int getUsedUraniumMonsterItem() {
		return usedUraniumMonsterItem;
	}

	public void setUsedUraniumMonsterItem(int usedUraniumMonsterItem) {
		this.usedUraniumMonsterItem = usedUraniumMonsterItem;
	}

    public boolean isTransportSucc() {
        return transportSucc;
    }

    public void setTransportSucc(boolean transportSucc) {
        this.transportSucc = transportSucc;
    }

    public long getPreSoldierPower() {
        return preSoldierPower;
    }

    public void setPreSoldierPower(long preSoldierPower) {
        this.preSoldierPower = preSoldierPower;
    }

    public long getFighterId() {
        return fighterId;
    }

    public void setFighterId(long fighterId) {
        this.fighterId = fighterId;
    }
}
