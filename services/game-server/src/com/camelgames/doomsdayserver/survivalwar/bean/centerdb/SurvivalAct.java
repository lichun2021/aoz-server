package com.camelgames.doomsdayserver.survivalwar.bean.centerdb;

import com.camelgames.doomsdayserver.GameEnums.SurvivalWarRoundStage;
import com.camelgames.doomsdayserver.bean.activity.common.SurvivalWarActivityConf;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewSurvivalWarRoundInfo;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewSurvivalWarStage;
import com.camelgames.doomsdayserver.service.activity.common.SurvivalWarActivityManager;
import com.camelgames.doomsdayserver.survivalwar.SurvivalWarService;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@CacheAnnotation(prefix = "survival_act_")
public class SurvivalAct extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "survival_act";

    private long actId; // 索引,活动Id
    private long chooseTime; // 调时阶段
    private long prepareTime; // 准备阶段
    private long fightTime; // 战斗阶段
    private long fightEndTime; // 战斗结束(展示阶段)
    private long endviewTime; // 活动结束展示时间(本轮结束时间 下一轮的调时阶段时间)
    private int round; // 当前轮数
    private int maxRound; // 最大轮数
    private int season; // 赛季
    private long initTime; // 初始化完成时间 需要等待所有游戏服将本服联盟数据初始化成功后执行
    private long matchTime; // 匹配完成时间
    private long actEndTime;//整个活动的结束时间
//    private int ladderMail;//段位分奖励 赛季结束的时候发

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        actId = rs.getLong("act_id");
        chooseTime = rs.getLong("choose_time");
        prepareTime = rs.getLong("prepare_time");
        fightTime = rs.getLong("fight_time");
        fightEndTime = rs.getLong("fight_end_time");
        endviewTime = rs.getLong("endview_time");
        round = rs.getInt("round");
        maxRound = rs.getInt("max_round");
        season = rs.getInt("season");
        initTime = rs.getLong("init_time");
        matchTime = rs.getLong("match_time");
        actEndTime = rs.getLong("act_end_time");
//        ladderMail = rs.getInt("ladder_mail");
    }

    @Override
    public String toString() {
        return "SurvivalAct{" +
                "actId=" + actId +
                ", 调时阶段=" + Time.formatDateTime1(chooseTime) +
                ", 准备阶段=" + Time.formatDateTime1(prepareTime) +
                ", 比赛阶段=" + Time.formatDateTime1(fightTime) +
                ", 展示阶段=" + Time.formatDateTime1(fightEndTime) +
                ", 展示结束(本轮结束时间)=" + Time.formatDateTime1(endviewTime) +
                ", 当前轮次=" + round +
                ", 最大轮次=" + maxRound +
                ", 当前赛季=" + season +
                ", initTime=" + Time.formatDateTime1(initTime) +
                ", 匹配时间=" + Time.formatDateTime1(matchTime) +
                ", 活动结束=" + Time.formatDateTime1(actEndTime) +
                '}';
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "act_id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] {"act_id", "choose_time", "prepare_time", "fight_time", "fight_end_time", "endview_time",
                "round", "max_round", "season", "init_time", "match_time", "act_end_time"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] {actId, chooseTime, prepareTime, fightTime, fightEndTime, endviewTime, round, maxRound, season, initTime, matchTime, actEndTime};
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
        return new String[] {"act_id"};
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
        return new long[] {actId};
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

    @Override
    public void setEntryObjectId(long id) {
        this.actId = id;
    }

    @Override
    public long getEntryObjectId() {
        return actId;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public long getActId() {
        return actId;
    }

    public void setActId(long actId) {
        this.actId = actId;
    }

    public long getEndviewTime() {
        return endviewTime;
    }

    public void setEndviewTime(long endviewTime) {
        this.endviewTime = endviewTime;
    }

    public long getChooseTime() {
        return chooseTime;
    }

    public void setChooseTime(long chooseTime) {
        this.chooseTime = chooseTime;
    }

    public long getPrepareTime() {
        return prepareTime;
    }

    public void setPrepareTime(long prepareTime) {
        this.prepareTime = prepareTime;
    }

    public long getFightTime() {
        return fightTime;
    }

    public void setFightTime(long fightTime) {
        this.fightTime = fightTime;
    }

    public int getRound() {
        return round;
    }

    public void setRound(int round) {
        this.round = round;
    }

    public int getMaxRound() {
        return maxRound;
    }

    public void setMaxRound(int maxRound) {
        this.maxRound = maxRound;
    }

    public int getSeason() {
        return season;
    }

    public void setSeason(int season) {
        this.season = season;
    }

    public long getInitTime() {
        return initTime;
    }

    public void setInitTime(long initTime) {
        this.initTime = initTime;
    }

    public long getMatchTime() {
        return matchTime;
    }

    public void setMatchTime(long matchTime) {
        this.matchTime = matchTime;
    }

    public long getFightEndTime() {
        return fightEndTime;
    }

    public void setFightEndTime(long fightEndTime) {
        this.fightEndTime = fightEndTime;
    }

    public long getActEndTime() {
        return actEndTime;
    }

    public void setActEndTime(long actEndTime) {
        this.actEndTime = actEndTime;
    }

    // 本轮实际的结束时间
    public long getActualEndTime() {
        SurvivalWarActivityConf activityConf = SurvivalWarActivityManager.instance.getActById(this.actId);
        if (activityConf == null) {
            return getActEndTime();
        }
        return this.chooseTime + this.maxRound * Time.Day * (activityConf.getDays1() + activityConf.getDays2() + activityConf.getDays3() + activityConf.getDays4());
    }

    public boolean isActualActEnd(long now) {
        return this.round >= this.maxRound && now >= getActualEndTime();
    }

    /**
     * 调时阶段
     *
     * @return
     */
    public boolean inChooseTime() {
        long now = Time.nowLong();
        return (chooseTime <= now && now < prepareTime);
    }

    /**
     * 准备阶段
     *
     * @return
     */
    public boolean inPrepareTime() {
        long now = Time.nowLong();
        return (prepareTime <= now && now < fightTime);
    }

    /**
     * 比赛阶段
     */
    public boolean inFightTime() {
        long now = Time.nowLong();
        return fightTime <= now && now < fightEndTime;
    }

    /**
     * 战斗结束后展示阶段
     *
     * @return
     */
    public boolean inEndViewTime() {
        long now = Time.nowLong();
        return (now > fightEndTime && now < endviewTime);
    }

    /**
     * 等待下一轮阶段
     *
     * @return
     */
    public boolean inWaitNextRound() {
        long now = Time.nowLong();
        return (fightEndTime <= now && now < endviewTime);
    }

    public boolean afterEndView() {
        long now = Time.nowLong();
        return (endviewTime <= now);
    }

    public boolean isActValid() {
        return this.initTime <= Time.nowLong() && Time.nowLong() <= this.actEndTime;
    }

    public ViewSurvivalWarRoundInfo toRoundInfoView() {
        // 不需要生成玩家联盟的具体参赛时间
        return toRoundInfoView(0);
    }

    public ViewSurvivalWarRoundInfo toRoundInfoView(long userId) {
        ViewSurvivalWarRoundInfo info = new ViewSurvivalWarRoundInfo();
        info.id = round;
        info.currentSeason = season;
        info.currentStage = getCurrentStage();
        info.stageList = Lists.newArrayList();
        info.stageList.add(ViewSurvivalWarStage.of(SurvivalWarRoundStage.chooseTime, chooseTime, prepareTime));
        if (matchTime <= 0) {
            info.stageList.add(ViewSurvivalWarStage.of(SurvivalWarRoundStage.prepare, prepareTime, fightTime));
        } else {
            info.stageList.add(ViewSurvivalWarStage.of(SurvivalWarRoundStage.standby, prepareTime, fightTime));
        }
        SurvivalWar currentWar = null;
        if (userId > 0) {
            currentWar = SurvivalWarService.instance.getCurrentWar(userId);
        }
        if (currentWar == null) {
            info.stageList.add(ViewSurvivalWarStage.of(SurvivalWarRoundStage.fight, fightTime, fightEndTime));
        } else if (currentWar.getStartTime() > 0L) {
            // 比赛阶段的具体开战时间
            info.stageList.add(ViewSurvivalWarStage.of(SurvivalWarRoundStage.fight, fightTime, fightEndTime, currentWar.getStartTime(), currentWar.getEndTime()));
        }
        info.stageList.add(ViewSurvivalWarStage.of(SurvivalWarRoundStage.show, fightEndTime, endviewTime));
        // if (round >= maxRound) {
        //     SurvivalWarActivityConf activityConf = SurvivalWarActivityManager.instance.getActById(actId);
        //     info.stageList.add(ViewSurvivalWarStage.of(SurvivalWarRoundStage.end, endviewTime, activityConf.getBase().getEndTime()));
        // }
        if (userId > 0 && info.currentStage == SurvivalWarRoundStage.prepare.id()) {
            if (currentWar != null) {
                // 玩家所在联盟已经匹配到战斗场次
                info.currentStage = SurvivalWarRoundStage.standby.id();
                ViewSurvivalWarStage prepareStage = info.stageList.stream().filter(stageInfo -> stageInfo.id == SurvivalWarRoundStage.prepare.id()).findFirst().orElse(null);
                if (prepareStage != null) {
                    prepareStage.id = SurvivalWarRoundStage.standby.id();
                }
            }
        }
        // 最后一轮可能有关闭阶段
        return info;
    }

    private int getCurrentStage() {
        if (inChooseTime()) {
            return SurvivalWarRoundStage.chooseTime.id();
        }
        if (inPrepareTime()) {
            if (matchTime <= 0) {
                return SurvivalWarRoundStage.prepare.id();
            } else {
                return SurvivalWarRoundStage.standby.id();
            }
        }
        if (inFightTime()) {
            return SurvivalWarRoundStage.fight.id();
        }
        if (inWaitNextRound()) {
            return SurvivalWarRoundStage.show.id();
            // if (round < maxRound) {
            //     return SurvivalWarRoundStage.show.id();
            // } else {
            //     return SurvivalWarRoundStage.end.id();
            // }
        }
        return SurvivalWarRoundStage.unknown.id();
    }

    public List<ViewSurvivalWarRoundInfo> toScheduleView(SurvivalWarActivityConf activityConf) {
        long start = activityConf.getActivityTime();
        long end = start;
        List<ViewSurvivalWarRoundInfo> roundInfos = Lists.newArrayList();
        for (int round = 1; round <= getMaxRound(); round++) {
            ViewSurvivalWarRoundInfo info;
            if (round == getRound()) {
                info = toRoundInfoView();
                start = start + (activityConf.getDays1() + activityConf.getDays2() + activityConf.getDays3() + activityConf.getDays4()) * Time.Day;
            } else {
                info = new ViewSurvivalWarRoundInfo();
                info.id = round;
                info.stageList = Lists.newArrayList();
                end = start + activityConf.getDays1() * Time.Day;
                info.stageList.add(ViewSurvivalWarStage.of(SurvivalWarRoundStage.chooseTime, start, end));
                start = end;
                end = start + activityConf.getDays2() * Time.Day;
                info.stageList.add(ViewSurvivalWarStage.of(SurvivalWarRoundStage.prepare, start, end));
                start = end;
                end = start + activityConf.getDays3() * Time.Day;
                info.stageList.add(ViewSurvivalWarStage.of(SurvivalWarRoundStage.fight, start, end));
                start = end;
                end = start + activityConf.getDays4() * Time.Day;
                info.stageList.add(ViewSurvivalWarStage.of(SurvivalWarRoundStage.show, start, end));
                start = end;
            }
            roundInfos.add(info);
        }
        return roundInfos;
    }
}
