package com.camelgames.doomsdayserver.bean.mail;

import java.io.Serializable;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.alibaba.fastjson.annotation.JSONField;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailNpc4Success;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailNpc4TroopData;
import com.camelgames.doomsdayserver.world.MapNode;
import com.camelgames.messages.MessageBase;
import com.camelgames.storage.CacheAnnotation;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "npc4s_m")
public class Npc4SuccessMail extends MailBasic {

    private static final long serialVersionUID = -6884505732644060528L;

    public static transient List<MailType> ValidateTypes = Lists.newArrayList();

    static {
        ValidateTypes.add(MailType.Npc4Success);
    }

    public static transient String EntryTableName = "mail_npc4_success";

    private static final TypeReference<Npc4TroopData> TROOP_TYPE = new TypeReference<Npc4TroopData>() {
    };
    private static final TypeReference<List<Npc4TroopData>> LEVEL_TROOP_TYPE = new TypeReference<List<Npc4TroopData>>() {
    };

    private long nodeId;
    private int winLevel;
    private Npc4TroopData totalData;
    private Npc4TroopData selfData;
    private List<Npc4TroopData> levelData = Lists.newArrayList();
    private int attackType = 0;
    private int attackRemGid; // 先于attackType判断
    private int attackRemLevel;
    private boolean attackRemWin;
    private int xp;
    private long playBackId;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);

        this.nodeId = rs.getLong("node_id");
        this.winLevel = rs.getInt("win");
        this.totalData = JSON.parseObject(rs.getString("total_data"), TROOP_TYPE);
        this.selfData = JSON.parseObject(rs.getString("self_data"), TROOP_TYPE);
        this.levelData = JSON.parseObject(rs.getString("level_data"), LEVEL_TROOP_TYPE);
        this.attackType = rs.getInt("attack_type");
        this.attackRemGid = rs.getInt("attack_rem_gid");
        this.attackRemLevel = rs.getInt("attack_rem_level");
        this.attackRemWin = rs.getBoolean("attack_rem_win");
        this.xp = rs.getInt("xp");
        this.playBackId = rs.getLong("play_back_id");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content", "reward", "node_id", "win", "total_data", "self_data", "level_data", "attack_type",
                "attack_rem_gid", "attack_rem_level", "attack_rem_win", "xp", "play_back_id" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.sender, this.receiver, this.mailType.id(), this.sendTime, this.titleId, this.contentId, GameUtility.convertListToString(this.reward),
                this.nodeId, this.winLevel, JSON.toJSONString(this.totalData), JSON.toJSONString(this.selfData), JSON.toJSONString(this.levelData),
                this.attackType, this.attackRemGid, this.attackRemLevel,
                this.attackRemWin, this.xp, this.playBackId };
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public long getNodeId() {
        return nodeId;
    }

    public void setNodeId(long nodeId) {
        this.nodeId = nodeId;
    }

    public int getWinLevel() {
        return winLevel;
    }

    public void setWinLevel(int winLevel) {
        this.winLevel = winLevel;
    }

    public Npc4TroopData getTotalData() {
        return totalData;
    }

    public void setTotalData(Npc4TroopData totalData) {
        this.totalData = totalData;
    }

    public Npc4TroopData getSelfData() {
        return selfData;
    }

    public void setSelfData(Npc4TroopData selfData) {
        this.selfData = selfData;
    }

    public List<Npc4TroopData> getLevelData() {
        return levelData;
    }

    public void setLevelData(List<Npc4TroopData> levelData) {
        this.levelData = levelData;
    }

    public int getAttackType() {
        return attackType;
    }

    public Npc4SuccessMail setAttackType(int attackType) {
        this.attackType = attackType;
        return this;
    }

    public int isAttackRemGid() {
        return attackRemGid;
    }

    public void setAttackRemGid(int attackRemGid) {
        this.attackRemGid = attackRemGid;
    }

    public boolean isAttackRemWin() {
        return attackRemWin;
    }

    public void setAttackRemWin(boolean attackRemWin) {
        this.attackRemWin = attackRemWin;
    }

    public void setAttackRemLevel(int attackRemLevel) {
        this.attackRemLevel = attackRemLevel;
    }

    @Override
    public MessageBase getExtData() {
        ViewMailNpc4Success extData = new ViewMailNpc4Success();
        if (this.attackRemGid == 0) {
            if (this.winLevel == -1) {
                extData.winLevel = this.winLevel;
            } else {
                extData.winLevel = this.winLevel + 1;
            }
            extData.type = this.attackType - 1;
        } else {
            extData.winLevel = 1;
            extData.type = 2;
            extData.attackRemGid = this.attackRemGid;
            extData.attackRemWin = this.attackRemWin;
            extData.attackRemLevel = this.attackRemLevel;
            extData.xp = this.xp;
            extData.playBackId = this.playBackId;
        }
        extData.x = MapNode.idToX(this.nodeId);
        extData.y = MapNode.idToY(this.nodeId);
        extData.total = createViewMailNpc4TroopData(this.totalData);
        extData.self = createViewMailNpc4TroopData(this.selfData);
        for (Npc4TroopData data : this.levelData) {
            extData.levels.add(createViewMailNpc4TroopData(data));
        }
        return extData;
    }

    private ViewMailNpc4TroopData createViewMailNpc4TroopData(Npc4TroopData data) {
        ViewMailNpc4TroopData view = new ViewMailNpc4TroopData();
        view.powerLose = data.getPowerLose();
        view.totalSolider = data.getTotalSolider();
        view.woundedSolider = data.getWoundedSolider();
        view.survivedSolider = data.getSurvivedSolider();
        return view;
    }

    public int getXp() {
        return xp;
    }

    public void setXp(int xp) {
        this.xp = xp;
    }

    public long getPlayBackId() {
        return playBackId;
    }

    public void setPlayBackId(long playBackId) {
        this.playBackId = playBackId;
    }

    public static class Npc4TroopData implements Serializable {

        private static final long serialVersionUID = -6046335111944522785L;

        @JSONField(name = "p")
        private int powerLose;

        @JSONField(name = "t")
        private int totalSolider;

        @JSONField(name = "w")
        private int woundedSolider;

        @JSONField(name = "s")
        private int survivedSolider;

        public void addPowerLose(int powerLose) {
            this.powerLose += powerLose;
        }

        public void addPowerLose(Map<Long, Integer> powerLoseMap) {
            for (int v : powerLoseMap.values())
                this.powerLose += v;
        }

        public void addSurvivedSolider(Map<Integer, Integer> survivedMap) {
            this.survivedSolider += WarriorConfManager.getInstance().getWarriorPopulation(survivedMap);
        }

        public void addTotalSolider(Map<Integer, Integer> soliderMap) {
            this.totalSolider += WarriorConfManager.getInstance().getWarriorPopulation(soliderMap);
        }

        public void addWoundedSolider(Map<Integer, Integer> woundedMap) {
            this.woundedSolider += WarriorConfManager.getInstance().getWarriorPopulation(woundedMap);
        }

        public int getPowerLose() {
            return powerLose;
        }

        public Npc4TroopData setPowerLose(int power) {
            this.powerLose = power;
            return this;
        }

        public int getTotalSolider() {
            return totalSolider;
        }

        public Npc4TroopData setTotalSolider(int total) {
            this.totalSolider = total;
            return this;
        }

        public int getWoundedSolider() {
            return woundedSolider;
        }

        public Npc4TroopData setWoundedSolider(int wounded) {
            this.woundedSolider = wounded;
            return this;
        }

        public int getSurvivedSolider() {
            return survivedSolider;
        }

        public Npc4TroopData setSurvivedSolider(int survived) {
            this.survivedSolider = survived;
            return this;
        }

    }

}
