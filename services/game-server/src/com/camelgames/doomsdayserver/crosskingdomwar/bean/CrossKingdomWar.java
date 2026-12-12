package com.camelgames.doomsdayserver.crosskingdomwar.bean;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import org.apache.commons.lang.StringUtils;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.GameEnums.CrossKingdomWarResult;
import com.camelgames.doomsdayserver.GameEnums.KingdomWarStatus;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

/**
 * 只记录跨服王城战数据
 */
@CacheAnnotation(prefix = "cr_kw")
public class CrossKingdomWar extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -5666886612595632246L;

    public static final String EntryTableName = "cross_kingdom_war";

    private long id;
    private int attackServerId;
    private int defendServerId;
    private long startTime; // 战斗开始时间
    private long finishTime;
    private long weekStart; // 本周开启时间
    private long loopStart; // 本场战斗循环所在的周期内, 主要是便于判断这场战斗是位于哪个周期中的
    private long openUser;
    private long createTime = Time.nowLong(); // 战斗创建时间
    private List<Long> attackAlliance = Lists.newArrayList();
    private List<Long> defendAlliance = Lists.newArrayList();
    private KingdomWarStatus status = KingdomWarStatus.waitingFirst;
    private int attackOldXp;
    private int attackNewXp;
    private int defendOldXp;
    private int defendNewXp;
    private Map<Long, Integer> scores = Maps.newHashMap();
    private long attackKingId;
    private long defendKingId;
    private boolean declareMail;
    private boolean remindMail;
    private boolean rewardMail;
    private boolean occupyMail;
    private CrossKingdomWarResult result = CrossKingdomWarResult.Waitting;
    private long attackWinAllianceId = AllianceInfo.NO_ALLIANCE;
    private long defendWinAllianceId = AllianceInfo.NO_ALLIANCE;

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.attackServerId = rs.getInt("attack_server_id");
        this.defendServerId = rs.getInt("defend_server_id");
        this.startTime = rs.getLong("start_time");
        this.finishTime = rs.getLong("finish_time");
        this.weekStart = rs.getLong("week_start");
        this.openUser = rs.getLong("open_user");
        this.createTime = rs.getLong("create_time");
        this.attackAlliance = GameUtility.convertStringToList(rs.getString("attack_alliance"), Long.class);
        this.defendAlliance = GameUtility.convertStringToList(rs.getString("defend_alliance"), Long.class);
        this.status = IdEnum.get(KingdomWarStatus.class, rs.getInt("status"));
        this.loopStart = rs.getLong("loop_start");
        this.attackOldXp = rs.getInt("attack_old_xp");
        this.attackNewXp = rs.getInt("attack_new_xp");
        this.defendOldXp = rs.getInt("defend_old_xp");
        this.defendNewXp = rs.getInt("defend_new_xp");
        String scoreStr = rs.getString("scores");
        if (!StringUtils.isEmpty(scoreStr)) {
            String[] str = scoreStr.split(",");
            for (int i = 0; i < str.length / 2; i++) {
                long allianceId = Long.parseLong(str[i * 2]);
                int score = Integer.parseInt(str[i * 2 + 1]);
                scores.put(allianceId, score);
            }
        }
        this.attackKingId = rs.getLong("attack_king_id");
        this.defendKingId = rs.getLong("defend_king_id");
        this.declareMail = rs.getBoolean("declare_mail");
        this.remindMail = rs.getBoolean("remind_mail");
        this.rewardMail = rs.getBoolean("reward_mail");
        this.occupyMail = rs.getBoolean("occupy_mail");
        this.result = IdEnum.get(CrossKingdomWarResult.class, rs.getInt("result"));
        this.attackWinAllianceId = rs.getLong("attack_win_alliance_id");
        this.defendWinAllianceId = rs.getLong("defend_win_alliance_id");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "attack_server_id", "defend_server_id", "start_time", "finish_time", "week_start", "open_user", "create_time", "attack_alliance", "defend_alliance", "status",
                "loop_start", "attack_old_xp", "attack_new_xp", "defend_old_xp", "defend_new_xp", "scores", "attack_king_id", "defend_king_id", "declare_mail", "remind_mail", "reward_mail",
                "occupy_mail", "result", "attack_win_alliance_id", "defend_win_alliance_id" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        List<Object> objs = new ArrayList<Object>();
        for (Entry<Long, Integer> entry : scores.entrySet()) {
            objs.add(entry.getKey());
            objs.add(entry.getValue());
        }
        return new Object[] { id, attackServerId, defendServerId, startTime, finishTime, weekStart, openUser, createTime, GameUtility.convertListToString(attackAlliance), GameUtility
                .convertListToString(defendAlliance), status.id(), this.loopStart, this.attackOldXp, this.attackNewXp, this.defendOldXp, this.defendNewXp, StringUtils.join(objs.toArray(new Object[0]),
                        ","), this.attackKingId, this.defendKingId, this.declareMail, this.remindMail, this.rewardMail, this.occupyMail, this.result.id(), this.attackWinAllianceId,
                this.defendWinAllianceId };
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

    public long getFinishTime() {
        return finishTime;
    }

    public long getWeekStart() {
        return weekStart;
    }

    public long getOpenUser() {
        return openUser;
    }

    public long getCreateTime() {
        return createTime;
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

    public void setFinishTime(long finishTime) {
        this.finishTime = finishTime;
    }

    public void setWeekStart(long weekStart) {
        this.weekStart = weekStart;
    }

    public void setOpenUser(long openUser) {
        this.openUser = openUser;
    }

    public void setCreateTime(long createTime) {
        this.createTime = createTime;
    }

    public List<Long> getAttackAlliance() {
        return Lists.newArrayList(attackAlliance);
    }

    public List<Long> getDefendAlliance() {
        return Lists.newArrayList(defendAlliance);
    }

    public void setAttackAlliance(List<Long> attackAlliance) {
        this.attackAlliance = attackAlliance;
    }

    public void setDefendAlliance(List<Long> defendAlliance) {
        this.defendAlliance = defendAlliance;
    }

    public KingdomWarStatus getStatus() {
        return status;
    }

    public void setStatus(KingdomWarStatus status) {
        this.status = status;
    }

    public long getLoopStart() {
        return loopStart;
    }

    public void setLoopStart(long loopStart) {
        this.loopStart = loopStart;
    }

    public int getAttackOldXp() {
        return attackOldXp;
    }

    public int getAttackNewXp() {
        return attackNewXp;
    }

    public int getDefendOldXp() {
        return defendOldXp;
    }

    public int getDefendNewXp() {
        return defendNewXp;
    }

    public void setAttackOldXp(int attackOldXp) {
        this.attackOldXp = attackOldXp;
    }

    public void setAttackNewXp(int attackNewXp) {
        this.attackNewXp = attackNewXp;
    }

    public void setDefendOldXp(int defendOldXp) {
        this.defendOldXp = defendOldXp;
    }

    public void setDefendNewXp(int defendNewXp) {
        this.defendNewXp = defendNewXp;
    }

    public Map<Long, Integer> getScores() {
        return Maps.newHashMap(scores);
    }

    public void setScores(Map<Long, Integer> scores) {
        this.scores = scores;
    }

    public int getStartTimeInt() {
        return (int) (this.startTime / Time.Second);
    }

    public int getFinishTimeInt() {
        return (int) (this.finishTime / Time.Second);
    }

    public int enemySvrId(int selfSvr) {
        return this.attackServerId == selfSvr ? this.defendServerId : this.attackServerId;
    }

    public long getEndviewTime() {
        return this.finishTime + GlobalConf.instance.getKingdomCrossWarEndViewTime();
    }

    public long getOccupyEndTime() {
        return this.weekStart + Time.Week + Time.Day * 4;
    }

    public long getAttackKingId() {
        return attackKingId;
    }

    public long getDefendKingId() {
        return defendKingId;
    }

    public void setAttackKingId(long attackKingId) {
        this.attackKingId = attackKingId;
    }

    public void setDefendKingId(long defendKingId) {
        this.defendKingId = defendKingId;
    }

    public long getPreviewTime() {
        return this.startTime - GlobalConf.instance.getKingdomCrossWarPreviewTime();
    }

    public boolean inPreviewStage() {
        long now = Time.nowLong();
        return this.startTime - GlobalConf.instance.getKingdomCrossWarPreviewTime() <= now && now <= this.startTime;
    }

    public boolean inMoveCityStage() {
        long now = Time.nowLong();
        return this.startTime - GlobalConf.instance.getKingdomCrossWarMoveCityTime() <= now && now <= this.finishTime;
    }

    public boolean inFightStage() {
        long now = Time.nowLong();
        return this.startTime <= now && now <= this.finishTime;
    }

    public boolean isAllianceInWar(long allianceId) {
        return this.defendAlliance.contains(allianceId) || this.attackAlliance.contains(allianceId);
    }

    public boolean isFinished() {
        return result != CrossKingdomWarResult.Waitting;
    }

    public void addScore(long allianceId, int score) {
        this.scores.put(allianceId, getAllianceScore(allianceId) + score);
    }

    public int getAllianceScore(long allianceId) {
        if (this.scores.containsKey(allianceId)) {
            return this.scores.get(allianceId).intValue();
        }
        return 0;
    }

    @Override
    public String toString() {
        Map<String, Object> data = new HashMap<String, Object>();
        data.put("id", id);
        data.put("attackServerId", attackServerId);
        data.put("defendServerId", defendServerId);
        data.put("startTime", startTime);
        data.put("finishTime", finishTime);
        data.put("weekStart", weekStart);
        data.put("loopStart", loopStart);
        data.put("openUser", openUser);
        data.put("createTime", createTime);
        data.put("attackAlliance", attackAlliance);
        data.put("defendAlliance", defendAlliance);
        data.put("status", status.id());
        data.put("scores", scores);
        data.put("attackOldXp", attackOldXp);
        data.put("attackNewXp", attackNewXp);
        data.put("defendOldXp", defendOldXp);
        data.put("defendNewXp", defendNewXp);
        data.put("attackKingId", attackKingId);
        data.put("defendKingId", defendKingId);
        data.put("declareMail", declareMail);
        data.put("remindMail", remindMail);
        data.put("rewardMail", rewardMail);
        data.put("occupyMail", occupyMail);
        data.put("result", this.result.id());
        data.put("attack_win_alliance_id", this.attackWinAllianceId);
        data.put("defend_win_alliance_id", this.defendWinAllianceId);
        return JsonUtils.toString(data);
    }

    public boolean isDefSvrInWar() {
        return this.defendServerId == ConstantConfig.server_id;
    }

    public boolean isDeclareMail() {
        return declareMail;
    }

    public boolean isRemindMail() {
        return remindMail;
    }

    public boolean isRewardMail() {
        return rewardMail;
    }

    public boolean isOccupyMail() {
        return occupyMail;
    }

    public void setDeclareMail(boolean declareMail) {
        this.declareMail = declareMail;
    }

    public void setRemindMail(boolean remindMail) {
        this.remindMail = remindMail;
    }

    public void setRewardMail(boolean rewardMail) {
        this.rewardMail = rewardMail;
    }

    public void setOccupyMail(boolean occupyMail) {
        this.occupyMail = occupyMail;
    }

    public int getSvrTotalScore(boolean attack) {
        List<Long> list = attack ? this.attackAlliance : this.defendAlliance;
        int s = 0;
        for (long aid : list) {
            s += this.getAllianceScore(aid);
        }
        return s;
    }

    public long getSvrTopAlliance(boolean attack) {
        List<Long> list = attack ? this.attackAlliance : this.defendAlliance;
        long maxAlli = AllianceInfo.NO_ALLIANCE;
        int maxScore = Integer.MIN_VALUE;
        for (long t : list) {
            int s = this.getAllianceScore(t);
            if (s > maxScore) {
                maxAlli = t;
                maxScore = s;
            }
        }
        return maxAlli;
    }

    public List<Integer> getBattleServers() {
        return Lists.newArrayList(this.attackServerId, this.defendServerId);
    }

    public int getChangeXp(boolean atk) {
        return atk ? this.attackNewXp - this.attackOldXp : this.defendNewXp - this.defendOldXp;
    }

    public long getMoveCityStage() {
        return this.startTime - GlobalConf.instance.getKingdomCrossWarMoveCityTime();
    }

    public CrossKingdomWarResult getResult() {
        return result;
    }

    public long getAttackWinAllianceId() {
        return attackWinAllianceId;
    }

    public long getDefendWinAllianceId() {
        return defendWinAllianceId;
    }

    public void setResult(CrossKingdomWarResult result) {
        this.result = result;
    }

    public void setAttackWinAllianceId(long attackWinAllianceId) {
        this.attackWinAllianceId = attackWinAllianceId;
    }

    public void setDefendWinAllianceId(long defendWinAllianceId) {
        this.defendWinAllianceId = defendWinAllianceId;
    }

    public long getWinAllianceId(boolean attack) {
        if (attack) {
            return this.attackWinAllianceId;
        } else {
            return this.result == CrossKingdomWarResult.AtkWin ? this.attackWinAllianceId : this.defendWinAllianceId;
        }
    }

}
