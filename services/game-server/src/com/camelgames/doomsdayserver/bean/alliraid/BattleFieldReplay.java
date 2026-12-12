package com.camelgames.doomsdayserver.bean.alliraid;

import java.io.ByteArrayInputStream;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang.StringUtils;
import org.msgpack.util.json.JSONUnpacker;

import com.camelgames.GameEnum;
import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.GameEnums.AlliBattleSyncType;
import com.camelgames.doomsdayserver.configs.AllianceWarMapConf;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAlliance;
import com.camelgames.doomsdayserver.messagepack.messages.view.alliancebattle.ViewAlliBattleNodeContainer;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "bf_replay")
public class BattleFieldReplay extends EntryObject implements SqlObject {
    private static final long serialVersionUID = 3873201404840710272L;

    private static final String EntryTableName = "battle_field_replay";

    private long warId;
    private long startTime;
    private long finishTime;
    private ViewAlliance attackAlliance;
    private ViewAlliance defenceAlliance;
    private List<Long> attackUsers = new ArrayList<Long>();
    private List<Long> defenceUsers = new ArrayList<Long>();
    private AllianceWarMapConf conf;
    private ViewAlliBattleNodeContainer nodeContainer;
    // 副本战斗需要读取BattleFieldReplayScene 记录
    private AlliBattleSyncType warType = AlliBattleSyncType.None;
    private int totalStage;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.warId = rs.getLong("war_id");
        this.startTime = rs.getLong("start_time");
        this.finishTime = rs.getLong("finish_time");
        this.attackUsers = GameUtility.convertStringToList(rs.getString("attack_users"), Long.class);
        this.defenceUsers = GameUtility.convertStringToList(rs.getString("defence_users"), Long.class);
        GameEnum val = IdEnum.tryGet(AlliBattleSyncType.class, rs.getInt("war_type"));
        if (val != null) {
            warType = (AlliBattleSyncType) val;
        } else {
            warType = AlliBattleSyncType.None;
        }
        this.totalStage = rs.getInt("total_stage");
        try {
            JSONUnpacker unpacker = new JSONUnpacker(new ByteArrayInputStream(rs.getString("attack_alliance").getBytes()));
            this.attackAlliance = decodeAllianceName(unpacker.read(ViewAlliance.class));
            unpacker = new JSONUnpacker(new ByteArrayInputStream(rs.getString("defence_alliance").getBytes()));
            this.defenceAlliance = decodeAllianceName(unpacker.read(ViewAlliance.class));

            String confStr = rs.getString("configs");
            if (StringUtils.isNotBlank(confStr)) {
                unpacker = new JSONUnpacker(new ByteArrayInputStream(rs.getString("configs").getBytes()));
                conf = unpacker.read(AllianceWarMapConf.class);
            } else {
                conf = null;
            }

            String containerStr = rs.getString("nodes");
            if (StringUtils.isNotBlank(containerStr)) {
                unpacker = new JSONUnpacker(new ByteArrayInputStream(containerStr.getBytes()));
                nodeContainer = unpacker.read(ViewAlliBattleNodeContainer.class);
            } else {
                nodeContainer = null;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    @Override
    public String getEntryObjectIdColunm() {
        return "war_id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "war_id", "start_time", "finish_time", "attack_alliance", "defence_alliance", "attack_users", "defence_users", "configs", "nodes", "war_type", "total_stage" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { warId, startTime, finishTime, encodeAllianceName(attackAlliance).toString(), encodeAllianceName(defenceAlliance).toString(), StringUtils.join(attackUsers, ","),
                StringUtils.join(defenceUsers, ","), conf == null ? "" : conf.toString(), nodeContainer == null ? "" : nodeContainer.toString(), warType.id(), totalStage };
    }

    @Override
    public Object[] getOldColumnValue() {
        return null;
    }

    @Override
    public void setOldColumnValue(Object[] oldColumnValue) {

    }

    @Override
    public String[] getSqlOwnerFields() {
        return new String[] { "war_id" };
    }

    @Override
    public String[] getIncrementColunmNames() {
        return null;
    }

    @Override
    public boolean isArrayElement() {
        return false;
    }

    @Override
    public long[] getOwners() {
        return new long[] { warId };
    }

    @Override
    public void setEntryObjectId(long id) {
        this.warId = id;

    }

    @Override
    public long getEntryObjectId() {
        return warId;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public long getWarId() {
        return warId;
    }

    public void setWarId(long warId) {
        this.warId = warId;
    }

    public long getStartTime() {
        return startTime;
    }

    public void setStartTime(long startTime) {
        this.startTime = startTime;
    }

    public long getFinishTime() {
        return finishTime;
    }

    public void setFinishTime(long finishTime) {
        this.finishTime = finishTime;
    }

    public ViewAlliance getAttackAlliance() {
        return attackAlliance;
    }

    public void setAttackAlliance(ViewAlliance attackAlliance) {
        this.attackAlliance = attackAlliance;
    }

    private ViewAlliance encodeAllianceName(ViewAlliance alliance) {
        // 过滤非法字符
        if (alliance == null) {
            return new ViewAlliance();
        } else {
            ViewAlliance newAlliance = alliance.copySimple();
            newAlliance.name = GameUtility.encodeStr(alliance.name);
            newAlliance.shortName = GameUtility.encodeStr(alliance.shortName);
            return newAlliance;
        }
    }

    private ViewAlliance decodeAllianceName(ViewAlliance alliance) {
        if (alliance == null) {
            return new ViewAlliance();
        } else {
            ViewAlliance newAlliance = alliance.copySimple();
            newAlliance.name = GameUtility.decodeStr(alliance.name);
            newAlliance.shortName = GameUtility.decodeStr(alliance.shortName);
            return newAlliance;
        }
    }

    public ViewAlliance getDefenceAlliance() {
        return defenceAlliance;
    }

    public void setDefenceAlliance(ViewAlliance defenceAlliance) {
        this.defenceAlliance = defenceAlliance;
    }

    public List<Long> getAttackUsers() {
        return attackUsers;
    }

    public List<Long> getDefenceUsers() {
        return defenceUsers;
    }

    public void setAttackUsers(List<Long> attackUsers) {
        this.attackUsers = attackUsers;
    }

    public void setDefenceUsers(List<Long> defenceUsers) {
        this.defenceUsers = defenceUsers;
    }

    public AllianceWarMapConf getConf() {
        return conf;
    }

    public void setConf(AllianceWarMapConf conf) {
        this.conf = conf;
    }

    public void setNodeContainer(ViewAlliBattleNodeContainer container) {
        nodeContainer = container;
    }

    public ViewAlliBattleNodeContainer getNodeContainer() {
        return nodeContainer;
    }

    public AlliBattleSyncType getWarType() {
        return warType;
    }

    public void setWarType(AlliBattleSyncType warType) {
        this.warType = warType;
    }

    public int getTotalStage() {
        return totalStage;
    }

    public void setTotalStage(int totalStage) {
        this.totalStage = totalStage;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }
}
