package com.camelgames.doomsdayserver.battlefield.bean;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.BattleFieldBuffType;
import com.camelgames.doomsdayserver.GameEnums.BattleFieldTroopType;
import com.camelgames.doomsdayserver.GameEnums.MarchType;
import com.camelgames.doomsdayserver.GameEnums.TroopStatus;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.WarriorConf;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;
import org.apache.commons.lang.StringUtils;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;

public abstract class BattleUnit extends EntryObject implements SqlObject {
    /**
     * 
     */
    private static final long serialVersionUID = -2946246913744841687L;

    protected long userId;
    // 如果是monster,value存储是monster血量,给战斗引擎使用的数据需要转换为double
    // 录像,watchBattle,战斗引擎
    // npc的军队会出现monster,玩家的不会出现
    // 如果玩家军队要使用monster,只要是伤兵和损兵的特殊处理
    // 不用double的原因是精度无法控制,int和double来回转换涉及的地方太多;
    protected Map<Integer, Integer> soldierMap = new HashMap<Integer, Integer>();
    private long fighterId;
    private int fighterAdvanceLevel = -1;
    private int fighterSkinGid = 0;
    protected long fromNodeId;
    protected long toNodeId;

    protected TroopStatus troopStatus = TroopStatus.stay;
    protected MarchType marchType = MarchType.defence;
    protected boolean isWithdraw;

    protected boolean isValid;
    protected long startMarchTime;
    protected long marchTime;
    protected long endMarchTime;
    protected float startPosition;
    protected boolean isRetreat;
    protected long warId;
    protected ConcurrentHashMap<Integer, Integer> buffs;
    // 传送门buff 在哪个节点
    protected long transferBuffNode;
    protected BattleFieldTroopType troopType = BattleFieldTroopType.user;

    transient protected Object[] oldColumnValue;

    public abstract long getBattleUnitId();

    protected abstract void processExtraColumns(ResultSet rs) throws SQLException;

    protected abstract String[] getExtraColumns();

    protected abstract Object[] getExtraValues();

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.userId = rs.getLong("user_id");
        String str = rs.getString("soldier");
        if (StringUtils.isNotBlank(str)) {
            this.soldierMap = GameUtility.convertListStringToMap(str);
        } else {
            this.soldierMap = new HashMap<Integer, Integer>();
        }
        this.fighterId = rs.getLong("fighter_id");
        this.fighterAdvanceLevel = rs.getInt("fighter_advance_level");
        this.fighterSkinGid = rs.getInt("fighter_skin_gid");
        this.fromNodeId = rs.getLong("from_node_id");
        this.toNodeId = rs.getLong("to_node_id");
        this.troopStatus = IdEnum.get(TroopStatus.class, rs.getInt("troop_status"));
        this.startMarchTime = rs.getLong("start_march_time");
        this.marchTime = rs.getLong("march_time");
        this.endMarchTime = rs.getLong("end_march_time");
        this.marchType = IdEnum.get(MarchType.class, rs.getInt("march_type"));
        this.startPosition = rs.getFloat("start_position");
        this.isValid = rs.getBoolean("is_valid");
        this.isWithdraw = rs.getBoolean("is_withdraw");
        this.isRetreat = rs.getBoolean("is_retreat");
        this.warId = rs.getLong("war_id");
        this.transferBuffNode = rs.getLong("transfer_node_id");
        str = rs.getString("buffs");
        if (!StringUtils.isBlank(str)) {
            this.buffs = new ConcurrentHashMap<Integer, Integer>(GameUtility.convertIntListToMap(GameUtility.convertStringArrayToIntegerList(rs.getString("buffs").split(","))));
        } else {
            this.buffs = new ConcurrentHashMap<Integer, Integer>();
        }
        this.troopType = IdEnum.get(BattleFieldTroopType.class, rs.getInt("troop_type"));
        processExtraColumns(rs);
    }

    public static <T> T[] concat(T[] first, T[] second) {
        T[] result = Arrays.copyOf(first, first.length + second.length);
        System.arraycopy(second, 0, result, first.length, second.length);
        return result;
    }

    @Override
    public String[] getEntryColunms() {
        String[] baseColumns = new String[] { "user_id", "soldier", "fighter_id", "fighter_advance_level", "fighter_skin_gid", "from_node_id", "to_node_id", "troop_status", "start_march_time", "march_time", "end_march_time", "march_type", "start_position",
                "is_valid", "is_withdraw", "is_retreat", "war_id", "troop_type", "buffs", "transfer_node_id" };
        return concat(baseColumns, getExtraColumns());
    }

    @Override
    public Object[] getEntryColunmValues() {
        Object[] baseValue = new Object[] { userId, GameUtility.convertIntMapToStr(soldierMap), fighterId, fighterAdvanceLevel, fighterSkinGid, fromNodeId, toNodeId, troopStatus.id(), startMarchTime, marchTime, endMarchTime, marchType.id(),
                startPosition, this.isValid, this.isWithdraw, this.isRetreat, this.warId, this.troopType.id(), GameUtility.convertIntMapToStr(buffs), transferBuffNode };
        return concat(baseValue, getExtraValues());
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
    public String[] getIncrementColunmNames() {
        return null;
    }

    public TroopStatus getStatus() {
        return troopStatus;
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

    public TroopStatus getTroopStatus() {
        return troopStatus;
    }

    public void setTroopStatus(TroopStatus troopStatus) {
        this.troopStatus = troopStatus;
    }

    public long getStartMarchTime() {
        return startMarchTime;
    }

    public void setStartMarchTime(long startMarchTime) {
        this.startMarchTime = startMarchTime;
    }

    public long getMarchTime() {
        return marchTime;
    }

    public void setMarchTime(long marchTime2) {
        this.marchTime = marchTime2;
    }

    public long getEndMarchTime() {
        return endMarchTime;
    }

    public void setEndMarchTime(long endMarchTime) {
        this.endMarchTime = endMarchTime;
    }

    public MarchType getMarchType() {
        return marchType;
    }

    // 战斗引擎使用的,将monster的个数变为血量
    public Map<Integer, Double> getFormationSoldiers() {
        return WarriorConfManager.getInstance().convertSoldiersIntToSoldiersDouble(soldierMap);
    }

    // 邮件中显示,怪物数量变成1
    public Map<Integer, Integer> getMailSurvivesSoldiers() {
        Map<Integer, Integer> retMap = new HashMap<Integer, Integer>();
        for (Integer key : soldierMap.keySet()) {
            WarriorConf conf = WarriorConfManager.getInstance().getWarriorConf(key);
            int count = soldierMap.get(key);
            if (conf == null) {
                continue;
            } else if (conf.isMonster()) {
                count = 1;
            }
            retMap.put(key, count);
        }
        return retMap;
    }

    public Map<Integer, Integer> getSoldiers() {
        if (soldierMap == null) {
            return new HashMap<Integer, Integer>();
        }
        return Collections.unmodifiableMap(soldierMap);
    }

    public void setMarchType(MarchType marchType) {
        this.marchType = marchType;

    }

    public long getTimeLeft() {
        switch (troopStatus) {
        case marching:
            return (endMarchTime - Time.nowLong());
        default:
            return 0;
        }
    }

    public List<Integer> getSoldierList() {
        List<Integer> retList = new ArrayList<Integer>();
        for (Integer key : soldierMap.keySet()) {
            WarriorConf conf = WarriorConfManager.getInstance().getWarriorConf(key);
            if (conf.isMonster()) {
                retList.add(key);
                retList.add((int) Math.ceil(soldierMap.get(key) * 1.0f / conf.getHp()));
            } else {
                retList.add(key);
                retList.add(soldierMap.get(key));
            }
        }
        return retList;
    }

    public List<Integer> createTroopFormation() {
        Map<Integer, Integer> formationData = new HashMap<Integer, Integer>();
        for (Entry<Integer, Integer> entry : soldierMap.entrySet()) {
            int modelType = WarriorConfManager.getInstance().getWarriorConf(entry.getKey()).getModelType();
            int count = entry.getValue();
            if (formationData.containsKey(modelType)) {
                count += formationData.get(modelType);
            }
            formationData.put(modelType, count);
        }
        List<Integer> ret = new ArrayList<Integer>();
        for (Integer modelType : WarriorConfManager.formationCol.keySet()) {
            if (formationData.containsKey(modelType)) {
                int rowCount = formationData.get(modelType);
                for (int i = 0; i < rowCount; i++) {
                    ret.add(modelType);
                    ret.add(WarriorConfManager.formationCol.get(modelType));
                }
            }
        }
        return ret;
    }

    // 非Npc不支持monster,这个接口针对非npc过滤掉monster
    public void addSodier(List<Integer> soldiers) {
        boolean filterMonster = filterMonster();
        for (int index = 0; index < soldiers.size(); index += 2) {
            int gid = soldiers.get(index);
            int count = soldiers.get(index + 1);
            WarriorConf conf = WarriorConfManager.getInstance().getWarriorConf(gid);
            if (filterMonster && (conf == null || conf.isMonster())) {
                LoggerService.debug("userId:{} add monster to troop key:{},value:{}", gid, soldiers.get(index + 1));
                continue;
            }

            if (!soldierMap.containsKey(gid)) {
                if (count > 0) {
                    soldierMap.put(gid, count);
                }
            } else {
                int newCount = soldierMap.get(gid) + count;
                if (newCount > 0) {
                    soldierMap.put(gid, newCount);
                } else {
                    soldierMap.remove(gid);
                }
            }

        }

    }

    private boolean filterMonster() {
        return userId != UserInfo.NPC_USER;
    }

    public void setSoldiers(Map<Integer, Integer> soldiers) {
        this.soldierMap = new HashMap<Integer, Integer>();
        addSodier(GameUtility.convertMapToIntList(soldiers));
    }

    public double getStartPostion() {
        return startPosition;
    }

    public void setStartPosition(float startPosition) {
        this.startPosition = startPosition;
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

    public int getTotalTime() {
        return (int) ((getEndMarchTime() - getStartMarchTime()) / 1000);
    }

    public boolean isValid() {
        return isValid;
    }

    public void setValid(boolean isValid) {
        this.isValid = isValid;
    }

    public Boolean isWithdraw() {
        return isWithdraw;
    }

    public void setWithdraw(boolean isWithdraw) {
        this.isWithdraw = isWithdraw;
    }

    public boolean isRetreat() {
        return isRetreat;
    }

    public void setRetreat(boolean isRetreat) {
        this.isRetreat = isRetreat;
    }

    public long getWarId() {
        return warId;
    }

    public void setWarId(long warId) {
        this.warId = warId;
    }

    public List<Double> getBuffs() {
        if (buffs != null) {
            List<Double> retList = new ArrayList<Double>();
            for (Integer key : buffs.keySet()) {
                double effectValue = buffs.get(key) * 1.0 / ConstantConfig.base_percent_value;
                retList.add(new Double(key));
                retList.add(effectValue);
            }
            return retList;
        } else {
            return new ArrayList<Double>();
        }
    }

    public BattleFieldTroopType getTroopType() {
        return troopType;
    }

    public void setTroopType(BattleFieldTroopType troopType) {
        this.troopType = troopType;
    }

    public void replaceBuff(int buffType, double effVal) {
        int saveValue = (int) (effVal * ConstantConfig.base_percent_value);
        if (saveValue == 0) {
            return;
        }
        if (buffs != null) {
            buffs.put(buffType, saveValue);
        } else {
            buffs = new ConcurrentHashMap<Integer, Integer>();
            buffs.put(buffType, saveValue);
        }

    }

    public boolean isNpc() {
        return userId == UserInfo.NPC_USER;
    }

    public long getTransferBuffNode() {
        return transferBuffNode;
    }

    public void setTransferBuffNode(long transferBuffNode) {
        this.transferBuffNode = transferBuffNode;
    }

    public void deleteBuff(BattleFieldBuffType deleteBuff) {
        if (buffs != null) {
            buffs.remove(deleteBuff.id());
        }
    }

    public boolean hasBuffByType(BattleFieldBuffType ty) {
        if (buffs != null) {
            return buffs.containsKey(ty.id());
        }
        return false;
    }

    public int getTransferBuffValue() {
        if (buffs != null) {
            Integer val = buffs.get(BattleFieldBuffType.Tranfer.id());
            if (val == null) {
                return 0;
            } else {
                return (int) (val / ConstantConfig.base_percent_value);
            }
        }
        return 0;
    }

    public boolean hasBuff() {
        return buffs != null && buffs.size() > 0;
    }

    public int getBuffValue(BattleFieldBuffType buffType) {
        if (buffs != null) {
            Integer val = buffs.get(buffType.id());
            if (val == null) {
                return 0;
            } else {
                return val;
            }
        }
        return 0;
    }

    public int getSoldierCount(Integer soldierGid) {
        Integer count = soldierMap.get(soldierGid);
        if (count != null) {
            return count;
        } else {
            return 0;
        }
    }

    public long getFighterId() {
        return fighterId;
    }

    public void setFighterId(long fighterId) {
        this.fighterId = fighterId;
    }

    public int getFighterAdvanceLevel() {
        return fighterAdvanceLevel;
    }

    public void setFighterAdvanceLevel(int fighterAdvanceLevel) {
        this.fighterAdvanceLevel = fighterAdvanceLevel;
    }

    public int getFighterSkinGid() {
        return fighterSkinGid;
    }

    public void setFighterSkinGid(int fighterSkinGid) {
        this.fighterSkinGid = fighterSkinGid;
    }
}
