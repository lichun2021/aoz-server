package com.camelgames.doomsdayserver.race.bean;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.GameEnums.AlliRaceWarStatus;
import com.camelgames.doomsdayserver.GameEnums.AlliVsRoundLoop;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "avs_team")
public class AlliVsTeam extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -1974645456762962887L;

    public static final String EntryTableName = "allivs_team";

    private long id;
    private long warId;
    private long allianceId;
    private long joinTime;
    private List<Long> formation1 = Lists.newArrayList();
    private List<Long> formation2 = Lists.newArrayList();
    private List<Long> formation3 = Lists.newArrayList();
    private AlliRaceWarStatus stage = AlliRaceWarStatus.Apply;
    private int position;
    private int serverId;

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.warId = rs.getLong("war_id");
        this.allianceId = rs.getLong("alliance_id");
        this.joinTime = rs.getLong("join_time");
        this.formation1 = GameUtility.convertStringToList(rs.getString("formation1"), Long.class);
        this.formation2 = GameUtility.convertStringToList(rs.getString("formation2"), Long.class);
        this.formation3 = GameUtility.convertStringToList(rs.getString("formation3"), Long.class);
        this.stage = IdEnum.get(AlliRaceWarStatus.class, rs.getInt("stage"));
        this.position = rs.getInt("position");
        this.serverId = rs.getInt("server_id");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "war_id", "alliance_id", "join_time", "formation1", "formation2", "formation3", "stage", "position", "server_id" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.warId, this.allianceId, this.joinTime, GameUtility.convertListToString(this.formation1), GameUtility.convertListToString(this.formation2), GameUtility
                .convertListToString(this.formation3), this.stage.id(), this.position, this.serverId };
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
        return new String[] { "war_id" };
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
        return new long[] { this.warId };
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

    public long getWarId() {
        return warId;
    }

    public long getAllianceId() {
        return allianceId;
    }

    public long getJoinTime() {
        return joinTime;
    }

    public List<Long> getFormation1() {
        return Lists.newArrayList(formation1);
    }

    public List<Long> getFormation2() {
        return Lists.newArrayList(formation2);
    }

    public List<Long> getFormation3() {
        return Lists.newArrayList(formation3);
    }

    public AlliVsTeam setId(long id) {
        this.id = id;
        return this;
    }

    public AlliVsTeam setWarId(long warId) {
        this.warId = warId;
        return this;
    }

    public AlliVsTeam setAllianceId(long allianceId) {
        this.allianceId = allianceId;
        return this;
    }

    public AlliVsTeam setJoinTime(long joinTime) {
        this.joinTime = joinTime;
        return this;
    }

    public AlliVsTeam setFormation1(List<Long> formation1) {
        this.formation1 = formation1;
        return this;
    }

    public AlliVsTeam setFormation2(List<Long> formation2) {
        this.formation2 = formation2;
        return this;
    }

    public AlliVsTeam setFormation3(List<Long> formation3) {
        this.formation3 = formation3;
        return this;
    }

    public AlliRaceWarStatus getStage() {
        return stage;
    }

    public AlliVsTeam setStage(AlliRaceWarStatus stage) {
        this.stage = stage;
        return this;
    }

    public int getPosition() {
        return position;
    }

    public AlliVsTeam setPosition(int position) {
        this.position = position;
        return this;
    }

    public int getServerId() {
        return serverId;
    }

    public AlliVsTeam setServerId(int serverId) {
        this.serverId = serverId;
        return this;
    }

    public void addFormation(long userId, AlliVsRoundLoop loop) {
        if (loop == AlliVsRoundLoop.first && !this.formation1.contains(userId)) {
            this.formation1.add(userId);
        } else if (loop == AlliVsRoundLoop.second && !this.formation2.contains(userId)) {
            this.formation2.add(userId);
        } else if (loop == AlliVsRoundLoop.third && !this.formation3.contains(userId)) {
            this.formation3.add(userId);
        }
    }

    public int formationSize(AlliVsRoundLoop loop) {
        if (loop == AlliVsRoundLoop.first) {
            return this.formation1.size();
        } else if (loop == AlliVsRoundLoop.second) {
            return this.formation2.size();
        } else if (loop == AlliVsRoundLoop.third) {
            return this.formation3.size();
        }
        return 0;
    }

    public void removeFormation(long userId) {
        this.formation1.remove(userId);
        this.formation2.remove(userId);
        this.formation3.remove(userId);
    }

    public boolean inFormation(long userId) {
        return this.formation1.contains(userId) || this.formation2.contains(userId) || this.formation3.contains(userId);
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

    public List<Long> getFormation(AlliVsRoundLoop loop) {
        if (loop == AlliVsRoundLoop.first) {
            return Lists.newArrayList(this.formation1);
        } else if (loop == AlliVsRoundLoop.second) {
            return Lists.newArrayList(this.formation2);
        } else {
            return Lists.newArrayList(this.formation3);
        }
    }

}
