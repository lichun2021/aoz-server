package com.camelgames.doomsdayserver.cross.bean;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang.StringUtils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.mail.PvpUser;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;
import com.google.common.collect.Maps;

@CacheAnnotation(prefix = "a_b_r_r", timeout = 0)
public class AlliBattleReportResult extends EntryObject implements SqlObject {
    private static final long serialVersionUID = 5472601697931890530L;

    public static final String EntryTableName = "alli_battle_report_result";

    private static TypeReference<Map<Long, PvpUser>> AttackerDefenderType = new TypeReference<Map<Long, PvpUser>>() {
    };
    
    private static TypeReference<Map<Integer, List<Long>>> ResultServerUserType = new TypeReference<Map<Integer, List<Long>>>() {
    };

    private long id;
    private List<Integer> serverIds;
    private Map<Integer, List<Long>> userIdMap;
    private long playBackId;
    private boolean attack;
    private long nodeId;
    private boolean win;
    private int endTime = Time.nowInt();
    private Map<Long, PvpUser> attackers = Maps.newHashMap();
    private Map<Long, PvpUser> defenders = Maps.newHashMap();
    private boolean quickFight;

    public final static long NO_REPORT = 0L;

    private Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        String str = rs.getString("server_id");
        if (!StringUtils.isNotBlank(str)) {
            this.serverIds = GameUtility.convertStringToList(str, Integer.class);
        }

        userIdMap = JSON.parseObject(rs.getString("user_id"), ResultServerUserType);

        this.playBackId = rs.getLong("play_back_id");
        this.attack = rs.getBoolean("attack");
        this.nodeId = rs.getLong("node_id");
        this.win = rs.getBoolean("win");
        this.endTime = rs.getInt("end_time");
        this.attackers = JSON.parseObject(rs.getString("attackers"), AttackerDefenderType);
        this.defenders = JSON.parseObject(rs.getString("defenders"), AttackerDefenderType);
        this.quickFight = rs.getBoolean("quick_fight");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "server_id", "user_id", "play_back_id", "attack", "node_id", "win", "end_time", "attackers", "defenders", "quick_fight" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, StringUtils.join(this.serverIds, ","), JSON.toJSONString(this.userIdMap), this.playBackId, this.attack, this.nodeId, this.win, this.endTime, JSON.toJSONString(this.attackers),
                JSON.toJSONString(this.defenders), this.quickFight };
    }

    @Override
    public Object[] getOldColumnValue() {
        return this.oldColumnValue;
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
        return new long[] { this.id };
    }

    @Override
    public void setEntryObjectId(long id) {
        this.id = id;
    }

    @Override
    public long getEntryObjectId() {
        return this.id;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public long getId() {
        return id;
    }

//    public long getUserId() {
//        return userId;
//    }

    public boolean isAttack() {
        return attack;
    }

    public long getNodeId() {
        return nodeId;
    }

    public boolean isWin() {
        return win;
    }

    public int getEndTime() {
        return endTime;
    }

//    public long getServerId() {
//        return serverId;
//    }

    public void setId(long id) {
        this.id = id;
    }

//    public void setUserId(long userId) {
//        this.userId = userId;
//    }

    public void setAttack(boolean attack) {
        this.attack = attack;
    }

    public void setNodeId(long nodeId) {
        this.nodeId = nodeId;
    }

    public void setWin(boolean win) {
        this.win = win;
    }

    public void setEndTime(int endTime) {
        this.endTime = endTime;
    }

//    public void setServerId(long serverId) {
//        this.serverId = serverId;
//    }

    public long getPlayBackId() {
        return playBackId;
    }

    public void setPlayBackId(long playBackId) {
        this.playBackId = playBackId;
    }

    public Map<Long, PvpUser> getAttackers() {
        return attackers;
    }

    public Map<Long, PvpUser> getDefenders() {
        return defenders;
    }

    public boolean isQuickFight() {
        return quickFight;
    }

    public void setAttackers(Map<Long, PvpUser> attackers) {
        this.attackers = attackers;
    }

    public void setDefenders(Map<Long, PvpUser> defenders) {
        this.defenders = defenders;
    }

    public void setQuickFight(boolean quickFight) {
        this.quickFight = quickFight;
    }

    public String getAttackerMapStr() {
        return JSON.toJSONString(this.attackers);
    }

    public String getDefenderMapStr() {
        return JSON.toJSONString(this.defenders);
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }
    
    public Map<Integer, List<Long>> getServerUserMap() {
        if (userIdMap == null) {
            return new HashMap<Integer, List<Long>>();
        } else {
            return Collections.unmodifiableMap(userIdMap);
        }
    }

    public void setServers(List<Integer> newList) {
        this.serverIds = newList;
    }

    public void setUsers(Map<Integer, List<Long>> serverUserMap) {
        this.userIdMap = serverUserMap;
    }

    public List<Integer> getServerIds() {
        if(serverIds==null) {
            return new ArrayList<Integer>();
        }else {
            return Collections.unmodifiableList(serverIds);
        }
    }

}
