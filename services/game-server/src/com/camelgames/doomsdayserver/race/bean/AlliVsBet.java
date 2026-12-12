package com.camelgames.doomsdayserver.race.bean;

import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.AlliVsBetStatus;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;

@CacheAnnotation(prefix = "avs_bet")
public class AlliVsBet extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -1974645456762962887L;

    public static final String EntryTableName = "allivs_bet";

    private long id;
    private long roundId;
    private long warId;
    private long userId;
    private int serverId;
    private long betTime = Time.nowLong();
    private int betMojo;
    private long supportAlliance;
    private String supportStr;
    private long opposeAlliance;
    private String opposeStr;
    private AlliVsBetStatus status = AlliVsBetStatus.wait;
    private int winMojo;
    private long flagId;
    private int cancelMojo;
    private long rewardTime = 0;

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.roundId = rs.getLong("round_id");
        this.warId = rs.getLong("war_id");
        this.userId = rs.getLong("user_id");
        this.serverId = rs.getInt("server_id");
        this.betTime = rs.getLong("bet_time");
        this.betMojo = rs.getInt("bet_mojo");
        this.supportAlliance = rs.getLong("support_alliance");
        try {
            this.supportStr = URLDecoder.decode(rs.getString("support_str"), "utf8");
        } catch (Throwable e) {
        }
        this.opposeAlliance = rs.getLong("oppose_alliance");
        try {
            this.opposeStr = URLDecoder.decode(rs.getString("oppose_str"), "utf8");
        } catch (Throwable e) {
        }
        this.status = IdEnum.get(AlliVsBetStatus.class, rs.getInt("status"));
        this.winMojo = rs.getInt("win_mojo");
        this.flagId = rs.getLong("flag_id");
        this.cancelMojo = rs.getInt("cancel_mojo");
        this.rewardTime = rs.getLong("reward_time");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "round_id", "war_id", "user_id", "server_id", "bet_time", "bet_mojo", "support_alliance", "support_str", "oppose_alliance", "oppose_str", "status", "win_mojo",
                "flag_id", "cancel_mojo", "reward_time" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        String support = "";
        try {
            support = URLEncoder.encode(this.supportStr, "utf8");
        } catch (UnsupportedEncodingException e) {
        }
        String oppose = "";
        try {
            oppose = URLEncoder.encode(this.opposeStr, "utf8");
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }
        return new Object[] { id, roundId, warId, userId, serverId, betTime, betMojo, supportAlliance, support, opposeAlliance, oppose, status.id(), winMojo, flagId, cancelMojo, this.rewardTime };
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
        return new String[] { "round_id" };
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
        return new long[] { this.roundId };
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

    public long getRoundId() {
        return roundId;
    }

    public long getWarId() {
        return warId;
    }

    public long getUserId() {
        return userId;
    }

    public int getServerId() {
        return serverId;
    }

    public long getBetTime() {
        return betTime;
    }

    public int getBetMojo() {
        return betMojo;
    }

    public long getSupportAlliance() {
        return supportAlliance;
    }

    public String getSupportStr() {
        return supportStr;
    }

    public long getOpposeAlliance() {
        return opposeAlliance;
    }

    public String getOpposeStr() {
        return opposeStr;
    }

    public AlliVsBetStatus getStatus() {
        return status;
    }

    public int getWinMojo() {
        return winMojo;
    }

    public AlliVsBet setId(long id) {
        this.id = id;
        return this;
    }

    public AlliVsBet setRoundId(long roundId) {
        this.roundId = roundId;
        return this;
    }

    public AlliVsBet setWarId(long warId) {
        this.warId = warId;
        return this;
    }

    public AlliVsBet setUserId(long userId) {
        this.userId = userId;
        return this;
    }

    public AlliVsBet setServerId(int serverId) {
        this.serverId = serverId;
        return this;
    }

    public AlliVsBet setBetTime(long betTime) {
        this.betTime = betTime;
        return this;
    }

    public AlliVsBet setBetMojo(int betMojo) {
        this.betMojo = betMojo;
        return this;
    }

    public AlliVsBet setSupportAlliance(long supportAlliance) {
        this.supportAlliance = supportAlliance;
        return this;
    }

    public AlliVsBet setSupportStr(String supportStr) {
        this.supportStr = supportStr;
        return this;
    }

    public AlliVsBet setOpposeAlliance(long opposeAlliance) {
        this.opposeAlliance = opposeAlliance;
        return this;
    }

    public AlliVsBet setOpposeStr(String opposeStr) {
        this.opposeStr = opposeStr;
        return this;
    }

    public AlliVsBet setStatus(AlliVsBetStatus status) {
        this.status = status;
        return this;
    }

    public AlliVsBet setWinMojo(int winMojo) {
        this.winMojo = winMojo;
        return this;
    }

    public long getFlagId() {
        return flagId;
    }

    public AlliVsBet setFlagId(long flagId) {
        this.flagId = flagId;
        return this;
    }

    public int getCancelMojo() {
        return cancelMojo;
    }

    public AlliVsBet setCancelMojo(int cancelMojo) {
        this.cancelMojo = cancelMojo;
        return this;
    }

    public boolean isWin() {
        return this.status == AlliVsBetStatus.win;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

    public long getRewardTime() {
        return rewardTime;
    }

    public AlliVsBet setRewardTime(long rewardTime) {
        this.rewardTime = rewardTime;
        return this;
    }

}
