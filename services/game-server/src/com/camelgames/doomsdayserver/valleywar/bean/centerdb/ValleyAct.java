package com.camelgames.doomsdayserver.valleywar.bean.centerdb;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.doomsdayserver.GameEnums.FinalStageDay;
import com.camelgames.doomsdayserver.GameEnums.GroupStageDay;
import com.camelgames.doomsdayserver.GameEnums.ValleyActAlliGrade;
import com.camelgames.doomsdayserver.GameEnums.ValleyActStatus;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "valley_act_")
public class ValleyAct extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "valley_act";

    private long actId;// 索引,活动Id
    private long previewTime; // 展示期
    private long startTime; // 活动开始
    private long endTime; // 活动结束
    private long endviewTime; // 活动结束展示时间

    // 小组赛
//    private long groupDay1; // 小组赛第一天 可准备第二天的布局
//    private long groupDay2; // 小组赛第二天 使用第一天的布局创建镜像开始战斗，同时准备第三天的布局
//    private long groupDay3;
//    private long groupDay4;
//    private long groupDay5;
    private List<Long> groupStageDays; // 小组赛日程 5天，第1天只能准备，第5天只能战斗，共准备4天，战斗4天
//    private long finalDay1; // 1/16决赛准备期
//    private long finalDay2; // 1/16决赛战斗期，1/8决赛准备期，准备的布局淘汰后用不上
//    private long finalDay3; // 1/8
//    private long finalDay4; // 1/4
//    private long finalDay5; // 半决赛
//    private long finalDay6; // 决赛
    private List<Long> finalStageDays; // 淘汰赛日程

    private boolean groupStagePrepared; // 小组赛分组结束
    private boolean top32Prepared; // 淘汰赛抽签完成
    private boolean top16Prepared; // 16强初始化
    private boolean top8Prepared;
    private boolean top4Prepared;
    private boolean top2Prepared;
    private boolean championPrepared;
    private boolean group1DefPrepared;
    private boolean group2DefPrepared;
    private boolean group3DefPrepared;
    private boolean group4DefPrepared;
    private boolean top32DefPrepared;
    private boolean top16DefPrepared;
    private boolean top8DefPrepared;
    private boolean top4DefPrepared;
    private boolean top2DefPrepared;

    private transient Object[] oldColumnValue;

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

    public boolean inFinalStage(long now) {
        long interval = finalStageDays.get(1) - finalStageDays.get(0);
        return now >= finalStageDays.get(0) && now < finalStageDays.get(FinalStageDay.TOP2.id() - 1) + interval;
    }

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        actId = rs.getLong("act_id");
        previewTime = rs.getLong("preview_time");
        startTime = rs.getLong("start_time");
        endTime = rs.getLong("end_time");
        endviewTime = rs.getLong("endview_time");
        groupStageDays = Lists.newArrayList();
        for (int i = 1; i <= 5; i++) {
            groupStageDays.add(rs.getLong("group_day_" + i));
        }
        finalStageDays = Lists.newArrayList();
        for (int i = 1; i <= 10; i++) {
            finalStageDays.add(rs.getLong("final_day_" + i));
        }
        groupStagePrepared = rs.getBoolean("group_stage_prepared");
        top32Prepared = rs.getBoolean("top32_prepared");
        top16Prepared = rs.getBoolean("top16_prepared");
        top8Prepared = rs.getBoolean("top8_prepared");
        top4Prepared = rs.getBoolean("top4_prepared");
        top2Prepared = rs.getBoolean("top2_prepared");
        championPrepared = rs.getBoolean("champion_prepared");
        group1DefPrepared = rs.getBoolean("group_1_def_prepared");
        group2DefPrepared = rs.getBoolean("group_2_def_prepared");
        group3DefPrepared = rs.getBoolean("group_3_def_prepared");
        group4DefPrepared = rs.getBoolean("group_4_def_prepared");
        top32DefPrepared = rs.getBoolean("top_32_def_prepared");
        top16DefPrepared = rs.getBoolean("top_16_def_prepared");
        top8DefPrepared = rs.getBoolean("top_8_def_prepared");
        top4DefPrepared = rs.getBoolean("top_4_def_prepared");
        top2DefPrepared = rs.getBoolean("top_2_def_prepared");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "act_id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "act_id", "preview_time", "start_time", "end_time", "endview_time", "group_day_1",
                "group_day_2", "group_day_3", "group_day_4", "group_day_5", "final_day_1", "final_day_2", "final_day_3",
                "final_day_4", "final_day_5", "final_day_6", "final_day_7", "final_day_8", "final_day_9",
                "final_day_10", "group_stage_prepared", "top32_prepared", "top16_prepared", "top8_prepared",
                "top4_prepared", "top2_prepared", "champion_prepared", "group_1_def_prepared", "group_2_def_prepared",
                "group_3_def_prepared", "group_4_def_prepared", "top_32_def_prepared", "top_16_def_prepared",
                "top_8_def_prepared", "top_4_def_prepared", "top_2_def_prepared" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { actId, previewTime, startTime, endTime, endviewTime, groupStageDays.get(0),
                groupStageDays.get(1), groupStageDays.get(2), groupStageDays.get(3), groupStageDays.get(4),
                finalStageDays.get(0), finalStageDays.get(1), finalStageDays.get(2), finalStageDays.get(3),
                finalStageDays.get(4), finalStageDays.get(5), finalStageDays.get(6), finalStageDays.get(7),
                finalStageDays.get(8), finalStageDays.get(9), groupStagePrepared, top32Prepared, top16Prepared,
                top8Prepared, top4Prepared, top2Prepared, championPrepared, group1DefPrepared, group2DefPrepared,
                group3DefPrepared, group4DefPrepared, top32DefPrepared, top16DefPrepared, top8DefPrepared,
                top4DefPrepared, top2DefPrepared };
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

    public boolean isTop32Prepared() {
        return top32Prepared;
    }

    public void setTop32Prepared(boolean top32Prepared) {
        this.top32Prepared = top32Prepared;
    }

    public boolean isTop16Prepared() {
        return top16Prepared;
    }

    public void setTop16Prepared(boolean top16Prepared) {
        this.top16Prepared = top16Prepared;
    }

    public boolean isTop8Prepared() {
        return top8Prepared;
    }

    public void setTop8Prepared(boolean top8Prepared) {
        this.top8Prepared = top8Prepared;
    }

    public boolean isTop4Prepared() {
        return top4Prepared;
    }

    public void setTop4Prepared(boolean top4Prepared) {
        this.top4Prepared = top4Prepared;
    }

    public boolean isTop2Prepared() {
        return top2Prepared;
    }

    public void setTop2Prepared(boolean top2Prepared) {
        this.top2Prepared = top2Prepared;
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
    
    public boolean isTop32DefPrepared() {
        return top32DefPrepared;
    }

    public void setTop32DefPrepared(boolean top32DefPrepared) {
        this.top32DefPrepared = top32DefPrepared;
    }

    public boolean isTop16DefPrepared() {
        return top16DefPrepared;
    }

    public void setTop16DefPrepared(boolean top16DefPrepared) {
        this.top16DefPrepared = top16DefPrepared;
    }

    public boolean isTop8DefPrepared() {
        return top8DefPrepared;
    }

    public void setTop8DefPrepared(boolean top8DefPrepared) {
        this.top8DefPrepared = top8DefPrepared;
    }

    public boolean isTop4DefPrepared() {
        return top4DefPrepared;
    }

    public void setTop4DefPrepared(boolean top4DefPrepared) {
        this.top4DefPrepared = top4DefPrepared;
    }

    public boolean isTop2DefPrepared() {
        return top2DefPrepared;
    }

    public void setTop2DefPrepared(boolean top2DefPrepared) {
        this.top2DefPrepared = top2DefPrepared;
    }

    public boolean isChampionPrepared() {
        return championPrepared;
    }

    public void setChampionPrepared(boolean championPrepared) {
        this.championPrepared = championPrepared;
    }
    /*
     * Getter and Setter End
     */

    public boolean isSettle() {
        ValleyActStatus status = getActStatus();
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
        case TOP32PREPARE:
            return top32Prepared;
        case TOP32:
            return top32DefPrepared;
        case TOP16PREPARE:
            return top16Prepared;
        case TOP16:
            return top16DefPrepared;
        case TOP8PREPARE:
            return top8Prepared;
        case TOP8:
            return top8DefPrepared;
        case TOP4PREPARE:
            return top4Prepared;
        case TOP4:
            return top4DefPrepared;
        case TOP2PREPARE:
            return top2Prepared;
        case TOP2:
            return top2DefPrepared;
        case RESULT:
            return championPrepared;
        default:
            return true;
        }
    }
    
    public boolean canLayout() {
        ValleyActStatus status = getActStatus();
        switch(status) {
        case GROUP1:
        case GROUP2:
        case GROUP3:
        case GROUP4:
        case TOP32PREPARE:
        case TOP16PREPARE:
        case TOP8PREPARE:
        case TOP4PREPARE:
        case TOP2PREPARE:
            return true;
        default:
            return false;
        }
    }

    public boolean inFight() {
        long now = Time.nowLong();
        if ((groupStageDays.get(1) <= now && now < finalStageDays.get(0)) || 
            (finalStageDays.get(1) <= now && now < finalStageDays.get(2)) ||
            (finalStageDays.get(3) <= now && now < finalStageDays.get(4)) ||
            (finalStageDays.get(5) <= now && now < finalStageDays.get(6)) ||
            (finalStageDays.get(7) <= now && now < finalStageDays.get(8)) ||
            (finalStageDays.get(9) <= now && now < endTime)) {
            return true;
        }
        return false;
    }
    
    public int getCurrentGrade() {
        long now = Time.nowLong();
        if (previewTime <= now && now < groupStageDays.get(0)) {
            return 0;
        }
        if (groupStageDays.get(0) <= now && now < finalStageDays.get(0)) {
            return ValleyActAlliGrade.Group.id();
        }
        if (finalStageDays.get(0) <= now && now < finalStageDays.get(2)) {
            return ValleyActAlliGrade.Top32.id();
        }
        if (finalStageDays.get(2) <= now && now < finalStageDays.get(4)) {
            return ValleyActAlliGrade.Top16.id();
        }
        if (finalStageDays.get(4) <= now && now < finalStageDays.get(6)) {
            return ValleyActAlliGrade.Top8.id();
        }
        if (finalStageDays.get(6) <= now && now < finalStageDays.get(8)) {
            return ValleyActAlliGrade.Top4.id();
        }
        if (finalStageDays.get(8) <= now && now < endviewTime) {
            return ValleyActAlliGrade.Top2.id();
        }
        return 0;
    }
    
    public ValleyActStatus getActStatus() {
        long now = Time.nowLong();
        if(now > endviewTime) {
        	return ValleyActStatus.FINISH;
        }
        if (previewTime <= now && now < groupStageDays.get(0)) {
            return ValleyActStatus.PREVIEW;
        }
        if (groupStageDays.get(0) <= now && now < groupStageDays.get(1)) {
            return ValleyActStatus.GROUP1;
        }
        if (groupStageDays.get(1) <= now && now < groupStageDays.get(2)) {
            return ValleyActStatus.GROUP2;
        }
        if (groupStageDays.get(2) <= now && now < groupStageDays.get(3)) {
            return ValleyActStatus.GROUP3;
        }
        if (groupStageDays.get(3) <= now && now < groupStageDays.get(4)) {
            return ValleyActStatus.GROUP4;
        }
        if (groupStageDays.get(4) <= now && now < finalStageDays.get(0)) {
            return ValleyActStatus.GROUP5;
        }
        if (finalStageDays.get(0) <= now && now < finalStageDays.get(1)) {
            return ValleyActStatus.TOP32PREPARE;
        }
        if (finalStageDays.get(1) <= now && now < finalStageDays.get(2)) {
            return ValleyActStatus.TOP32;
        }
        if (finalStageDays.get(2) <= now && now < finalStageDays.get(3)) {
            return ValleyActStatus.TOP16PREPARE;
        }
        if (finalStageDays.get(3) <= now && now < finalStageDays.get(4)) {
            return ValleyActStatus.TOP16;
        }
        if (finalStageDays.get(4) <= now && now < finalStageDays.get(5)) {
            return ValleyActStatus.TOP8PREPARE;
        }
        if (finalStageDays.get(5) <= now && now < finalStageDays.get(6)) {
            return ValleyActStatus.TOP8;
        }
        if (finalStageDays.get(6) <= now && now < finalStageDays.get(7)) {
            return ValleyActStatus.TOP4PREPARE;
        }
        if (finalStageDays.get(7) <= now && now < finalStageDays.get(8)) {
            return ValleyActStatus.TOP4;
        }
        if (finalStageDays.get(8) <= now && now < finalStageDays.get(9)) {
            return ValleyActStatus.TOP2PREPARE;
        }
        if (finalStageDays.get(9) <= now && now < endTime) {
            return ValleyActStatus.TOP2;
        }
        if (endTime <= now && now < endviewTime) {
            return ValleyActStatus.RESULT;
        }
        
        return null;
    }

    public ValleyActStatus getActStatus(long startTime) {
        if (previewTime <= startTime && startTime < groupStageDays.get(0)) {
            return ValleyActStatus.PREVIEW;
        }
        if (groupStageDays.get(0) <= startTime && startTime < groupStageDays.get(1)) {
            return ValleyActStatus.GROUP1;
        }
        if (groupStageDays.get(1) <= startTime && startTime < groupStageDays.get(2)) {
            return ValleyActStatus.GROUP2;
        }
        if (groupStageDays.get(2) <= startTime && startTime < groupStageDays.get(3)) {
            return ValleyActStatus.GROUP3;
        }
        if (groupStageDays.get(3) <= startTime && startTime < groupStageDays.get(4)) {
            return ValleyActStatus.GROUP4;
        }
        if (groupStageDays.get(4) <= startTime && startTime < finalStageDays.get(0)) {
            return ValleyActStatus.GROUP5;
        }
        if (finalStageDays.get(0) <= startTime && startTime < finalStageDays.get(1)) {
            return ValleyActStatus.TOP32PREPARE;
        }
        if (finalStageDays.get(1) <= startTime && startTime < finalStageDays.get(2)) {
            return ValleyActStatus.TOP32;
        }
        if (finalStageDays.get(2) <= startTime && startTime < finalStageDays.get(3)) {
            return ValleyActStatus.TOP16PREPARE;
        }
        if (finalStageDays.get(3) <= startTime && startTime < finalStageDays.get(4)) {
            return ValleyActStatus.TOP16;
        }
        if (finalStageDays.get(4) <= startTime && startTime < finalStageDays.get(5)) {
            return ValleyActStatus.TOP8PREPARE;
        }
        if (finalStageDays.get(5) <= startTime && startTime < finalStageDays.get(6)) {
            return ValleyActStatus.TOP8;
        }
        if (finalStageDays.get(6) <= startTime && startTime < finalStageDays.get(7)) {
            return ValleyActStatus.TOP4PREPARE;
        }
        if (finalStageDays.get(7) <= startTime && startTime < finalStageDays.get(8)) {
            return ValleyActStatus.TOP4;
        }
        if (finalStageDays.get(8) <= startTime && startTime < finalStageDays.get(9)) {
            return ValleyActStatus.TOP2PREPARE;
        }
        if (finalStageDays.get(9) <= startTime && startTime < endTime) {
            return ValleyActStatus.TOP2;
        }
        if (endTime <= startTime && startTime < endviewTime) {
            return ValleyActStatus.RESULT;
        }
        return null;
    }

    public boolean isActValid() {
        return this.previewTime <= Time.nowLong() && Time.nowLong() <= this.endviewTime;
    }

    public Long getActStatusStartTime() {
        long now = Time.nowLong();
        if (previewTime <= now && now <= startTime) {
            return previewTime;
        }
        if (this.inGroupStage(now)) {
            long interval = groupStageDays.get(1) - groupStageDays.get(0);
            for (int i = 0; i < groupStageDays.size(); i++) {
                long startTime = groupStageDays.get(i);
                long endTime = startTime + interval;
                if (startTime <= now && now <= endTime) {
                    return startTime;
                }
            }
        }
        if (this.inFinalStage(now)) {
            long interval = finalStageDays.get(1) - finalStageDays.get(0);
            for (int i = 0; i < finalStageDays.size(); i++) {
                long startTime = finalStageDays.get(i);
                long endTime = finalStageDays.get(i) + interval;
                if (startTime <= now && now <= endTime) {
                    return startTime;
                }
            }
        }
        if (endTime <= now && now <= this.endviewTime) {
            return endTime;
        }
        if (endviewTime <= now) {
            return endviewTime;
        }
        return endviewTime;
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
}
