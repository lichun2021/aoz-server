package com.camelgames.doomsdayserver.race.bean;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.GameEnums.AlliRaceWarStatus;
import com.camelgames.doomsdayserver.GameEnums.AlliVsFight;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "avs_")
public class AlliVs extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -5666886612595632246L;

    public static final String EntryTableName = "allivs";

    public static long FightDuration = 2 * Time.Hour;

    private long id;
    private long applyTime; // 报名时间
    private long fight32Time;// 32强开启时间
    private AlliVsFight fight32 = AlliVsFight.wait;
    private long fight16Time;// 16强开启时间
    private AlliVsFight fight16 = AlliVsFight.wait;
    private long fight8Time;// 8强开启时间
    private AlliVsFight fight8 = AlliVsFight.wait;
    private long fight4Time;// 4强开启时间
    private AlliVsFight fight4 = AlliVsFight.wait;
    private long fight2Time;// 2强开启时间
    private AlliVsFight fight2 = AlliVsFight.wait;
    private long fight1Time;// 1强开启时间
    private AlliVsFight fight1 = AlliVsFight.wait;
    private List<Integer> servers = Lists.newArrayList();
    private AlliRaceWarStatus stage = AlliRaceWarStatus.Apply;
    private int battleServerId;
    private int loopNum;
    private long createTime = Time.nowLong();
    private long winAllianceId;
    private String winFullName = "";
    private String winShortName = "";
    private int winServerId;
    private int warIndex;
    private int warGroup;
    private long finishedTime;

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.applyTime = rs.getLong("apply_time");
        this.fight32Time = rs.getLong("fight_32_time");
        this.fight32 = IdEnum.get(AlliVsFight.class, rs.getInt("fight_32"));
        this.fight16Time = rs.getLong("fight_16_time");
        this.fight16 = IdEnum.get(AlliVsFight.class, rs.getInt("fight_16"));
        this.fight8Time = rs.getLong("fight_8_time");
        this.fight8 = IdEnum.get(AlliVsFight.class, rs.getInt("fight_8"));
        this.fight4Time = rs.getLong("fight_4_time");
        this.fight4 = IdEnum.get(AlliVsFight.class, rs.getInt("fight_4"));
        this.fight2Time = rs.getLong("fight_2_time");
        this.fight2 = IdEnum.get(AlliVsFight.class, rs.getInt("fight_2"));
        this.fight1Time = rs.getLong("fight_1_time");
        this.fight1 = IdEnum.get(AlliVsFight.class, rs.getInt("fight_1"));
        this.servers = GameUtility.convertStringToList(rs.getString("servers"), Integer.class);
        this.stage = IdEnum.get(AlliRaceWarStatus.class, rs.getInt("stage"));
        this.battleServerId = rs.getInt("battle_server_id");
        this.loopNum = rs.getInt("loop_num");
        this.createTime = rs.getLong("create_time");
        this.winAllianceId = rs.getLong("win_alliance_id");
        this.winFullName = rs.getString("win_full_name");
        this.winShortName = rs.getString("win_short_name");
        this.winServerId = rs.getInt("win_server_id");
        this.warIndex = rs.getInt("war_index");
        this.warGroup = rs.getInt("war_group");
        this.finishedTime = rs.getLong("finished_time");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "apply_time", "fight_32_time", "fight_32", "fight_16_time", "fight_16", "fight_8_time", "fight_8", "fight_4_time", "fight_4", "fight_2_time", "fight_2",
                "fight_1_time", "fight_1", "servers", "stage", "battle_server_id", "loop_num", "create_time", "win_alliance_id", "win_full_name", "win_short_name", "win_server_id", "war_index",
                "war_group", "finished_time" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.applyTime, this.fight32Time, this.fight32.id(), this.fight16Time, this.fight16.id(), this.fight8Time, this.fight8.id(), this.fight4Time, this.fight4.id(),
                this.fight2Time, this.fight2.id(), this.fight1Time, this.fight1.id(), GameUtility.convertListToString(this.servers), this.stage.id(), this.battleServerId, this.loopNum,
                this.createTime, this.winAllianceId, this.winFullName, this.winShortName, this.winServerId, this.warIndex, this.warGroup, this.finishedTime };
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
        return new String[] { "id" };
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

    public long getApplyTime() {
        return applyTime;
    }

    public long getFight32Time() {
        return fight32Time;
    }

    public AlliVsFight getFight32() {
        return fight32;
    }

    public long getFight16Time() {
        return fight16Time;
    }

    public AlliVsFight getFight16() {
        return fight16;
    }

    public long getFight8Time() {
        return fight8Time;
    }

    public AlliVsFight getFight8() {
        return fight8;
    }

    public long getFight4Time() {
        return fight4Time;
    }

    public AlliVsFight getFight4() {
        return fight4;
    }

    public long getFight2Time() {
        return fight2Time;
    }

    public AlliVsFight getFight2() {
        return fight2;
    }

    public long getFight1Time() {
        return fight1Time;
    }

    public AlliVsFight getFight1() {
        return fight1;
    }

    public List<Integer> getServers() {
        return servers;
    }

    public AlliRaceWarStatus getStage() {
        return stage;
    }

    public int getBattleServerId() {
        return battleServerId;
    }

    public int getLoopNum() {
        return loopNum;
    }

    public AlliVs setId(long id) {
        this.id = id;
        return this;
    }

    public AlliVs setApplyTime(long applyTime) {
        this.applyTime = applyTime;
        return this;
    }

    public AlliVs setFight32Time(long fight32Time) {
        this.fight32Time = fight32Time;
        return this;
    }

    public AlliVs setFight32(AlliVsFight fight32) {
        this.fight32 = fight32;
        return this;
    }

    public AlliVs setFight16Time(long fight16Time) {
        this.fight16Time = fight16Time;
        return this;
    }

    public AlliVs setFight16(AlliVsFight fight16) {
        this.fight16 = fight16;
        return this;
    }

    public AlliVs setFight8Time(long fight8Time) {
        this.fight8Time = fight8Time;
        return this;
    }

    public AlliVs setFight8(AlliVsFight fight8) {
        this.fight8 = fight8;
        return this;
    }

    public AlliVs setFight4Time(long fight4Time) {
        this.fight4Time = fight4Time;
        return this;
    }

    public AlliVs setFight4(AlliVsFight fight4) {
        this.fight4 = fight4;
        return this;
    }

    public AlliVs setFight2Time(long fight2Time) {
        this.fight2Time = fight2Time;
        return this;
    }

    public AlliVs setFight2(AlliVsFight fight2) {
        this.fight2 = fight2;
        return this;
    }

    public AlliVs setFight1Time(long fight1Time) {
        this.fight1Time = fight1Time;
        return this;
    }

    public AlliVs setFight1(AlliVsFight fight1) {
        this.fight1 = fight1;
        return this;
    }

    public AlliVs setServers(List<Integer> servers) {
        this.servers = servers;
        return this;
    }

    public AlliVs setStage(AlliRaceWarStatus stage) {
        this.stage = stage;
        return this;
    }

    public AlliVs setBattleServerId(int battleServerId) {
        this.battleServerId = battleServerId;
        return this;
    }

    public AlliVs setLoopNum(int loopNum) {
        this.loopNum = loopNum;
        return this;
    }

    public long getCreateTime() {
        return createTime;
    }

    public AlliVs setCreateTime(long createTime) {
        this.createTime = createTime;
        return this;
    }

    public long getWinAllianceId() {
        return winAllianceId;
    }

    public String getWinFullName() {
        return winFullName;
    }

    public String getWinShortName() {
        return winShortName;
    }

    public int getWinServerId() {
        return winServerId;
    }

    public AlliVs setWinAllianceId(long winAllianceId) {
        this.winAllianceId = winAllianceId;
        return this;
    }

    public AlliVs setWinFullName(String winFullName) {
        this.winFullName = winFullName;
        return this;
    }

    public AlliVs setWinShortName(String winShortName) {
        this.winShortName = winShortName;
        return this;
    }

    public AlliVs setWinServerId(int winServerId) {
        this.winServerId = winServerId;
        return this;
    }

    public long getstartFightTime(AlliRaceWarStatus fightStage) {
        if (fightStage == AlliRaceWarStatus.Fight32)
            return this.fight32Time;
        else if (fightStage == AlliRaceWarStatus.Fight16)
            return this.fight16Time;
        else if (fightStage == AlliRaceWarStatus.Fight8)
            return this.fight8Time;
        else if (fightStage == AlliRaceWarStatus.Fight4)
            return this.fight4Time;
        else if (fightStage == AlliRaceWarStatus.Fight2)
            return this.fight2Time;
        else if (fightStage == AlliRaceWarStatus.Fight1)
            return this.fight1Time;
        return this.applyTime;
    }

    public boolean isComplete(AlliRaceWarStatus fightStage, AlliVsFight fight) {
        if (fightStage == AlliRaceWarStatus.Fight32)
            return this.fight32 == fight;
        else if (fightStage == AlliRaceWarStatus.Fight16)
            return this.fight16 == fight;
        else if (fightStage == AlliRaceWarStatus.Fight8)
            return this.fight8 == fight;
        else if (fightStage == AlliRaceWarStatus.Fight4)
            return this.fight4 == fight;
        else if (fightStage == AlliRaceWarStatus.Fight2)
            return this.fight2 == fight;
        else if (fightStage == AlliRaceWarStatus.Fight1)
            return this.fight1 == fight;
        return false;
    }

    public void setComplete(AlliRaceWarStatus fightStage, AlliVsFight fight) {
        if (fightStage == AlliRaceWarStatus.Fight32)
            this.fight32 = fight;
        else if (fightStage == AlliRaceWarStatus.Fight16)
            this.fight16 = fight;
        else if (fightStage == AlliRaceWarStatus.Fight8)
            this.fight8 = fight;
        else if (fightStage == AlliRaceWarStatus.Fight4)
            this.fight4 = fight;
        else if (fightStage == AlliRaceWarStatus.Fight2)
            this.fight2 = fight;
        else if (fightStage == AlliRaceWarStatus.Fight1)
            this.fight1 = fight;
    }

    public void addLoop() {
        this.loopNum++;
    }

    public String getWinStr() {
        return "#" + this.winServerId + "(" + this.winShortName + ")" + this.winFullName;
    }

    public boolean openInServer(int serverId) {
        return this.servers.contains(serverId);
    }

    public boolean isEnd() {
        return this.stage == AlliRaceWarStatus.Finished || this.stage == AlliRaceWarStatus.Cancel;
    }

    public boolean inBattleServer() {
        return this.battleServerId == ConstantConfig.server_id;
    }

    public int getWarIndex() {
        return warIndex;
    }

    public AlliVs setWarIndex(int warIndex) {
        this.warIndex = warIndex;
        return this;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

    public boolean inFightStage() {
        return Lists.newArrayList(AlliRaceWarStatus.Fight32, AlliRaceWarStatus.Fight32, AlliRaceWarStatus.Fight16, AlliRaceWarStatus.Fight8, AlliRaceWarStatus.Fight4, AlliRaceWarStatus.Fight2,
                AlliRaceWarStatus.Fight1).contains(this.stage);
    }

    public boolean inApplyStage() {
        return AlliRaceWarStatus.Apply == this.stage;
    }

    public boolean inPrepareStage() {
        return Lists.newArrayList(AlliRaceWarStatus.Apply, AlliRaceWarStatus.Prepare16, AlliRaceWarStatus.Prepare8, AlliRaceWarStatus.Prepare4, AlliRaceWarStatus.Prepare2, AlliRaceWarStatus.Fight2,
                AlliRaceWarStatus.Prepare1).contains(this.stage);
    }

    public boolean inFinishStage() {
        return AlliRaceWarStatus.Finished == this.stage;
    }

    public boolean inCancelStage() {
        return AlliRaceWarStatus.Cancel == this.stage;
    }

    public int getWarGroup() {
        return warGroup;
    }

    public AlliVs setWarGroup(int warGroup) {
        this.warGroup = warGroup;
        return this;
    }

    public int maxServer() {
        return GameUtility.max(this.servers);
    }

    public int minServer() {
        return GameUtility.min(this.servers);
    }

    public long getFinishedTime() {
        return finishedTime;
    }

    public AlliVs setFinishedTime(long finishedTime) {
        this.finishedTime = finishedTime;
        return this;
    }

}
