package com.camelgames.survialwarserver.bean;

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
import com.camelgames.doomsdayserver.GameEnums.SurvivalWarStatus;
import com.camelgames.doomsdayserver.GameEnums.TroopStatus;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.FarmPointConfManager;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.WarriorConf;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.survialwarserver.service.LoggerService;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "survival_war_troop_")
public class SurvivalWarTroop extends EntryObject implements SqlObject, Cloneable {
    private static final long serialVersionUID = 5505153828489831285L;
    public static final long NPC_TROOP_ID = 0;

    public final static int NO_TROOP = -1;
    public static final String EntryName = "survival_war_troop";

    private long id;
    private long userId;
    private long fromNodeId;
    private long toNodeId;
    private long rallyNodeId;
    private MarchType marchType = MarchType.attack;
    private TroopStatus troopStatus = TroopStatus.marching;
    private HashMap<Integer, Integer> resource = new HashMap<Integer, Integer>();
    private long startMarchTime;
    private int marchTime;
    private long endMarchTime;
    private long refreshFarmTime = 0;
    private long endFarmTime;
    private long endBattleTime;
    private long startRallyTime;
    private float farmSpeed;
    private int resourceLoad;
    private HashMap<Integer, Integer> soldiers = new LinkedHashMap<Integer, Integer>();
    private long fighterId;
    private float startPosition = 0;
    private long leaderRallyTroopId = NO_TROOP;
    private long leaderRallyUserId = UserInfo.NO_USER;
    private LinkedHashMap<Long, Long> joinedRallyTroops;
    private int usedStamina = 0;
    private int petStamina;
    private List<Integer> pathNodes;
    private long warId;
    private float marchSpeed;
    private float marchPveRate;
    private int expireTime = Time.nowInt();
    private SurvivalWarStatus status = SurvivalWarStatus.Wait;
    private List<Integer> itemGids;//部队携带道具
    private int power;
    private int troopPowerLimit;
    
    private String replayUUID;

	Object[] oldColumnValue;

    public SurvivalWarTroop() {

    }

    public SurvivalWarTroop(Map<Integer, Integer> soldiers) {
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
        fighterId = rs.getLong("fighter_id");
        startRallyTime = rs.getLong("start_rally_time");
        startPosition = rs.getFloat("position");
        leaderRallyTroopId = rs.getLong("rally_leader");
        leaderRallyUserId = rs.getLong("rally_leader_user");
        joinedRallyTroops = parseTroopMap(rs.getString("rally_partners"));
        marchTime = rs.getInt("march_time");
        usedStamina = rs.getInt("used_stamina");
        rallyNodeId = rs.getLong("rally_node");
        endBattleTime = rs.getLong("end_battle_time");
        petStamina = rs.getInt("pet_stamina");
        warId = rs.getLong("war_id");
        marchSpeed = rs.getFloat("march_speed");
        marchPveRate = rs.getFloat("march_pve_rate");
        expireTime = rs.getInt("expire_time");
        status = IdEnum.get(SurvivalWarStatus.class, rs.getInt("status"));
        pathNodes = GameUtility.splitAsIntegerList(rs.getString("path_nodes"), ",");
        itemGids =  GameUtility.splitAsIntegerList(rs.getString("item_gids"),",") ;
        power = rs.getInt("power");
        troopPowerLimit = rs.getInt("troop_power_limit");
        replayUUID = rs.getString("replay_uuid");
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
                "refresh_farm_time", "end_farm_time", "start_rally_time", "position", "rally_leader_user", "rally_leader", "rally_partners", "march_time", "used_stamina", "rally_node",
                "end_battle_time", "pet_stamina", "war_id",  "march_speed", "march_pve_rate", "expire_time", "status", "path_nodes", "item_gids", "power", "troop_power_limit","replay_uuid"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, userId, fromNodeId, toNodeId, marchType.id(), troopStatus.id(), GameUtility.parseTypeCountMapToString(resource), startMarchTime, endMarchTime, GameUtility
                .parseTypeCountMapToString(soldiers), fighterId, farmSpeed, resourceLoad, refreshFarmTime, endFarmTime, startRallyTime, startPosition, leaderRallyUserId, leaderRallyTroopId, JsonUtils.toString(
                joinedRallyTroops), marchTime, usedStamina, rallyNodeId, endBattleTime, petStamina, warId, marchSpeed, marchPveRate, expireTime, status.id(), StringUtils.join(pathNodes, ","),StringUtils.join(itemGids, ","), power, troopPowerLimit, replayUUID};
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
        return id;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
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
                if (marchType == MarchType.farm) {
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

    public int getTotalTime() {
        switch (troopStatus) {
            case marching:
                return (int) (endMarchTime - startMarchTime);
            case battle:
            case stay:
                if (marchType == MarchType.farm) {
                    return Math.max(0, (int) (endFarmTime - endMarchTime));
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

    public int getSoldierPop() {
        return WarriorConfManager.getInstance().getWarriorPopulation(soldiers);
    }

    public List<Integer> getFormationData() {
        List<Integer> ret = new ArrayList<Integer>();

//        LinkedHashMap<Integer, Integer> formationData = new LinkedHashMap<Integer, Integer>();
        switch (marchType) {
//        case spy:
//            return Lists.newArrayList(WarriorConfManager.spyModelType, 1);
            case farm:
                return Lists.newArrayList(WarriorConfManager.visitNpcType, 1);
            default:
                if (marchType == MarchType.npc && soldiers.isEmpty()) {
                    return Lists.newArrayList(WarriorConfManager.spyModelType, 1);
                } else {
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
                    return ret;
                }
        }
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

    public boolean isRallyPartner() {
        return marchType == MarchType.joinRally;
    }

    public boolean isRallyPartnerInRallyMarching() {
        return isRallyPartner() && isInRallyMarching();
    }

    public boolean isRallyPartnerInBattle() {
        return isRallyPartner() && this.troopStatus == TroopStatus.battle;
    }

    public boolean isInRallyMarching() {
        return this.toNodeId == this.rallyNodeId && this.troopStatus == TroopStatus.marching;
    }

    public boolean isRallyPartnerInWaiting() {
        return isRallyPartner() && this.troopStatus == TroopStatus.rallying;
    }

    public boolean isRallyTroop() {
        return isRallyLeader() || isRallyPartner();
    }

    public void setMarchTime(int marchTime) {
        this.marchTime = marchTime;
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

    public long getRallyNodeId() {
        return rallyNodeId;
    }

    public void setRallyNodeId(long rallyNodeId) {
        this.rallyNodeId = rallyNodeId;
    }

    public boolean canJoinPVPBattle() {
        return !Lists.newArrayList(MarchType.spy, MarchType.joinRally, MarchType.npc).contains(marchType);
    }

    public SurvivalWarTroop clone() {
        SurvivalWarTroop o = null;
        try {
            o = (SurvivalWarTroop) super.clone();
            o.id = 0;
        } catch (CloneNotSupportedException e) {
            LoggerService.debug(e.getMessage());
        }
        return o;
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

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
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

    public long getWarId() {
        return warId;
    }

    public void setWarId(long warId) {
        this.warId = warId;
    }

    public float getMarchSpeed() {
        return marchSpeed;
    }

    public void setMarchSpeed(float marchSpeed) {
        this.marchSpeed = marchSpeed;
    }

    public float getMarchPveRate() {
        return marchPveRate;
    }

    public void setMarchPveRate(float marchPveRate) {
        this.marchPveRate = marchPveRate;
    }

    public int getExpireTime() {
        return expireTime;
    }

    public void setExpireTime(int expireTime) {
        this.expireTime = expireTime;
    }

    public void setStatus(SurvivalWarStatus status) {
        this.status = status;
    }

    public List<Integer> getPathNodes() {
        return pathNodes;
    }

    public void setPathNodes(List<Integer> pathNodes) {
        this.pathNodes = pathNodes;
    }
    
    public List<Integer> getItemGids() {
		return itemGids;
	}

	public void setItemGids(List<Integer> itemGids) {
		this.itemGids = itemGids;
	}

    public int getPower() {
        return power;
    }

    public void setPower(int power) {
        this.power = power;
    }

    public int getTroopPowerLimit() {
        return troopPowerLimit;
    }

    public void setTroopPowerLimit(int troopPowerLimit) {
        this.troopPowerLimit = troopPowerLimit;
    }

    public long getFighterId() {
        return fighterId;
    }

    public void setFighterId(Long fighterId) {
        if (fighterId != null) {
            this.fighterId = fighterId;
        }
    }
    
    public String getReplayUUID() {
		return replayUUID;
	}

	public void setReplayUUID(String replayUUID) {
		this.replayUUID = replayUUID;
	}
}
