package com.camelgames.doomsdayserver.spacewar.bean;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.SpaceWarResult;
import com.camelgames.doomsdayserver.GameEnums.SpaceWarStatus;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "space_war")
public class SpaceWar extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -5666886612595632246L;

    public static final String EntryTableName = "space_war";

    private long id;
    private int attackServerId;
    private int defendServerId;
    private long startTime;
    private long finishTime;
    private long weekStart;
    private long loopStart;
    private SpaceWarStatus status = SpaceWarStatus.Waitting;
    private SpaceWarResult result = SpaceWarResult.Waitting;
    private long attackScore;
    private long defendScore;

    /**
     * 清理玩家跨服飞城的标记,这四个字段废弃了,清理数据单走逻辑
     */
    private int attackKick; // 进攻方服务器清理敌人(进攻方服务器修改)
    private int defendRecall; // 防守方服务器通过消息拉回自己人(RPCSTWarKickEnemy.Request消息是由进攻方服务器发送的,在防守方服务器修改)
    private int defendKick; // 防守方服务器清理敌人(防守方服务器修改)
    private int attackRecall; // 进攻方服务器通过消息拉回自己人(RPCSTWarKickEnemy.Request消息是由防守方服务器发送的,在进攻方服务器修改)
    /**
     * 邮件相关的标记
     */
    private int attackDeclared;
    private int defendDeclared;
    private int attackReminded;
    private int defendReminded;
    private int attackRewarded;
    private int defendRewarded;
    private int revengeWar;
    private int revengeMail;

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.attackServerId = rs.getInt("attack_server_id");
        this.defendServerId = rs.getInt("defend_server_id");
        this.startTime = rs.getLong("start_time");
        this.finishTime = rs.getLong("finish_time");
        this.weekStart = rs.getLong("week_start");
        this.loopStart = rs.getLong("loop_start");
        this.status = IdEnum.get(SpaceWarStatus.class, rs.getInt("status"));
        this.result = IdEnum.get(SpaceWarResult.class, rs.getInt("result"));
        this.attackScore = rs.getLong("attack_score");
        this.defendScore = rs.getLong("defend_score");
        this.attackKick = rs.getInt("attack_kick");
        this.defendRecall = rs.getInt("defend_recall");
        this.defendKick = rs.getInt("defend_kick");
        this.attackRecall = rs.getInt("attack_recall");
        this.attackDeclared = rs.getInt("attack_declared");
        this.defendDeclared = rs.getInt("defend_declared");
        this.attackReminded = rs.getInt("attack_reminded");
        this.defendReminded = rs.getInt("defend_reminded");
        this.attackRewarded = rs.getInt("attack_rewarded");
        this.defendRewarded = rs.getInt("defend_rewarded");
        this.revengeWar = rs.getInt("r_w");
        this.revengeMail = rs.getInt("r_m");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "attack_server_id", "defend_server_id", "start_time", "finish_time", "week_start", "loop_start", "status", "result", "attack_score", "defend_score", "attack_kick",
                "defend_recall", "defend_kick", "attack_recall", "attack_declared", "defend_declared", "attack_reminded", "defend_reminded", "attack_rewarded",
                "defend_rewarded", "r_w", "r_m" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.attackServerId, this.defendServerId, this.startTime, this.finishTime, this.weekStart, this.loopStart, this.status.id(), this.result.id(), this.attackScore,
                this.defendScore, this.attackKick, this.defendRecall, this.defendKick, this.attackRecall, this.attackDeclared, this.defendDeclared, this.attackReminded, this.defendReminded,
                this.attackRewarded, this.defendRewarded, this.revengeWar, this.revengeMail };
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
        return new String[] { "attack_score", "defend_score", "attack_kick", "defend_recall", "defend_kick", "attack_recall", "attack_declared", "defend_declared", "attack_reminded",
                "defend_reminded", "attack_rewarded", "defend_rewarded", "r_w", "r_m" };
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
    public OwnerType getOwnerType() {
        return OwnerType.None;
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

    public int getAttackServerId() {
        return attackServerId;
    }

    public int getDefendServerId() {
        return defendServerId;
    }

    public long getStartTime() {
        return startTime;
    }

    public long getLoopStart() {
        return loopStart;
    }

    public SpaceWarStatus getStatus() {
        return status;
    }

    public SpaceWarResult getResult() {
        return result;
    }

    public long getAttackScore() {
        return attackScore;
    }

    public long getDefendScore() {
        return defendScore;
    }

    public void setId(long id) {
        this.id = id;
    }

    public void setAttackServerId(int attackServerId) {
        this.attackServerId = attackServerId;
    }

    public void setDefendServerId(int defendServerId) {
        this.defendServerId = defendServerId;
    }

    public void setStartTime(long startTime) {
        this.startTime = startTime;
    }

    public void setLoopStart(long loopStart) {
        this.loopStart = loopStart;
    }

    public void setStatus(SpaceWarStatus status) {
        this.status = status;
    }

    public void setResult(SpaceWarResult result) {
        this.result = result;
    }

    public void setAttackScore(long attackScore) {
        this.attackScore = attackScore;
    }

    public void setDefendScore(long defendScore) {
        this.defendScore = defendScore;
    }

    public long getFinishTime() {
        return finishTime;
    }

    public void setFinishTime(long finishTime) {
        this.finishTime = finishTime;
    }

    public long getWeekStart() {
        return weekStart;
    }

    public void setWeekStart(long weekStart) {
        this.weekStart = weekStart;
    }

    public List<Integer> getBattleServerList() {
        return Lists.newArrayList(this.attackServerId, this.defendServerId);
    }

    public boolean isInDefSvr() {
        return this.defendServerId == ConstantConfig.server_id;
    }

    public void addKillScore(long killScore, int killerSvrId) {
        if (killerSvrId == this.attackServerId) {
            this.attackScore += killScore;
        } else if (killerSvrId == this.defendServerId) {
            this.defendScore += killScore;
        }
    }

    public List<Reward> getServerReward() {
        if (isInDefSvr()) {
            return this.result == SpaceWarResult.DefWin ? GlobalConf.instance.getStWarWinReward() : GlobalConf.instance.getStWarLoseReward();
        } else {
            return this.result == SpaceWarResult.AtkWin ? GlobalConf.instance.getStWarWinReward() : GlobalConf.instance.getStWarLoseReward();
        }
    }

    public boolean isFight() {
        return this.status == SpaceWarStatus.Fight;
    }

    public int getOtherSvr() {
        return this.attackServerId == ConstantConfig.server_id ? this.defendServerId : this.attackServerId;
    }

    public int getAttackKick() {
        return attackKick;
    }

    public int getDefendRecall() {
        return defendRecall;
    }

    public int getDefendKick() {
        return defendKick;
    }

    public int getAttackRecall() {
        return attackRecall;
    }

    public void setAttackKick(int attackKick) {
        this.attackKick = attackKick;
    }

    public void setDefendRecall(int defendRecall) {
        this.defendRecall = defendRecall;
    }

    public void setDefendKick(int defendKick) {
        this.defendKick = defendKick;
    }

    public void setAttackRecall(int attackRecall) {
        this.attackRecall = attackRecall;
    }

    public int getAttackDeclared() {
        return attackDeclared;
    }

    public int getDefendDeclared() {
        return defendDeclared;
    }

    public int getAttackReminded() {
        return attackReminded;
    }

    public int getDefendReminded() {
        return defendReminded;
    }

    public int getAttackRewarded() {
        return attackRewarded;
    }

    public int getDefendRewarded() {
        return defendRewarded;
    }

    public void setAttackDeclared(int attackDeclared) {
        this.attackDeclared = attackDeclared;
    }

    public void setDefendDeclared(int defendDeclared) {
        this.defendDeclared = defendDeclared;
    }

    public void setAttackReminded(int attackReminded) {
        this.attackReminded = attackReminded;
    }

    public void setDefendReminded(int defendReminded) {
        this.defendReminded = defendReminded;
    }

    public void setAttackRewarded(int attackRewarded) {
        this.attackRewarded = attackRewarded;
    }

    public void setDefendRewarded(int defendRewarded) {
        this.defendRewarded = defendRewarded;
    }

    public int getRevengeWar() {
        return revengeWar;
    }

    public void setRevengeWar(int revengeWar) {
        this.revengeWar = revengeWar;
    }

    public int getRevengeMail() {
        return revengeMail;
    }

    public void setRevengeMail(int revengeMail) {
        this.revengeMail = revengeMail;
    }

}
