package com.camelgames.doomsdayserver.threekingdom.bean.centerdb;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.GroupStageDay;
import com.camelgames.doomsdayserver.GameEnums.ThreeKingdomActAlliGrade;
import com.camelgames.doomsdayserver.GameEnums.ThreeKingdomStatus;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "three_kingdom_act_")
public class ThreeKingdomAct extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "three_kingdom_act";

    private long actId;// 索引,活动Id
    private long previewTime; // 展示期
    private long startTime; // 活动开始
    private long endTime; // 活动结束
    private long endviewTime; // 活动结束展示时间
    private long genGradeTime;//生成分组时间戳

    // 小组赛
    private List<Long> groupStageDays; // 小组赛日程 5天，第1天只能准备，第5天只能战斗，共准备4天，战斗4天
    private List<Long> finalStageDays; // 积分赛日程

    private boolean groupStagePrepared; // 小组赛匹配完成

    private boolean final1Prepared; // 第一轮匹配完成
    private boolean final1DefPrepared;//防守阵型第一场设置完成
    private boolean final2Prepared; // final3_prepared
    private boolean final2DefPrepared;//防守阵型第一场设置完成
    private boolean final3Prepared;
    private boolean final3DefPrepared;//防守阵型第一场设置完成
    private boolean resultPrepared; //发奖状态
    private boolean sendOtherRwsPrepared;//自动探宝状态

    private boolean group1DefPrepared;//小组赛第1轮防守阵型设置完成
    private boolean group2DefPrepared;
    private boolean group3DefPrepared;
    private boolean group4DefPrepared;


    private transient Object[] oldColumnValue;



    @Override
    public void processRow(ResultSet rs) throws SQLException {
        actId = rs.getLong("act_id");
        previewTime = rs.getLong("preview_time");
        startTime = rs.getLong("start_time");
        endTime = rs.getLong("end_time");
        endviewTime = rs.getLong("endview_time");

        genGradeTime = rs.getLong("gen_grade_time");
        groupStageDays = Lists.newArrayList();
        for (int i = 1; i <= 5; i++) {
            groupStageDays.add(rs.getLong("group_day_" + i));
        }
        finalStageDays = Lists.newArrayList();
        for (int i = 1; i <= 6; i++) {
            finalStageDays.add(rs.getLong("final_day_" + i));
        }
        groupStagePrepared = rs.getBoolean("group_stage_prepared");

        group1DefPrepared = rs.getBoolean("group1_def_prepared");//小组赛第1轮防守阵型设置完成
        group2DefPrepared = rs.getBoolean("group2_def_prepared");
        group3DefPrepared = rs.getBoolean("group3_def_prepared");
        group4DefPrepared = rs.getBoolean("group4_def_prepared");

        final1Prepared = rs.getBoolean("final1_prepared");
        final1DefPrepared = rs.getBoolean("final1_def_prepared");
        final2Prepared = rs.getBoolean("final2_prepared");
        final2DefPrepared = rs.getBoolean("final2_def_prepared");
        final3Prepared = rs.getBoolean("final3_prepared");
        final3DefPrepared = rs.getBoolean("final3_def_prepared");
        resultPrepared = rs.getBoolean("result_prepared");
        sendOtherRwsPrepared = rs.getBoolean("send_other_rwd_prepared");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "act_id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "act_id", "preview_time", "start_time", "end_time", "endview_time", "gen_grade_time","group_day_1",
                "group_day_2", "group_day_3", "group_day_4", "group_day_5", "final_day_1", "final_day_2", "final_day_3",
                "final_day_4", "final_day_5", "final_day_6",  "group_stage_prepared",
                "group1_def_prepared","group2_def_prepared", "group3_def_prepared", "group4_def_prepared",
                "final1_prepared", "final1_def_prepared", "final2_prepared","final2_def_prepared", "final3_prepared",
                "final3_def_prepared","result_prepared", "send_other_rwd_prepared" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { actId, previewTime, startTime, endTime, endviewTime, genGradeTime, groupStageDays.get(0),
                groupStageDays.get(1), groupStageDays.get(2), groupStageDays.get(3), groupStageDays.get(4),
                finalStageDays.get(0), finalStageDays.get(1), finalStageDays.get(2), finalStageDays.get(3),
                finalStageDays.get(4), finalStageDays.get(5), groupStagePrepared,
                group1DefPrepared, group2DefPrepared, group3DefPrepared, group4DefPrepared,
                final1Prepared, final1DefPrepared, final2Prepared,final2DefPrepared,
                final3Prepared,final3DefPrepared, resultPrepared, sendOtherRwsPrepared};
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
        return new String[] { "act_id" };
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
        return new long[] { actId };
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

    /*
     * Getter and Setter Start
     */
    public long getActId() {
        return actId;
    }

    public void setActId(long actId) {
        this.actId = actId;
    }

    public long getPreviewTime() {
        return previewTime;
    }

    public void setPreviewTime(long previewTime) {
        this.previewTime = previewTime;
    }

    public long getStartTime() {
        return startTime;
    }

    public void setStartTime(long startTime) {
        this.startTime = startTime;
    }

    public long getEndTime() {
        return endTime;
    }

    public void setEndTime(long endTime) {
        this.endTime = endTime;
    }

    public long getEndviewTime() {
        return endviewTime;
    }

    public void setEndviewTime(long endviewTime) {
        this.endviewTime = endviewTime;
    }

    public List<Long> getGroupStageDays() {
        return groupStageDays;
    }

    public void setGroupStageDays(List<Long> groupStageDays) {
        this.groupStageDays = groupStageDays;
    }

    public List<Long> getFinalStageDays() {
        return finalStageDays;
    }

    public void setFinalStageDays(List<Long> finalStageDays) {
        this.finalStageDays = finalStageDays;
    }

    public boolean isGroupStagePrepared() {
        return groupStagePrepared;
    }

    public void setGroupStagePrepared(boolean groupStagePrepared) {
        this.groupStagePrepared = groupStagePrepared;
    }

    public boolean isFinal1Prepared() {
        return final1Prepared;
    }

    public void setFinal1Prepared(boolean final1Prepared) {
        this.final1Prepared = final1Prepared;
    }

    public boolean isFinal3Prepared() {
        return final3Prepared;
    }

    public void setFinal3Prepared(boolean final3Prepared) {
        this.final3Prepared = final3Prepared;
    }

    public boolean isResultPrepared() {
        return resultPrepared;
    }

    public void setResultPrepared(boolean resultPrepared) {
        this.resultPrepared = resultPrepared;
    }

    public boolean isFinal1DefPrepared() {
        return final1DefPrepared;
    }

    public void setFinal1DefPrepared(boolean final1DefPrepared) {
        this.final1DefPrepared = final1DefPrepared;
    }

    public boolean isFinal3DefPrepared() {
        return final3DefPrepared;
    }

    public void setFinal3DefPrepared(boolean final3DefPrepared) {
        this.final3DefPrepared = final3DefPrepared;
    }

    public boolean isFinal2Prepared() {
        return final2Prepared;
    }

    public void setFinal2Prepared(boolean final2Prepared) {
        this.final2Prepared = final2Prepared;
    }

    public boolean isFinal2DefPrepared() {
        return final2DefPrepared;
    }

    public void setFinal2DefPrepared(boolean final2DefPrepared) {
        this.final2DefPrepared = final2DefPrepared;
    }

    public boolean isGroup1DefPrepared() {
        return group1DefPrepared;
    }

    public void setGroup1DefPrepared(boolean group1DefPrepared) {
        this.group1DefPrepared = group1DefPrepared;
    }

    public boolean isGroup2DefPrepared() {
        return group2DefPrepared;
    }

    public void setGroup2DefPrepared(boolean group2DefPrepared) {
        this.group2DefPrepared = group2DefPrepared;
    }

    public boolean isGroup3DefPrepared() {
        return group3DefPrepared;
    }

    public void setGroup3DefPrepared(boolean group3DefPrepared) {
        this.group3DefPrepared = group3DefPrepared;
    }

    public boolean isGroup4DefPrepared() {
        return group4DefPrepared;
    }

    public void setGroup4DefPrepared(boolean group4DefPrepared) {
        this.group4DefPrepared = group4DefPrepared;
    }

    public long getGenGradeTime() {
        return genGradeTime;
    }

    public void setGenGradeTime(long genGradeTime) {
        this.genGradeTime = genGradeTime;
    }

    public boolean isSendOtherRwsPrepared() {
        return sendOtherRwsPrepared;
    }

    public void setSendOtherRwsPrepared(boolean sendOtherRwsPrepared) {
        this.sendOtherRwsPrepared = sendOtherRwsPrepared;
    }

    public boolean isActValid() {
        return this.previewTime <= Time.nowLong() && Time.nowLong() <= this.endviewTime;
    }

    public ThreeKingdomStatus getActStatus(){

            long now = Time.nowLong();
            if (previewTime <= now && now < groupStageDays.get(0)) {
                return ThreeKingdomStatus.PREVIEW;
            }
            if (groupStageDays.get(0) <= now && now < groupStageDays.get(1)) {
                return ThreeKingdomStatus.GROUP1;
            }
            if (groupStageDays.get(1) <= now && now < groupStageDays.get(2)) {
                return ThreeKingdomStatus.GROUP2;
            }
            if (groupStageDays.get(2) <= now && now < groupStageDays.get(3)) {
                return ThreeKingdomStatus.GROUP3;
            }
            if (groupStageDays.get(3) <= now && now < groupStageDays.get(4)) {
                return ThreeKingdomStatus.GROUP4;
            }
            if (groupStageDays.get(4) <= now && now < finalStageDays.get(0)) {
                return ThreeKingdomStatus.GROUP5;
            }
            if (finalStageDays.get(0) <= now && now < finalStageDays.get(1)) {
                return ThreeKingdomStatus.FINAL1PREPARE;
            }
            if (finalStageDays.get(1) <= now && now < finalStageDays.get(2)) {
                return ThreeKingdomStatus.FINAL1FIGHT;
            }
            if (finalStageDays.get(2) <= now && now < finalStageDays.get(3)) {
                return ThreeKingdomStatus.FINAL2PREPARE;
            }
            if (finalStageDays.get(3) <= now && now < finalStageDays.get(4)) {
                return ThreeKingdomStatus.FINAL2FIGHT;
            }
            if (finalStageDays.get(4) <= now && now < finalStageDays.get(5)) {
                return ThreeKingdomStatus.FINAL3PREPARE;
            }
            if (finalStageDays.get(5) <= now && now < endTime) {
                return ThreeKingdomStatus.FINAL3FIGHT;
            }

            if (endTime <= now && now < endviewTime) {
                return ThreeKingdomStatus.RESULT;
            }
            return ThreeKingdomStatus.FINISH;

    }

    public ThreeKingdomStatus getActStatus(long startTime) {
        if (previewTime <= startTime && startTime < groupStageDays.get(0)) {
            return ThreeKingdomStatus.PREVIEW;
        }
        if (groupStageDays.get(0) <= startTime && startTime < groupStageDays.get(1)) {
            return ThreeKingdomStatus.GROUP1;
        }
        if (groupStageDays.get(1) <= startTime && startTime < groupStageDays.get(2)) {
            return ThreeKingdomStatus.GROUP2;
        }
        if (groupStageDays.get(2) <= startTime && startTime < groupStageDays.get(3)) {
            return ThreeKingdomStatus.GROUP3;
        }
        if (groupStageDays.get(3) <= startTime && startTime < groupStageDays.get(4)) {
            return ThreeKingdomStatus.GROUP4;
        }
        if (groupStageDays.get(4) <= startTime && startTime < finalStageDays.get(0)) {
            return ThreeKingdomStatus.GROUP5;
        }
        if (finalStageDays.get(0) <= startTime && startTime < finalStageDays.get(1)) {
            return ThreeKingdomStatus.FINAL1PREPARE;
        }
        if (finalStageDays.get(1) <= startTime && startTime < finalStageDays.get(2)) {
            return ThreeKingdomStatus.FINAL1FIGHT;
        }
        if (finalStageDays.get(2) <= startTime && startTime < finalStageDays.get(3)) {
            return ThreeKingdomStatus.FINAL2PREPARE;
        }
        if (finalStageDays.get(3) <= startTime && startTime < finalStageDays.get(4)) {
            return ThreeKingdomStatus.FINAL2FIGHT;
        }
        if (finalStageDays.get(4) <= startTime && startTime < finalStageDays.get(5)) {
            return ThreeKingdomStatus.FINAL3PREPARE;
        }
        if (finalStageDays.get(5) <= startTime && startTime < endTime) {
            return ThreeKingdomStatus.FINAL3FIGHT;
        }

        if (endTime <= startTime && startTime < endviewTime) {
            return ThreeKingdomStatus.RESULT;
        }
        return null;
    }
    public boolean inPreview(long now) {
        return now >= previewTime && now < startTime;
    }

    public boolean inGroupStage(long now) {
        long interval = groupStageDays.get(1) - groupStageDays.get(0);
        return now >= groupStageDays.get(0) && now < groupStageDays.get(GroupStageDay.DAY5.id() - 1) + interval;
    }

    public int getGroupStageDay(long now) {
        if (!inGroupStage(now)) {
            throw RPCExceptions.error(RPCErrorType.ErrorValleyWarNotInGroupStage);
        }
        for (int i = GroupStageDay.DAY1.id(); i < groupStageDays.size(); i++) {
            long time = groupStageDays.get(i);
            if (now < time) {
                return i;
            }
        }
        return groupStageDays.size();
    }


    public int getCurrentGrade() {
        long now = Time.nowLong();
        if (previewTime <= now && now < groupStageDays.get(0)) {
            return 0;
        }
        if (groupStageDays.get(0) <= now && now < finalStageDays.get(0)) {
            return ThreeKingdomActAlliGrade.Group.id();
        }
        if (finalStageDays.get(0) <= now && now < endviewTime) {
            return ThreeKingdomActAlliGrade.Point.id();
        }

        return 0;
    }

    public boolean inFinalStage(long now) {
        long interval = finalStageDays.get(1) - finalStageDays.get(0);
        return now >= finalStageDays.get(0) && now < finalStageDays.get(GameEnums.TkFinalStageDay.FINAL3DEFPREPARED.id() - 1) + interval;
    }

    public boolean isGenedGrade() {
        return genGradeTime > 0;
    }
    
    public boolean canLayout() {
        ThreeKingdomStatus status = getActStatus();
        switch(status) {
        case GROUP1:
        case GROUP2:
        case GROUP3:
        case GROUP4:
        case FINAL1PREPARE:
        case FINAL2PREPARE:
        case FINAL3PREPARE:
            return true;
        default:
            return false;
        }
    }
    
    public long getNextWarTime() {
        ThreeKingdomStatus status = getActStatus();
        switch(status) {
        case GROUP1:
            return groupStageDays.get(1);
        case GROUP2:
            return groupStageDays.get(2);
        case GROUP3:
            return groupStageDays.get(3);
        case GROUP4:
            return groupStageDays.get(4);
        case FINAL1PREPARE:
            return finalStageDays.get(1);
        case FINAL2PREPARE:
            return finalStageDays.get(3);
        case FINAL3PREPARE:
            return finalStageDays.get(5);
        default:
            return 0;
        }
    }
    
    public boolean isSettle() {
        ThreeKingdomStatus status = getActStatus();
        switch (status) {
        case GROUP1:
            return groupStagePrepared;
        case GROUP2:
            return group1DefPrepared;
        case GROUP3:
            return group2DefPrepared;
        case GROUP4:
            return group3DefPrepared;
        case GROUP5:
            return group4DefPrepared;
        case FINAL1PREPARE:
            return final1Prepared;
        case FINAL1FIGHT:
            return final1DefPrepared;
        case FINAL2PREPARE:
            return final2Prepared;
        case FINAL2FIGHT:
            return final2DefPrepared;
        case FINAL3PREPARE:
            return final3Prepared;
        case FINAL3FIGHT:
            return final3DefPrepared;
        case RESULT:
            return resultPrepared;
        default:
            return true;
        }
    }


    public Long getActStatusEndTimes() {
        long now = Time.nowLong();
        if (previewTime <= now && now <= startTime) {
            return startTime - now;
        }
        if (this.inGroupStage(now)) {
            long interval = groupStageDays.get(1) - groupStageDays.get(0);
            for (int i = 0; i < groupStageDays.size(); i++) {
                long endTime = groupStageDays.get(i) + interval;
                if (now < endTime) {
                    return endTime - now;
                }
            }
        }
        if (this.inFinalStage(now)) {
            long interval = finalStageDays.get(1) - finalStageDays.get(0);
            for (int i = 0; i < finalStageDays.size(); i++) {
                long endTime = finalStageDays.get(i) + interval;
                if (now < endTime) {
                    return endTime - now;
                }
            }
        }
        if (endTime <= now && now <= this.endviewTime) {
            return endviewTime - now;
        }
        if (endviewTime <= now) {
            return 0L;
        }
        return 0L;
    }

    public boolean inFight() {
        long now = Time.nowLong();
        if ((groupStageDays.get(1) <= now && now < finalStageDays.get(0)) ||
                (finalStageDays.get(1) <= now && now < finalStageDays.get(2)) ||
                (finalStageDays.get(3) <= now && now < finalStageDays.get(4)) ||
                (finalStageDays.get(5) <= now && now < endTime) ) {
            return true;
        }
        return false;
    }
    
    public boolean needRefreshInspire(long time) {
        ThreeKingdomStatus lastStatus = this.getActStatus(time);
        ThreeKingdomStatus currentStatus = this.getActStatus();
        switch (currentStatus) {
        case GROUP1:
        case GROUP2:
        case GROUP3:
        case GROUP4:
        case GROUP5:
            return lastStatus.id() < currentStatus.id();
        case FINAL1PREPARE:
        case FINAL1FIGHT:
            return lastStatus.id() < ThreeKingdomStatus.FINAL1PREPARE.id();
        case FINAL2PREPARE:
        case FINAL2FIGHT:
            return lastStatus.id() < ThreeKingdomStatus.FINAL2PREPARE.id();
        case FINAL3PREPARE:
        case FINAL3FIGHT:
            return lastStatus.id() < ThreeKingdomStatus.FINAL3PREPARE.id();
        default:
            return false;
        }
    }
}
