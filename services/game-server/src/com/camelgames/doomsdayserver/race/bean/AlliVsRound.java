package com.camelgames.doomsdayserver.race.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.AlliRaceWarStatus;
import com.camelgames.doomsdayserver.GameEnums.AlliVsRoundLoop;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;

@CacheAnnotation(prefix = "avs_round")
public class AlliVsRound extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -1974645456762962887L;

    public static final String EntryTableName = "allivs_round";

    private long id;
    private long warId;
    private long attackAllianceId;
    private int attackServerId;
    private long defendAllianceId;
    private int defendServerId;
    private long createTime = Time.nowLong();
    private long battleTime;
    private long round1Win;
    private long round1BattleId;
    private long round2Win;
    private long round2BattleId;
    private long round3Win;
    private long round3BattleId;
    private AlliRaceWarStatus stage = AlliRaceWarStatus.Fight32;
    private boolean attackWin;
    private int loopNum;

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.warId = rs.getLong("war_id");
        this.attackAllianceId = rs.getLong("attack_alliance_id");
        this.attackServerId = rs.getInt("attack_server_id");
        this.defendAllianceId = rs.getLong("defend_alliance_id");
        this.defendServerId = rs.getInt("defend_server_id");
        this.createTime = rs.getLong("create_time");
        this.battleTime = rs.getLong("battle_time");
        this.round1Win = rs.getLong("round1_win");
        this.round1BattleId = rs.getLong("round1_battle_id");
        this.round2Win = rs.getLong("round2_win");
        this.round2BattleId = rs.getLong("round2_battle_id");
        this.round3Win = rs.getLong("round3_win");
        this.round3BattleId = rs.getLong("round3_battle_id");
        this.stage = IdEnum.get(AlliRaceWarStatus.class, rs.getInt("stage"));
        this.attackWin = rs.getBoolean("attack_win");
        this.loopNum = rs.getInt("loop_num");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "war_id", "attack_alliance_id", "attack_server_id", "defend_alliance_id", "defend_server_id", "create_time", "battle_time", "round1_win", "round1_battle_id",
                "round2_win", "round2_battle_id", "round3_win", "round3_battle_id", "stage", "attack_win", "loop_num" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.warId, this.attackAllianceId, this.attackServerId, this.defendAllianceId, this.defendServerId, this.createTime, this.battleTime, this.round1Win,
                this.round1BattleId, this.round2Win, this.round2BattleId, this.round3Win, this.round3BattleId, this.stage.id(), this.attackWin, this.loopNum };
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

    public long getAttackAllianceId() {
        return attackAllianceId;
    }

    public long getDefendAllianceId() {
        return defendAllianceId;
    }

    public long getBattleTime() {
        return battleTime;
    }

    public long getRound1Win() {
        return round1Win;
    }

    public long getRound1BattleId() {
        return round1BattleId;
    }

    public long getRound2Win() {
        return round2Win;
    }

    public long getRound2BattleId() {
        return round2BattleId;
    }

    public long getRound3Win() {
        return round3Win;
    }

    public long getRound3BattleId() {
        return round3BattleId;
    }

    public AlliVsRound setId(long id) {
        this.id = id;
        return this;
    }

    public AlliVsRound setWarId(long warId) {
        this.warId = warId;
        return this;
    }

    public AlliVsRound setAttackAllianceId(long attackAllianceId) {
        this.attackAllianceId = attackAllianceId;
        return this;
    }

    public AlliVsRound setDefendAllianceId(long defendAllianceId) {
        this.defendAllianceId = defendAllianceId;
        return this;
    }

    public AlliVsRound setBattleTime(long battleTime) {
        this.battleTime = battleTime;
        return this;
    }

    public AlliVsRound setRound1Win(long round1Win) {
        this.round1Win = round1Win;
        return this;
    }

    public AlliVsRound setRound1BattleId(long round1BattleId) {
        this.round1BattleId = round1BattleId;
        return this;
    }

    public AlliVsRound setRound2Win(long round2Win) {
        this.round2Win = round2Win;
        return this;
    }

    public AlliVsRound setRound2BattleId(long round2BattleId) {
        this.round2BattleId = round2BattleId;
        return this;
    }

    public AlliVsRound setRound3Win(long round3Win) {
        this.round3Win = round3Win;
        return this;
    }

    public AlliVsRound setRound3BattleId(long round3BattleId) {
        this.round3BattleId = round3BattleId;
        return this;
    }

    public int getAttackServerId() {
        return attackServerId;
    }

    public int getDefendServerId() {
        return defendServerId;
    }

    public AlliVsRound setAttackServerId(int attackServerId) {
        this.attackServerId = attackServerId;
        return this;
    }

    public AlliVsRound setDefendServerId(int defendServerId) {
        this.defendServerId = defendServerId;
        return this;
    }

    public boolean isAttackWin() {
        return attackWin;
    }

    public AlliVsRound setAttackWin(boolean attackWin) {
        this.attackWin = attackWin;
        return this;
    }

    public AlliRaceWarStatus getStage() {
        return stage;
    }

    public AlliVsRound setStage(AlliRaceWarStatus stage) {
        this.stage = stage;
        return this;
    }

    public int getLoopNum() {
        return loopNum;
    }

    public AlliVsRound setLoopNum(int loopNum) {
        this.loopNum = loopNum;
        return this;
    }

    public long getCreateTime() {
        return createTime;
    }

    public AlliVsRound setCreateTime(long createTime) {
        this.createTime = createTime;
        return this;
    }

    public boolean finish() {
        return this.round1Win != AllianceInfo.NO_ALLIANCE && this.round2Win != AllianceInfo.NO_ALLIANCE && this.round3Win != AllianceInfo.NO_ALLIANCE;
    }

    public long getWinAllianceId() {
        return this.attackWin ? this.attackAllianceId : this.defendAllianceId;
    }

    public long getLoseAllianceId() {
        return this.attackWin ? this.defendAllianceId : this.attackAllianceId;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

    public boolean needFight(AlliVsRoundLoop loop) {
        if (loop == AlliVsRoundLoop.first)
            return this.round1Win == AllianceInfo.NO_ALLIANCE;
        else if (loop == AlliVsRoundLoop.second)
            return this.round2Win == AllianceInfo.NO_ALLIANCE;
        else
            return this.round3Win == AllianceInfo.NO_ALLIANCE;
    }

    public void setWin(AlliVsRoundLoop loop, long winAllianceId, long battleReportId) {
        if (loop == AlliVsRoundLoop.first) {
            this.round1Win = winAllianceId;
            this.round1BattleId = battleReportId;
        } else if (loop == AlliVsRoundLoop.second) {
            this.round2Win = winAllianceId;
            this.round2BattleId = battleReportId;
        } else {
            this.round3Win = winAllianceId;
            this.round3BattleId = battleReportId;
        }
    }

}
